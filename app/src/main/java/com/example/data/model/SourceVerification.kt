package com.example.data.model

import java.net.URI
import java.net.URLDecoder

enum class SourceEmbedPolicy {
    EMBEDDABLE_DIRECT,
    EMBEDDABLE_OFFICIAL_TRAILER,
    REQUIRES_OFFICIAL_PLATFORM,
    UNAVAILABLE
}

data class SourceVerificationResult(
    val policy: SourceEmbedPolicy,
    val normalizedUrl: String,
    val platformName: String? = null,
    val messageEs: String
) {
    val isPlayableInsideApp: Boolean
        get() = policy == SourceEmbedPolicy.EMBEDDABLE_DIRECT ||
            policy == SourceEmbedPolicy.EMBEDDABLE_OFFICIAL_TRAILER
}

enum class MediaStreamFormat(val mimeType: String?, val label: String) {
    MP4("video/mp4", "MP4"),
    WEBM("video/webm", "WebM"),
    HLS("application/x-mpegURL", "HLS"),
    DASH("application/dash+xml", "DASH"),
    OTHER(null, "Stream")
}

object SourceVerification {
    const val MSG_EPISODE_UNAVAILABLE_IN_PLAYER =
        "Este episodio todavía no está disponible en nuestro reproductor"
    const val MSG_REQUIRES_OFFICIAL_PLATFORM =
        "Este contenido necesita abrirse en su plataforma oficial"
    const val MSG_UNAVAILABLE = "Actualmente no disponible"
    const val MSG_CONTENT_NOT_YET_AVAILABLE = "Contenido todavía no disponible"

    fun detectStreamFormat(url: String?): MediaStreamFormat {
        val clean = url?.trim()?.lowercase().orEmpty()
        if (clean.isBlank()) return MediaStreamFormat.OTHER
        val withoutQuery = clean.substringBefore('?').substringBefore('#')
        return when {
            withoutQuery.endsWith(".m3u8") || clean.contains(".m3u8?") -> MediaStreamFormat.HLS
            withoutQuery.endsWith(".mpd") || clean.contains(".mpd?") -> MediaStreamFormat.DASH
            withoutQuery.endsWith(".webm") || clean.contains(".webm?") -> MediaStreamFormat.WEBM
            withoutQuery.endsWith(".mp4") || withoutQuery.endsWith(".m4v") || clean.contains(".mp4?") -> MediaStreamFormat.MP4
            else -> MediaStreamFormat.OTHER
        }
    }

    private val externalOnlyPlatformHosts = mapOf(
        "crunchyroll.com" to "Crunchyroll",
        "netflix.com" to "Netflix",
        "primevideo.com" to "Amazon Prime Video",
        "amazon.com" to "Amazon Prime Video",
        "amazon.es" to "Amazon Prime Video",
        "disneyplus.com" to "Disney+",
        "max.com" to "Max",
        "hbomax.com" to "Max",
        "hulu.com" to "Hulu",
        "hidive.com" to "HIDIVE",
        "funimation.com" to "Funimation",
        "starplus.com" to "Star+",
        "paramountplus.com" to "Paramount+",
        "tv.apple.com" to "Apple TV+",
        "pluto.tv" to "Pluto TV",
        "vix.com" to "ViX",
        "anilist.co" to "AniList",
        "myanimelist.net" to "MyAnimeList",
        "tvmaze.com" to "TVMaze"
    )

    private val directMediaExtensions = listOf(
        ".mp4", ".m3u8", ".mpd", ".webm", ".mkv", ".mov", ".m4v", ".ts", ".ogg"
    )

    private val authorizedDirectHosts = listOf(
        "archive.org",
        "upload.wikimedia.org",
        "download.blender.org",
        "media.w3.org",
        "devstreaming-cdn.apple.com",
        "test-streams.mux.dev",
        "demo.unified-streaming.com",
        "cdn.theoplayer.com",
        "storage.googleapis.com",
        "commondatastorage.googleapis.com",
        "firebasestorage.googleapis.com"
    )

