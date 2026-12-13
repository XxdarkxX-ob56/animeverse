package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.catalog.SeedCatalog
import com.example.data.model.AdminDiagnosticsReport
import com.example.data.model.AnimeCatalogItem
import com.example.data.model.AnimeStatus
import com.example.data.model.AnimeSummary
import com.example.data.model.ApiDiagnosticItem
import com.example.data.model.DiagnosticHealthStatus
import com.example.data.model.DiagnosticTelemetry
import com.example.data.model.EpisodeItem
import com.example.data.model.EpisodeUi
import com.example.data.model.MediaCategory
import com.example.data.model.OfficialPlatformLink
import com.example.data.model.ReleaseNotification
import com.example.data.model.ServerDiagnosticItem
import com.example.data.model.SmartServerSources
import com.example.data.model.SortOption
import com.example.data.remote.AniListApiService
import com.example.data.remote.AniListGraphQlRequest
import com.example.data.remote.AniListMediaDto
import com.example.data.remote.AniListVariables
import com.example.data.remote.JikanAnimeDto
import com.example.data.remote.JikanApiService
import com.example.data.remote.SmartSourceResolver
import com.example.data.remote.TvMazeApiService
import com.example.data.remote.TvMazeShowDto
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class MediaEnrichment(
    val trailerYoutubeId: String? = null,
    val officialLinks: List<OfficialPlatformLink> = emptyList()
)

