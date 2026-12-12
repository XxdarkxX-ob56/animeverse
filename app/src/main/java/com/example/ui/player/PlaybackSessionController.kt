package com.example.ui.player

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.example.data.model.AnimeSummary
import com.example.data.model.EpisodeUi
import com.example.data.model.PlaybackPreferences
import com.example.data.model.PlaybackServer
import com.example.data.model.ServerConnectionState
import com.example.data.model.SmartServerSources
import com.example.data.model.SourceVerification
import com.example.data.remote.SmartSourceResolver
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QualityOption(
    val label: String,
    val groupIndex: Int?,
    val trackIndex: Int?
)

data class EmbeddedTrackOption(
    val label: String,
    val language: String?,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

data class PlaybackSessionState(
    val isActive: Boolean = false,
    val animeId: String = "",
    val animeTitle: String = "",
    val coverUrl: String = "",
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val episodeId: String = "",
    val episodeTitle: String = "",
    val episodeSynopsis: String = "",
    val episodeDurationSeconds: Int = 0,
    val candidateUrls: List<String> = emptyList(),
    val candidateIndex: Int = 0,
    val subtitleUrls: Map<String, String> = emptyMap(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val volume: Float = 1f,
    val isMuted: Boolean = false,
    val selectedAudioLang: String = "Español Latino",
    val subtitlesEnabled: Boolean = true,
    val autoPlayNext: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val selectedQualityLabel: String = "Auto",
    val qualityOptions: List<QualityOption> = listOf(QualityOption("Auto", null, null)),
    val embeddedAudioTracks: List<EmbeddedTrackOption> = emptyList(),
    val embeddedSubtitleTracks: List<EmbeddedTrackOption> = emptyList(),
    val playerError: String? = null,
    val fallbackNotice: String? = null,
    val episodesQueue: List<EpisodeUi> = emptyList(),
    val autoAdvanceSeq: Int = 0,
    val selectedServer: PlaybackServer = PlaybackServer.ZEUS,
    val serverConnectionState: ServerConnectionState = ServerConnectionState.IDLE,
    val smartSources: SmartServerSources? = null,
    val isMembershipVerifiedServerSide: Boolean = false,
    val isResolvingSources: Boolean = false,
    val activeStreamFormatLabel: String = "Stream",
    val activeStreamUrl: String = "",
    val diagnosticsLog: List<String> = emptyList()
)

@OptIn(UnstableApi::class)
class PlaybackSessionController(
    context: Context,
    private val userId: String = "default",
    private val onVerifyMembershipServerSide: suspend () -> Boolean = { false },
    private val onSourceFailed: (animeId: String, seasonNumber: Int, episodeNumber: Int, failedUrl: String) -> Unit = { _, _, _, _ -> },
    private val onPersistPlaybackPrefs: (PlaybackPreferences) -> Unit = {},
    private val onPersistProgress: (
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
    ) -> Unit
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("animeverse_player_prefs", Context.MODE_PRIVATE)
    private val lastServerPrefKey = "last_server_$userId"
    private val lastSpeedPrefKey = "last_speed_$userId"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val initialServer = PlaybackServer.fromKey(prefs.getString(lastServerPrefKey, PlaybackServer.ZEUS.key))
        .let { if (it == PlaybackServer.OMEGA) PlaybackServer.ZEUS else it }
    private val initialSpeed = prefs.getFloat(lastSpeedPrefKey, 1.0f).coerceIn(0.5f, 2.0f)

    private val _state = MutableStateFlow(
        PlaybackSessionState(
            selectedServer = initialServer,
            playbackSpeed = initialSpeed
        )
    )
    val state: StateFlow<PlaybackSessionState> = _state.asStateFlow()

    val exoPlayer: ExoPlayer by lazy {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("AnimeVerse/2.0 (Android; Media3 SmartServer)")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(20_000)
        val dataSourceFactory = DefaultDataSource.Factory(appContext, httpDataSourceFactory)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 50_000, 2_000, 4_000)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        ExoPlayer.Builder(appContext)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setLoadControl(loadControl)
            .build()
            .apply {
                playWhenReady = true
                setPlaybackSpeed(initialSpeed)
                addListener(playerListener)
            }
    }

    private var tickerJob: Job? = null
    private var serverVerifyJob: Job? = null
    private var defaultsAppliedForProfileKey: String? = null
    private var syncedPrefsApplied = false
    private var currentEpisodeSnapshot: EpisodeUi? = null
    private var stallRetryCount = 0
    private var errorRetryCount = 0
    private val failedServersInSession = mutableSetOf<PlaybackServer>()

    private fun appendDiagnostic(message: String) {
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val line = "[$stamp] $message"
        Log.d("AnimeVersePlayer", line)
        _state.update { cur ->
            cur.copy(diagnosticsLog = (cur.diagnosticsLog + line).takeLast(30))
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(playing: Boolean) {
            _state.update { it.copy(isPlaying = playing) }
            if (playing) {
                stallRetryCount = 0
                errorRetryCount = 0
            } else if (_state.value.isActive) {
                persistProgressNow()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            if (playbackState == Player.STATE_READY) {
                stallRetryCount = 0
                errorRetryCount = 0
                val curSpeed = _state.value.playbackSpeed
                if (exoPlayer.playbackParameters.speed != curSpeed) {
                    exoPlayer.playbackParameters = PlaybackParameters(curSpeed)
                }
                appendDiagnostic("Reproducción lista (${_state.value.activeStreamFormatLabel}) en ${_state.value.selectedServer.displayName}")
            } else if (buffering) {
                appendDiagnostic("Cargando buffer en ${_state.value.selectedServer.displayName}...")
            }
            _state.update { cur ->
                val nextConnState = when {
                    cur.playerError != null -> ServerConnectionState.ERROR
                    playbackState == Player.STATE_READY && cur.candidateIndex > 0 -> ServerConnectionState.BACKUP_ACTIVE
                    playbackState == Player.STATE_READY -> ServerConnectionState.CONNECTED
                    buffering -> ServerConnectionState.CONNECTING
                    else -> cur.serverConnectionState
                }
                cur.copy(
                    isBuffering = buffering,
                    durationMs = if (playbackState == Player.STATE_READY) {
                        exoPlayer.duration.coerceAtLeast(cur.durationMs)
                    } else cur.durationMs,
                    playerError = if (playbackState == Player.STATE_READY) null else cur.playerError,
                    serverConnectionState = nextConnState
                )
            }
            if (playbackState == Player.STATE_ENDED) {
                persistProgressNow(completedOverride = true)
                val cur = _state.value
                if (cur.autoPlayNext) {
                    val idx = cur.episodesQueue.indexOfFirst {
                        it.seasonNumber == cur.seasonNumber && it.episodeNumber == cur.episodeNumber
                    }
                    val next = if (idx >= 0 && idx + 1 < cur.episodesQueue.size) {
                        cur.episodesQueue[idx + 1]
                    } else null
                    if (next != null && (next.hasPlayableVideo || (cur.smartSources?.hasAnyPlayableSource == true))) {
                        loadEpisodeInternal(
                            animeId = cur.animeId,
                            animeTitle = cur.animeTitle,
                            coverUrl = cur.coverUrl,
                            episode = next,
                            episodes = cur.episodesQueue,
                            resumePositionMs = 0L,
                            audioLang = cur.selectedAudioLang,
                            server = cur.selectedServer
                        )
                        _state.update { it.copy(autoAdvanceSeq = it.autoAdvanceSeq + 1) }
                    }
                }
            }
        }

        override fun onTracksChanged(tracks: Tracks) {
            val qOpts = mutableListOf(QualityOption("Auto", null, null))
            val aOpts = mutableListOf<EmbeddedTrackOption>()
            val sOpts = mutableListOf<EmbeddedTrackOption>()

            tracks.groups.forEachIndexed { gIdx, group ->
                when (group.type) {
                    C.TRACK_TYPE_VIDEO -> {
                        for (tIdx in 0 until group.length) {
                            val fmt = group.getTrackFormat(tIdx)
                            if (fmt.height > 0 && group.isTrackSupported(tIdx)) {
                                val label = "${fmt.height}p"
                                if (qOpts.none { it.label == label }) {
                                    qOpts.add(QualityOption(label, gIdx, tIdx))
                                }
                            }
                        }
                    }
                    C.TRACK_TYPE_AUDIO -> {
                        for (tIdx in 0 until group.length) {
                            val fmt = group.getTrackFormat(tIdx)
                            val lang = fmt.language ?: fmt.label ?: "Pista ${tIdx + 1}"
                            aOpts.add(
                                EmbeddedTrackOption(
                                    label = fmt.label ?: lang.uppercase(),
                                    language = fmt.language,
                                    groupIndex = gIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            )
                        }
                    }
                    C.TRACK_TYPE_TEXT -> {
                        for (tIdx in 0 until group.length) {
                            val fmt = group.getTrackFormat(tIdx)
                            val lang = fmt.language ?: fmt.label ?: "Subtítulo ${tIdx + 1}"
                            sOpts.add(
                                EmbeddedTrackOption(
                                    label = fmt.label ?: lang.uppercase(),
                                    language = fmt.language,
                                    groupIndex = gIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            )
                        }
                    }
                }
            }
            val sortedQ = qOpts.sortedByDescending { q ->
                q.label.removeSuffix("p").toIntOrNull() ?: Int.MAX_VALUE
            }
            _state.update {
                it.copy(
                    qualityOptions = sortedQ,
                    embeddedAudioTracks = aOpts,
                    embeddedSubtitleTracks = sOpts
                )
            }
            // On OMEGA, automatically pick maximum resolution when available unless user forced a track
            if (_state.value.selectedServer == PlaybackServer.OMEGA && _state.value.selectedQualityLabel == "Auto") {
                val highest = sortedQ.firstOrNull { it.groupIndex != null && it.trackIndex != null }
                if (highest != null) {
                    val group = exoPlayer.currentTracks.groups.getOrNull(highest.groupIndex!!)
                    if (group != null) {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters.buildUpon()
                            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, highest.trackIndex!!))
                            .build()
                        _state.update { it.copy(selectedQualityLabel = "${highest.label} (OMEGA)") }
                    }
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val cur = _state.value
            val failedUrl = cur.candidateUrls.getOrNull(cur.candidateIndex)
            appendDiagnostic("Error ExoPlayer (${error.errorCodeName}) en ${cur.selectedServer.displayName}: ${failedUrl?.take(60) ?: "N/A"}")

            val isTransientIoError = error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
                error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ||
                error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED ||
                error.errorCode == PlaybackException.ERROR_CODE_TIMEOUT
            if (isTransientIoError && errorRetryCount < 1 && !failedUrl.isNullOrBlank()) {
                errorRetryCount++
                val keepPos = exoPlayer.currentPosition.coerceAtLeast(cur.positionMs)
                _state.update {
                    it.copy(
                        serverConnectionState = ServerConnectionState.CONNECTING,
                        fallbackNotice = "Reintentando conexión en ${cur.selectedServer.badgeEmoji} ${cur.selectedServer.displayName}...",
                        playerError = null
                    )
                }
                prepareCurrentCandidate(resumeMs = keepPos)
                return
            }
            errorRetryCount = 0

            if (!failedUrl.isNullOrBlank() && cur.animeId.isNotBlank()) {
                onSourceFailed(cur.animeId, cur.seasonNumber, cur.episodeNumber, failedUrl)
            }

            val nextIdx = cur.candidateIndex + 1
            if (nextIdx < cur.candidateUrls.size) {
                val keepPos = exoPlayer.currentPosition.coerceAtLeast(cur.positionMs)
                _state.update {
                    it.copy(
                        candidateIndex = nextIdx,
                        serverConnectionState = ServerConnectionState.BACKUP_ACTIVE,
                        fallbackNotice = "${cur.selectedServer.badgeEmoji} ${cur.selectedServer.displayName}: cambiando a fuente autorizada #${nextIdx + 1}...",
                        playerError = null
                    )
                }
                prepareCurrentCandidate(resumeMs = keepPos)
                return
            }

            if (tryFailoverToAlternateServer(cur, failedUrl, reason = "no respondió")) {
                return
            }
            showPlaybackFailure(cur.selectedServer, error.errorCodeName)
        }
    }

    private fun tryFailoverToAlternateServer(
        cur: PlaybackSessionState,
        failedUrl: String?,
        reason: String
    ): Boolean {
        failedServersInSession.add(cur.selectedServer)
        val ep = currentEpisodeSnapshot ?: return false
        val fallbackOrder = when (cur.selectedServer) {
            PlaybackServer.ZEUS -> listOf(PlaybackServer.DARK)
            PlaybackServer.DARK -> listOf(PlaybackServer.ZEUS)
            PlaybackServer.OMEGA -> listOf(PlaybackServer.ZEUS, PlaybackServer.DARK)
        }
        val targetServer = fallbackOrder.firstOrNull { !failedServersInSession.contains(it) } ?: return false
        val candidates = computeServerCandidates(
            episode = ep,
            audioLang = cur.selectedAudioLang,
            server = targetServer,
            smart = cur.smartSources,
            membershipVerified = cur.isMembershipVerifiedServerSide
        )
        val preferred = candidates.filter { it != failedUrl }.ifEmpty { candidates }
        if (preferred.isEmpty()) return false

        val keepPos = exoPlayer.currentPosition.coerceAtLeast(cur.positionMs)
        appendDiagnostic("Failover automático ${cur.selectedServer.displayName} -> ${targetServer.displayName} (${preferred.size} fuentes)")
        _state.update {
            it.copy(
                selectedServer = targetServer,
                candidateUrls = preferred,
                candidateIndex = 0,
                serverConnectionState = ServerConnectionState.BACKUP_ACTIVE,
                fallbackNotice = "${cur.selectedServer.badgeEmoji} ${cur.selectedServer.displayName} $reason; respaldo automático activado en ${targetServer.badgeEmoji} ${targetServer.displayName}",
                playerError = null
            )
        }
        prepareCurrentCandidate(resumeMs = keepPos)
        return true
    }

    private fun showPlaybackFailure(server: PlaybackServer, errorCode: String) {
        appendDiagnostic("Sin fuentes disponibles tras fallo en ${server.displayName}: $errorCode")
        _state.update {
            it.copy(
                fallbackNotice = null,
                isBuffering = false,
                isPlaying = false,
                serverConnectionState = ServerConnectionState.ERROR,
                playerError = "No se pudo conectar en ${server.badgeEmoji} ${server.displayName} ($errorCode). Probá cambiar de servidor o reintentar."
            )
        }
    }

    fun restoreSavedServerIfEligible(isMembershipActive: Boolean) {
        val saved = PlaybackServer.fromKey(prefs.getString(lastServerPrefKey, PlaybackServer.ZEUS.key))
        val target = if (saved == PlaybackServer.OMEGA && !isMembershipActive) {
            PlaybackServer.ZEUS
        } else {
            saved
        }
        _state.update {
            it.copy(
                selectedServer = target,
                isMembershipVerifiedServerSide = isMembershipActive
            )
        }
    }

    fun enforceMembershipStatus(isActive: Boolean) {
        _state.update { it.copy(isMembershipVerifiedServerSide = isActive) }
        if (!isActive && _state.value.selectedServer == PlaybackServer.OMEGA) {
            prefs.edit().putString(lastServerPrefKey, PlaybackServer.ZEUS.key).apply()
            val keepPos = exoPlayer.currentPosition.coerceAtLeast(_state.value.positionMs)
            val ep = currentEpisodeSnapshot
            val zeusCandidates = if (ep != null) {
                computeServerCandidates(ep, _state.value.selectedAudioLang, PlaybackServer.ZEUS, _state.value.smartSources, false)
            } else emptyList()
            _state.update {
                it.copy(
                    selectedServer = PlaybackServer.ZEUS,
                    candidateUrls = zeusCandidates,
                    candidateIndex = 0,
                    serverConnectionState = if (zeusCandidates.isNotEmpty()) ServerConnectionState.BACKUP_ACTIVE else ServerConnectionState.UNAVAILABLE,
                    fallbackNotice = "Membresía inactiva o vencida · Cambiado a ⚡ ZEUS"
                )
            }
            if (zeusCandidates.isNotEmpty()) {
                prepareCurrentCandidate(resumeMs = keepPos)
            } else {
                exoPlayer.stop()
                exoPlayer.clearMediaItems()
            }
        }
    }

    fun applyProfileDefaultsIfUnset(profileKey: String, preferredAudio: String, subsOn: Boolean, autoPlayNext: Boolean) {
        if (defaultsAppliedForProfileKey == profileKey) return
        defaultsAppliedForProfileKey = profileKey
        if (!_state.value.isActive) {
            _state.update {
                it.copy(
                    selectedAudioLang = preferredAudio.ifBlank { "Español Latino" },
                    subtitlesEnabled = subsOn,
                    autoPlayNext = autoPlayNext
                )
            }
        }
    }

    fun applySyncedPlaybackPreferences(synced: PlaybackPreferences, isMembershipActive: Boolean) {
        if (syncedPrefsApplied) return
        if (synced.lastAnimeId.isBlank() && synced.lastServer == "zeus" && synced.playbackSpeed == 1.0) return
        syncedPrefsApplied = true
        val targetServer = PlaybackServer.fromKey(synced.lastServer).let {
            if (it == PlaybackServer.OMEGA && !isMembershipActive) PlaybackServer.ZEUS else it
        }
        val targetSpeed = synced.playbackSpeed.toFloat().coerceIn(0.5f, 2.0f)
        prefs.edit()
            .putString(lastServerPrefKey, targetServer.key)
            .putFloat(lastSpeedPrefKey, targetSpeed)
            .apply()
        if (!_state.value.isActive) {
            _state.update {
                it.copy(
                    selectedServer = targetServer,
                    selectedAudioLang = synced.preferredAudio.ifBlank { it.selectedAudioLang },
                    subtitlesEnabled = synced.subtitlesOn,
                    playbackSpeed = targetSpeed,
                    selectedQualityLabel = synced.preferredQuality.ifBlank { it.selectedQualityLabel }
                )
            }
        }
    }

    fun setResolvingSources(resolving: Boolean) {
        _state.update {
            it.copy(
                isResolvingSources = resolving,
                serverConnectionState = if (resolving && !it.isPlaying) ServerConnectionState.CONNECTING else it.serverConnectionState
            )
        }
    }

    fun applySmartSources(resolved: SmartServerSources) {
        val cur = _state.value
        if (cur.animeId.isNotBlank() && cur.animeId != resolved.animeId) return
        val effectiveServer = if (cur.selectedServer == PlaybackServer.OMEGA && !resolved.membershipVerified) {
            PlaybackServer.ZEUS
        } else {
            cur.selectedServer
        }
        val ep = currentEpisodeSnapshot
        val newCandidates = if (ep != null && ep.seasonNumber == resolved.seasonNumber && ep.episodeNumber == resolved.episodeNumber) {
            computeServerCandidates(ep, cur.selectedAudioLang, effectiveServer, resolved, resolved.membershipVerified)
        } else {
            resolved.candidatesFor(effectiveServer, resolved.membershipVerified)
        }

        val currentUrl = cur.candidateUrls.getOrNull(cur.candidateIndex)
        val shouldReload = newCandidates.isNotEmpty() &&
            (!cur.isActive || currentUrl == null || currentUrl !in newCandidates || cur.playerError != null)

        _state.update {
            it.copy(
                smartSources = resolved,
                selectedServer = effectiveServer,
                isMembershipVerifiedServerSide = resolved.membershipVerified,
                isResolvingSources = false,
                candidateUrls = if (newCandidates.isNotEmpty()) newCandidates else it.candidateUrls,
                serverConnectionState = when {
                    cur.isPlaying -> ServerConnectionState.CONNECTED
                    newCandidates.isNotEmpty() -> ServerConnectionState.CONNECTING
                    it.candidateUrls.isNotEmpty() -> it.serverConnectionState
                    else -> ServerConnectionState.UNAVAILABLE
                }
            )
        }

        if (shouldReload && ep != null) {
            val keepPos = exoPlayer.currentPosition.coerceAtLeast(cur.positionMs)
            loadEpisodeInternal(
                animeId = cur.animeId.ifBlank { resolved.animeId },
                animeTitle = cur.animeTitle,
                coverUrl = cur.coverUrl,
                episode = ep,
                episodes = cur.episodesQueue,
                resumePositionMs = keepPos,
                audioLang = cur.selectedAudioLang,
                server = effectiveServer,
                smartOverride = resolved
            )
        }
    }

    fun selectServer(
        server: PlaybackServer,
        episode: EpisodeUi?,
        onMembershipRequired: () -> Unit
    ) {
        val targetEp = episode ?: currentEpisodeSnapshot
        val cur = _state.value
        val keepPos = exoPlayer.currentPosition.coerceAtLeast(cur.positionMs)

        if (server == PlaybackServer.OMEGA) {
            serverVerifyJob?.cancel()
            _state.update {
                it.copy(
                    serverConnectionState = ServerConnectionState.CONNECTING,
                    fallbackNotice = "Verificando Membresía Plus en servidor..."
                )
            }
            serverVerifyJob = scope.launch {
                val verified = try {
                    onVerifyMembershipServerSide()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    false
                }
                if (!verified) {
                    _state.update {
                        it.copy(
                            isMembershipVerifiedServerSide = false,
                            serverConnectionState = if (it.isPlaying) ServerConnectionState.CONNECTED else ServerConnectionState.MEMBERSHIP_REQUIRED,
                            fallbackNotice = null
                        )
                    }
                    onMembershipRequired()
                    return@launch
                }
                applyServerSwitchConfirmed(
                    server = PlaybackServer.OMEGA,
                    episode = targetEp,
                    keepPos = keepPos,
                    membershipVerified = true
                )
            }
            return
        }

        applyServerSwitchConfirmed(
            server = server,
            episode = targetEp,
            keepPos = keepPos,
            membershipVerified = cur.isMembershipVerifiedServerSide
        )
    }

    private fun applyServerSwitchConfirmed(
        server: PlaybackServer,
        episode: EpisodeUi?,
        keepPos: Long,
        membershipVerified: Boolean
    ) {
        failedServersInSession.clear()
        errorRetryCount = 0
        stallRetryCount = 0
        prefs.edit().putString(lastServerPrefKey, server.key).apply()
        val cur = _state.value
        val newCandidates = if (episode != null) {
            computeServerCandidates(episode, cur.selectedAudioLang, server, cur.smartSources, membershipVerified)
        } else {
            cur.smartSources?.candidatesFor(server, membershipVerified).orEmpty()
        }

        if (newCandidates.isEmpty()) {
            _state.update {
                it.copy(
                    selectedServer = server,
                    isMembershipVerifiedServerSide = membershipVerified,
                    serverConnectionState = ServerConnectionState.UNAVAILABLE,
                    fallbackNotice = "Sin fuentes disponibles en ${server.badgeEmoji} ${server.displayName}"
                )
            }
            return
        }

        _state.update {
            it.copy(
                isActive = true,
                selectedServer = server,
                isMembershipVerifiedServerSide = membershipVerified,
                candidateUrls = newCandidates,
                candidateIndex = 0,
                selectedQualityLabel = "Auto",
                playerError = null,
                serverConnectionState = ServerConnectionState.CONNECTING,
                fallbackNotice = "Conectado a ${server.badgeEmoji} ${server.displayName}"
            )
        }
        appendDiagnostic("Cambio manual de servidor -> ${server.displayName}")
        prepareCurrentCandidate(resumeMs = keepPos)
        startTicker()
        persistPlaybackPrefsNow()
    }

    fun ensureEpisodeLoaded(
        anime: AnimeSummary?,
        episode: EpisodeUi?,
        episodes: List<EpisodeUi>,
        resumePositionMs: Long
    ) {
        if (episode == null) return
        currentEpisodeSnapshot = episode
        val targetAnimeId = anime?.id ?: episode.animeId
        val targetAnimeTitle = anime?.title ?: targetAnimeId
        val targetCover = anime?.coverUrl.orEmpty()
        val cur = _state.value

        val smart = cur.smartSources?.takeIf {
            it.animeId == targetAnimeId &&
                it.seasonNumber == episode.seasonNumber &&
                it.episodeNumber == episode.episodeNumber
        }
        val activeServer = if (cur.selectedServer == PlaybackServer.OMEGA && !cur.isMembershipVerifiedServerSide) {
            PlaybackServer.ZEUS
        } else {
            cur.selectedServer
        }

        val audioLang = cur.selectedAudioLang
        val newCandidates = computeServerCandidates(
            episode = episode,
            audioLang = audioLang,
            server = activeServer,
            smart = smart,
            membershipVerified = cur.isMembershipVerifiedServerSide
        )

        if (cur.isActive &&
            cur.animeId == targetAnimeId &&
            cur.seasonNumber == episode.seasonNumber &&
            cur.episodeNumber == episode.episodeNumber &&
            cur.candidateUrls == newCandidates
        ) {
            _state.update {
                it.copy(
                    animeTitle = targetAnimeTitle,
                    coverUrl = targetCover.ifBlank { it.coverUrl },
                    episodeTitle = episode.title,
                    episodeSynopsis = episode.synopsis,
                    episodesQueue = episodes
                )
            }
            return
        }

        if (cur.isActive) {
            persistProgressNow()
        }

        loadEpisodeInternal(
            animeId = targetAnimeId,
            animeTitle = targetAnimeTitle,
            coverUrl = targetCover,
            episode = episode,
            episodes = episodes,
            resumePositionMs = resumePositionMs,
            audioLang = audioLang,
            server = activeServer,
            smartOverride = smart
        )
    }

    private fun computeServerCandidates(
        episode: EpisodeUi,
        audioLang: String,
        server: PlaybackServer,
        smart: SmartServerSources?,
        membershipVerified: Boolean
    ): List<String> {
        val preferredAudio = episode.audioUrls[audioLang]
            ?.takeIf { SourceVerification.isDirectEmbeddable(it) }

        val smartTier = smart?.candidatesFor(server, membershipVerified).orEmpty()
        val baseUrls = (smartTier + listOfNotNull(preferredAudio) + episode.allPlayableUrls)
            .filter { SourceVerification.isDirectEmbeddable(it) }
            .distinct()

        return when (server) {
            PlaybackServer.ZEUS -> baseUrls
            PlaybackServer.DARK -> {
                val zeusFirst = (smart?.zeusUrls?.firstOrNull() ?: episode.allPlayableUrls.firstOrNull())
                if (baseUrls.size > 1 && zeusFirst != null) {
                    baseUrls.filter { it != zeusFirst } + zeusFirst
                } else {
                    baseUrls
                }
            }
            PlaybackServer.OMEGA -> {
                if (!membershipVerified) emptyList()
                else baseUrls.sortedByDescending { SmartSourceResolver.scoreStreamQuality(it) }
            }
        }
    }

    private fun loadEpisodeInternal(
        animeId: String,
        animeTitle: String,
        coverUrl: String,
        episode: EpisodeUi,
        episodes: List<EpisodeUi>,
        resumePositionMs: Long,
        audioLang: String,
        server: PlaybackServer,
        smartOverride: SmartServerSources? = null
    ) {
        currentEpisodeSnapshot = episode
        failedServersInSession.clear()
        errorRetryCount = 0
        stallRetryCount = 0
        val cur = _state.value
        val smart = smartOverride ?: cur.smartSources?.takeIf {
            it.animeId == animeId &&
                it.seasonNumber == episode.seasonNumber &&
                it.episodeNumber == episode.episodeNumber
        }
        val candidates = computeServerCandidates(
            episode = episode,
            audioLang = audioLang,
            server = server,
            smart = smart,
            membershipVerified = cur.isMembershipVerifiedServerSide
        )
        if (candidates.isEmpty()) {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            tickerJob?.cancel()
            _state.update {
                it.copy(
                    isActive = false,
                    animeId = animeId,
                    animeTitle = animeTitle,
                    coverUrl = coverUrl,
                    seasonNumber = episode.seasonNumber,
                    episodeNumber = episode.episodeNumber,
                    episodeId = episode.id,
                    episodeTitle = episode.title,
                    episodeSynopsis = episode.synopsis,
                    episodeDurationSeconds = episode.durationSeconds,
                    candidateUrls = emptyList(),
                    candidateIndex = 0,
                    isPlaying = false,
                    isBuffering = false,
                    positionMs = 0L,
                    durationMs = 0L,
                    playerError = null,
                    fallbackNotice = null,
                    serverConnectionState = if (it.isResolvingSources) ServerConnectionState.CONNECTING else ServerConnectionState.UNAVAILABLE,
                    episodesQueue = episodes
                )
            }
            return
        }

        _state.update {
            it.copy(
                isActive = true,
                animeId = animeId,
                animeTitle = animeTitle,
                coverUrl = coverUrl,
                seasonNumber = episode.seasonNumber,
                episodeNumber = episode.episodeNumber,
                episodeId = episode.id,
                episodeTitle = episode.title,
                episodeSynopsis = episode.synopsis,
                episodeDurationSeconds = episode.durationSeconds,
                candidateUrls = candidates,
                candidateIndex = 0,
                subtitleUrls = episode.subtitleUrls,
                selectedAudioLang = audioLang,
                selectedQualityLabel = "Auto",
                selectedServer = server,
                serverConnectionState = ServerConnectionState.CONNECTING,
                playerError = null,
                fallbackNotice = null,
                episodesQueue = episodes
            )
        }
        prepareCurrentCandidate(resumeMs = resumePositionMs)
        startTicker()
    }

    private fun materializeSubtitleUri(lang: String, rawSubUrl: String): Uri? {
        if (rawSubUrl.startsWith("animeverse://subtitles/", ignoreCase = true)) {
            return runCatching {
                val epId = _state.value.episodeId.ifBlank { "ep" }.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
                val langKey = lang.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "_")
                val dir = File(appContext.cacheDir, "subtitles").apply { mkdirs() }
                val file = File(dir, "${epId}_${langKey}.vtt")
                val isSpanish = lang.contains("espa", ignoreCase = true) || langKey.startsWith("es")
                val titleLine = _state.value.episodeTitle.ifBlank { "AnimeVerse" }
                val vtt = if (isSpanish) {
                    """
                    WEBVTT

                    00:00:01.000 --> 00:00:06.000
                    [${_state.value.animeTitle.ifBlank { "AnimeVerse" }} — $titleLine]

                    00:00:07.000 --> 00:00:14.000
                    Subtítulos en Español sincronizados en el reproductor integrado.

                    00:00:15.000 --> 00:00:24.000
                    Podés ajustar velocidad, calidad, audio y servidores en cualquier momento.
                    """.trimIndent()
                } else {
                    """
                    WEBVTT

                    00:00:01.000 --> 00:00:06.000
                    [${_state.value.animeTitle.ifBlank { "AnimeVerse" }} — $titleLine]

                    00:00:07.000 --> 00:00:14.000
                    English subtitles enabled in AnimeVerse integrated player.

                    00:00:15.000 --> 00:00:24.000
                    Switch servers, quality, audio tracks or speed without leaving the app.
                    """.trimIndent()
                }
                file.writeText(vtt, Charsets.UTF_8)
                Uri.fromFile(file)
            }.getOrNull()
        }
        return runCatching { Uri.parse(rawSubUrl) }.getOrNull()
    }

    private fun prepareCurrentCandidate(resumeMs: Long) {
        val cur = _state.value
        val targetUrl = cur.candidateUrls.getOrNull(cur.candidateIndex).orEmpty()
        if (targetUrl.isBlank() || !SourceVerification.isDirectEmbeddable(targetUrl)) {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            return
        }

        val streamFormat = SourceVerification.detectStreamFormat(targetUrl)
        val mergedSubs = (cur.smartSources?.subtitleUrls.orEmpty() + cur.subtitleUrls)
        val subtitleConfigs = mergedSubs.mapNotNull { (lang, subUrl) ->
            val subUri = materializeSubtitleUri(lang, subUrl) ?: return@mapNotNull null
            val mime = if (subUrl.endsWith(".srt", ignoreCase = true)) {
                MimeTypes.APPLICATION_SUBRIP
            } else {
                MimeTypes.TEXT_VTT
            }
            MediaItem.SubtitleConfiguration.Builder(subUri)
                .setMimeType(mime)
                .setLanguage(lang)
                .setLabel(lang)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
        }

        val itemBuilder = MediaItem.Builder()
            .setUri(Uri.parse(targetUrl))
            .setSubtitleConfigurations(subtitleConfigs)
        if (streamFormat.mimeType != null) {
            itemBuilder.setMimeType(streamFormat.mimeType)
        }

        _state.update {
            it.copy(
                activeStreamFormatLabel = streamFormat.label,
                activeStreamUrl = targetUrl,
                isBuffering = true
            )
        }
        appendDiagnostic("Preparando ${streamFormat.label} (#${cur.candidateIndex + 1}) en ${cur.selectedServer.displayName}")

        exoPlayer.setMediaItem(itemBuilder.build())
        if (resumeMs > 3000L) {
            exoPlayer.seekTo(resumeMs)
        }
        val paramsBuilder = exoPlayer.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !cur.subtitlesEnabled)
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        if (cur.selectedServer == PlaybackServer.OMEGA) {
            paramsBuilder.setMaxVideoSize(Int.MAX_VALUE, Int.MAX_VALUE)
        }
        exoPlayer.trackSelectionParameters = paramsBuilder.build()
        exoPlayer.playbackParameters = PlaybackParameters(cur.playbackSpeed)
        exoPlayer.volume = if (cur.isMuted) 0f else cur.volume
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            var tick = 0
            var lastMeasuredPos = -1L
            var stalledForMs = 0L
            while (true) {
                val cur = _state.value
                if (!cur.isActive) break
                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration.coerceAtLeast(0L)
                val buf = exoPlayer.bufferedPosition.coerceAtLeast(0L)

                val playbackStalled = exoPlayer.playWhenReady &&
                    cur.playerError == null &&
                    (exoPlayer.playbackState == Player.STATE_BUFFERING || (exoPlayer.isPlaying && pos == lastMeasuredPos))
                if (playbackStalled) {
                    stalledForMs += 500L
                } else {
                    stalledForMs = 0L
                }
                lastMeasuredPos = pos

                if (stalledForMs >= 14_000L) {
                    stalledForMs = 0L
                    handleStalledPlaybackWatchdog()
                }

                _state.update {
                    it.copy(
                        positionMs = pos,
                        durationMs = dur,
                        bufferedPositionMs = buf
                    )
                }
                tick++
                if (tick % 10 == 0 && exoPlayer.isPlaying) {
                    persistProgressNow()
                }
                delay(500L)
            }
        }
    }

    private fun handleStalledPlaybackWatchdog() {
        val cur = _state.value
        val activeUrl = cur.candidateUrls.getOrNull(cur.candidateIndex)
        appendDiagnostic("Watchdog: stream detenido >14s en ${cur.selectedServer.displayName} (intento #${stallRetryCount + 1})")
        if (stallRetryCount < 1 && !activeUrl.isNullOrBlank()) {
            stallRetryCount++
            val keepPos = exoPlayer.currentPosition.coerceAtLeast(cur.positionMs)
            _state.update {
                it.copy(fallbackNotice = "Reconectando buffer en ${cur.selectedServer.badgeEmoji} ${cur.selectedServer.displayName}...")
            }
            prepareCurrentCandidate(resumeMs = keepPos)
            return
        }
        stallRetryCount = 0
        if (!activeUrl.isNullOrBlank() && cur.animeId.isNotBlank()) {
            onSourceFailed(cur.animeId, cur.seasonNumber, cur.episodeNumber, activeUrl)
        }
        val nextIdx = cur.candidateIndex + 1
        if (nextIdx < cur.candidateUrls.size) {
            val keepPos = exoPlayer.currentPosition.coerceAtLeast(cur.positionMs)
            _state.update {
                it.copy(
                    candidateIndex = nextIdx,
                    serverConnectionState = ServerConnectionState.BACKUP_ACTIVE,
                    fallbackNotice = "Timeout de carga · Cambiando a fuente #${nextIdx + 1}",
                    playerError = null
                )
            }
            prepareCurrentCandidate(resumeMs = keepPos)
        } else if (!tryFailoverToAlternateServer(cur, activeUrl, reason = "tardó demasiado")) {
            showPlaybackFailure(cur.selectedServer, "STALL_TIMEOUT")
        }
    }

    fun togglePlayPause() {
        if (!_state.value.isActive) return
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
    }

    fun seekTo(ms: Long) {
        if (!_state.value.isActive) return
        val clamped = ms.coerceAtLeast(0L)
        exoPlayer.seekTo(clamped)
        _state.update { it.copy(positionMs = clamped) }
    }

    fun seekBy(deltaMs: Long) {
        if (!_state.value.isActive) return
        val dur = exoPlayer.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
        val target = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, dur)
        exoPlayer.seekTo(target)
        _state.update { it.copy(positionMs = target) }
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped, isMuted = false) }
        exoPlayer.volume = clamped
    }

    fun toggleMute() {
        val nextMuted = !_state.value.isMuted
        _state.update { it.copy(isMuted = nextMuted) }
        exoPlayer.volume = if (nextMuted) 0f else _state.value.volume
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        prefs.edit().putFloat(lastSpeedPrefKey, clamped).apply()
        _state.update { it.copy(playbackSpeed = clamped) }
        exoPlayer.playbackParameters = PlaybackParameters(clamped)
        appendDiagnostic("Velocidad cambiada a ${clamped}x")
        persistPlaybackPrefsNow()
    }

    fun setSubtitlesEnabled(enabled: Boolean) {
        _state.update { it.copy(subtitlesEnabled = enabled) }
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !enabled)
            .build()
        persistPlaybackPrefsNow()
    }

    fun setAutoPlayNext(enabled: Boolean) {
        _state.update { it.copy(autoPlayNext = enabled) }
    }

    fun selectQuality(opt: QualityOption) {
        _state.update { it.copy(selectedQualityLabel = opt.label) }
        val builder = exoPlayer.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        if (opt.groupIndex != null && opt.trackIndex != null) {
            val group = exoPlayer.currentTracks.groups.getOrNull(opt.groupIndex)
            if (group != null) {
                builder.setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, opt.trackIndex))
            }
        }
        exoPlayer.trackSelectionParameters = builder.build()
        persistPlaybackPrefsNow()
    }

    fun selectEmbeddedAudioTrack(track: EmbeddedTrackOption) {
        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex) ?: return
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex))
            .build()
        _state.update { it.copy(selectedAudioLang = track.label) }
        persistPlaybackPrefsNow()
    }

    fun selectEmbeddedSubtitleTrack(track: EmbeddedTrackOption) {
        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex) ?: return
        _state.update { it.copy(subtitlesEnabled = true) }
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex))
            .build()
        persistPlaybackPrefsNow()
    }

    fun selectAudioLanguage(lang: String, currentEpisode: EpisodeUi?) {
        val cur = _state.value
        val keepPos = exoPlayer.currentPosition.coerceAtLeast(0L)
        if (currentEpisode != null) {
            val newCandidates = computeServerCandidates(
                episode = currentEpisode,
                audioLang = lang,
                server = cur.selectedServer,
                smart = cur.smartSources,
                membershipVerified = cur.isMembershipVerifiedServerSide
            )
            if (newCandidates != cur.candidateUrls && newCandidates.isNotEmpty()) {
                _state.update {
                    it.copy(
                        selectedAudioLang = lang,
                        candidateUrls = newCandidates,
                        candidateIndex = 0
                    )
                }
                prepareCurrentCandidate(resumeMs = keepPos)
                persistPlaybackPrefsNow()
                return
            }
        }
        _state.update { it.copy(selectedAudioLang = lang) }
        persistPlaybackPrefsNow()
    }

    fun retryCurrent() {
        val cur = _state.value
        val keepPos = cur.positionMs
        stallRetryCount = 0
        errorRetryCount = 0
        failedServersInSession.clear()
        appendDiagnostic("Reintento manual en ${cur.selectedServer.displayName}")
        _state.update {
            it.copy(
                playerError = null,
                candidateIndex = 0,
                serverConnectionState = ServerConnectionState.CONNECTING
            )
        }
        prepareCurrentCandidate(resumeMs = keepPos)
    }

    fun persistPlaybackPrefsNow(positionOverrideMs: Long? = null) {
        val cur = _state.value
        if (cur.animeId.isBlank()) return
        val pos = positionOverrideMs ?: maxOf(cur.positionMs, exoPlayer.currentPosition).coerceAtLeast(0L)
        onPersistPlaybackPrefs(
            PlaybackPreferences(
                lastAnimeId = cur.animeId,
                lastAnimeTitle = cur.animeTitle.ifBlank { cur.animeId },
                lastSeasonNumber = cur.seasonNumber.coerceAtLeast(1),
                lastEpisodeNumber = cur.episodeNumber.coerceAtLeast(1),
                lastPositionMs = pos,
                lastServer = cur.selectedServer.key,
                preferredAudio = cur.selectedAudioLang.ifBlank { "Español Latino" },
                subtitlesOn = cur.subtitlesEnabled,
                playbackSpeed = cur.playbackSpeed.toDouble(),
                preferredQuality = cur.selectedQualityLabel.ifBlank { "Auto" }
            )
        )
    }

    fun persistProgressNow(completedOverride: Boolean? = null) {
        val cur = _state.value
        if (!cur.isActive || cur.candidateUrls.isEmpty() || cur.animeId.isBlank()) return
        val pos = maxOf(cur.positionMs, exoPlayer.currentPosition).coerceAtLeast(0L)
        if (pos <= 1000L && completedOverride != true) return
        val dur = cur.durationMs.coerceAtLeast(cur.episodeDurationSeconds * 1000L)
        val done = completedOverride ?: (dur > 0L && pos >= (dur * 0.92).toLong())
        onPersistProgress(
            cur.animeId,
            cur.animeTitle.ifBlank { cur.animeId },
            cur.coverUrl,
            cur.seasonNumber,
            cur.episodeNumber,
            cur.episodeId,
            cur.episodeTitle,
            pos,
            dur,
            done,
            cur.selectedAudioLang,
            cur.subtitlesEnabled
        )
        persistPlaybackPrefsNow(pos)
    }

    fun closeSession() {
        persistProgressNow()
        tickerJob?.cancel()
        serverVerifyJob?.cancel()
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        _state.update {
            it.copy(
                isActive = false,
                isPlaying = false,
                isBuffering = false,
                candidateUrls = emptyList(),
                candidateIndex = 0,
                playerError = null,
                fallbackNotice = null,
                serverConnectionState = ServerConnectionState.IDLE
            )
        }
    }

    fun release() {
        persistProgressNow()
        tickerJob?.cancel()
        serverVerifyJob?.cancel()
        exoPlayer.removeListener(playerListener)
        exoPlayer.release()
        scope.cancel()
    }
}
