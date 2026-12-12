package com.example

import com.example.data.model.EpisodeUi
import com.example.data.model.SourceEmbedPolicy
import com.example.data.model.SourceVerification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SourceVerificationTest {

    @Test
    fun `empty source reports unavailable message`() {
        val result = SourceVerification.verify("")
        assertEquals(SourceEmbedPolicy.UNAVAILABLE, result.policy)
        assertEquals("Actualmente no disponible", result.messageEs)
        assertFalse(result.isPlayableInsideApp)
    }

    @Test
    fun `external platforms require official platform without redirect`() {
        val urls = listOf(
            "https://www.crunchyroll.com/series/GY9PJ5KWR/naruto",
            "https://www.primevideo.com/detail/example",
            "https://www.netflix.com/title/70205012",
            "https://www.disneyplus.com/movies/the-simpsons-movie/259261",
            "https://www.max.com/"
        )
        urls.forEach { url ->
            val res = SourceVerification.verify(url)
            assertEquals("Expected external-only for $url", SourceEmbedPolicy.REQUIRES_OFFICIAL_PLATFORM, res.policy)
            assertEquals("Este contenido necesita abrirse en su plataforma oficial", res.messageEs)
            assertFalse(res.isPlayableInsideApp)
        }
    }

    @Test
    fun `direct streams and local content uris are embeddable`() {
        val valid = listOf(
            "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            "https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4",
            "content://media/picker/0/com.android.providers.media.photopicker/media/100"
        )
        valid.forEach { url ->
            val res = SourceVerification.verify(url)
            assertEquals("Expected direct embed for $url", SourceEmbedPolicy.EMBEDDABLE_DIRECT, res.policy)
            assertTrue(res.isPlayableInsideApp)
        }
    }

    @Test
    fun `youtube trailer resolves to embedded trailer url`() {
        val res = SourceVerification.verify("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        assertEquals(SourceEmbedPolicy.EMBEDDABLE_OFFICIAL_TRAILER, res.policy)
        assertEquals("https://www.youtube.com/embed/dQw4w9WgXcQ", res.normalizedUrl)
        assertTrue(res.isPlayableInsideApp)
    }

    @Test
    fun `episode filters out non embeddable links from playable list`() {
        val ep = EpisodeUi(
            id = "ep1",
            animeId = "naruto",
            seasonNumber = 1,
            episodeNumber = 1,
            title = "Episodio 1",
            synopsis = "",
            thumbnailUrl = "",
            durationSeconds = 1440,
            videoUrl = "https://www.crunchyroll.com/watch/12345",
            languages = listOf("Español Latino"),
            fallbackVideoUrls = listOf("https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4")
        )
        assertNotNull(ep.externalPlatformVerification)
        assertEquals(
            listOf("https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4"),
            ep.allPlayableUrls
        )
    }
}
