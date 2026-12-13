package com.example.data.remote

import com.example.data.model.AnimeSummary
import com.example.data.model.ApiDiagnosticItem
import com.example.data.model.AutoSourceDoc
import com.example.data.model.DiagnosticHealthStatus
import com.example.data.model.DiagnosticTelemetry
import com.example.data.model.EpisodeUi
import com.example.data.model.ManagedSourceRecord
import com.example.data.model.MediaStreamFormat
import com.example.data.model.PlaybackServer
import com.example.data.model.SmartServerSources
import com.example.data.model.SourceCheckStatus
import com.example.data.model.SourceVerification
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class SmartSourceResolver(
    private val db: FirebaseFirestore? = null,
    private val auth: FirebaseAuth? = null,
    private val archiveApi: ArchiveOrgApiService = ArchiveOrgApiService.create(),
    private val httpClient: OkHttpClient = defaultHealthClient()
) {
    private data class CachedHealth(val healthy: Boolean, val permanentDead: Boolean, val checkedAtMs: Long)
    data class ProbeOutcome(val healthy: Boolean, val permanentDead: Boolean)

    private val healthCache = ConcurrentHashMap<String, CachedHealth>()
    private val resolvedCache = ConcurrentHashMap<String, SmartServerSources>()

    suspend fun resolveForEpisode(
        anime: AnimeSummary?,
        episode: EpisodeUi,
        includeOmega: Boolean,
        forceRefresh: Boolean = false
    ): SmartServerSources {
        val cacheKey = "${episode.animeId}_s${episode.seasonNumber}_e${episode.episodeNumber}_o$includeOmega"
        if (!forceRefresh) {
            resolvedCache[cacheKey]?.let { cached ->
                if (cached.hasAnyPlayableSource) return cached
            }
        }

        val collected = linkedSetOf<String>()
        val omegaCollected = linkedSetOf<String>()

        // 1. Episode's built-in / Firestore / custom authorized URLs
        episode.allPlayableUrls.forEach { collected.add(it) }

        // 2. Query Firestore autoSources (ZEUS / DARK)
        val safeAnimeId = sanitizeId(episode.animeId)
        if (db != null) {
            val autoDocs = fetchAutoSources(safeAnimeId, episode.seasonNumber, episode.episodeNumber)
            autoDocs.filter { it.healthy && SourceVerification.isDirectEmbeddable(it.videoUrl) }
                .forEach { doc ->
                    if (doc.serverTier == PlaybackServer.OMEGA.key) {
                        if (includeOmega) omegaCollected.add(doc.videoUrl)
                    } else {
                        collected.add(doc.videoUrl)
                    }
                }

            // 3. Query protected /omegaSources ONLY when server-verified membership is active
            if (includeOmega) {
                val omegaDocs = fetchOmegaSources(safeAnimeId, episode.seasonNumber, episode.episodeNumber)
                omegaDocs.filter { it.healthy && SourceVerification.isDirectEmbeddable(it.videoUrl) }
                    .sortedByDescending { scoreStreamQuality(it.videoUrl) }
                    .forEach { omegaCollected.add(it.videoUrl) }
            }
        }

        // 4. If no direct stream found yet, attempt automatic legal discovery via Archive.org public-domain/CC API
        if (collected.isEmpty() && anime != null) {
            val discovered = discoverArchiveOrgAuthorizedUrls(anime, episode)
            discovered.forEach { collected.add(it) }
        }

        // 5. Health-check candidate URLs (non-local HTTP/HTTPS) and tolerate transient probe timeouts
        val allToCheck = (collected + omegaCollected).toList()
        val healthySet = linkedSetOf<String>()
        val failedSet = linkedSetOf<String>()
        val permanentDeadSet = linkedSetOf<String>()
        val checkedAt = System.currentTimeMillis()
        var checkedCount = 0
        for (url in allToCheck) {
            checkedCount++
            if (url.startsWith("content://", ignoreCase = true) || url.startsWith("file://", ignoreCase = true)) {
                healthySet.add(url)
                continue
            }
            val outcome = probeUrlHealth(url, bypassCache = forceRefresh)
            if (outcome.healthy) {
                healthySet.add(url)
            } else if (outcome.permanentDead) {
                failedSet.add(url)
                permanentDeadSet.add(url)
                markAutoSourceUnhealthyInFirestore(safeAnimeId, episode.seasonNumber, episode.episodeNumber, url)
            } else {
                failedSet.add(url)
            }
        }

        val healthyStandard = collected.filter { it in healthySet }.ifEmpty {
            collected.filter { it !in permanentDeadSet }
        }
        val healthyOmegaSpecific = omegaCollected.filter { it in healthySet }.ifEmpty {
            omegaCollected.filter { it !in permanentDeadSet }
        }

        // Persist newly discovered healthy URLs to /autoSources for fast future lookups
        val verifiedOnlyStandard = collected.filter { it in healthySet }
        if (verifiedOnlyStandard.isNotEmpty() && episode.allPlayableUrls.isEmpty()) {
            persistAutoDiscoveredSources(
                animeId = safeAnimeId,
                seasonNumber = episode.seasonNumber,
                episodeNumber = episode.episodeNumber,
                urls = verifiedOnlyStandard
            )
        }

        val audioLang = episode.languages.firstOrNull() ?: "Español Latino"
        val result = buildSmartServerSources(
            animeId = episode.animeId,
            seasonNumber = episode.seasonNumber,
            episodeNumber = episode.episodeNumber,
            standardUrls = healthyStandard,
            omegaDedicatedUrls = healthyOmegaSpecific,
            failedUrls = permanentDeadSet.toList(),
            audioLanguage = audioLang,
            subtitleUrls = episode.subtitleUrls,
            includeOmega = includeOmega,
            checkedUrlsCount = checkedCount,
            checkedAtMs = checkedAt
        )
        resolvedCache[cacheKey] = result
        return result
    }

    suspend fun reportPlaybackFailureAndRefresh(
        anime: AnimeSummary?,
        episode: EpisodeUi,
        failedUrl: String,
        includeOmega: Boolean
    ): SmartServerSources {
        DiagnosticTelemetry.recordError("Reproductor", "Fallo de fuente en ${episode.animeId} T${episode.seasonNumber}E${episode.episodeNumber}")
        healthCache[failedUrl] = CachedHealth(healthy = false, permanentDead = false, checkedAtMs = System.currentTimeMillis())
        val safeAnimeId = sanitizeId(episode.animeId)
        markAutoSourceUnhealthyInFirestore(safeAnimeId, episode.seasonNumber, episode.episodeNumber, failedUrl)
        resolvedCache.keys.filter { it.startsWith("${episode.animeId}_s${episode.seasonNumber}_e${episode.episodeNumber}") }
            .forEach { resolvedCache.remove(it) }
        return resolveForEpisode(anime, episode, includeOmega, forceRefresh = true)
    }

    suspend fun checkUrlHealthy(url: String, bypassCache: Boolean = false): Boolean =
        probeUrlHealth(url, bypassCache).healthy

    suspend fun probeArchiveOrgHealth(): ApiDiagnosticItem {
        val started = System.currentTimeMillis()
        return try {
            val res = archiveApi.searchPublicDomainVideos(query = "title:(Sintel)", rows = 1)
            val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
            val count = res.response?.docs?.size ?: 0
            ApiDiagnosticItem(
                name = "Archive.org",
                status = DiagnosticHealthStatus.OK,
                latencyMs = latency,
                detail = "Dominio público / CC ($count resultado)"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
            DiagnosticTelemetry.recordError("Archive.org", e.message)
            ApiDiagnosticItem(
                name = "Archive.org",
                status = DiagnosticHealthStatus.DEGRADED,
                latencyMs = latency,
                detail = DiagnosticTelemetry.sanitize(e.message).ifBlank { "Timeout o error de red" }
            )
        }
    }

    suspend fun probeUrlHealth(url: String, bypassCache: Boolean = false): ProbeOutcome {
        val now = System.currentTimeMillis()
        if (!bypassCache) {
            healthCache[url]?.let { cached ->
                val ttl = if (cached.healthy) HEALTH_CACHE_OK_TTL_MS else HEALTH_CACHE_FAIL_TTL_MS
                if (now - cached.checkedAtMs < ttl) {
                    return ProbeOutcome(healthy = cached.healthy, permanentDead = cached.permanentDead)
                }
            }
        }
        val outcome = withContext(Dispatchers.IO) {
            try {
                val headReq = Request.Builder()
                    .url(url)
                    .head()
                    .header("User-Agent", "AnimeVerse/1.0 (Android; SourceCheck)")
                    .build()
                httpClient.newCall(headReq).execute().use { resp ->
                    if (resp.isSuccessful) return@withContext ProbeOutcome(healthy = true, permanentDead = false)
                    if (resp.code == 404 || resp.code == 410) {
                        return@withContext ProbeOutcome(healthy = false, permanentDead = true)
                    }
                    if (resp.code != 405 && resp.code != 501 && resp.code != 403) {
                        return@withContext ProbeOutcome(healthy = false, permanentDead = false)
                    }
                }
                // Fallback tiny ranged GET for CDNs rejecting HEAD
                val rangeReq = Request.Builder()
                    .url(url)
                    .get()
                    .header("Range", "bytes=0-1023")
                    .header("User-Agent", "AnimeVerse/1.0 (Android; SourceCheck)")
                    .build()
                httpClient.newCall(rangeReq).execute().use { resp ->
                    when {
                        resp.isSuccessful || resp.code == 206 -> ProbeOutcome(healthy = true, permanentDead = false)
                        resp.code == 404 || resp.code == 410 || resp.code == 403 -> ProbeOutcome(healthy = false, permanentDead = true)
                        else -> ProbeOutcome(healthy = false, permanentDead = false)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DiagnosticTelemetry.recordError("ProbeStream", e.message)
                ProbeOutcome(healthy = false, permanentDead = false)
            }
        }
        healthCache[url] = CachedHealth(
            healthy = outcome.healthy,
            permanentDead = outcome.permanentDead,
            checkedAtMs = now
        )
        return outcome
    }

    private suspend fun fetchAutoSources(
        safeAnimeId: String,
        season: Int,
        episode: Int
    ): List<AutoSourceDoc> {
        val firestore = db ?: return emptyList()
        return try {
            firestore.collection("autoSources")
                .whereEqualTo("animeId", safeAnimeId)
                .whereEqualTo("seasonNumber", season)
                .whereEqualTo("episodeNumber", episode)
                .get(Source.DEFAULT)
                .await()
                .toObjects(AutoSourceDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun fetchOmegaSources(
        safeAnimeId: String,
        season: Int,
        episode: Int
    ): List<AutoSourceDoc> {
        val firestore = db ?: return emptyList()
        return try {
            firestore.collection("omegaSources")
                .whereEqualTo("animeId", safeAnimeId)
                .whereEqualTo("seasonNumber", season)
                .whereEqualTo("episodeNumber", episode)
                .get(Source.SERVER)
                .await()
                .toObjects(AutoSourceDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun discoverArchiveOrgAuthorizedUrls(
        anime: AnimeSummary,
        episode: EpisodeUi
    ): List<String> {
        val titleClean = anime.title
            .replace(Regex("[^a-zA-Z0-9 ]"), " ")
            .trim()
        if (titleClean.length < 3) return emptyList()

        return try {
            // Strictly search legal open-license / public-domain / Creative Commons collections on Archive.org
            val query = "title:(\"$titleClean\") AND mediatype:(movies) AND (licenseurl:*creativecommons* OR licenseurl:*publicdomain* OR collection:opensource_movies OR collection:animationandcartoons)"
            val searchResp = archiveApi.searchPublicDomainVideos(query = query, rows = 4)
            val docs = searchResp.response?.docs.orEmpty()
            val urls = linkedSetOf<String>()
            for (doc in docs.take(2)) {
                val id = doc.identifier.trim()
                if (id.isBlank()) continue
                val meta = runCatching { archiveApi.getItemMetadata(id) }.getOrNull() ?: continue
                val titleTokens = titleClean.lowercase().split(Regex("\\s+")).filter { it.length >= 3 }
                val docTitleLower = doc.title.orEmpty().lowercase()
                val matchesTitle = titleTokens.isEmpty() || titleTokens.any { it in docTitleLower }
                if (!matchesTitle) continue

                val candidateFiles = meta.files.filter { file ->
                    val nameLower = file.name.lowercase()
                    val isVideoExt = nameLower.endsWith(".mp4") || nameLower.endsWith(".webm")
                    val notSample = !nameLower.contains("_512kb") || meta.files.none { it.name.endsWith(".mp4") && !it.name.contains("_512kb") }
                    isVideoExt && notSample
                }.sortedByDescending { scoreStreamQuality(it.name) }

                candidateFiles.take(3).forEach { file ->
                    val directUrl = "https://archive.org/download/$id/${file.name.trimStart('/')}"
                    if (SourceVerification.isDirectEmbeddable(directUrl)) {
                        urls.add(directUrl)
                    }
                }
            }
            urls.toList()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    private suspend fun persistAutoDiscoveredSources(
        animeId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        urls: List<String>
    ) {
        val firestore = db ?: return
        if (auth?.currentUser == null) return
        urls.filter { it.startsWith("https://", ignoreCase = true) }.take(2).forEachIndexed { idx, url ->
            val tier = if (idx == 0) PlaybackServer.ZEUS.key else PlaybackServer.DARK.key
            val docId = sanitizeId("${animeId}_s${seasonNumber}_e${episodeNumber}_$tier")
            val qualityLabel = inferAvailableQualities(url).firstOrNull().orEmpty().ifBlank { "Auto" }.take(30)
            runCatching {
                val docRef = firestore.collection("autoSources").document(docId)
                val exists = docRef.get().await().exists()
                if (exists) {
                    docRef.update(
                        mapOf(
                            "videoUrl" to url.take(2000),
                            "providerName" to "Archive.org (CC)",
                            "healthy" to true,
                            "qualityLabel" to qualityLabel,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "animeId" to animeId,
                            "seasonNumber" to seasonNumber.coerceIn(1, 100),
                            "episodeNumber" to episodeNumber.coerceIn(1, 10000),
                            "serverTier" to tier,
                            "videoUrl" to url.take(2000),
                            "providerName" to "Archive.org (CC)",
                            "healthy" to true,
                            "qualityLabel" to qualityLabel,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }
    }

    private suspend fun markAutoSourceUnhealthyInFirestore(
        animeId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        failedUrl: String
    ) {
        val firestore = db ?: return
        if (auth?.currentUser == null) return
        runCatching {
            val snap = firestore.collection("autoSources")
                .whereEqualTo("animeId", animeId)
                .whereEqualTo("seasonNumber", seasonNumber)
                .whereEqualTo("episodeNumber", episodeNumber)
                .whereEqualTo("videoUrl", failedUrl)
                .get()
                .await()
            snap.documents.forEach { doc ->
                doc.reference.update(
                    mapOf(
                        "healthy" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .trim('_')
            .ifBlank { "item" }
            .take(128)

    companion object {
        private const val HEALTH_CACHE_OK_TTL_MS = 10 * 60 * 1000L
        private const val HEALTH_CACHE_FAIL_TTL_MS = 30 * 1000L

        private fun defaultHealthClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()

        fun scoreStreamQuality(url: String): Int {
            val lower = url.lowercase()
            return when {
                lower.contains("master.m3u8") || lower.contains("x36xhzz.m3u8") || lower.contains("1080") -> 1080
                lower.contains(".m3u8") -> 950
                lower.contains(".mpd") -> 940
                lower.contains("2048") -> 900
                lower.contains("720p") || lower.contains("_hd") || lower.contains("hd_") -> 720
                lower.endsWith(".mp4") -> 600
                lower.endsWith(".webm") -> 540
                lower.contains("512kb") || lower.contains("320x180") -> 360
                else -> 500
            }
        }

        fun inferAvailableQualities(url: String): List<String> {
            val fmt = SourceVerification.detectStreamFormat(url)
            return when (fmt) {
                MediaStreamFormat.HLS, MediaStreamFormat.DASH -> listOf("Auto", "1080p", "720p", "480p", "360p")
                else -> {
                    val score = scoreStreamQuality(url)
                    when {
                        score >= 900 -> listOf("1080p", "720p")
                        score >= 700 -> listOf("720p", "480p")
                        else -> listOf("480p", "360p")
                    }
                }
            }
        }

        /**
         * Partitions healthy embeddable URLs across ZEUS, DARK, and OMEGA and builds
         * per-server [ManagedSourceRecord] metadata with primary/secondary URL, format,
         * audio/subtitle info, available qualities, and verification status.
         */
        fun buildSmartServerSources(
            animeId: String,
            seasonNumber: Int,
            episodeNumber: Int,
            standardUrls: List<String>,
            omegaDedicatedUrls: List<String> = emptyList(),
            failedUrls: List<String> = emptyList(),
            audioLanguage: String = "Español Latino",
            subtitleUrls: Map<String, String> = emptyMap(),
            includeOmega: Boolean,
            checkedUrlsCount: Int = standardUrls.size + omegaDedicatedUrls.size + failedUrls.size,
            checkedAtMs: Long = System.currentTimeMillis()
        ): SmartServerSources {
            val failedSet = failedUrls.map { it.trim() }.toSet()
            val cleanStandard = standardUrls
                .map { it.trim() }
                .filter { it !in failedSet && SourceVerification.isDirectEmbeddable(it) }
                .distinct()

            val cleanOmegaDedicated = omegaDedicatedUrls
                .map { it.trim() }
                .filter { it !in failedSet && SourceVerification.isDirectEmbeddable(it) }
                .distinct()

            val zeusList = cleanStandard
            val zeusPrimary = zeusList.firstOrNull()

            // DARK must try an authorized source different from ZEUS first when available
            val darkList = if (cleanStandard.size > 1 && zeusPrimary != null) {
                val alternates = cleanStandard.filter { it != zeusPrimary }
                alternates + zeusPrimary
            } else {
                cleanStandard
            }

            // OMEGA uses dedicated /omegaSources + highest-quality adaptive streams, strictly gated by membership
            val omegaList = if (includeOmega) {
                (cleanOmegaDedicated + cleanStandard)
                    .distinct()
                    .sortedByDescending { scoreStreamQuality(it) }
            } else {
                emptyList()
            }

            fun recordFor(urls: List<String>, locked: Boolean = false): ManagedSourceRecord {
                val primary = urls.firstOrNull().orEmpty()
                val secondary = urls.getOrNull(1)
                val status = when {
                    locked -> SourceCheckStatus.UNCHECKED
                    primary.isNotBlank() -> SourceCheckStatus.WORKING
                    failedSet.isNotEmpty() -> SourceCheckStatus.FAILED
                    else -> SourceCheckStatus.UNCHECKED
                }
                return ManagedSourceRecord(
                    primaryUrl = primary,
                    secondaryUrl = secondary,
                    audioLanguage = audioLanguage,
                    subtitleUrls = subtitleUrls,
                    availableQualities = if (primary.isNotBlank()) inferAvailableQualities(primary) else listOf("Auto"),
                    status = status,
                    lastCheckedAtMs = checkedAtMs,
                    format = SourceVerification.detectStreamFormat(primary)
                )
            }

            val metadata = mapOf(
                PlaybackServer.ZEUS.key to recordFor(zeusList),
                PlaybackServer.DARK.key to recordFor(darkList),
                PlaybackServer.OMEGA.key to recordFor(omegaList, locked = !includeOmega)
            )

            return SmartServerSources(
                animeId = animeId,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                zeusUrls = zeusList,
                darkUrls = darkList,
                omegaUrls = omegaList,
                subtitleUrls = subtitleUrls,
                sourceMetadata = metadata,
                checkedUrlsCount = checkedUrlsCount,
                checkedAtMs = checkedAtMs,
                membershipVerified = includeOmega,
                isResolving = false
            )
        }
    }
}
