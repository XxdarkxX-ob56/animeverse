package com.example

import com.example.data.catalog.SeedCatalog
import com.example.data.model.AnimeStatus
import com.example.data.model.AnimeSummary
import com.example.data.model.AutoSourceDoc
import com.example.data.model.CatalogCategoryFilter
import com.example.data.model.EpisodeUi
import com.example.data.model.MediaCategory
import com.example.data.model.MediaStreamFormat
import com.example.data.model.MembershipSubscription
import com.example.data.model.PlaybackPreferences
import com.example.data.model.PlaybackServer
import com.example.data.model.SourceCheckStatus
import com.example.data.model.SourceVerification
import com.example.data.remote.SmartSourceResolver
import com.google.firebase.Timestamp
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.Date

class SmartServerTest {

    @Test
    fun darkServerPrioritizesDifferentAuthorizedSourceFromZeus() {
        val urls = listOf(
            "https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4",
            "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4",
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        )
        val resolved = SmartSourceResolver.buildSmartServerSources(
            animeId = "open_sintel",
            seasonNumber = 1,
            episodeNumber = 1,
            standardUrls = urls,
            includeOmega = false
        )

        assertTrue(resolved.zeusUrls.isNotEmpty())
        assertTrue(resolved.darkUrls.isNotEmpty())
        assertNotEquals(
            "DARK must select an alternate source different from ZEUS primary",
            resolved.zeusUrls.first(),
            resolved.darkUrls.first()
        )
    }

    @Test
    fun omegaServerIsBlockedWithoutActiveMembership() {
        val urls = listOf(
            "https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4",
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        )
        val omegaOnly = listOf("https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8")

        val resolvedNoMember = SmartSourceResolver.buildSmartServerSources(
            animeId = "open_sintel",
            seasonNumber = 1,
            episodeNumber = 1,
            standardUrls = urls,
            omegaDedicatedUrls = omegaOnly,
            includeOmega = false
        )

        assertTrue(resolvedNoMember.omegaUrls.isEmpty())
        assertTrue(resolvedNoMember.candidatesFor(PlaybackServer.OMEGA, isOmegaAllowed = false).isEmpty())
    }

    @Test
    fun omegaServerPrioritizesHighestQualityAndDedicatedSourcesWhenVerified() {
        val urls = listOf(
            "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4",
            "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4",
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        )
        val resolvedMember = SmartSourceResolver.buildSmartServerSources(
            animeId = "open_sintel",
            seasonNumber = 1,
            episodeNumber = 1,
            standardUrls = urls,
            includeOmega = true
        )

        assertEquals(
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            resolvedMember.omegaUrls.first()
        )
        assertTrue(resolvedMember.omegaUrls.size == 3)
    }

    @Test
    fun membershipValidityChecksActiveAndExpiration() {
        val now = 1_700_000_000_000L
        val inactive = MembershipSubscription(active = false)
        val expired = MembershipSubscription(active = true, expiresAt = Timestamp(Date(now - 5_000L)))
        val valid = MembershipSubscription(active = true, expiresAt = Timestamp(Date(now + 60_000L)))

        assertFalse(inactive.isValidAt(now))
        assertFalse(expired.isValidAt(now))
        assertTrue(valid.isValidAt(now))
    }

    @Test
    fun detectsMp4WebmHlsAndDashFormatsAccurately() {
        assertEquals(
            MediaStreamFormat.MP4,
            SourceVerification.detectStreamFormat("https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4")
        )
        assertEquals(
            MediaStreamFormat.WEBM,
            SourceVerification.detectStreamFormat("https://upload.wikimedia.org/wikipedia/commons/1/1d/Namakura_Gatana_with_music.webm")
        )
        assertEquals(
            MediaStreamFormat.HLS,
            SourceVerification.detectStreamFormat("https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8?token=abc")
        )
        assertEquals(
            MediaStreamFormat.DASH,
            SourceVerification.detectStreamFormat("https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.mpd")
        )
    }

    @Test
    fun seedCatalogProvidesDashEpisodeAndLocalizedSubtitles() {
        val sintelEp1 = SeedCatalog.openLicenseEpisodesByAnimeId["open_sintel"]?.first()
        assertTrue(sintelEp1 != null)
        assertTrue(sintelEp1!!.subtitleUrls.containsKey("Español"))
        assertTrue(sintelEp1.subtitleUrls.containsKey("English"))

        val tosEps = SeedCatalog.openLicenseEpisodesByAnimeId["open_tears_of_steel"].orEmpty()
        assertTrue(tosEps.any { SourceVerification.detectStreamFormat(it.videoUrl) == MediaStreamFormat.DASH })
    }

    @Test
    fun errorRecoveryFiltersFailedUrlsAndStripsExternalRedirectHosts() {
        val failedUrl = "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4"
        val healthyHls = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        val healthyDash = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.mpd"

        val resolved = SmartSourceResolver.buildSmartServerSources(
            animeId = "open_tears_of_steel",
            seasonNumber = 1,
            episodeNumber = 3,
            standardUrls = listOf(
                "https://www.crunchyroll.com/watch/forbidden",
                "https://www.netflix.com/watch/forbidden",
                failedUrl,
                healthyDash,
                healthyHls
            ),
            failedUrls = listOf(failedUrl),
            subtitleUrls = mapOf("Español" to "animeverse://subtitles/open_tos_s1_e3/es.vtt"),
            includeOmega = false
        )

        assertFalse(resolved.zeusUrls.contains(failedUrl))
        assertFalse(resolved.zeusUrls.any { it.contains("crunchyroll.com") || it.contains("netflix.com") })
        assertEquals(healthyDash, resolved.zeusUrls.first())
        assertEquals(healthyHls, resolved.darkUrls.first())
        val zeusMeta = resolved.sourceMetadata[PlaybackServer.ZEUS.key]
        assertEquals(SourceCheckStatus.WORKING, zeusMeta?.status)
        assertEquals(MediaStreamFormat.DASH, zeusMeta?.format)
        assertTrue(zeusMeta?.availableQualities?.contains("1080p") == true)
        assertTrue(resolved.subtitleUrls.containsKey("Español"))
    }

