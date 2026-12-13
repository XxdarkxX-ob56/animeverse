package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AnimeStatus(val value: String, val labelEs: String) {
    Airing("Airing", "En emisión"),
    Finished("Finished", "Finalizado"),
    Upcoming("Upcoming", "Próximamente");

    companion object {
        fun fromRaw(raw: String?): AnimeStatus =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true) }
                ?: Airing
    }
}

enum class SortOption(val labelEs: String) {
    POPULARITY("Popularidad"),
    SCORE("Calificación"),
    YEAR("Año (recientes)"),
    CHRONOLOGICAL("Cronológico"),
    TITLE("Nombre A-Z")
}

enum class MediaCategory(val key: String, val labelEs: String) {
    ALL("all", "Todo"),
    SERIES("series", "Series"),
    MOVIE("movie", "Películas"),
    SPECIAL("special", "Especiales"),
    OVA("ova", "OVAs / ONAs");

    companion object {
        fun fromRaw(raw: String?): MediaCategory = when (raw?.trim()?.uppercase()) {
            "TV", "TV_SHORT", "SERIES", "ANIMATION" -> SERIES
            "MOVIE" -> MOVIE
            "SPECIAL", "MUSIC" -> SPECIAL
            "OVA", "ONA" -> OVA
            else -> SERIES
        }
    }
}

enum class CatalogCategoryFilter(val key: String, val labelEs: String) {
    ALL("all", "Todo"),
    POPULAR("popular", "Populares"),
    RECENT("recent", "Recientes"),
    CLASSIC("classic", "Clásicos"),
    MOVIE("movie", "Películas"),
    SEASONS("seasons", "Temporadas"),
    SERIES("series", "Series"),
    OVA("ova", "OVAs / ONAs"),
    SPECIAL("special", "Especiales");

    fun matches(anime: AnimeSummary): Boolean = when (this) {
        ALL -> true
        POPULAR -> anime.popularityRank <= 50 || anime.rating >= 8.3 || anime.featured
        RECENT -> anime.year >= 2022 || anime.premiere
        CLASSIC -> anime.year in 1900..2010
        MOVIE -> anime.mediaCategory == MediaCategory.MOVIE
        SEASONS -> anime.seasonsCount > 1
        SERIES -> anime.mediaCategory == MediaCategory.SERIES
        OVA -> anime.mediaCategory == MediaCategory.OVA
        SPECIAL -> anime.mediaCategory == MediaCategory.SPECIAL
    }

    fun toApiMediaCategory(): MediaCategory = when (this) {
        MOVIE -> MediaCategory.MOVIE
        SERIES -> MediaCategory.SERIES
        OVA -> MediaCategory.OVA
        SPECIAL -> MediaCategory.SPECIAL
        else -> MediaCategory.ALL
    }
}

enum class AvailabilityStatus(val labelEs: String, val shortBadge: String) {
    DIRECT_STREAM("Disponible para reproducción integrada", "VER"),
    OFFICIAL_PLATFORM(SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER, "NO DISP."),
    CATALOG_ONLY(SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER, "NO DISP.")
}