class AnimeRepository(
    private val db: FirebaseFirestore,
    private val jikanApi: JikanApiService = JikanApiService.create(),
    private val aniListApi: AniListApiService = AniListApiService.create(),
    private val tvMazeApi: TvMazeApiService = TvMazeApiService.create(),
    private val auth: FirebaseAuth = Firebase.auth,
    private val smartResolver: SmartSourceResolver = SmartSourceResolver(db = db, auth = auth)
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    suspend fun resolveSmartSourcesForEpisode(
        anime: AnimeSummary?,
        episode: EpisodeUi,
        includeOmega: Boolean,
        forceRefresh: Boolean = false
    ): SmartServerSources = smartResolver.resolveForEpisode(
        anime = anime,
        episode = episode,
        includeOmega = includeOmega,
        forceRefresh = forceRefresh
    )

    suspend fun reportBrokenSourceAndRefresh(
        anime: AnimeSummary?,
        episode: EpisodeUi,
        failedUrl: String,
        includeOmega: Boolean
    ): SmartServerSources = smartResolver.reportPlaybackFailureAndRefresh(
        anime = anime,
        episode = episode,
        failedUrl = failedUrl,
        includeOmega = includeOmega
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Debes iniciar sesión con Google.")

    fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .trim('_')
            .ifBlank { "item_${System.currentTimeMillis()}" }
            .take(128)

    private suspend fun DocumentReference.getCacheFirstOrNull(): DocumentSnapshot? {
        val cached = try {
            get(Source.CACHE).await()
        } catch (_: Exception) {
            null
        }
        if (cached != null && cached.exists()) return cached
        return try {
            get(Source.SERVER).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            val isOfflineOrTransient =
                e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                    e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ||
                    e.message?.contains("offline", ignoreCase = true) == true
            if (isOfflineOrTransient) cached else throw e
        }
    }

    fun observeCatalogAnimes(): Flow<List<AnimeSummary>> =
        db.collection("animes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AnimeCatalogItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { item ->
                    AnimeSummary(
                        id = item.id,
                        title = item.title,
                        synopsis = item.synopsis,
                        coverUrl = item.coverUrl,
                        bannerUrl = item.bannerUrl.ifBlank { item.coverUrl },
                        genres = item.genres,
                        year = item.year,
                        status = AnimeStatus.fromRaw(item.status),
                        seasonsCount = item.seasonsCount.coerceAtLeast(1),
                        episodesCount = item.episodesCount.coerceAtLeast(0),
                        rating = item.rating,
                        popularityRank = item.popularityRank,
                        languages = item.languages,
                        featured = item.featured,
                        weeklyPick = item.weeklyPick,
                        premiere = item.premiere,
                        trailerUrl = item.trailerUrl,
                        isFromCatalog = true,
                        hasPlayableSource = false
                    )
                }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth.currentUser != null && fsError != null) {
                    handleFirestoreError(fsError, OperationType.LIST, "animes")
                }
                throw error
            }

    fun observeAnimeEpisodes(animeId: String): Flow<List<EpisodeUi>> = flow {
        val safeId = sanitizeId(animeId)
        val path = "animes/$safeId/episodes"
        val stream = db.collection("animes").document(safeId).collection("episodes")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    EpisodeItem::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { ep ->
                    EpisodeUi(
                        id = ep.id,
                        animeId = ep.animeId,
                        seasonNumber = ep.seasonNumber,
                        episodeNumber = ep.episodeNumber,
                        title = ep.title,
                        synopsis = ep.synopsis,
                        thumbnailUrl = ep.thumbnailUrl,
                        durationSeconds = ep.durationSeconds,
                        videoUrl = ep.videoUrl,
                        languages = ep.languages,
                        audioUrls = ep.audioUrls,
                        subtitleUrls = ep.subtitleUrls
                    )
                }.sortedWith(compareBy({ it.seasonNumber }, { it.episodeNumber }))
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth.currentUser != null && fsError != null) {
                    handleFirestoreError(fsError, OperationType.LIST, path)
                }
                throw error
            }
        emitAll(stream)
    }

    fun observeNotifications(): Flow<List<ReleaseNotification>> =
        db.collection("notifications")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ReleaseNotification::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth.currentUser != null && fsError != null) {
                    handleFirestoreError(fsError, OperationType.LIST, "notifications")
                }
                throw error
            }

    // --- Multi-API Legal Catalog Integrations (AniList + Jikan + TVMaze) ---

    suspend fun fetchPopularCombined(): List<AnimeSummary> = coroutineScope {
        val anilistDeferred = async {
            try {
                aniListApi.queryGraphQl(
                    AniListGraphQlRequest(
                        query = AniListApiService.QUERY_PAGE_MEDIA,
                        variables = AniListVariables(page = 1, perPage = 24, sort = listOf("POPULARITY_DESC"))
                    )
                ).data?.Page?.media.orEmpty().map { it.toSummary() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DiagnosticTelemetry.recordError("AniList", e.message)
                emptyList()
            }
        }
        val jikanDeferred = async {
            try {
                jikanApi.getTopAnime(filter = "bypopularity", limit = 20).data.map { it.toSummary() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DiagnosticTelemetry.recordError("Jikan", e.message)
                emptyList()
            }
        }
        val combined = mergeCatalogLists(anilistDeferred.await(), jikanDeferred.await())
        combined.ifEmpty { SeedCatalog.fallbackRealAnimeMetadata }
    }

    suspend fun fetchSeasonNowCombined(): List<AnimeSummary> = coroutineScope {
        val anilistDeferred = async {
            try {
                aniListApi.queryGraphQl(
                    AniListGraphQlRequest(
                        query = AniListApiService.QUERY_PAGE_MEDIA,
                        variables = AniListVariables(page = 1, perPage = 20, sort = listOf("TRENDING_DESC"))
                    )
                ).data?.Page?.media.orEmpty().map { it.toSummary(isPremiere = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DiagnosticTelemetry.recordError("AniList", e.message)
                emptyList()
            }
        }
        val jikanDeferred = async {
            try {
                jikanApi.getSeasonNow(limit = 16).data.map { it.toSummary(isPremiere = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DiagnosticTelemetry.recordError("Jikan", e.message)
                emptyList()
            }
        }
        val combined = mergeCatalogLists(anilistDeferred.await(), jikanDeferred.await())
        combined.ifEmpty { SeedCatalog.fallbackRealAnimeMetadata.filter { it.premiere || it.year >= 2023 } }
    }

    suspend fun searchAllCatalog(
        query: String,
        genreEs: String?,
        mediaCategory: MediaCategory,
        sortOption: SortOption
    ): List<AnimeSummary> = coroutineScope {
        val cleanQuery = query.trim().takeIf { it.isNotBlank() }

        val anilistDeferred = async {
            try {
                val aniGenre = SeedCatalog.spanishGenreToAniList(genreEs)
                val formats = when (mediaCategory) {
                    MediaCategory.ALL -> null
                    MediaCategory.SERIES -> listOf("TV", "TV_SHORT")
                    MediaCategory.MOVIE -> listOf("MOVIE")
                    MediaCategory.SPECIAL -> listOf("SPECIAL")
                    MediaCategory.OVA -> listOf("OVA", "ONA")
                }
                val aniSort = when (sortOption) {
                    SortOption.POPULARITY -> listOf("POPULARITY_DESC")
                    SortOption.SCORE -> listOf("SCORE_DESC")
                    SortOption.YEAR -> listOf("START_DATE_DESC")
                    SortOption.CHRONOLOGICAL -> listOf("START_DATE")
                    SortOption.TITLE -> listOf("TITLE_ROMAJI")
                }
                aniListApi.queryGraphQl(
                    AniListGraphQlRequest(
                        query = AniListApiService.QUERY_PAGE_MEDIA,
                        variables = AniListVariables(
                            page = 1,
                            perPage = 28,
                            search = cleanQuery,
                            genre = aniGenre,
                            formatIn = formats,
                            sort = aniSort
                        )
                    )
                ).data?.Page?.media.orEmpty().map { it.toSummary() }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        }

        val jikanDeferred = async {
            try {
                val genreId = genreEs?.let { SeedCatalog.jikanGenreIdsBySpanishName[it] }?.toString()
                val jikanType = when (mediaCategory) {
                    MediaCategory.ALL -> null
                    MediaCategory.SERIES -> "tv"
                    MediaCategory.MOVIE -> "movie"
                    MediaCategory.SPECIAL -> "special"
                    MediaCategory.OVA -> "ova"
                }
                val orderBy = when (sortOption) {
                    SortOption.POPULARITY -> "popularity"
                    SortOption.SCORE -> "score"
                    SortOption.YEAR, SortOption.CHRONOLOGICAL -> "start_date"
                    SortOption.TITLE -> "title"
                }
                val sortDir = if (sortOption == SortOption.TITLE || sortOption == SortOption.POPULARITY || sortOption == SortOption.CHRONOLOGICAL) {
                    "asc"
                } else {
                    "desc"
                }
                jikanApi.searchAnime(
                    query = cleanQuery,
                    genres = genreId,
                    type = jikanType,
                    orderBy = orderBy,
                    sort = sortDir,
                    limit = 24
                ).data.map { it.toSummary() }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        }

        val tvMazeDeferred = async {
            if (cleanQuery != null && (mediaCategory == MediaCategory.ALL || mediaCategory == MediaCategory.SERIES || mediaCategory == MediaCategory.SPECIAL)) {
                try {
                    tvMazeApi.searchShows(cleanQuery)
                        .mapNotNull { it.show }
                        .filter { show ->
                            val type = show.type.orEmpty()
                            type.equals("Animation", ignoreCase = true) ||
                                show.genres.any { it.equals("Anime", ignoreCase = true) || it.equals("Comedy", ignoreCase = true) }
                        }
                        .take(8)
                        .map { it.toSummary() }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyList()
                }
            } else {
                emptyList()
            }
        }

        val merged = mergeCatalogLists(anilistDeferred.await(), jikanDeferred.await()) + tvMazeDeferred.await()
        merged.ifEmpty {
            SeedCatalog.fallbackRealAnimeMetadata.filter { anime ->
                val matchesQuery = cleanQuery == null ||
                    anime.title.contains(cleanQuery, ignoreCase = true) ||
                    anime.franchiseTag?.contains(cleanQuery, ignoreCase = true) == true
                val matchesGenre = genreEs == null || anime.genres.any { it.equals(genreEs, ignoreCase = true) }
                val matchesCat = mediaCategory == MediaCategory.ALL || anime.mediaCategory == mediaCategory
                matchesQuery && matchesGenre && matchesCat
            }
        }
    }

    suspend fun fetchMediaEnrichment(anime: AnimeSummary): MediaEnrichment? = coroutineScope {
        val aniListDeferred = async {
            if (anime.anilistId == null && anime.malId == null) return@async null
            try {
                aniListApi.queryGraphQl(
                    AniListGraphQlRequest(
                        query = AniListApiService.QUERY_MEDIA_DETAIL,
                        variables = AniListVariables(mediaId = anime.anilistId, malId = if (anime.anilistId == null) anime.malId else null)
                    )
                ).data?.Media
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        }
        val jikanFullDeferred = async {
            val malId = anime.malId ?: return@async null
            try {
                jikanApi.getAnimeFull(malId).data
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        }
        val jikanStreamDeferred = async {
            val malId = anime.malId ?: return@async emptyList()
            try {
                jikanApi.getAnimeStreaming(malId).data
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        }

        val aniMedia = aniListDeferred.await()
        val jikanFull = jikanFullDeferred.await()
        val jikanStreams = jikanStreamDeferred.await()

        val ytId = aniMedia?.trailer?.takeIf { it.site.equals("youtube", ignoreCase = true) }?.id
            ?: jikanFull?.trailer?.youtubeId?.takeIf { it.isNotBlank() }

        val links = linkedMapOf<String, OfficialPlatformLink>()
        aniMedia?.externalLinks.orEmpty().forEach { ext ->
            val site = ext.site?.trim().orEmpty()
            val url = ext.url?.trim().orEmpty()
            if (site.isNotBlank() && url.startsWith("http")) {
                val isStream = ext.type.equals("STREAMING", ignoreCase = true)
                if (isStream || site.contains("Crunchyroll", true) || site.contains("Netflix", true) || site.contains("Hulu", true) || site.contains("Max", true) || site.contains("Disney", true) || site.contains("Official", true)) {
                    links.putIfAbsent(site.lowercase(), OfficialPlatformLink(site, url, isStream))
                }
            }
        }
        (jikanFull?.streaming.orEmpty() + jikanStreams).forEach { s ->
            val site = s.name.trim()
            val url = s.url.trim()
            if (site.isNotBlank() && url.startsWith("http")) {
                links.putIfAbsent(site.lowercase(), OfficialPlatformLink(site, url, isStreaming = true))
            }
        }

        if (ytId == null && links.isEmpty()) null
        else MediaEnrichment(trailerYoutubeId = ytId, officialLinks = links.values.toList())
    }

    /**
     * Fetches ONLY real episodes from TVMaze (for Los Simpson / animated series),
     * Jikan API (pages 1..3), and AniList streamingEpisodes. Never invents fake episodes.
     */
    suspend fun fetchRealEpisodes(anime: AnimeSummary): List<EpisodeUi> = coroutineScope {
        if (anime.tvmazeId != null) {
            return@coroutineScope fetchTvMazeEpisodes(anime)
        }

        val jikanDeferred = async {
            val malId = anime.malId ?: return@async emptyList()
            val collected = mutableListOf<EpisodeUi>()
            val pagesToFetch = if (anime.episodesCount > 200) 3 else if (anime.episodesCount > 100) 2 else 1
            for (page in 1..pagesToFetch) {
                try {
                    val data = jikanApi.getAnimeEpisodes(malId, page = page).data
                    if (data.isEmpty()) break
                    data.forEachIndexed { idx, ep ->
                        val epNum = if (ep.malId > 0) ep.malId else ((page - 1) * 100 + idx + 1)
                        collected.add(
                            EpisodeUi(
                                id = "${anime.id}_s1_e$epNum",
                                animeId = anime.id,
                                seasonNumber = 1,
                                episodeNumber = epNum,
                                title = ep.title?.takeIf { it.isNotBlank() } ?: "Episodio $epNum",
                                synopsis = if (ep.aired != null) "Emitido: ${ep.aired.take(10)}" else "Ficha oficial del catálogo.",
                                thumbnailUrl = anime.coverUrl,
                                durationSeconds = 1440,
                                videoUrl = "",
                                languages = anime.languages
                            )
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    break
                }
            }
            collected
        }

        val aniListEpsDeferred = async {
            if (anime.anilistId == null && anime.malId == null) return@async emptyList()
            try {
                aniListApi.queryGraphQl(
                    AniListGraphQlRequest(
                        query = AniListApiService.QUERY_MEDIA_DETAIL,
                        variables = AniListVariables(
                            mediaId = anime.anilistId,
                            malId = if (anime.anilistId == null) anime.malId else null
                        )
                    )
                ).data?.Media?.streamingEpisodes.orEmpty()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
        }

        val jikanEps = jikanDeferred.await()
        val aniStreamEps = aniListEpsDeferred.await()

        if (jikanEps.isNotEmpty()) {
            // Enrich thumbnails where AniList streamingEpisodes carries a real episode thumbnail
            return@coroutineScope jikanEps.mapIndexed { index, ep ->
                val aniThumb = aniStreamEps.getOrNull(index)?.thumbnail?.takeIf { it.isNotBlank() }
                if (aniThumb != null) ep.copy(thumbnailUrl = aniThumb) else ep
            }
        }

        if (aniStreamEps.isNotEmpty()) {
            return@coroutineScope aniStreamEps.mapIndexed { idx, streamEp ->
                val rawTitle = streamEp.title?.trim().orEmpty()
                val parsedEpNum = Regex("Episode\\s+(\\d+)", RegexOption.IGNORE_CASE)
                    .find(rawTitle)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    ?: (idx + 1)
                EpisodeUi(
                    id = "${anime.id}_s1_e$parsedEpNum",
                    animeId = anime.id,
                    seasonNumber = 1,
                    episodeNumber = parsedEpNum,
                    title = rawTitle.ifBlank { "Episodio $parsedEpNum" },
                    synopsis = "Episodio listado en ${streamEp.site ?: "plataforma oficial"}.",
                    thumbnailUrl = streamEp.thumbnail?.takeIf { it.isNotBlank() } ?: anime.coverUrl,
                    durationSeconds = 1440,
                    videoUrl = "",
                    languages = anime.languages
                )
            }.distinctBy { it.seasonNumber to it.episodeNumber }
        }

        emptyList()
    }

    private suspend fun fetchTvMazeEpisodes(anime: AnimeSummary): List<EpisodeUi> {
        val showId = anime.tvmazeId ?: return emptyList()
        return try {
            val raw = tvMazeApi.getShowEpisodes(showId = showId, specials = 1)
            var specialSeqBySeason = mutableMapOf<Int, Int>()
            raw.map { ep ->
                val season = ep.season.coerceAtLeast(1)
                val isSpecial = ep.number == null || !ep.type.equals("regular", ignoreCase = true)
                val epNum = ep.number ?: run {
                    val nextSeq = (specialSeqBySeason[season] ?: 900) + 1
                    specialSeqBySeason[season] = nextSeq
                    nextSeq
                }
                val cleanTitle = ep.name?.trim().orEmpty().ifBlank { "Episodio $epNum" }
                val finalTitle = if (isSpecial) "[Especial] $cleanTitle" else cleanTitle
                val cleanSummary = stripHtmlTags(ep.summary)
                    .ifBlank { if (!ep.airdate.isNullOrBlank()) "Emitido: ${ep.airdate}" else "Episodio oficial registrado." }
                val thumb = ep.image?.original?.takeIf { it.isNotBlank() }
                    ?: ep.image?.medium?.takeIf { it.isNotBlank() }
                    ?: anime.coverUrl
                EpisodeUi(
                    id = "${anime.id}_s${season}_e$epNum",
                    animeId = anime.id,
                    seasonNumber = season,
                    episodeNumber = epNum,
                    title = finalTitle,
                    synopsis = cleanSummary,
                    thumbnailUrl = thumb,
                    durationSeconds = (ep.runtime ?: 22).coerceAtLeast(1) * 60,
                    videoUrl = "",
                    languages = anime.languages
                )
            }.distinctBy { it.seasonNumber to it.episodeNumber }
                .sortedWith(compareBy({ it.seasonNumber }, { it.episodeNumber }))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    // --- Firestore Admin & Persistence Operations ---

    suspend fun saveAnime(
        animeId: String?,
        title: String,
        synopsis: String,
        coverUrl: String,
        bannerUrl: String,
        genres: List<String>,
        year: Int,
        status: AnimeStatus,
        seasonsCount: Int,
        episodesCount: Int,
        rating: Double,
        popularityRank: Int,
        languages: List<String>,
        featured: Boolean,
        weeklyPick: Boolean,
        premiere: Boolean,
        trailerUrl: String?
    ): Result<String> {
        val docId = if (animeId.isNullOrBlank()) {
            sanitizeId("anime_${title.lowercase().take(24)}_${System.currentTimeMillis() % 10000}")
        } else {
            sanitizeId(animeId)
        }
        val path = "animes/$docId"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotBlank()) { "El título no puede estar vacío." }
            val docRef = db.collection("animes").document(docId)
            val exists = docRef.getCacheFirstOrNull()?.exists() == true
            val cleanGenres = genres.map { it.trim() }.filter { it.isNotBlank() }.take(15)
            val cleanLangs = languages.map { it.trim() }.filter { it.isNotBlank() }.take(15)
            val cleanTrailer = trailerUrl?.trim()?.takeIf { it.isNotBlank() }?.take(1000)

            if (!exists) {
                val payload = mapOf(
                    "title" to cleanTitle,
                    "synopsis" to synopsis.trim().take(4000),
                    "coverUrl" to coverUrl.trim().take(1000),
                    "bannerUrl" to bannerUrl.trim().ifBlank { coverUrl.trim() }.take(1000),
                    "genres" to cleanGenres,
                    "year" to year.coerceIn(1900, 2100),
                    "status" to status.value,
                    "seasonsCount" to seasonsCount.coerceIn(1, 100),
                    "episodesCount" to episodesCount.coerceIn(0, 10000),
                    "rating" to rating.coerceIn(0.0, 10.0),
                    "popularityRank" to popularityRank.coerceIn(0, 100000),
                    "languages" to cleanLangs,
                    "featured" to featured,
                    "weeklyPick" to weeklyPick,
                    "premiere" to premiere,
                    "trailerUrl" to cleanTrailer,
                    "createdBy" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "title" to cleanTitle,
                    "synopsis" to synopsis.trim().take(4000),
                    "coverUrl" to coverUrl.trim().take(1000),
                    "bannerUrl" to bannerUrl.trim().ifBlank { coverUrl.trim() }.take(1000),
                    "genres" to cleanGenres,
                    "year" to year.coerceIn(1900, 2100),
                    "status" to status.value,
                    "seasonsCount" to seasonsCount.coerceIn(1, 100),
                    "episodesCount" to episodesCount.coerceIn(0, 10000),
                    "rating" to rating.coerceIn(0.0, 10.0),
                    "popularityRank" to popularityRank.coerceIn(0, 100000),
                    "languages" to cleanLangs,
                    "featured" to featured,
                    "weeklyPick" to weeklyPick,
                    "premiere" to premiere,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanTrailer != null) updates["trailerUrl"] = cleanTrailer
                docRef.update(updates).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnime(animeId: String): Result<Unit> {
        val safeId = sanitizeId(animeId)
        val path = "animes/$safeId"
        return try {
            requireUserId()
            db.collection("animes").document(safeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveEpisode(
        animeId: String,
        episodeId: String?,
        seasonNumber: Int,
        episodeNumber: Int,
        title: String,
        synopsis: String,
        thumbnailUrl: String,
        durationSeconds: Int,
        videoUrl: String,
        languages: List<String>,
        audioUrls: Map<String, String>,
        subtitleUrls: Map<String, String>
    ): Result<String> {
        val safeAnimeId = sanitizeId(animeId)
        val safeEpId = if (episodeId.isNullOrBlank()) {
            sanitizeId("s${seasonNumber}_e$episodeNumber")
        } else {
            sanitizeId(episodeId)
        }
        val path = "animes/$safeAnimeId/episodes/$safeEpId"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(200)
            require(cleanTitle.isNotBlank()) { "El título del episodio es obligatorio." }
            val docRef = db.collection("animes").document(safeAnimeId)
                .collection("episodes").document(safeEpId)
            val exists = docRef.getCacheFirstOrNull()?.exists() == true
            val cleanLangs = languages.map { it.trim() }.filter { it.isNotBlank() }.take(15)
            val cleanAudioUrls = audioUrls.filter { it.key.isNotBlank() && it.value.isNotBlank() }.entries.take(10)
                .associate { it.key.trim() to it.value.trim().take(2000) }
            val cleanSubUrls = subtitleUrls.filter { it.key.isNotBlank() && it.value.isNotBlank() }.entries.take(10)
                .associate { it.key.trim() to it.value.trim().take(2000) }

            if (!exists) {
                val payload = mapOf(
                    "animeId" to safeAnimeId,
                    "seasonNumber" to seasonNumber.coerceIn(1, 100),
                    "episodeNumber" to episodeNumber.coerceIn(1, 10000),
                    "title" to cleanTitle,
                    "synopsis" to synopsis.trim().take(2000),
                    "thumbnailUrl" to thumbnailUrl.trim().take(1000),
                    "durationSeconds" to durationSeconds.coerceIn(0, 86400),
                    "videoUrl" to videoUrl.trim().take(2000),
                    "languages" to cleanLangs,
                    "audioUrls" to cleanAudioUrls,
                    "subtitleUrls" to cleanSubUrls,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "seasonNumber" to seasonNumber.coerceIn(1, 100),
                        "episodeNumber" to episodeNumber.coerceIn(1, 10000),
                        "title" to cleanTitle,
                        "synopsis" to synopsis.trim().take(2000),
                        "thumbnailUrl" to thumbnailUrl.trim().take(1000),
                        "durationSeconds" to durationSeconds.coerceIn(0, 86400),
                        "videoUrl" to videoUrl.trim().take(2000),
                        "languages" to cleanLangs,
                        "audioUrls" to cleanAudioUrls,
                        "subtitleUrls" to cleanSubUrls,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(safeEpId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteEpisode(animeId: String, episodeId: String): Result<Unit> {
        val safeAnimeId = sanitizeId(animeId)
        val safeEpId = sanitizeId(episodeId)
        val path = "animes/$safeAnimeId/episodes/$safeEpId"
        return try {
            requireUserId()
            db.collection("animes").document(safeAnimeId)
                .collection("episodes").document(safeEpId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishNotification(
        title: String,
        message: String,
        animeId: String,
        animeTitle: String,
        episodeNumber: Int,
        coverUrl: String
    ): Result<Unit> {
        val notifId = sanitizeId("notif_${System.currentTimeMillis()}")
        val path = "notifications/$notifId"
        return try {
            requireUserId()
            db.collection("notifications").document(notifId).set(
                mapOf(
                    "title" to title.trim().take(150).ifBlank { "Nuevo episodio disponible" },
                    "message" to message.trim().take(500).ifBlank { "$animeTitle — Episodio $episodeNumber" },
                    "animeId" to sanitizeId(animeId),
                    "animeTitle" to animeTitle.trim().take(200),
                    "episodeNumber" to episodeNumber.coerceIn(0, 10000),
                    "coverUrl" to coverUrl.trim().take(1000),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedOpenCatalogToFirestore(): Result<Unit> {
        return try {
            requireUserId()
            for (anime in SeedCatalog.openLicenseCatalog) {
                saveAnime(
                    animeId = anime.id,
                    title = anime.title,
                    synopsis = anime.synopsis,
                    coverUrl = anime.coverUrl,
                    bannerUrl = anime.bannerUrl,
                    genres = anime.genres,
                    year = anime.year,
                    status = anime.status,
                    seasonsCount = anime.seasonsCount,
                    episodesCount = anime.episodesCount,
                    rating = anime.rating,
                    popularityRank = anime.popularityRank,
                    languages = anime.languages,
                    featured = anime.featured,
                    weeklyPick = anime.weeklyPick,
                    premiere = anime.premiere,
                    trailerUrl = anime.trailerUrl
                ).getOrThrow()

                val eps = SeedCatalog.openLicenseEpisodesByAnimeId[anime.id].orEmpty()
                for (ep in eps) {
                    saveEpisode(
                        animeId = anime.id,
                        episodeId = ep.id,
                        seasonNumber = ep.seasonNumber,
                        episodeNumber = ep.episodeNumber,
                        title = ep.title,
                        synopsis = ep.synopsis,
                        thumbnailUrl = ep.thumbnailUrl,
                        durationSeconds = ep.durationSeconds,
                        videoUrl = ep.videoUrl,
                        languages = ep.languages,
                        audioUrls = ep.audioUrls,
                        subtitleUrls = ep.subtitleUrls
                    ).getOrThrow()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DiagnosticTelemetry.recordError("FirestoreSeed", e.message)
            Result.failure(e)
        }
    }

    suspend fun runAdminDiagnostics(
        playerSummary: String,
        playerCapabilities: List<String>,
        playerErrors: List<String>
    ): AdminDiagnosticsReport = coroutineScope {
        val checkedAt = System.currentTimeMillis()
        val serverProbes = listOf(
            Triple("zeus", "ZEUS ⚡ (Estándar)", "https://archive.org/download/Sintel/sintel-2048-stereo_512kb.mp4"),
            Triple("dark", "DARK 🌑 (Alternativo)", "https://download.blender.org/durian/trailer/sintel_trailer-720p.mp4"),
            Triple("omega", "OMEGA 👑 (Membresía Plus)", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8")
        ).map { (key, name, url) ->
            async {
                val started = System.currentTimeMillis()
                val outcome = smartResolver.probeUrlHealth(url, bypassCache = true)
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                val host = runCatching { java.net.URI(url).host.orEmpty() }.getOrDefault("")
                val status = when {
                    outcome.healthy -> DiagnosticHealthStatus.OK
                    outcome.permanentDead -> DiagnosticHealthStatus.ERROR
                    else -> DiagnosticHealthStatus.DEGRADED
                }
                val detail = when (status) {
                    DiagnosticHealthStatus.OK -> "Stream verificado en línea (${latency} ms)"
                    DiagnosticHealthStatus.DEGRADED -> "Latencia alta o timeout temporal (${latency} ms)"
                    DiagnosticHealthStatus.ERROR -> "Fuente inaccesible (403/404/410)"
                }
                ServerDiagnosticItem(
                    key = key,
                    name = name,
                    status = status,
                    latencyMs = latency,
                    detail = detail,
                    checkedHost = host
                )
            }
        }

        val firestoreDeferred = async {
            val started = System.currentTimeMillis()
            try {
                val snap = db.collection("animes").limit(1).get(Source.SERVER).await()
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                ApiDiagnosticItem(
                    name = "Firestore DB",
                    status = DiagnosticHealthStatus.OK,
                    latencyMs = latency,
                    detail = "Conexión en vivo verificada (${snap.size()} doc leído)"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                DiagnosticTelemetry.recordError("Firestore", e.message)
                ApiDiagnosticItem(
                    name = "Firestore DB",
                    status = DiagnosticHealthStatus.ERROR,
                    latencyMs = latency,
                    detail = DiagnosticTelemetry.sanitize(e.message).ifBlank { "Error al consultar Firestore" }
                )
            }
        }

        val anilistDeferred = async {
            val started = System.currentTimeMillis()
            try {
                val res = aniListApi.queryGraphQl(
                    AniListGraphQlRequest(
                        query = AniListApiService.QUERY_PAGE_MEDIA,
                        variables = AniListVariables(page = 1, perPage = 1, sort = listOf("POPULARITY_DESC"))
                    )
                )
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                val count = res.data?.Page?.media?.size ?: 0
                ApiDiagnosticItem(
                    name = "AniList GraphQL",
                    status = if (count > 0) DiagnosticHealthStatus.OK else DiagnosticHealthStatus.DEGRADED,
                    latencyMs = latency,
                    detail = "Catálogo oficial ($count muestra)"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                DiagnosticTelemetry.recordError("AniList", e.message)
                ApiDiagnosticItem(
                    name = "AniList GraphQL",
                    status = DiagnosticHealthStatus.DEGRADED,
                    latencyMs = latency,
                    detail = DiagnosticTelemetry.sanitize(e.message).ifBlank { "Error de red" }
                )
            }
        }

        val jikanDeferred = async {
            val started = System.currentTimeMillis()
            try {
                val res = jikanApi.getTopAnime(filter = "bypopularity", limit = 1)
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                ApiDiagnosticItem(
                    name = "Jikan / MyAnimeList",
                    status = if (res.data.isNotEmpty()) DiagnosticHealthStatus.OK else DiagnosticHealthStatus.DEGRADED,
                    latencyMs = latency,
                    detail = "Catálogo MAL (${res.data.size} muestra)"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                DiagnosticTelemetry.recordError("Jikan", e.message)
                ApiDiagnosticItem(
                    name = "Jikan / MyAnimeList",
                    status = DiagnosticHealthStatus.DEGRADED,
                    latencyMs = latency,
                    detail = DiagnosticTelemetry.sanitize(e.message).ifBlank { "Timeout o límite de tasa" }
                )
            }
        }

        val tvMazeDeferred = async {
            val started = System.currentTimeMillis()
            try {
                val res = tvMazeApi.searchShows("Simpsons")
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                ApiDiagnosticItem(
                    name = "TVMaze",
                    status = DiagnosticHealthStatus.OK,
                    latencyMs = latency,
                    detail = "Series y episodios (${res.size} coincidencias)"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val latency = (System.currentTimeMillis() - started).coerceAtLeast(1L)
                DiagnosticTelemetry.recordError("TVMaze", e.message)
                ApiDiagnosticItem(
                    name = "TVMaze",
                    status = DiagnosticHealthStatus.DEGRADED,
                    latencyMs = latency,
                    detail = DiagnosticTelemetry.sanitize(e.message).ifBlank { "Error de red" }
                )
            }
        }

        val archiveDeferred = async { smartResolver.probeArchiveOrgHealth() }

        val formattedTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(checkedAt))
        val sanitizedPlayerErrors = playerErrors.mapNotNull { err ->
            DiagnosticTelemetry.sanitize(err).takeIf { it.isNotBlank() }
        }

        AdminDiagnosticsReport(
            servers = serverProbes.map { it.await() },
            database = firestoreDeferred.await(),
            apis = listOf(
                anilistDeferred.await(),
                jikanDeferred.await(),
                tvMazeDeferred.await(),
                archiveDeferred.await()
            ),
            playerSummary = playerSummary,
            playerCapabilities = playerCapabilities,
            playerErrors = sanitizedPlayerErrors,
            recentErrors = DiagnosticTelemetry.recentErrors(),
            checkedAtFormatted = formattedTime,
            checkedAtMs = checkedAt
        )
    }

    // --- DTO Mappers & Helpers ---

    private fun mergeCatalogLists(primary: List<AnimeSummary>, secondary: List<AnimeSummary>): List<AnimeSummary> {
        val map = linkedMapOf<String, AnimeSummary>()
        (primary + secondary).forEach { item ->
            val existing = map[item.id]
            if (existing == null) {
                map[item.id] = item
            } else {
                map[item.id] = existing.copy(
                    anilistId = existing.anilistId ?: item.anilistId,
                    malId = existing.malId ?: item.malId,
                    trailerYoutubeId = existing.trailerYoutubeId ?: item.trailerYoutubeId,
                    officialLinks = (existing.officialLinks + item.officialLinks).distinctBy { it.site.lowercase() },
                    synopsis = if (existing.synopsis.length >= item.synopsis.length) existing.synopsis else item.synopsis
                )
            }
        }
        return map.values.toList()
    }

    private fun stripHtmlTags(raw: String?): String =
        raw.orEmpty()
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
            .replace("&quot;", "\"")
            .replace("&amp;", "&")
            .replace("&#039;", "'")
            .trim()

    private fun AniListMediaDto.toSummary(isPremiere: Boolean = false): AnimeSummary {
        val resolvedId = if (idMal != null) "mal_$idMal" else "anilist_$id"
        val resolvedTitle = title?.english?.takeIf { it.isNotBlank() }
            ?: title?.romaji?.takeIf { it.isNotBlank() }
            ?: title?.native.orEmpty()
        val cover = coverImage?.extraLarge?.takeIf { it.isNotBlank() }
            ?: coverImage?.large?.takeIf { it.isNotBlank() }
            ?: coverImage?.medium.orEmpty()
        val banner = bannerImage?.takeIf { it.isNotBlank() } ?: cover
        val parsedYear = startDate?.year ?: seasonYear ?: 2024
        val mappedStatus = when (status?.uppercase()) {
            "RELEASING" -> AnimeStatus.Airing
            "NOT_YET_RELEASED" -> AnimeStatus.Upcoming
            else -> AnimeStatus.Finished
        }
        val category = MediaCategory.fromRaw(format)
        val links = externalLinks.mapNotNull { ext ->
            val s = ext.site?.trim().orEmpty()
            val u = ext.url?.trim().orEmpty()
            val isStream = ext.type.equals("STREAMING", ignoreCase = true)
            if (s.isNotBlank() && u.startsWith("http") && (isStream || s.contains("Crunchyroll", true) || s.contains("Netflix", true) || s.contains("Hulu", true) || s.contains("Max", true) || s.contains("Disney", true))) {
                OfficialPlatformLink(s, u, isStream)
            } else null
        }.distinctBy { it.site.lowercase() }
        val ytTrailer = trailer?.takeIf { it.site.equals("youtube", ignoreCase = true) }?.id
        val franchise = when {
            resolvedTitle.contains("Dragon Ball", ignoreCase = true) -> "Dragon Ball"
            resolvedTitle.contains("Simpson", ignoreCase = true) -> "Los Simpson"
            else -> null
        }

        return AnimeSummary(
            id = resolvedId,
            malId = idMal,
            anilistId = id,
            title = resolvedTitle.ifBlank { "Anime #$id" },
            synopsis = stripHtmlTags(description).ifBlank { "Sin sinopsis disponible en AniList." },
            coverUrl = cover,
            bannerUrl = banner,
            genres = genres.map { SeedCatalog.translateGenreToSpanish(it) }.distinct().ifEmpty { listOf("Acción", "Aventura") },
            year = parsedYear,
            status = mappedStatus,
            seasonsCount = 1,
            episodesCount = episodes ?: if (category == MediaCategory.MOVIE) 1 else 12,
            rating = ((averageScore ?: 75) / 10.0),
            popularityRank = popularity?.let { (1000000 - it).coerceAtLeast(1) } ?: 999,
            languages = listOf("Japonés", "Español Latino"),
            mediaCategory = category,
            franchiseTag = franchise,
            officialLinks = links,
            featured = false,
            weeklyPick = false,
            premiere = isPremiere || mappedStatus == AnimeStatus.Airing,
            trailerUrl = ytTrailer?.let { "https://www.youtube.com/watch?v=$it" },
            trailerYoutubeId = ytTrailer,
            isFromCatalog = false,
            hasPlayableSource = false
        )
    }

    private fun TvMazeShowDto.toSummary(): AnimeSummary {
        val cover = image?.original?.takeIf { it.isNotBlank() } ?: image?.medium.orEmpty()
        val parsedYear = premiered?.take(4)?.toIntOrNull() ?: 2000
        val franchise = if (name.contains("Simpson", ignoreCase = true)) "Los Simpson" else null
        val mappedStatus = when {
            status.equals("Running", ignoreCase = true) -> AnimeStatus.Airing
            status.equals("In Development", ignoreCase = true) -> AnimeStatus.Upcoming
            else -> AnimeStatus.Finished
        }
        val category = if (name.contains("Short", ignoreCase = true) || name.contains("Especial", ignoreCase = true)) {
            MediaCategory.SPECIAL
        } else {
            MediaCategory.SERIES
        }
        val links = listOfNotNull(
            officialSite?.takeIf { it.startsWith("http") }?.let { OfficialPlatformLink("Sitio Oficial", it, true) },
            OfficialPlatformLink("TVMaze Ficha", "https://www.tvmaze.com/shows/$id", false)
        )
        return AnimeSummary(
            id = "tvmaze_$id",
            tvmazeId = id,
            title = name,
            synopsis = stripHtmlTags(summary).ifBlank { "Serie de animación registrada en TVMaze." },
            coverUrl = cover,
            bannerUrl = cover,
            genres = genres.map { SeedCatalog.translateGenreToSpanish(it) }.distinct().ifEmpty { listOf("Comedia", "Aventura") },
            year = parsedYear,
            status = mappedStatus,
            seasonsCount = 1,
            episodesCount = 1,
            rating = rating?.average ?: 8.0,
            popularityRank = 40,
            languages = listOf("Inglés", "Español Latino"),
            mediaCategory = category,
            franchiseTag = franchise,
            officialLinks = links
        )
    }

    private fun JikanAnimeDto.toSummary(isPremiere: Boolean = false): AnimeSummary {
        val cover = images?.webp?.largeImageUrl
            ?: images?.jpg?.largeImageUrl
            ?: images?.jpg?.imageUrl
            ?: ""
        val resolvedTitle = titleEnglish?.takeIf { it.isNotBlank() } ?: title
        val rawGenres = (genres + themes).map { SeedCatalog.translateGenreToSpanish(it.name) }.distinct()
        val parsedYear = year ?: aired?.from?.take(4)?.toIntOrNull() ?: 2024
        val mappedStatus = when {
            status.orEmpty().contains("Currently Airing", ignoreCase = true) -> AnimeStatus.Airing
            status.orEmpty().contains("Not yet aired", ignoreCase = true) -> AnimeStatus.Upcoming
            else -> AnimeStatus.Finished
        }
        val category = MediaCategory.fromRaw(type)
        val franchise = when {
            resolvedTitle.contains("Dragon Ball", ignoreCase = true) -> "Dragon Ball"
            resolvedTitle.contains("Simpson", ignoreCase = true) -> "Los Simpson"
            else -> null
        }
        val links = streaming.mapNotNull { s ->
            if (s.name.isNotBlank() && s.url.startsWith("http")) {
                OfficialPlatformLink(s.name.trim(), s.url.trim(), isStreaming = true)
            } else null
        }
        return AnimeSummary(
            id = "mal_$malId",
            malId = malId,
            title = resolvedTitle,
            synopsis = synopsis?.takeIf { it.isNotBlank() } ?: "Sin sinopsis disponible en MyAnimeList.",
            coverUrl = cover,
            bannerUrl = cover,
            genres = rawGenres.ifEmpty { listOf("Acción", "Aventura") },
            year = parsedYear,
            status = mappedStatus,
            seasonsCount = 1,
            episodesCount = episodes ?: if (category == MediaCategory.MOVIE) 1 else 12,
            rating = score ?: 7.8,
            popularityRank = popularity ?: 999,
            languages = listOf("Japonés", "Español Latino"),
            mediaCategory = category,
            franchiseTag = franchise,
            officialLinks = links,
            featured = (popularity ?: 999) <= 5,
            weeklyPick = false,
            premiere = isPremiere || mappedStatus == AnimeStatus.Airing,
            trailerUrl = trailer?.url,
            trailerYoutubeId = trailer?.youtubeId,
            isFromCatalog = false,
            hasPlayableSource = false
        )
    }
}