    @Test
    fun unavailableMessageMatchesInAppPlayerRequirementWithoutRedirects() {
        assertEquals(
            "Este episodio todavía no está disponible en nuestro reproductor",
            SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER
        )
        val defaults = PlaybackPreferences()
        assertEquals("zeus", defaults.lastServer)
        assertEquals(1.0, defaults.playbackSpeed, 0.001)
        assertTrue(defaults.subtitlesOn)
    }

    @Test
    fun autoSourceDocMatchesFirestoreRulesSchemaFields() {
        val doc = AutoSourceDoc(
            id = "open_sintel_s1_e1_zeus",
            animeId = "open_sintel",
            seasonNumber = 1,
            episodeNumber = 1,
            serverTier = "zeus",
            videoUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            providerName = "Archive.org (CC)",
            healthy = true,
            qualityLabel = "1080p"
        )
        assertEquals("Archive.org (CC)", doc.providerName)
        assertEquals("1080p", doc.qualityLabel)
        assertTrue(doc.healthy)
    }

    @Test
    fun catalogCategoryFilterMatchesPopularRecentClassicMovieAndSeasons() {
        val classicSeasons = AnimeSummary(
            id = "mal_813",
            title = "Dragon Ball Z",
            synopsis = "Clásico",
            coverUrl = "",
            bannerUrl = "",
            genres = listOf("Acción"),
            year = 1989,
            status = AnimeStatus.Finished,
            seasonsCount = 9,
            episodesCount = 291,
            rating = 8.7,
            popularityRank = 10,
            languages = listOf("Español Latino"),
            mediaCategory = MediaCategory.SERIES
        )
        val recentMovie = AnimeSummary(
            id = "recent_movie",
            title = "Estreno Película",
            synopsis = "Reciente",
            coverUrl = "",
            bannerUrl = "",
            genres = listOf("Fantasía"),
            year = 2024,
            status = AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = 1,
            rating = 8.4,
            popularityRank = 15,
            languages = listOf("Japonés"),
            mediaCategory = MediaCategory.MOVIE,
            premiere = true
        )

        assertTrue(CatalogCategoryFilter.CLASSIC.matches(classicSeasons))
        assertFalse(CatalogCategoryFilter.CLASSIC.matches(recentMovie))
        assertTrue(CatalogCategoryFilter.SEASONS.matches(classicSeasons))
        assertFalse(CatalogCategoryFilter.SEASONS.matches(recentMovie))
        assertTrue(CatalogCategoryFilter.RECENT.matches(recentMovie))
        assertTrue(CatalogCategoryFilter.MOVIE.matches(recentMovie))
        assertTrue(CatalogCategoryFilter.POPULAR.matches(classicSeasons))
    }

    @Test
    fun resolverDropsPermanent404UrlsWhileKeepingStreamsOnTransientTimeout() = runBlocking {
        val deadUrl = "https://archive.org/download/Sintel/dead-404.mp4"
        val timedOutValidUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val url = chain.request().url.toString()
                if (url == deadUrl) {
                    Response.Builder()
                        .request(chain.request())
                        .protocol(Protocol.HTTP_1_1)
                        .code(404)
                        .message("Not Found")
                        .body("".toResponseBody("text/plain".toMediaType()))
                        .build()
                } else {
                    throw IOException("Simulated probe timeout")
                }
            }
            .build()

        val resolver = SmartSourceResolver(db = null, auth = null, httpClient = mockHttp)
        val ep = EpisodeUi(
            id = "ep1",
            animeId = "open_sintel",
            seasonNumber = 1,
            episodeNumber = 1,
            title = "Ep 1",
            synopsis = "",
            thumbnailUrl = "",
            durationSeconds = 600,
            videoUrl = deadUrl,
            languages = listOf("Español Latino"),
            fallbackVideoUrls = listOf(timedOutValidUrl)
        )

        val resolved = resolver.resolveForEpisode(null, ep, includeOmega = false, forceRefresh = true)
        assertFalse(resolved.zeusUrls.contains(deadUrl))
        assertTrue(resolved.zeusUrls.contains(timedOutValidUrl))
    }

    @Test
    fun diagnosticTelemetryRedactsTokensAndApiKeys() {
        com.example.data.model.DiagnosticTelemetry.clearForTest()
        com.example.data.model.DiagnosticTelemetry.recordError(
            "TestApi",
            "Failed with Authorization Bearer eyJhbGciOiJSUzI1NiJ9.abc.xyz and ?key=AIzaSyDummySecretKey1234567890123&token=mySecretToken99"
        )
        val entries = com.example.data.model.DiagnosticTelemetry.recentErrors()
        assertEquals(1, entries.size)
        val logged = entries.first()
        assertFalse(logged.contains("eyJhbGciOiJSUzI1NiJ9"))
        assertFalse(logged.contains("AIzaSyDummySecretKey"))
        assertFalse(logged.contains("mySecretToken99"))
        assertTrue(logged.contains("[REDACTED]"))
    }
}