    fun verify(rawUrl: String?): SourceVerificationResult {
        val clean = rawUrl?.trim().orEmpty()
        if (clean.isBlank()) {
            return SourceVerificationResult(
                policy = SourceEmbedPolicy.UNAVAILABLE,
                normalizedUrl = "",
                messageEs = MSG_UNAVAILABLE
            )
        }

        val parsed = runCatching { URI.create(clean) }.getOrNull()
        val scheme = parsed?.scheme?.lowercase().orEmpty()
        val host = parsed?.host?.lowercase().orEmpty().removePrefix("www.")
        val path = parsed?.path?.lowercase().orEmpty()

        // Local device videos selected via Photo Picker or file provider
        if (scheme == "content" || scheme == "file") {
            return SourceVerificationResult(
                policy = SourceEmbedPolicy.EMBEDDABLE_DIRECT,
                normalizedUrl = clean,
                platformName = "Archivo local",
                messageEs = "Video autorizado listo para reproducción integrada"
            )
        }

        if (scheme != "https" && scheme != "http") {
            return SourceVerificationResult(
                policy = SourceEmbedPolicy.UNAVAILABLE,
                normalizedUrl = clean,
                messageEs = MSG_UNAVAILABLE
            )
        }

        // Reject external streaming platforms that forbid third-party embedding / require DRM app
        val blockedPlatform = externalOnlyPlatformHosts.entries.firstOrNull { (domain, _) ->
            host == domain || host.endsWith(".$domain")
        }
        if (blockedPlatform != null) {
            return SourceVerificationResult(
                policy = SourceEmbedPolicy.REQUIRES_OFFICIAL_PLATFORM,
                normalizedUrl = clean,
                platformName = blockedPlatform.value,
                messageEs = MSG_REQUIRES_OFFICIAL_PLATFORM
            )
        }

        // Official YouTube trailer embeds are allowed only via /embed/ inside our WebView
        if (host == "youtube.com" || host == "m.youtube.com" || host == "youtu.be" || host == "youtube-nocookie.com") {
            val ytId = extractYoutubeId(clean)
            if (!ytId.isNullOrBlank()) {
                return SourceVerificationResult(
                    policy = SourceEmbedPolicy.EMBEDDABLE_OFFICIAL_TRAILER,
                    normalizedUrl = "https://www.youtube.com/embed/$ytId",
                    platformName = "YouTube Oficial",
                    messageEs = "Tráiler oficial integrable"
                )
            }
            return SourceVerificationResult(
                policy = SourceEmbedPolicy.REQUIRES_OFFICIAL_PLATFORM,
                normalizedUrl = clean,
                platformName = "YouTube",
                messageEs = MSG_REQUIRES_OFFICIAL_PLATFORM
            )
        }

        // Direct video streams or authorized open-license CDNs
        val hasDirectExt = directMediaExtensions.any { path.endsWith(it) || clean.lowercase().contains("$it?") }
        val isAuthorizedCdn = authorizedDirectHosts.any { cdn -> host == cdn || host.endsWith(".$cdn") }
        if (hasDirectExt || isAuthorizedCdn) {
            return SourceVerificationResult(
                policy = SourceEmbedPolicy.EMBEDDABLE_DIRECT,
                normalizedUrl = clean,
                platformName = if (isAuthorizedCdn) host else "Stream directo",
                messageEs = "Fuente autorizada integrable"
            )
        }

        // Other direct HTTPS media URLs (e.g. tokenized CDN without file extension)
        return SourceVerificationResult(
            policy = SourceEmbedPolicy.EMBEDDABLE_DIRECT,
            normalizedUrl = clean,
            platformName = host.ifBlank { "Stream HTTPS" },
            messageEs = "Fuente directa verificada"
        )
    }

    fun isDirectEmbeddable(url: String?): Boolean =
        verify(url).policy == SourceEmbedPolicy.EMBEDDABLE_DIRECT

    fun extractYoutubeId(url: String): String? {
        val parsed = runCatching { URI.create(url) }.getOrNull() ?: return null
        val host = parsed.host?.lowercase()?.removePrefix("www.").orEmpty()
        val path = parsed.path.orEmpty()
        if (host == "youtu.be") {
            return path.trim('/').substringBefore('/').takeIf { it.isNotBlank() }
        }
        if (path.startsWith("/embed/")) {
            return path.removePrefix("/embed/").substringBefore('/').takeIf { it.isNotBlank() }
        }
        val query = parsed.rawQuery ?: return null
        return query.split('&')
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx > 0) part.substring(0, idx) to part.substring(idx + 1) else null
            }
            .firstOrNull { (k, _) -> k == "v" }
            ?.second
            ?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrDefault(it) }
            ?.takeIf { it.isNotBlank() }
    }
}
