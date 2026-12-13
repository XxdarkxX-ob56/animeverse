package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.SeedCatalog
import com.example.data.firebase.AnimeRepository
import com.example.data.firebase.ProfileRepository
import com.example.data.firebase.unwrapFirestoreError
import com.example.data.model.AdminDiagnosticsReport
import com.example.data.model.AnimeStatus
import com.example.data.model.AnimeSummary
import com.example.data.model.AppCustomization
import com.example.data.model.CatalogCategoryFilter
import com.example.data.model.CustomList
import com.example.data.model.CustomVideoSource
import com.example.data.model.DiagnosticTelemetry
import com.example.data.model.EpisodeUi
import com.example.data.model.FavoriteAnime
import com.example.data.model.MediaCategory
import com.example.data.model.MembershipSubscription
import com.example.data.model.OfficialPlatformLink
import com.example.data.model.PlaybackPreferences
import com.example.data.model.ReleaseNotification
import com.example.data.model.SmartServerSources
import com.example.data.model.SortOption
import com.example.data.model.SourceEmbedPolicy
import com.example.data.model.SourceVerification
import com.example.data.model.UserAccount
import com.example.data.model.UserProfile
import com.example.data.model.WatchHistoryEntry
import com.example.ui.player.PlaybackSessionState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class AnimeVerseViewModel(
    private val animeRepo: AnimeRepository,
    private val profileRepo: ProfileRepository,
    val currentUserId: String
) : ViewModel() {

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _apiPopular = MutableStateFlow<List<AnimeSummary>>(SeedCatalog.fallbackRealAnimeMetadata)
    private val _apiSeasonNow = MutableStateFlow<List<AnimeSummary>>(SeedCatalog.fallbackRealAnimeMetadata.filter { it.year >= 2023 })
    private val _apiSearchResults = MutableStateFlow<List<AnimeSummary>>(emptyList())
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedGenre = MutableStateFlow<String?>(null)
    val selectedGenre: StateFlow<String?> = _selectedGenre.asStateFlow()

    private val _selectedCategory = MutableStateFlow(CatalogCategoryFilter.ALL)
    val selectedCategory: StateFlow<CatalogCategoryFilter> = _selectedCategory.asStateFlow()

    private val _selectedFranchise = MutableStateFlow<String?>(null)
    val selectedFranchise: StateFlow<String?> = _selectedFranchise.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.POPULARITY)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _episodesByAnimeId = MutableStateFlow<Map<String, List<EpisodeUi>>>(emptyMap())
    private val _smartSourcesByEpKey = MutableStateFlow<Map<String, SmartServerSources>>(emptyMap())
    val smartSourcesByEpKey: StateFlow<Map<String, SmartServerSources>> = _smartSourcesByEpKey.asStateFlow()
    private val _trailerOverrides = MutableStateFlow<Map<String, String>>(emptyMap())
    private val _officialLinksOverrides = MutableStateFlow<Map<String, List<OfficialPlatformLink>>>(emptyMap())
    private val enrichedIds = mutableSetOf<String>()

    val userAccount: StateFlow<UserAccount?> = profileRepo.observeUserAccount(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing user account", root)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val isAdmin: StateFlow<Boolean> = profileRepo.observeIsAdmin(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error checking admin status", root)
            emit(false)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val profiles: StateFlow<List<UserProfile>> = profileRepo.observeProfiles(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing profiles", root)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeProfile: StateFlow<UserProfile?> = combine(userAccount, profiles) { account, profList ->
        val targetId = account?.activeProfileId
        profList.firstOrNull { it.id == targetId } ?: profList.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val favorites: StateFlow<List<FavoriteAnime>> = activeProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else profileRepo.observeFavorites(currentUserId, profile.id)
        }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing favorites", root)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customLists: StateFlow<List<CustomList>> = activeProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else profileRepo.observeCustomLists(currentUserId, profile.id)
        }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing custom lists", root)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val watchHistory: StateFlow<List<WatchHistoryEntry>> = activeProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else profileRepo.observeWatchHistory(currentUserId, profile.id)
        }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing watch history", root)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customSources: StateFlow<List<CustomVideoSource>> = profileRepo.observeCustomSources(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing custom sources", root)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val firestoreCatalog: StateFlow<UiState<List<AnimeSummary>>> = animeRepo.observeCatalogAnimes()
        .map<List<AnimeSummary>, UiState<List<AnimeSummary>>> { UiState.Success(it) }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing catalog", root)
            emit(UiState.Error(root.message ?: "Error al cargar el catálogo"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val notifications: StateFlow<List<ReleaseNotification>> = animeRepo.observeNotifications()
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing notifications", root)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminUsers: StateFlow<List<UserAccount>> = isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(emptyList())
            else profileRepo.observeAllUsersForAdmin()
        }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing admin users", root)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _adminDiagnostics = MutableStateFlow<UiState<AdminDiagnosticsReport>?>(null)
    val adminDiagnostics: StateFlow<UiState<AdminDiagnosticsReport>?> = _adminDiagnostics.asStateFlow()

    val membership: StateFlow<MembershipSubscription?> = profileRepo.observeMembership(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing membership", root)
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val isMembershipActive: StateFlow<Boolean> = membership
        .map { it?.isValidAt() == true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val customization: StateFlow<AppCustomization> = profileRepo.observeCustomization(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing customization", root)
            emit(AppCustomization())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppCustomization())

    val effectiveCustomization: StateFlow<AppCustomization> = combine(
        isMembershipActive,
        customization
    ) { active, custom ->
        if (active) custom else AppCustomization()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppCustomization())

    val playbackPreferences: StateFlow<PlaybackPreferences> = profileRepo.observePlaybackPreferences(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            Log.w(TAG, "Error observing playback preferences", root)
            emit(PlaybackPreferences())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlaybackPreferences())

    private val apiCombined = combine(
        _apiPopular,
        _apiSeasonNow,
        _apiSearchResults
    ) { popular, seasonal, searchRes -> popular + seasonal + searchRes }

    private val metadataOverrides = combine(
        _trailerOverrides,
        _officialLinksOverrides
    ) { trailers, links -> trailers to links }

    private val userSourcesAndEpisodes = combine(
        customSources,
        _episodesByAnimeId
    ) { sources, epsMap -> sources to epsMap }

    val allCatalogAnimes: StateFlow<List<AnimeSummary>> = combine(
        firestoreCatalog,
        apiCombined,
        userSourcesAndEpisodes,
        metadataOverrides
    ) { fsState, apiList, (sources, epsMap), (trailers, linksMap) ->
        val fsItems = (fsState as? UiState.Success)?.data.orEmpty()
        val openFallback = SeedCatalog.openLicenseCatalog
        val curatedMeta = SeedCatalog.fallbackRealAnimeMetadata
        val mergedMap = linkedMapOf<String, AnimeSummary>()

        fun hasPlayableOverride(id: String): Boolean =
            sources.any { it.animeId == id && SourceVerification.isDirectEmbeddable(it.videoUrl) } ||
                epsMap[id]?.any { it.hasPlayableVideo } == true

        fsItems.forEach { item ->
            val openMatch = openFallback.firstOrNull { it.id == item.id }
            val curatedMatch = curatedMeta.firstOrNull { it.id == item.id }
            val playableFromUserOrEps = hasPlayableOverride(item.id)
            mergedMap[item.id] = when {
                openMatch != null -> item.copy(
                    coverUrl = if (SeedCatalog.isBrokenLegacyUrl(item.coverUrl)) openMatch.coverUrl else item.coverUrl,
                    bannerUrl = if (SeedCatalog.isBrokenLegacyUrl(item.bannerUrl)) openMatch.bannerUrl else item.bannerUrl,
                    seasonsCount = maxOf(item.seasonsCount, openMatch.seasonsCount),
                    episodesCount = maxOf(item.episodesCount, openMatch.episodesCount),
                    mediaCategory = openMatch.mediaCategory,
                    officialLinks = openMatch.officialLinks,
                    hasPlayableSource = true
                )
                curatedMatch != null -> item.copy(
                    anilistId = curatedMatch.anilistId,
                    tvmazeId = curatedMatch.tvmazeId,
                    mediaCategory = curatedMatch.mediaCategory,
                    franchiseTag = curatedMatch.franchiseTag,
                    officialLinks = (item.officialLinks + curatedMatch.officialLinks).distinctBy { it.site.lowercase() },
                    hasPlayableSource = playableFromUserOrEps
                )
                else -> item.copy(hasPlayableSource = item.hasPlayableSource || playableFromUserOrEps)
            }
        }

        openFallback.forEach { if (!mergedMap.containsKey(it.id)) mergedMap[it.id] = it }

        // Ensure complete Dragon Ball, Los Simpson & Classic curated entries are always present with rich Spanish titles/categories
        curatedMeta.forEach { curated ->
            val hasCustomOrEps = hasPlayableOverride(curated.id)
            val existing = mergedMap[curated.id]
            val resolvedTrailer = curated.trailerYoutubeId ?: trailers[curated.id]
            val resolvedLinks = (curated.officialLinks + linksMap[curated.id].orEmpty()).distinctBy { it.site.lowercase() }
            if (existing == null) {
                mergedMap[curated.id] = curated.copy(
                    hasPlayableSource = hasCustomOrEps,
                    trailerYoutubeId = resolvedTrailer,
                    officialLinks = resolvedLinks
                )
            } else {
                mergedMap[curated.id] = existing.copy(
                    hasPlayableSource = existing.hasPlayableSource || hasCustomOrEps,
                    trailerYoutubeId = existing.trailerYoutubeId ?: resolvedTrailer,
                    officialLinks = (existing.officialLinks + resolvedLinks).distinctBy { it.site.lowercase() }
                )
            }
        }

        // Merge live AniList / Jikan / TVMaze discoveries
        apiList.forEach { apiItem ->
            val existing = mergedMap[apiItem.id]
            val resolvedTrailer = apiItem.trailerYoutubeId ?: trailers[apiItem.id]
            val resolvedLinks = (apiItem.officialLinks + linksMap[apiItem.id].orEmpty()).distinctBy { it.site.lowercase() }
            val hasCustomOrEps = hasPlayableOverride(apiItem.id)
            if (existing == null) {
                mergedMap[apiItem.id] = apiItem.copy(
                    hasPlayableSource = hasCustomOrEps,
                    trailerYoutubeId = resolvedTrailer,
                    officialLinks = resolvedLinks
                )
            } else {
                mergedMap[apiItem.id] = existing.copy(
                    anilistId = existing.anilistId ?: apiItem.anilistId,
                    malId = existing.malId ?: apiItem.malId,
                    tvmazeId = existing.tvmazeId ?: apiItem.tvmazeId,
                    hasPlayableSource = existing.hasPlayableSource || hasCustomOrEps,
                    trailerYoutubeId = existing.trailerYoutubeId ?: resolvedTrailer,
                    officialLinks = (existing.officialLinks + resolvedLinks).distinctBy { it.site.lowercase() }
                )
            }
        }

        mergedMap.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedCatalog.openLicenseCatalog + SeedCatalog.fallbackRealAnimeMetadata)

    val filteredCatalog: StateFlow<List<AnimeSummary>> = combine(
        allCatalogAnimes,
        _searchQuery,
        _selectedGenre,
        _selectedCategory,
        _selectedFranchise,
        _sortOption
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val all = values[0] as List<AnimeSummary>
        val query = (values[1] as String).trim()
        val genre = values[2] as String?
        val category = values[3] as CatalogCategoryFilter
        val franchise = values[4] as String?
        val sort = values[5] as SortOption

        val filtered = all.filter { anime ->
            val matchesQ = query.isBlank() ||
                anime.title.contains(query, ignoreCase = true) ||
                anime.synopsis.contains(query, ignoreCase = true) ||
                anime.franchiseTag?.contains(query, ignoreCase = true) == true ||
                anime.genres.any { it.contains(query, ignoreCase = true) }
            val matchesGenre = genre == null || anime.genres.any { it.equals(genre, ignoreCase = true) }
            val matchesCat = category.matches(anime)
            val matchesFranchise = franchise == null || anime.franchiseTag.equals(franchise, ignoreCase = true)
            matchesQ && matchesGenre && matchesCat && matchesFranchise
        }

        when (sort) {
            SortOption.POPULARITY -> filtered.sortedWith(
                compareByDescending<AnimeSummary> { it.hasPlayableSource }
                    .thenBy { it.popularityRank }
            )
            SortOption.SCORE -> filtered.sortedByDescending { it.rating }
            SortOption.YEAR -> filtered.sortedByDescending { it.year }
            SortOption.CHRONOLOGICAL -> filtered.sortedWith(
                compareBy<AnimeSummary> { it.year }.thenBy { it.popularityRank }
            )
            SortOption.TITLE -> filtered.sortedBy { it.title.lowercase() }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SeedCatalog.openLicenseCatalog + SeedCatalog.fallbackRealAnimeMetadata)

    val recommendedAnimes: StateFlow<List<AnimeSummary>> = combine(
        allCatalogAnimes,
        favorites,
        watchHistory
    ) { all, favs, history ->
        val preferredGenres = favs.flatMap { it.genres }.groupingBy { it }.eachCount()
        val watchedIds = history.map { it.animeId }.toSet()
        if (preferredGenres.isEmpty()) {
            all.sortedByDescending { it.rating }.take(12)
        } else {
            all.sortedByDescending { anime ->
                val genreScore = anime.genres.sumOf { preferredGenres[it] ?: 0 } * 2.0
                val unwatchedBonus = if (anime.id !in watchedIds) 1.5 else 0.0
                genreScore + unwatchedBonus + anime.rating
            }.take(12)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            profileRepo.ensureUserAccountInitialized()
            refreshApiFeeds()
        }
        viewModelScope.launch {
            var syncedOnce = false
            combine(isAdmin, firestoreCatalog) { admin, state -> admin to state }
                .collect { (admin, state) ->
                    if (admin && !syncedOnce && state is UiState.Success) {
                        val needsSync = state.data.isEmpty() ||
                            SeedCatalog.openLicenseCatalog.any { open -> state.data.none { it.id == open.id } } ||
                            state.data.any { SeedCatalog.isBrokenLegacyUrl(it.coverUrl) || SeedCatalog.isBrokenLegacyUrl(it.bannerUrl) }
                        if (needsSync) {
                            syncedOnce = true
                            animeRepo.seedOpenCatalogToFirestore()
                        }
                    }
                }
        }
    }

    fun ensureMediaDetailsLoaded(anime: AnimeSummary) {
        if (enrichedIds.contains(anime.id)) return
        if (anime.malId == null && anime.anilistId == null) return
        enrichedIds.add(anime.id)
        viewModelScope.launch {
            val enrichment = animeRepo.fetchMediaEnrichment(anime) ?: return@launch
            if (!enrichment.trailerYoutubeId.isNullOrBlank()) {
                _trailerOverrides.value = _trailerOverrides.value + (anime.id to enrichment.trailerYoutubeId)
            }
            if (enrichment.officialLinks.isNotEmpty()) {
                _officialLinksOverrides.value = _officialLinksOverrides.value + (anime.id to enrichment.officialLinks)
            }
        }
    }

    fun ensureTrailerLoaded(anime: AnimeSummary) = ensureMediaDetailsLoaded(anime)

    fun refreshApiFeeds() {
        viewModelScope.launch {
            _apiPopular.value = animeRepo.fetchPopularCombined()
            _apiSeasonNow.value = animeRepo.fetchSeasonNowCombined()
        }
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
        triggerCatalogSearch()
    }

    fun selectGenre(genre: String?) {
        _selectedGenre.value = genre
        triggerCatalogSearch()
    }

    fun selectCatalogCategory(category: CatalogCategoryFilter) {
        _selectedCategory.value = category
        triggerCatalogSearch()
    }

    fun selectMediaCategory(category: MediaCategory) {
        val mapped = when (category) {
            MediaCategory.ALL -> CatalogCategoryFilter.ALL
            MediaCategory.SERIES -> CatalogCategoryFilter.SERIES
            MediaCategory.MOVIE -> CatalogCategoryFilter.MOVIE
            MediaCategory.SPECIAL -> CatalogCategoryFilter.SPECIAL
            MediaCategory.OVA -> CatalogCategoryFilter.OVA
        }
        selectCatalogCategory(mapped)
    }

    fun selectFranchise(franchise: String?) {
        _selectedFranchise.value = franchise
        if (franchise != null && _searchQuery.value.isBlank()) {
            viewModelScope.launch {
                _isSearching.value = true
                _apiSearchResults.value = animeRepo.searchAllCatalog(
                    query = franchise,
                    genreEs = _selectedGenre.value,
                    mediaCategory = _selectedCategory.value.toApiMediaCategory(),
                    sortOption = _sortOption.value
                )
                _isSearching.value = false
            }
        }
    }

    fun selectSort(sort: SortOption) {
        _sortOption.value = sort
        triggerCatalogSearch()
    }

    private fun triggerCatalogSearch() {
        val q = _searchQuery.value
        val g = _selectedGenre.value
        val cat = _selectedCategory.value
        val s = if (cat == CatalogCategoryFilter.RECENT && _sortOption.value == SortOption.POPULARITY) {
            SortOption.YEAR
        } else {
            _sortOption.value
        }
        if (q.isBlank() && g == null && cat == CatalogCategoryFilter.ALL) return
        viewModelScope.launch {
            _isSearching.value = true
            _apiSearchResults.value = animeRepo.searchAllCatalog(q, g, cat.toApiMediaCategory(), s)
            _isSearching.value = false
        }
    }

    fun findAnimeById(animeId: String): AnimeSummary? =
        allCatalogAnimes.value.firstOrNull { it.id == animeId }

    fun observeEpisodesForAnime(animeId: String): StateFlow<List<EpisodeUi>> {
        val existingFlow = MutableStateFlow<List<EpisodeUi>>(
            SeedCatalog.openLicenseEpisodesByAnimeId[animeId].orEmpty()
        )
        viewModelScope.launch {
            val anime = findAnimeById(animeId)
            val realApiEps = if (anime != null && SeedCatalog.openLicenseEpisodesByAnimeId[animeId].isNullOrEmpty()) {
                animeRepo.fetchRealEpisodes(anime)
            } else {
                emptyList()
            }
            combine(
                animeRepo.observeAnimeEpisodes(animeId).catch { emit(emptyList()) },
                customSources
            ) { fsEps, userSources ->
                val openEps = SeedCatalog.openLicenseEpisodesByAnimeId[animeId].orEmpty()
                val baseMap = linkedMapOf<Pair<Int, Int>, EpisodeUi>()
                if (openEps.isNotEmpty()) {
                    openEps.forEach { baseMap[it.seasonNumber to it.episodeNumber] = it }
                } else if (realApiEps.isNotEmpty()) {
                    realApiEps.forEach { baseMap[it.seasonNumber to it.episodeNumber] = it }
                } else if (
                    fsEps.isEmpty() && anime != null &&
                    (anime.mediaCategory == MediaCategory.MOVIE ||
                        anime.mediaCategory == MediaCategory.SPECIAL ||
                        anime.mediaCategory == MediaCategory.OVA ||
                        anime.episodesCount == 1)
                ) {
                    // Single standalone movie / OVA / special card representing the title itself (never invents episodes)
                    baseMap[1 to 1] = EpisodeUi(
                        id = "${animeId}_s1_e1",
                        animeId = animeId,
                        seasonNumber = 1,
                        episodeNumber = 1,
                        title = anime.title,
                        synopsis = anime.synopsis,
                        thumbnailUrl = anime.coverUrl,
                        durationSeconds = if (anime.mediaCategory == MediaCategory.MOVIE) 5400 else 1440,
                        videoUrl = "",
                        languages = anime.languages
                    )
                }

                fsEps.forEach { fsEp ->
                    val key = fsEp.seasonNumber to fsEp.episodeNumber
                    val openMatch = baseMap[key]
                    baseMap[key] = if (openMatch != null && SeedCatalog.isBrokenLegacyUrl(fsEp.videoUrl)) {
                        openMatch
                    } else if (openMatch != null) {
                        fsEp.copy(
                            thumbnailUrl = if (SeedCatalog.isBrokenLegacyUrl(fsEp.thumbnailUrl)) openMatch.thumbnailUrl else fsEp.thumbnailUrl,
                            fallbackVideoUrls = (fsEp.fallbackVideoUrls + openMatch.fallbackVideoUrls).distinct()
                        )
                    } else {
                        fsEp
                    }
                }

                val baseList = baseMap.values.toList()
                val animeCustomSources = userSources.filter { it.animeId == animeId }
                val merged = baseList.map { ep ->
                    val matchingSources = animeCustomSources
                        .filter { it.seasonNumber == ep.seasonNumber && it.episodeNumber == ep.episodeNumber }
                        .sortedWith(
                            compareBy<CustomVideoSource> { it.id.contains("_bak_") }
                                .thenBy { it.createdAt?.seconds ?: 0L }
                        )
                    if (matchingSources.isNotEmpty()) {
                        val primary = matchingSources.first()
                        val backupUrls = matchingSources.drop(1).map { it.videoUrl }
                        val mergedAudio = ep.audioUrls + matchingSources.associate { it.audioLanguage to it.videoUrl }
                        val firstSub = matchingSources.firstNotNullOfOrNull { it.subtitleUrl?.takeIf { s -> s.isNotBlank() } }
                        ep.copy(
                            videoUrl = primary.videoUrl,
                            languages = (ep.languages + matchingSources.map { it.audioLanguage }).distinct(),
                            audioUrls = mergedAudio,
                            subtitleUrls = if (!firstSub.isNullOrBlank()) {
                                ep.subtitleUrls + ("Personalizado" to firstSub)
                            } else ep.subtitleUrls,
                            fallbackVideoUrls = (ep.fallbackVideoUrls + backupUrls).distinct(),
                            isUserCustomSource = true
                        )
                    } else ep
                }

                val extraGrouped = animeCustomSources.filter { cs ->
                    merged.none { it.seasonNumber == cs.seasonNumber && it.episodeNumber == cs.episodeNumber }
                }.groupBy { it.seasonNumber to it.episodeNumber }

                val extraCustom = extraGrouped.values.map { group ->
                    val sorted = group.sortedWith(
                        compareBy<CustomVideoSource> { it.id.contains("_bak_") }
                            .thenBy { it.createdAt?.seconds ?: 0L }
                    )
                    val primary = sorted.first()
                    EpisodeUi(
                        id = primary.id,
                        animeId = animeId,
                        seasonNumber = primary.seasonNumber,
                        episodeNumber = primary.episodeNumber,
                        title = primary.title,
                        synopsis = "Fuente autorizada vinculada por el usuario.",
                        thumbnailUrl = anime?.coverUrl.orEmpty(),
                        durationSeconds = 1440,
                        videoUrl = primary.videoUrl,
                        languages = sorted.map { it.audioLanguage }.distinct(),
                        audioUrls = sorted.associate { it.audioLanguage to it.videoUrl },
                        subtitleUrls = primary.subtitleUrl?.let { mapOf("Personalizado" to it) } ?: emptyMap(),
                        fallbackVideoUrls = sorted.drop(1).map { it.videoUrl }.distinct(),
                        isUserCustomSource = true
                    )
                }

                val finalList = (merged + extraCustom).sortedWith(compareBy({ it.seasonNumber }, { it.episodeNumber }))
                _episodesByAnimeId.value = _episodesByAnimeId.value + (animeId to finalList)
                finalList
            }.collect { existingFlow.value = it }
        }
        return existingFlow.asStateFlow()
    }

    fun getCachedEpisodes(animeId: String): List<EpisodeUi> =
        _episodesByAnimeId.value[animeId]
            ?: SeedCatalog.openLicenseEpisodesByAnimeId[animeId]
            ?: emptyList()

    fun toggleFavorite(anime: AnimeSummary) {
        val prof = activeProfile.value ?: return
        val currentlyFav = favorites.value.any { it.animeId == anime.id }
        viewModelScope.launch {
            profileRepo.toggleFavorite(prof.id, anime, currentlyFav)
                .onSuccess {
                    _snackbarMessage.value = if (currentlyFav) {
                        "${anime.title} eliminado de favoritos"
                    } else {
                        "${anime.title} añadido a favoritos"
                    }
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Error al actualizar favoritos" }
        }
    }

    fun createCustomList(name: String, description: String) {
        val prof = activeProfile.value ?: return
        viewModelScope.launch {
            profileRepo.createCustomList(prof.id, name, description)
                .onSuccess { _snackbarMessage.value = "Lista '$name' creada" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "No se pudo crear la lista" }
        }
    }

    fun toggleAnimeInList(list: CustomList, animeId: String) {
        val prof = activeProfile.value ?: return
        val updatedIds = if (animeId in list.animeIds) {
            list.animeIds - animeId
        } else {
            list.animeIds + animeId
        }
        viewModelScope.launch {
            profileRepo.updateListAnimes(prof.id, list.id, updatedIds)
                .onSuccess {
                    _snackbarMessage.value = if (animeId in list.animeIds) {
                        "Quitado de '${list.name}'"
                    } else {
                        "Agregado a '${list.name}'"
                    }
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Error al actualizar lista" }
        }
    }

    fun deleteCustomList(listId: String) {
        val prof = activeProfile.value ?: return
        viewModelScope.launch {
            profileRepo.deleteCustomList(prof.id, listId)
                .onSuccess { _snackbarMessage.value = "Lista eliminada" }
                .onFailure { _snackbarMessage.value = it.localizedMessage }
        }
    }

    fun selectProfile(profileId: String) {
        viewModelScope.launch {
            profileRepo.selectActiveProfile(profileId)
                .onFailure { _snackbarMessage.value = it.localizedMessage }
        }
    }

    fun saveProfile(
        profileId: String?,
        name: String,
        avatarKey: String,
        maturityLevel: String,
        preferredAudio: String,
        subtitlesOn: Boolean,
        autoPlayNext: Boolean
    ) {
        viewModelScope.launch {
            profileRepo.createOrUpdateProfile(
                profileId = profileId,
                name = name,
                avatarKey = avatarKey,
                maturityLevel = maturityLevel,
                preferredAudio = preferredAudio,
                subtitlesOn = subtitlesOn,
                autoPlayNext = autoPlayNext
            ).onSuccess { newId ->
                profileRepo.selectActiveProfile(newId)
                _snackbarMessage.value = if (profileId == null) "Perfil '$name' creado" else "Perfil actualizado"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Error al guardar perfil"
            }
        }
    }

    fun deleteProfile(profileId: String) {
        if (profiles.value.size <= 1) {
            _snackbarMessage.value = "Debe quedar al menos un perfil activo"
            return
        }
        viewModelScope.launch {
            profileRepo.deleteProfile(profileId)
                .onSuccess { _snackbarMessage.value = "Perfil eliminado" }
                .onFailure { _snackbarMessage.value = it.localizedMessage }
        }
    }

    fun saveWatchProgress(
        animeId: String,
        animeTitle: String,
        coverUrl: String,
        seasonNumber: Int,
        episodeNumber: Int,
        episodeId: String,
        episodeTitle: String,
        positionMs: Long,
        durationMs: Long,
        completed: Boolean,
        audioLanguage: String,
        subtitlesOn: Boolean
    ) {
        val prof = activeProfile.value ?: return
        viewModelScope.launch {
            profileRepo.saveWatchProgress(
                profileId = prof.id,
                animeId = animeId,
                animeTitle = animeTitle,
                coverUrl = coverUrl,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                episodeId = episodeId,
                episodeTitle = episodeTitle,
                positionMs = positionMs,
                durationMs = durationMs,
                completed = completed,
                audioLanguage = audioLanguage,
                subtitlesOn = subtitlesOn
            )
        }
    }

    fun bindCustomVideoSource(
        animeId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        title: String,
        videoUrl: String,
        audioLanguage: String,
        subtitleUrl: String?,
        backupVideoUrl: String? = null,
        addAsBackup: Boolean = false
    ) {
        val verification = SourceVerification.verify(videoUrl)
        if (verification.policy == SourceEmbedPolicy.REQUIRES_OFFICIAL_PLATFORM) {
            _snackbarMessage.value = "Esta fuente externa no permite reproducción integrada dentro de AnimeVerse."
            return
        }
        if (verification.policy == SourceEmbedPolicy.UNAVAILABLE) {
            _snackbarMessage.value = SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER
            return
        }
        val cleanBackup = backupVideoUrl?.trim()?.takeIf { it.isNotBlank() }
        if (cleanBackup != null && !SourceVerification.isDirectEmbeddable(cleanBackup)) {
            _snackbarMessage.value = "El respaldo no permite reproducción integrada dentro de AnimeVerse."
            return
        }

        viewModelScope.launch {
            profileRepo.saveCustomSource(
                animeId = animeId,
                seasonNumber = seasonNumber,
                episodeNumber = episodeNumber,
                title = title,
                videoUrl = verification.normalizedUrl,
                audioLanguage = audioLanguage,
                subtitleUrl = subtitleUrl,
                addAsBackup = addAsBackup
            ).onSuccess {
                if (cleanBackup != null) {
                    profileRepo.saveCustomSource(
                        animeId = animeId,
                        seasonNumber = seasonNumber,
                        episodeNumber = episodeNumber,
                        title = "$title (Respaldo)",
                        videoUrl = cleanBackup,
                        audioLanguage = audioLanguage,
                        subtitleUrl = subtitleUrl,
                        addAsBackup = true
                    )
                }
                _snackbarMessage.value = if (addAsBackup) {
                    "Fuente de respaldo agregada al T$seasonNumber·E$episodeNumber"
                } else {
                    "Fuente autorizada vinculada al T$seasonNumber·E$episodeNumber"
                }
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "No se pudo guardar la fuente"
            }
        }
    }

    fun removeCustomVideoSource(sourceId: String) {
        viewModelScope.launch {
            profileRepo.deleteCustomSource(sourceId)
                .onSuccess { _snackbarMessage.value = "Fuente personalizada eliminada" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "No se pudo eliminar" }
        }
    }

    suspend fun verifyMembershipForOmegaServer(): Boolean =
        profileRepo.verifyActiveMembershipFromServer()

    suspend fun resolveSmartSourcesForEpisode(
        anime: AnimeSummary?,
        episode: EpisodeUi,
        forceRefresh: Boolean = false
    ): SmartServerSources {
        val omegaVerified = profileRepo.verifyActiveMembershipFromServer()
        val resolved = animeRepo.resolveSmartSourcesForEpisode(
            anime = anime,
            episode = episode,
            includeOmega = omegaVerified,
            forceRefresh = forceRefresh
        )
        val key = "${episode.animeId}_s${episode.seasonNumber}_e${episode.episodeNumber}"
        _smartSourcesByEpKey.value = _smartSourcesByEpKey.value + (key to resolved)
        return resolved
    }

    fun reportPlaybackFailureAndRefresh(
        animeId: String,
        seasonNumber: Int,
        episodeNumber: Int,
        failedUrl: String,
        onRefreshed: (SmartServerSources) -> Unit
    ) {
        viewModelScope.launch {
            val anime = findAnimeById(animeId)
            val ep = getCachedEpisodes(animeId).firstOrNull {
                it.seasonNumber == seasonNumber && it.episodeNumber == episodeNumber
            } ?: return@launch
            val omegaVerified = profileRepo.verifyActiveMembershipFromServer()
            val refreshed = animeRepo.reportBrokenSourceAndRefresh(
                anime = anime,
                episode = ep,
                failedUrl = failedUrl,
                includeOmega = omegaVerified
            )
            val key = "${animeId}_s${seasonNumber}_e$episodeNumber"
            _smartSourcesByEpKey.value = _smartSourcesByEpKey.value + (key to refreshed)
            onRefreshed(refreshed)
        }
    }

    // --- Admin Actions ---
    fun adminSaveAnime(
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
    ) {
        viewModelScope.launch {
            animeRepo.saveAnime(
                animeId, title, synopsis, coverUrl, bannerUrl, genres, year, status,
                seasonsCount, episodesCount, rating, popularityRank, languages,
                featured, weeklyPick, premiere, trailerUrl
            ).onSuccess {
                _snackbarMessage.value = "Anime '$title' guardado en el catálogo"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Error de permisos al guardar anime"
            }
        }
    }

    fun adminDeleteAnime(animeId: String) {
        viewModelScope.launch {
            animeRepo.deleteAnime(animeId)
                .onSuccess { _snackbarMessage.value = "Anime eliminado del catálogo" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Error al eliminar anime" }
        }
    }

    fun adminSaveEpisode(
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
    ) {
        viewModelScope.launch {
            animeRepo.saveEpisode(
                animeId, episodeId, seasonNumber, episodeNumber, title, synopsis,
                thumbnailUrl, durationSeconds, videoUrl, languages, audioUrls, subtitleUrls
            ).onSuccess {
                val anime = findAnimeById(animeId)
                animeRepo.publishNotification(
                    title = "Nuevo episodio disponible",
                    message = "${anime?.title ?: animeId} — T$seasonNumber E$episodeNumber: $title",
                    animeId = animeId,
                    animeTitle = anime?.title ?: animeId,
                    episodeNumber = episodeNumber,
                    coverUrl = thumbnailUrl.ifBlank { anime?.coverUrl.orEmpty() }
                )
                _snackbarMessage.value = "Episodio $episodeNumber guardado y notificado"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Error al guardar episodio"
            }
        }
    }

    fun adminDeleteEpisode(animeId: String, episodeId: String) {
        viewModelScope.launch {
            animeRepo.deleteEpisode(animeId, episodeId)
                .onSuccess { _snackbarMessage.value = "Episodio eliminado" }
                .onFailure { _snackbarMessage.value = it.localizedMessage }
        }
    }

    fun adminSetUserRole(user: UserAccount, makeAdmin: Boolean) {
        viewModelScope.launch {
            profileRepo.setUserAdminStatus(user, makeAdmin)
                .onSuccess {
                    _snackbarMessage.value = if (makeAdmin) {
                        "${user.displayName} ahora es administrador"
                    } else {
                        "Permisos de admin revocados para ${user.displayName}"
                    }
                }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Error al actualizar rol" }
        }
    }

    fun adminSeedCatalog() {
        viewModelScope.launch {
            animeRepo.seedOpenCatalogToFirestore()
                .onSuccess { _snackbarMessage.value = "Catálogo inicial con fuentes abiertas publicado" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Error al poblar catálogo" }
        }
    }

    fun runAdminDiagnostics(playbackState: PlaybackSessionState = PlaybackSessionState()) {
        if (!isAdmin.value) {
            _adminDiagnostics.value = UiState.Error("Acceso restringido al rol administrador.")
            return
        }
        viewModelScope.launch {
            _adminDiagnostics.value = UiState.Loading
            try {
                val playerSummary = if (playbackState.isActive) {
                    val statusText = if (playbackState.isPlaying) "Reproduciendo" else playbackState.serverConnectionState.labelEs
                    "Media3 ExoPlayer · $statusText · ${playbackState.selectedServer.displayName} (${playbackState.activeStreamFormatLabel}) · ${playbackState.animeTitle} T${playbackState.seasonNumber}·E${playbackState.episodeNumber}"
                } else {
                    "Media3 ExoPlayer listo · En espera (${playbackState.selectedServer.displayName} seleccionado)"
                }
                val capabilities = listOf("MP4", "WebM", "HLS (.m3u8)", "MPEG-DASH (.mpd)", "Multi-Audio", "Subtítulos SRT/VTT/TTML", "0.5x–2.0x")
                val playerErrors = buildList {
                    playbackState.playerError?.takeIf { it.isNotBlank() }?.let { add(it) }
                    playbackState.diagnosticsLog
                        .filter { it.contains("Error", ignoreCase = true) || it.contains("fall", ignoreCase = true) }
                        .take(5)
                        .forEach { add(it) }
                }
                val report = animeRepo.runAdminDiagnostics(
                    playerSummary = playerSummary,
                    playerCapabilities = capabilities,
                    playerErrors = playerErrors
                )
                _adminDiagnostics.value = UiState.Success(report)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                DiagnosticTelemetry.recordError("AdminDiag", e.message)
                _adminDiagnostics.value = UiState.Error(
                    DiagnosticTelemetry.sanitize(e.message).ifBlank { "No se pudo completar el diagnóstico." }
                )
            }
        }
    }

    // --- Membership ($2.000 ARS/mes) & Personalization ---
    fun activatePlusMembership() {
        viewModelScope.launch {
            profileRepo.setMembershipActive(
                targetUserId = currentUserId,
                active = true,
                paymentLabel = "Activación Plus ($2.000 ARS/mes)"
            ).onSuccess {
                _snackbarMessage.value = "¡AnimeVerse Plus ($2.000 ARS/mes) activada! Ya podés personalizar toda la app."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "No se pudo activar la membresía"
            }
        }
    }

    fun cancelMembership() {
        viewModelScope.launch {
            profileRepo.setMembershipActive(
                targetUserId = currentUserId,
                active = false,
                paymentLabel = "Plan Gratuito"
            ).onSuccess {
                _snackbarMessage.value = "Membresía cancelada. Se restauró el estilo predeterminado."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "No se pudo cancelar la membresía"
            }
        }
    }

    fun adminToggleUserMembership(user: UserAccount, active: Boolean) {
        viewModelScope.launch {
            profileRepo.setMembershipActive(
                targetUserId = user.userId,
                active = active,
                paymentLabel = if (active) "Concedida por Admin ($2.000 ARS/mes)" else "Plan Gratuito"
            ).onSuccess {
                _snackbarMessage.value = if (active) {
                    "Membresía Plus activada para ${user.displayName}"
                } else {
                    "Membresía Plus desactivada para ${user.displayName}"
                }
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Error al actualizar membresía"
            }
        }
    }

    fun updateCustomization(updated: AppCustomization) {
        if (!isMembershipActive.value) {
            _snackbarMessage.value = "Activa AnimeVerse Plus ($2.000 ARS/mes) para aplicar personalización"
            return
        }
        viewModelScope.launch {
            profileRepo.saveCustomization(updated)
                .onFailure {
                    _snackbarMessage.value = it.localizedMessage ?: "Error al guardar personalización"
                }
        }
    }

    fun resetCustomizationToDefault() {
        if (!isMembershipActive.value) return
        viewModelScope.launch {
            profileRepo.saveCustomization(AppCustomization())
                .onSuccess { _snackbarMessage.value = "Estilo restablecido al predeterminado" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Error al restablecer estilo" }
        }
    }

    fun savePlaybackPreferences(prefs: PlaybackPreferences) {
        viewModelScope.launch {
            profileRepo.savePlaybackPreferences(prefs)
                .onFailure { error ->
                    Log.w(TAG, "Error saving playback preferences", error)
                }
        }
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    companion object {
        private const val TAG = "AnimeVerseVM"
    }
}
