package com.example.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionDisabled
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.example.data.model.AnimeSummary
import com.example.data.model.EpisodeUi
import com.example.data.model.PlaybackServer
import com.example.data.model.ServerConnectionState
import com.example.data.model.SourceVerification
import com.example.ui.components.AnimePosterCard
import com.example.ui.player.PlaybackSessionController
import com.example.ui.player.PlaybackSessionState
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.LocalAnimeVerseStyle
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.AnimeVerseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlayerScreen(
    animeId: String,
    initialSeason: Int,
    initialEpisode: Int,
    viewModel: AnimeVerseViewModel,
    playbackController: PlaybackSessionController,
    onBack: () -> Unit,
    onOpenMembership: () -> Unit = {},
    onOpenAnime: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val activity = context as? Activity
    val style = LocalAnimeVerseStyle.current
    val customization by viewModel.effectiveCustomization.collectAsStateWithLifecycle()
    val isMembershipActive by viewModel.isMembershipActive.collectAsStateWithLifecycle()
    val seekSeconds = customization.seekIncrementSeconds.coerceIn(5, 30)
    val seekMs = seekSeconds * 1000L

    val allAnimes by viewModel.allCatalogAnimes.collectAsStateWithLifecycle()
    val anime = remember(allAnimes, animeId) { allAnimes.firstOrNull { it.id == animeId } }
    LaunchedEffect(anime?.id, anime?.malId, anime?.anilistId) {
        anime?.let { viewModel.ensureMediaDetailsLoaded(it) }
    }

    val episodesFlow = remember(animeId) { viewModel.observeEpisodesForAnime(animeId) }
    val episodes by episodesFlow.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val sessionState by playbackController.state.collectAsStateWithLifecycle()

    LaunchedEffect(activeProfile?.id) {
        activeProfile?.let { prof ->
            playbackController.applyProfileDefaultsIfUnset(
                profileKey = prof.id,
                preferredAudio = prof.preferredAudio,
                subsOn = prof.subtitlesOn,
                autoPlayNext = prof.autoPlayNext
            )
        }
    }

    var currentSeason by remember(animeId, initialSeason) { mutableIntStateOf(initialSeason) }
    var currentEpisodeNum by remember(animeId, initialEpisode) { mutableIntStateOf(initialEpisode) }

    LaunchedEffect(sessionState.autoAdvanceSeq) {
        if (sessionState.autoAdvanceSeq > 0 && sessionState.animeId == animeId) {
            currentSeason = sessionState.seasonNumber
            currentEpisodeNum = sessionState.episodeNumber
        }
    }

    val currentEpisode: EpisodeUi? = remember(episodes, currentSeason, currentEpisodeNum) {
        episodes.firstOrNull { it.seasonNumber == currentSeason && it.episodeNumber == currentEpisodeNum }
            ?: episodes.firstOrNull()
    }
    val currentIndex = remember(episodes, currentEpisode) {
        episodes.indexOfFirst { it.id == currentEpisode?.id }
    }
    val prevEpisode = if (currentIndex > 0) episodes[currentIndex - 1] else null
    val nextEpisode = if (currentIndex >= 0 && currentIndex + 1 < episodes.size) episodes[currentIndex + 1] else null

    var isFullscreen by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interactionPulse by remember { mutableIntStateOf(0) }
    var showQualitySheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    var showSubtitlesSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showEpisodesSheet by remember { mutableStateOf(false) }
    var showDiagnosticsSheet by remember { mutableStateOf(false) }
    var showOmegaMembershipModal by remember { mutableStateOf(false) }

    val relatedAnimes = remember(allAnimes, anime) {
        if (anime == null) emptyList()
        else {
            allAnimes.filter { it.id != anime.id }
                .sortedByDescending { cand ->
                    val sameFranchise = if (!anime.franchiseTag.isNullOrBlank() && cand.franchiseTag == anime.franchiseTag) 10 else 0
                    val sharedGenres = cand.genres.count { g -> anime.genres.any { it.equals(g, ignoreCase = true) } }
                    val playableBonus = if (cand.hasPlayableSource) 2 else 0
                    sameFranchise + sharedGenres * 2 + playableBonus
                }
                .take(10)
        }
    }

    LaunchedEffect(
        controlsVisible,
        interactionPulse,
        sessionState.isPlaying,
        sessionState.isBuffering,
        sessionState.playerError,
        showQualitySheet,
        showAudioSheet,
        showSubtitlesSheet,
        showSpeedSheet,
        showEpisodesSheet,
        showDiagnosticsSheet
    ) {
        val anySheetOpen = showQualitySheet || showAudioSheet || showSubtitlesSheet || showSpeedSheet || showEpisodesSheet || showDiagnosticsSheet
        if (controlsVisible && sessionState.isPlaying && !sessionState.isBuffering && sessionState.playerError == null && !anySheetOpen) {
            delay(3500L)
            controlsVisible = false
        }
    }

    // Synchronize persistent ExoPlayer + trigger automatic legal source discovery & health check
    LaunchedEffect(anime?.id, currentEpisode?.id, currentEpisode?.allPlayableUrls, episodes.size, isMembershipActive) {
        val ep = currentEpisode ?: return@LaunchedEffect
        val savedEntry = watchHistory.firstOrNull {
            it.animeId == animeId &&
                it.seasonNumber == ep.seasonNumber &&
                it.episodeNumber == ep.episodeNumber
        }
        val resumeMs = if (savedEntry != null && !savedEntry.completed && savedEntry.positionMs > 3000L) {
            savedEntry.positionMs
        } else 0L
        playbackController.ensureEpisodeLoaded(
            anime = anime,
            episode = ep,
            episodes = episodes,
            resumePositionMs = resumeMs
        )
        playbackController.setResolvingSources(true)
        val resolved = viewModel.resolveSmartSourcesForEpisode(anime, ep)
        playbackController.applySmartSources(resolved)
    }

    DisposableEffect(isFullscreen) {
        if (activity != null) {
            val window = activity.window
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (isFullscreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose { }
    }

    // Only restore screen orientation & system bars on exit — keep ExoPlayer alive for seamless catalog browsing
    DisposableEffect(Unit) {
        onDispose {
            playbackController.persistProgressNow()
            if (activity != null) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    BackHandler {
        if (isFullscreen) {
            isFullscreen = false
        } else {
            playbackController.persistProgressNow()
            onBack()
        }
    }

    val hasPlayableUrls = currentEpisode?.hasPlayableVideo == true ||
        (sessionState.smartSources?.hasAnyPlayableSource == true) ||
        sessionState.candidateUrls.isNotEmpty()
    val isExoPlayable = hasPlayableUrls && sessionState.animeId == animeId
    val isInitializingEpisode = currentEpisode != null && (
        sessionState.isResolvingSources ||
            sessionState.animeId != animeId
        )
    val isTrailerWebViewMode = !hasPlayableUrls && !isInitializingEpisode && !anime?.trailerYoutubeId.isNullOrBlank()
    val onAutoDiscoverRefresh: () -> Unit = {
        currentEpisode?.let { ep ->
            coroutineScope.launch {
                playbackController.setResolvingSources(true)
                val refreshed = viewModel.resolveSmartSourcesForEpisode(anime, ep, forceRefresh = true)
                playbackController.applySmartSources(refreshed)
                if (!refreshed.hasAnyPlayableSource) {
                    viewModel.showSnackbar(SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER)
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(style.backgroundBrush)
            .then(if (!isFullscreen) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
    ) {
        val isWideAdaptive = !isFullscreen && maxWidth >= 840.dp

        if (isWideAdaptive) {
            // Adaptive Tablet / PC Two-Pane Layout
            Row(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(0.64f)
                        .fillMaxHeight()
                ) {
                    PlayerViewportBox(
                        isFullscreen = false,
                        isExoPlayable = isExoPlayable,
                        isInitializingEpisode = isInitializingEpisode,
                        isTrailerWebViewMode = isTrailerWebViewMode,
                        controlsVisible = controlsVisible,
                        onToggleControls = {
                            controlsVisible = !controlsVisible
                            interactionPulse++
                        },
                        onUserInteraction = {
                            controlsVisible = true
                            interactionPulse++
                        },
                        anime = anime,
                        currentEpisode = currentEpisode,
                        prevEpisode = prevEpisode,
                        nextEpisode = nextEpisode,
                        sessionState = sessionState,
                        playbackController = playbackController,
                        seekSeconds = seekSeconds,
                        seekMs = seekMs,
                        onBackOrMinimize = {
                            playbackController.persistProgressNow()
                            onBack()
                        },
                        onToggleFullscreen = { isFullscreen = !isFullscreen },
                        onSelectEpisode = { ep ->
                            currentSeason = ep.seasonNumber
                            currentEpisodeNum = ep.episodeNumber
                        },
                        onOpenEpisodes = { showEpisodesSheet = true },
                        onOpenAudio = { showAudioSheet = true },
                        onOpenSubtitles = { showSubtitlesSheet = true },
                        onOpenQuality = { showQualitySheet = true },
                        onOpenSpeed = { showSpeedSheet = true },
                        onOpenDiagnostics = { showDiagnosticsSheet = true },
                        onRefreshSources = onAutoDiscoverRefresh,
                        onBlockedExternalRedirect = {
                            viewModel.showSnackbar("Permanecés en AnimeVerse: navegación externa bloqueada")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black)
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            SmartServerSelectorBar(
                                selectedServer = sessionState.selectedServer,
                                connectionState = sessionState.serverConnectionState,
                                isMembershipActive = isMembershipActive && sessionState.isMembershipVerifiedServerSide,
                                isResolving = sessionState.isResolvingSources,
                                candidateCount = sessionState.candidateUrls.size,
                                onSelectServer = { server ->
                                    playbackController.selectServer(
                                        server = server,
                                        episode = currentEpisode,
                                        onMembershipRequired = { showOmegaMembershipModal = true }
                                    )
                                },
                                onRefreshSources = onAutoDiscoverRefresh,
                                onOpenDiagnostics = { showDiagnosticsSheet = true }
                            )
                        }
                        item {
                            EpisodeDetailsAndControlsCard(
                                anime = anime,
                                currentEpisode = currentEpisode,
                                prevEpisode = prevEpisode,
                                nextEpisode = nextEpisode,
                                sessionState = sessionState,
                                isTrailerWebViewMode = isTrailerWebViewMode,
                                onToggleAutoPlay = { playbackController.setAutoPlayNext(it) },
                                onSelectEpisode = { ep ->
                                    currentSeason = ep.seasonNumber
                                    currentEpisodeNum = ep.episodeNumber
                                },
                                onRefreshSources = onAutoDiscoverRefresh
                            )
                        }
                        if (relatedAnimes.isNotEmpty()) {
                            item {
                                RelatedRecommendationsRow(
                                    relatedAnimes = relatedAnimes,
                                    onOpenAnime = onOpenAnime
                                )
                            }
                        }
                    }
                }

                // Right Pane: Episode Queue on Tablet/PC
                Column(
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxHeight()
                        .background(VoidBlack.copy(alpha = 0.35f))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Episodios (${episodes.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(episodes, key = { "wide_${it.id}" }) { ep ->
                            PlayerEpisodeRow(
                                ep = ep,
                                isCurrent = ep.id == currentEpisode?.id,
                                anime = anime,
                                onClick = {
                                    currentSeason = ep.seasonNumber
                                    currentEpisodeNum = ep.episodeNumber
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Mobile & Fullscreen Adaptive Layout
            Column(modifier = Modifier.fillMaxSize()) {
                val videoModifier = if (isFullscreen) {
                    Modifier.fillMaxSize().background(Color.Black)
                } else {
                    Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)
                }
                PlayerViewportBox(
                    isFullscreen = isFullscreen,
                    isExoPlayable = isExoPlayable,
                    isInitializingEpisode = isInitializingEpisode,
                    isTrailerWebViewMode = isTrailerWebViewMode,
                    controlsVisible = controlsVisible,
                    onToggleControls = {
                        controlsVisible = !controlsVisible
                        interactionPulse++
                    },
                    onUserInteraction = {
                        controlsVisible = true
                        interactionPulse++
                    },
                    anime = anime,
                    currentEpisode = currentEpisode,
                    prevEpisode = prevEpisode,
                    nextEpisode = nextEpisode,
                    sessionState = sessionState,
                    playbackController = playbackController,
                    seekSeconds = seekSeconds,
                    seekMs = seekMs,
                    onBackOrMinimize = {
                        if (isFullscreen) isFullscreen = false
                        else {
                            playbackController.persistProgressNow()
                            onBack()
                        }
                    },
                    onToggleFullscreen = { isFullscreen = !isFullscreen },
                    onSelectEpisode = { ep ->
                        currentSeason = ep.seasonNumber
                        currentEpisodeNum = ep.episodeNumber
                    },
                    onOpenEpisodes = { showEpisodesSheet = true },
                    onOpenAudio = { showAudioSheet = true },
                    onOpenSubtitles = { showSubtitlesSheet = true },
                    onOpenQuality = { showQualitySheet = true },
                    onOpenSpeed = { showSpeedSheet = true },
                    onOpenDiagnostics = { showDiagnosticsSheet = true },
                    onRefreshSources = onAutoDiscoverRefresh,
                    onBlockedExternalRedirect = {
                        viewModel.showSnackbar("Permanecés en AnimeVerse: navegación externa bloqueada")
                    },
                    modifier = videoModifier
                )

                if (!isFullscreen) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SmartServerSelectorBar(
                                selectedServer = sessionState.selectedServer,
                                connectionState = sessionState.serverConnectionState,
                                isMembershipActive = isMembershipActive && sessionState.isMembershipVerifiedServerSide,
                                isResolving = sessionState.isResolvingSources,
                                candidateCount = sessionState.candidateUrls.size,
                                onSelectServer = { server ->
                                    playbackController.selectServer(
                                        server = server,
                                        episode = currentEpisode,
                                        onMembershipRequired = { showOmegaMembershipModal = true }
                                    )
                                },
                                onRefreshSources = onAutoDiscoverRefresh,
                                onOpenDiagnostics = { showDiagnosticsSheet = true }
                            )
                        }
                        item {
                            EpisodeDetailsAndControlsCard(
                                anime = anime,
                                currentEpisode = currentEpisode,
                                prevEpisode = prevEpisode,
                                nextEpisode = nextEpisode,
                                sessionState = sessionState,
                                isTrailerWebViewMode = isTrailerWebViewMode,
                                onToggleAutoPlay = { playbackController.setAutoPlayNext(it) },
                                onSelectEpisode = { ep ->
                                    currentSeason = ep.seasonNumber
                                    currentEpisodeNum = ep.episodeNumber
                                },
                                onRefreshSources = onAutoDiscoverRefresh
                            )
                        }

                        item {
                            Text(
                                text = "Episodios (${episodes.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = StarlightWhite
                            )
                        }

                        items(episodes, key = { it.id }) { ep ->
                            PlayerEpisodeRow(
                                ep = ep,
                                isCurrent = ep.id == currentEpisode?.id,
                                anime = anime,
                                onClick = {
                                    currentSeason = ep.seasonNumber
                                    currentEpisodeNum = ep.episodeNumber
                                }
                            )
                        }

                        if (relatedAnimes.isNotEmpty()) {
                            item {
                                RelatedRecommendationsRow(
                                    relatedAnimes = relatedAnimes,
                                    onOpenAnime = onOpenAnime
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Quality Sheet
    if (showQualitySheet) {
        ModalBottomSheet(onDismissRequest = { showQualitySheet = false }, containerColor = MidnightSurface) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Calidad de video", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                Spacer(Modifier.height(12.dp))
                sessionState.qualityOptions.forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                playbackController.selectQuality(opt)
                                showQualitySheet = false
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = sessionState.selectedQualityLabel == opt.label, onClick = null)
                        Spacer(Modifier.width(10.dp))
                        Text(opt.label, color = StarlightWhite, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Audio Language Sheet
    if (showAudioSheet) {
        val availableLanguages = (
            (currentEpisode?.languages.orEmpty()) +
                listOf("Español Latino", "Español Castellano", "Japonés", "Inglés")
            ).distinct()
        ModalBottomSheet(onDismissRequest = { showAudioSheet = false }, containerColor = MidnightSurface) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Idioma de audio / doblaje", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                Spacer(Modifier.height(8.dp))
                if (sessionState.embeddedAudioTracks.isNotEmpty()) {
                    Text("Pistas integradas en el stream:", style = MaterialTheme.typography.labelLarge, color = style.secondaryAccent)
                    sessionState.embeddedAudioTracks.forEach { track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playbackController.selectEmbeddedAudioTrack(track)
                                    showAudioSheet = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = track.isSelected, onClick = null)
                            Spacer(Modifier.width(10.dp))
                            Text(track.label, color = StarlightWhite)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Text("Pistas configuradas:", style = MaterialTheme.typography.labelLarge, color = style.primaryAccent)
                availableLanguages.forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                playbackController.selectAudioLanguage(lang, currentEpisode)
                                showAudioSheet = false
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = sessionState.selectedAudioLang == lang, onClick = null)
                        Spacer(Modifier.width(10.dp))
                        val hasDedicatedUrl = currentEpisode?.audioUrls?.containsKey(lang) == true
                        Text(
                            text = if (hasDedicatedUrl) "$lang (Fuente dedicada)" else lang,
                            color = StarlightWhite
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Subtitles Sheet
    if (showSubtitlesSheet) {
        ModalBottomSheet(onDismissRequest = { showSubtitlesSheet = false }, containerColor = MidnightSurface) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Subtítulos", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                    Switch(
                        checked = sessionState.subtitlesEnabled,
                        onCheckedChange = { playbackController.setSubtitlesEnabled(it) }
                    )
                }
                Spacer(Modifier.height(12.dp))
                if (sessionState.embeddedSubtitleTracks.isEmpty()) {
                    Text(
                        text = "Este stream no reportó pistas internas adicionales; puedes activar/desactivar subtítulos o vincular un archivo .vtt/.srt en 'Fuentes'.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    sessionState.embeddedSubtitleTracks.forEach { sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playbackController.selectEmbeddedSubtitleTrack(sub)
                                    showSubtitlesSheet = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = sessionState.subtitlesEnabled && sub.isSelected, onClick = null)
                            Spacer(Modifier.width(10.dp))
                            Text(sub.label, color = StarlightWhite)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // In-player Episodes Sheet
    if (showEpisodesSheet) {
        ModalBottomSheet(onDismissRequest = { showEpisodesSheet = false }, containerColor = MidnightSurface) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Seleccionar episodio", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items(episodes, key = { "sheet_${it.id}" }) { ep ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentSeason = ep.seasonNumber
                                    currentEpisodeNum = ep.episodeNumber
                                    showEpisodesSheet = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("T${ep.seasonNumber}·E${ep.episodeNumber}", color = style.secondaryAccent, style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.width(10.dp))
                            Text(ep.title, color = StarlightWhite, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    if (showSpeedSheet) {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        ModalBottomSheet(onDismissRequest = { showSpeedSheet = false }, containerColor = MidnightSurface) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Velocidad de reproducción", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                Spacer(Modifier.height(12.dp))
                speeds.forEach { spd ->
                    val label = if (spd == 1.0f) "1.0x (Normal)" else "${spd}x"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                playbackController.setPlaybackSpeed(spd)
                                showSpeedSheet = false
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = kotlin.math.abs(sessionState.playbackSpeed - spd) < 0.01f, onClick = null)
                        Spacer(Modifier.width(10.dp))
                        Text(label, color = StarlightWhite, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showDiagnosticsSheet) {
        ModalBottomSheet(onDismissRequest = { showDiagnosticsSheet = false }, containerColor = MidnightSurface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .testTag("player_diagnostics_sheet"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Diagnóstico técnico del reproductor", style = MaterialTheme.typography.titleLarge, color = StarlightWhite, fontWeight = FontWeight.Bold)
                Text(
                    text = "Servidor: ${sessionState.selectedServer.badgeEmoji} ${sessionState.selectedServer.displayName} · Estado: ${sessionState.serverConnectionState.labelEs}",
                    style = MaterialTheme.typography.labelLarge,
                    color = style.secondaryAccent
                )
                Text(
                    text = "Formato: ${sessionState.activeStreamFormatLabel} · Velocidad: ${sessionState.playbackSpeed}x · Fuente ${sessionState.candidateIndex + 1}/${sessionState.candidateUrls.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightWhite
                )
                val activeMeta = sessionState.smartSources?.sourceMetadata?.get(sessionState.activeStreamUrl)
                if (activeMeta != null) {
                    Text(
                        text = "Estado de fuente: ${activeMeta.status.labelEs} · Calidades: ${activeMeta.availableQualities.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonGreen
                    )
                }
                Surface(
                    color = VoidBlack,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Registro de eventos recientes:", style = MaterialTheme.typography.labelMedium, color = style.primaryAccent)
                        if (sessionState.diagnosticsLog.isEmpty()) {
                            Text("Sin eventos registrados todavía.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            sessionState.diagnosticsLog.takeLast(8).forEach { entry ->
                                Text(entry, style = MaterialTheme.typography.labelSmall, color = StarlightWhite)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showOmegaMembershipModal) {
        AlertDialog(
            onDismissRequest = { showOmegaMembershipModal = false },
            containerColor = MidnightSurface,
            modifier = Modifier.testTag("omega_membership_modal"),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = NeonAmber)
                    Text("👑 Servidor OMEGA Exclusivo", color = StarlightWhite, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "OMEGA requiere una membresía AnimeVerse Plus activa y verificada en el servidor ($2.000 ARS/mes).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarlightWhite
                    )
                    Text(
                        text = "Incluye máxima calidad disponible, prioridad de conexión, recuperación automática y personalización completa de la app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showOmegaMembershipModal = false
                        onOpenMembership()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonAmber),
                    modifier = Modifier.testTag("omega_go_membership_button")
                ) {
                    Text("Activar Membresía ($2.000 ARS)", color = VoidBlack, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOmegaMembershipModal = false }) {
                    Text("Seguir en ZEUS / DARK", color = StarlightWhite)
                }
            }
        )
    }
}

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerViewportBox(
    isFullscreen: Boolean,
    isExoPlayable: Boolean,
    isInitializingEpisode: Boolean,
    isTrailerWebViewMode: Boolean,
    controlsVisible: Boolean,
    onToggleControls: () -> Unit,
    onUserInteraction: () -> Unit,
    anime: AnimeSummary?,
    currentEpisode: EpisodeUi?,
    prevEpisode: EpisodeUi?,
    nextEpisode: EpisodeUi?,
    sessionState: PlaybackSessionState,
    playbackController: PlaybackSessionController,
    seekSeconds: Int,
    seekMs: Long,
    onBackOrMinimize: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onSelectEpisode: (EpisodeUi) -> Unit,
    onOpenEpisodes: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenSubtitles: () -> Unit,
    onOpenQuality: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onRefreshSources: () -> Unit,
    onBlockedExternalRedirect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAnimeVerseStyle.current

    Box(
        modifier = modifier.then(
            if (!isTrailerWebViewMode) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggleControls
                )
            } else Modifier
        )
    ) {
        if (isExoPlayable) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = playbackController.exoPlayer
                        useController = false
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    if (view.player !== playbackController.exoPlayer) {
                        view.player = playbackController.exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else if (isTrailerWebViewMode) {
            val ytId = anime?.trailerYoutubeId.orEmpty()
            key(ytId) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.setSupportMultipleWindows(false)
                            webChromeClient = WebChromeClient()
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url?.toString().orEmpty()
                                    val allowInline = url.startsWith("https://www.youtube.com/embed/") ||
                                        url.startsWith("https://www.youtube-nocookie.com/embed/")
                                    if (!allowInline) {
                                        onBlockedExternalRedirect()
                                        return true
                                    }
                                    return false
                                }
                            }
                            val html = """
                                <html><body style="margin:0;background:#000;">
                                <iframe width="100%" height="100%" src="https://www.youtube.com/embed/$ytId?autoplay=1&playsinline=1&rel=0"
                                frameborder="0" allow="autoplay; encrypted-media; fullscreen" allowfullscreen></iframe>
                                </body></html>
                            """.trimIndent()
                            loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
                        }
                    },
                    onRelease = { webView ->
                        webView.stopLoading()
                        webView.destroy()
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(VoidBlack.copy(alpha = 0.68f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackOrMinimize,
                    modifier = Modifier.testTag("player_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = StarlightWhite)
                }
                Text(
                    text = "Tráiler Oficial integrado · ${anime?.title.orEmpty()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = style.secondaryAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onRefreshSources) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = style.primaryAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Buscar fuente", color = StarlightWhite, style = MaterialTheme.typography.labelMedium)
                }
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.testTag("player_fullscreen_button")
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = "Pantalla completa",
                        tint = StarlightWhite
                    )
                }
            }
        } else if (isInitializingEpisode && !isExoPlayable) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(style.surfaceCard, VoidBlack)))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = style.secondaryAccent)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Buscando y validando fuentes autorizadas...",
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightWhite,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Discrete integrated unavailable message without any external redirect buttons
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(style.surfaceCard, VoidBlack)))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = style.secondaryAccent,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = StarlightWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("player_unavailable_message")
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "AnimeVerse verificó automáticamente los servidores ZEUS, DARK y fuentes autorizadas sin salir de la aplicación.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 3
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onRefreshSources,
                    modifier = Modifier.testTag("player_auto_retry_discovery_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = style.primaryAccent)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF110A1E))
                    Spacer(Modifier.width(6.dp))
                    Text("Reintentar búsqueda automática", color = Color(0xFF110A1E), fontWeight = FontWeight.Bold)
                }
            }
        }

        if (sessionState.isBuffering && isExoPlayable) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = style.secondaryAccent
            )
        }

        if (sessionState.fallbackNotice != null && isExoPlayable) {
            Surface(
                color = NeonAmber.copy(alpha = 0.9f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 52.dp, start = 16.dp, end = 16.dp)
            ) {
                Text(
                    text = sessionState.fallbackNotice,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = VoidBlack,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        if (sessionState.playerError != null && isExoPlayable) {
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(20.dp),
                color = MidnightSurface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(sessionState.playerError, color = StarlightWhite, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { playbackController.retryCurrent() }) {
                            Text("Reintentar")
                        }
                        OutlinedButton(
                            onClick = {
                                val nextServer = if (sessionState.selectedServer == PlaybackServer.ZEUS) {
                                    PlaybackServer.DARK
                                } else {
                                    PlaybackServer.ZEUS
                                }
                                playbackController.selectServer(nextServer, currentEpisode) {}
                            }
                        ) {
                            Text("Probar otro servidor")
                        }
                    }
                }
            }
        }

        // Custom Neon HUD Overlay
        AnimatedVisibility(
            visible = controlsVisible && !isTrailerWebViewMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                VoidBlack.copy(alpha = 0.78f),
                                Color.Transparent,
                                VoidBlack.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackOrMinimize,
                        modifier = Modifier.testTag("player_back_button")
                    ) {
                        Icon(
                            imageVector = if (isExoPlayable && !isFullscreen) {
                                Icons.Default.KeyboardArrowDown
                            } else {
                                Icons.AutoMirrored.Filled.ArrowBack
                            },
                            contentDescription = if (isExoPlayable && !isFullscreen) {
                                "Minimizar y seguir navegando"
                            } else {
                                "Volver"
                            },
                            tint = StarlightWhite
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = anime?.title ?: "AnimeVerse Player",
                            style = MaterialTheme.typography.labelLarge,
                            color = style.secondaryAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentEpisode?.let { "T${it.seasonNumber} E${it.episodeNumber} · ${it.title}" } ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StarlightWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onUserInteraction(); onOpenEpisodes() }) {
                        Icon(Icons.Default.PlaylistPlay, contentDescription = "Episodios", tint = StarlightWhite)
                    }
                    IconButton(
                        onClick = { onUserInteraction(); onOpenDiagnostics() },
                        modifier = Modifier.testTag("player_diagnostics_button")
                    ) {
                        Icon(Icons.Default.Terminal, contentDescription = "Diagnóstico técnico", tint = style.secondaryAccent)
                    }
                    IconButton(
                        onClick = { onUserInteraction(); onToggleFullscreen() },
                        modifier = Modifier.testTag("player_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "Pantalla completa",
                            tint = StarlightWhite
                        )
                    }
                }

                if (isExoPlayable) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                onUserInteraction()
                                prevEpisode?.let(onSelectEpisode)
                            },
                            enabled = prevEpisode != null
                        ) {
                            Icon(
                                Icons.Default.SkipPrevious,
                                contentDescription = "Episodio anterior",
                                tint = if (prevEpisode != null) StarlightWhite else StarlightWhite.copy(alpha = 0.35f),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(onClick = { onUserInteraction(); playbackController.seekBy(-seekMs) }) {
                                Icon(Icons.Default.Replay10, contentDescription = "Retroceder $seekSeconds segundos", tint = StarlightWhite, modifier = Modifier.size(34.dp))
                            }
                            if (seekSeconds != 10) {
                                Text("-${seekSeconds}s", style = MaterialTheme.typography.labelSmall, color = style.secondaryAccent)
                            }
                        }

                        IconButton(
                            onClick = { onUserInteraction(); playbackController.togglePlayPause() },
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(style.primaryAccent.copy(alpha = 0.94f))
                                .testTag("player_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (sessionState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (sessionState.isPlaying) "Pausar" else "Reproducir",
                                tint = Color(0xFF110A1E),
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(onClick = { onUserInteraction(); playbackController.seekBy(seekMs) }) {
                                Icon(Icons.Default.Forward10, contentDescription = "Adelantar $seekSeconds segundos", tint = StarlightWhite, modifier = Modifier.size(34.dp))
                            }
                            if (seekSeconds != 10) {
                                Text("+${seekSeconds}s", style = MaterialTheme.typography.labelSmall, color = style.secondaryAccent)
                            }
                        }

                        IconButton(
                            onClick = {
                                onUserInteraction()
                                nextEpisode?.let(onSelectEpisode)
                            },
                            enabled = nextEpisode != null
                        ) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = "Siguiente episodio",
                                tint = if (nextEpisode != null) StarlightWhite else StarlightWhite.copy(alpha = 0.35f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        val bufferFraction = if (sessionState.durationMs > 0L) {
                            (sessionState.bufferedPositionMs.toFloat() / sessionState.durationMs.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = formatTimeMs(sessionState.positionMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = StarlightWhite
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(StarlightWhite.copy(alpha = 0.2f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(bufferFraction)
                                            .fillMaxHeight()
                                            .background(style.secondaryAccent.copy(alpha = 0.45f))
                                    )
                                }
                                Slider(
                                    value = if (sessionState.durationMs > 0L) {
                                        (sessionState.positionMs.toFloat() / sessionState.durationMs.toFloat()).coerceIn(0f, 1f)
                                    } else 0f,
                                    onValueChange = { fraction ->
                                        onUserInteraction()
                                        if (sessionState.durationMs > 0L) {
                                            playbackController.seekTo((fraction * sessionState.durationMs).toLong())
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = SliderDefaults.colors(
                                        thumbColor = style.secondaryAccent,
                                        activeTrackColor = style.primaryAccent,
                                        inactiveTrackColor = Color.Transparent
                                    )
                                )
                            }
                            Text(
                                text = formatTimeMs(sessionState.durationMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = StarlightWhite
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onUserInteraction(); playbackController.toggleMute() }) {
                                    Icon(
                                        imageVector = if (sessionState.isMuted || sessionState.volume == 0f) {
                                            Icons.AutoMirrored.Filled.VolumeOff
                                        } else {
                                            Icons.AutoMirrored.Filled.VolumeUp
                                        },
                                        contentDescription = "Volumen",
                                        tint = StarlightWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Slider(
                                    value = if (sessionState.isMuted) 0f else sessionState.volume,
                                    onValueChange = { onUserInteraction(); playbackController.setVolume(it) },
                                    modifier = Modifier.width(72.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = StarlightWhite,
                                        activeTrackColor = style.secondaryAccent
                                    )
                                )
                            }

                            FlowRow(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                TextButton(
                                    onClick = { onUserInteraction(); onOpenAudio() },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("player_audio_button")
                                ) {
                                    Icon(Icons.Default.Language, contentDescription = null, tint = style.secondaryAccent, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(sessionState.selectedAudioLang.take(7), color = StarlightWhite, style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(
                                    onClick = { onUserInteraction(); onOpenSubtitles() },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("player_subtitles_button")
                                ) {
                                    Icon(
                                        imageVector = if (sessionState.subtitlesEnabled) Icons.Default.ClosedCaption else Icons.Default.ClosedCaptionDisabled,
                                        contentDescription = null,
                                        tint = if (sessionState.subtitlesEnabled) style.secondaryAccent else StarlightWhite.copy(alpha = 0.6f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(if (sessionState.subtitlesEnabled) "SUB" else "OFF", color = StarlightWhite, style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(
                                    onClick = { onUserInteraction(); onOpenSpeed() },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("player_speed_button")
                                ) {
                                    Icon(Icons.Default.Speed, contentDescription = null, tint = style.secondaryAccent, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("${sessionState.playbackSpeed}x", color = StarlightWhite, style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(
                                    onClick = { onUserInteraction(); onOpenQuality() },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("player_quality_button")
                                ) {
                                    Icon(Icons.Default.HighQuality, contentDescription = null, tint = style.primaryAccent, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(sessionState.selectedQualityLabel, color = StarlightWhite, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartServerSelectorBar(
    selectedServer: PlaybackServer,
    connectionState: ServerConnectionState,
    isMembershipActive: Boolean,
    isResolving: Boolean,
    candidateCount: Int,
    onSelectServer: (PlaybackServer) -> Unit,
    onRefreshSources: () -> Unit,
    onOpenDiagnostics: () -> Unit
) {
    val style = LocalAnimeVerseStyle.current
    val statusColor = when (connectionState) {
        ServerConnectionState.CONNECTED -> NeonGreen
        ServerConnectionState.BACKUP_ACTIVE -> NeonAmber
        ServerConnectionState.CONNECTING -> style.secondaryAccent
        ServerConnectionState.MEMBERSHIP_REQUIRED -> NeonAmber
        ServerConnectionState.ERROR, ServerConnectionState.UNAVAILABLE -> ErrorCrimson
        ServerConnectionState.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = style.surfaceCard,
        shape = RoundedCornerShape(style.cardCornerDp),
        border = BorderStroke(1.dp, style.borderGlow),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("smart_server_selector_bar")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Servidores Inteligentes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = StarlightWhite
                    )
                    Text(
                        text = "Activo: ${selectedServer.badgeEmoji} ${selectedServer.displayName} · ${selectedServer.descriptionEs}",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.secondaryAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = statusColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = if (isResolving) "Verificando..." else connectionState.labelEs,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlaybackServer.entries.forEach { server ->
                    val isSelected = selectedServer == server
                    val isLocked = server.requiresMembership && !isMembershipActive
                    val accent = when (server) {
                        PlaybackServer.ZEUS -> style.secondaryAccent
                        PlaybackServer.DARK -> style.primaryAccent
                        PlaybackServer.OMEGA -> NeonAmber
                    }
                    Surface(
                        onClick = { onSelectServer(server) },
                        color = if (isSelected) accent.copy(alpha = 0.22f) else MidnightSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) accent else style.borderGlow
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("server_button_${server.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${server.badgeEmoji} ${server.displayName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) accent else StarlightWhite,
                                maxLines = 1
                            )
                            if (isLocked) {
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Bloqueado - Requiere Membresía",
                                    tint = NeonAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (candidateCount > 0) "$candidateCount fuente(s) verificada(s) en cola" else "Sin fuentes activas en este servidor",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onOpenDiagnostics,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(14.dp), tint = style.primaryAccent)
                        Spacer(Modifier.width(4.dp))
                        Text("Diagnóstico", style = MaterialTheme.typography.labelSmall, color = style.primaryAccent)
                    }
                    TextButton(
                        onClick = onRefreshSources,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = style.secondaryAccent)
                        Spacer(Modifier.width(4.dp))
                        Text("Actualizar", style = MaterialTheme.typography.labelSmall, color = style.secondaryAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodeDetailsAndControlsCard(
    anime: AnimeSummary?,
    currentEpisode: EpisodeUi?,
    prevEpisode: EpisodeUi?,
    nextEpisode: EpisodeUi?,
    sessionState: PlaybackSessionState,
    isTrailerWebViewMode: Boolean,
    onToggleAutoPlay: (Boolean) -> Unit,
    onSelectEpisode: (EpisodeUi) -> Unit,
    onRefreshSources: () -> Unit
) {
    val style = LocalAnimeVerseStyle.current
    Surface(
        color = style.surfaceCard,
        shape = RoundedCornerShape(style.cardCornerDp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!anime?.title.isNullOrBlank()) {
                Text(
                    text = "${anime?.title} · Temporada ${currentEpisode?.seasonNumber ?: 1} · Episodio ${currentEpisode?.episodeNumber ?: 1}",
                    style = MaterialTheme.typography.labelLarge,
                    color = style.secondaryAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = currentEpisode?.title ?: anime?.title ?: "Reproductor",
                style = MaterialTheme.typography.titleLarge,
                color = StarlightWhite
            )
            if (sessionState.candidateUrls.isNotEmpty()) {
                Text(
                    text = "${sessionState.selectedServer.badgeEmoji} ${sessionState.selectedServer.displayName} (${sessionState.activeStreamFormatLabel}) · Fuente ${sessionState.candidateIndex + 1} de ${sessionState.candidateUrls.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonGreen
                )
            } else if (isTrailerWebViewMode) {
                Text(
                    text = "Tráiler oficial integrado dentro de AnimeVerse",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonAmber
                )
            } else {
                Text(
                    text = SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonAmber
                )
            }

            Text(
                text = currentEpisode?.synopsis?.takeIf { it.isNotBlank() } ?: anime?.synopsis.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Reproducción automática", style = MaterialTheme.typography.labelLarge, color = StarlightWhite)
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = sessionState.autoPlayNext, onCheckedChange = onToggleAutoPlay)
                }
                OutlinedButton(onClick = onRefreshSources) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Auto-buscar")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { prevEpisode?.let(onSelectEpisode) },
                    enabled = prevEpisode != null,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Anterior")
                }
                Button(
                    onClick = { nextEpisode?.let(onSelectEpisode) },
                    enabled = nextEpisode != null,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = style.primaryAccent)
                ) {
                    Text("Siguiente", color = Color(0xFF110A1E), fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFF110A1E))
                }
            }
        }
    }
}

@Composable
private fun RelatedRecommendationsRow(
    relatedAnimes: List<AnimeSummary>,
    onOpenAnime: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("player_related_recommendations"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Recomendaciones relacionadas",
            style = MaterialTheme.typography.titleLarge,
            color = StarlightWhite,
            fontWeight = FontWeight.Bold
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(relatedAnimes, key = { "rel_${it.id}" }) { rel ->
                AnimePosterCard(
                    anime = rel,
                    onClick = { onOpenAnime(rel.id) },
                    cardWidth = 136.dp
                )
            }
        }
    }
}

@Composable
private fun PlayerEpisodeRow(
    ep: EpisodeUi,
    isCurrent: Boolean,
    anime: AnimeSummary?,
    onClick: () -> Unit
) {
    val style = LocalAnimeVerseStyle.current
    Surface(
        color = if (isCurrent) style.surfaceElevated else style.surfaceCard,
        shape = RoundedCornerShape(style.cardCornerDp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isCurrent) style.primaryAccent else VoidBlack),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${ep.episodeNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrent) Color(0xFF110A1E) else StarlightWhite
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "T${ep.seasonNumber} · ${ep.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCurrent) style.secondaryAccent else StarlightWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        ep.hasPlayableVideo -> "Disponible (${ep.allPlayableUrls.size} fuentes) · ${ep.languages.joinToString(", ")}"
                        !anime?.trailerYoutubeId.isNullOrBlank() -> "Tráiler Oficial integrado"
                        else -> SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isCurrent) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Reproduciendo", tint = style.secondaryAccent)
            }
        }
    }
}

fun formatTimeMs(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