data class OfficialPlatformLink(
    val site: String,
    val url: String,
    val isStreaming: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class AnimeCatalogItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val synopsis: String = "",
    val coverUrl: String = "",
    val bannerUrl: String = "",
    val genres: List<String> = emptyList(),
    val year: Int = 2024,
    val status: String = AnimeStatus.Finished.value,
    val seasonsCount: Int = 1,
    val episodesCount: Int = 1,
    val rating: Double = 8.0,
    val popularityRank: Int = 100,
    val languages: List<String> = listOf("Japonés", "Español Latino"),
    val featured: Boolean = false,
    val weeklyPick: Boolean = false,
    val premiere: Boolean = false,
    val trailerUrl: String? = null,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EpisodeItem(
    @DocumentId val id: String = "",
    val animeId: String = "",
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val title: String = "",
    val synopsis: String = "",
    val thumbnailUrl: String = "",
    val durationSeconds: Int = 0,
    val videoUrl: String = "",
    val languages: List<String> = emptyList(),
    val audioUrls: Map<String, String> = emptyMap(),
    val subtitleUrls: Map<String, String> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReleaseNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val animeId: String = "",
    val animeTitle: String = "",
    val episodeNumber: Int = 1,
    val coverUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Unified UI model combining Firestore catalog anime, live AniList/Jikan/TVMaze metadata,
 * official legal platform links, and open-license playable items.
 */
data class AnimeSummary(
    val id: String,
    val malId: Int? = null,
    val anilistId: Int? = null,
    val tvmazeId: Int? = null,
    val title: String,
    val synopsis: String,
    val coverUrl: String,
    val bannerUrl: String,
    val genres: List<String>,
    val year: Int,
    val status: AnimeStatus,
    val seasonsCount: Int,
    val episodesCount: Int,
    val rating: Double,
    val popularityRank: Int,
    val languages: List<String>,
    val mediaCategory: MediaCategory = MediaCategory.SERIES,
    val franchiseTag: String? = null,
    val officialLinks: List<OfficialPlatformLink> = emptyList(),
    val featured: Boolean = false,
    val weeklyPick: Boolean = false,
    val premiere: Boolean = false,
    val trailerUrl: String? = null,
    val trailerYoutubeId: String? = null,
    val isFromCatalog: Boolean = false,
    val hasPlayableSource: Boolean = false
) {
    val availabilityStatus: AvailabilityStatus
        get() = if (hasPlayableSource) {
            AvailabilityStatus.DIRECT_STREAM
        } else {
            AvailabilityStatus.CATALOG_ONLY
        }
}

data class EpisodeUi(
    val id: String,
    val animeId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val synopsis: String,
    val thumbnailUrl: String,
    val durationSeconds: Int,
    val videoUrl: String,
    val languages: List<String>,
    val audioUrls: Map<String, String> = emptyMap(),
    val subtitleUrls: Map<String, String> = emptyMap(),
    val fallbackVideoUrls: List<String> = emptyList(),
    val isUserCustomSource: Boolean = false
) {
    val allRawUrls: List<String>
        get() = (listOf(videoUrl) + audioUrls.values + fallbackVideoUrls)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

    val allPlayableUrls: List<String>
        get() = allRawUrls.filter { SourceVerification.isDirectEmbeddable(it) }

    val externalPlatformVerification: SourceVerificationResult?
        get() = allRawUrls
            .map { SourceVerification.verify(it) }
            .firstOrNull { it.policy == SourceEmbedPolicy.REQUIRES_OFFICIAL_PLATFORM }

    val hasPlayableVideo: Boolean
        get() = allPlayableUrls.isNotEmpty()
}

enum class PlaybackServer(
    val key: String,
    val displayName: String,
    val badgeEmoji: String,
    val descriptionEs: String,
    val requiresMembership: Boolean
) {
    ZEUS(
        key = "zeus",
        displayName = "ZEUS",
        badgeEmoji = "⚡",
        descriptionEs = "Estándar estable · Calidad adaptable",
        requiresMembership = false
    ),
    DARK(
        key = "dark",
        displayName = "DARK",
        badgeEmoji = "🌑",
        descriptionEs = "Servidor alternativo · Cambio automático ante fallos",
        requiresMembership = false
    ),
    OMEGA(
        key = "omega",
        displayName = "OMEGA",
        badgeEmoji = "👑",
        descriptionEs = "Máxima calidad y prioridad · Exclusivo Membresía Plus",
        requiresMembership = true
    );

    companion object {
        fun fromKey(key: String?): PlaybackServer =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: ZEUS
    }
}

enum class ServerConnectionState(val labelEs: String) {
    IDLE("Listo"),
    CONNECTING("Conectando..."),
    CONNECTED("Conectado"),
    BACKUP_ACTIVE("Respaldo activo"),
    MEMBERSHIP_REQUIRED("Requiere Membresía Plus"),
    UNAVAILABLE("Sin fuente disponible"),
    ERROR("Error de conexión")
}

enum class SourceCheckStatus(val key: String, val labelEs: String) {
    WORKING("working", "Funcionando"),
    FAILED("failed", "Con fallo"),
    UNCHECKED("unchecked", "Sin verificar")
}

data class ManagedSourceRecord(
    val primaryUrl: String,
    val secondaryUrl: String? = null,
    val audioLanguage: String = "Español Latino",
    val subtitleUrls: Map<String, String> = emptyMap(),
    val availableQualities: List<String> = listOf("Auto"),
    val status: SourceCheckStatus = SourceCheckStatus.UNCHECKED,
    val lastCheckedAtMs: Long = 0L,
    val format: MediaStreamFormat = SourceVerification.detectStreamFormat(primaryUrl)
)

@Keep
@IgnoreExtraProperties
data class PlaybackPreferences(
    val lastAnimeId: String = "",
    val lastAnimeTitle: String = "",
    val lastSeasonNumber: Int = 1,
    val lastEpisodeNumber: Int = 1,
    val lastPositionMs: Long = 0L,
    val lastServer: String = "zeus",
    val preferredAudio: String = "Español Latino",
    val subtitlesOn: Boolean = true,
    val playbackSpeed: Double = 1.0,
    val preferredQuality: String = "Auto",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AutoSourceDoc(
    @DocumentId val id: String = "",
    val animeId: String = "",
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val serverTier: String = "zeus",
    val videoUrl: String = "",
    val providerName: String = "AnimeVerse Auto",
    val healthy: Boolean = true,
    val qualityLabel: String = "Auto",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class SmartServerSources(
    val animeId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val zeusUrls: List<String> = emptyList(),
    val darkUrls: List<String> = emptyList(),
    val omegaUrls: List<String> = emptyList(),
    val subtitleUrls: Map<String, String> = emptyMap(),
    val sourceMetadata: Map<String, ManagedSourceRecord> = emptyMap(),
    val checkedUrlsCount: Int = 0,
    val checkedAtMs: Long = System.currentTimeMillis(),
    val membershipVerified: Boolean = false,
    val isResolving: Boolean = false
) {
    fun candidatesFor(server: PlaybackServer, isOmegaAllowed: Boolean): List<String> = when (server) {
        PlaybackServer.ZEUS -> zeusUrls
        PlaybackServer.DARK -> darkUrls
        PlaybackServer.OMEGA -> if (isOmegaAllowed) omegaUrls else emptyList()
    }

    val hasAnyPlayableSource: Boolean
        get() = zeusUrls.isNotEmpty() || darkUrls.isNotEmpty() || omegaUrls.isNotEmpty()
}

enum class DiagnosticHealthStatus(val key: String, val labelEs: String) {
    OK("ok", "Disponible"),
    DEGRADED("degraded", "Degradado"),
    ERROR("error", "Error")
}

data class ServerDiagnosticItem(
    val key: String,
    val name: String,
    val status: DiagnosticHealthStatus,
    val latencyMs: Long,
    val detail: String,
    val checkedHost: String
)

data class ApiDiagnosticItem(
    val name: String,
    val status: DiagnosticHealthStatus,
    val latencyMs: Long,
    val detail: String
)

data class AdminDiagnosticsReport(
    val servers: List<ServerDiagnosticItem>,
    val database: ApiDiagnosticItem,
    val apis: List<ApiDiagnosticItem>,
    val playerSummary: String,
    val playerCapabilities: List<String>,
    val playerErrors: List<String>,
    val recentErrors: List<String>,
    val checkedAtFormatted: String,
    val checkedAtMs: Long
)

object DiagnosticTelemetry {
    private const val MAX_ERRORS = 25
    private val errorsLock = Any()
    private val buffer = ArrayDeque<String>(MAX_ERRORS)

    private val bearerRegex = Regex("Bearer\\s+[A-Za-z0-9._\\-]+", RegexOption.IGNORE_CASE)
    private val secretParamRegex = Regex("([?&](?:key|token|secret|password|apikey|api_key)=)[^&\\s]+", RegexOption.IGNORE_CASE)
    private val googleKeyRegex = Regex("AIza[0-9A-Za-z_\\-]{20,}")

    fun sanitize(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        return raw
            .replace(bearerRegex, "Bearer [REDACTED]")
            .replace(secretParamRegex, "$1[REDACTED]")
            .replace(googleKeyRegex, "[REDACTED_API_KEY]")
            .take(240)
    }

    fun recordError(source: String, rawMessage: String?) {
        val cleanMsg = sanitize(rawMessage).ifBlank { "Error de conexión" }
        val entry = "[${source.trim()}] $cleanMsg"
        synchronized(errorsLock) {
            if (buffer.firstOrNull() == entry) return
            buffer.addFirst(entry)
            while (buffer.size > MAX_ERRORS) {
                buffer.removeLast()
            }
        }
    }

    fun recentErrors(): List<String> = synchronized(errorsLock) { buffer.toList() }

    fun clearForTest() = synchronized(errorsLock) { buffer.clear() }
}

