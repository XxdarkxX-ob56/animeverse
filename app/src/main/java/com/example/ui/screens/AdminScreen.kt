package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AdminDiagnosticsReport
import com.example.data.model.AnimeStatus
import com.example.data.model.AnimeSummary
import com.example.data.model.DiagnosticHealthStatus
import com.example.data.model.EpisodeUi
import com.example.ui.player.PlaybackSessionState
import com.example.ui.theme.CardBorderGlow
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedViolet
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.HyperMagenta
import com.example.ui.theme.LavenderMuted
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.AnimeVerseViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun AdminScreen(
    viewModel: AnimeVerseViewModel,
    playbackState: PlaybackSessionState = PlaybackSessionState(),
    onBack: () -> Unit
) {
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val catalogState by viewModel.firestoreCatalog.collectAsStateWithLifecycle()
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val diagnosticsState by viewModel.adminDiagnostics.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingAnime by remember { mutableStateOf<AnimeSummary?>(null) }
    var showAnimeDialog by remember { mutableStateOf(false) }

    var selectedAnimeForEpisodes by remember { mutableStateOf<AnimeSummary?>(null) }
    var editingEpisode by remember { mutableStateOf<EpisodeUi?>(null) }
    var showEpisodeDialog by remember { mutableStateOf(false) }

    val catalogAnimes = (catalogState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = StarlightWhite)
            }
            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = HyperMagenta)
            Spacer(Modifier.width(8.dp))
            Text("Panel Administrativo", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
        }

        if (!isAdmin) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = "Acceso restringido: las operaciones administrativas están protegidas en el servidor de Firestore.",
                    color = ErrorCrimson,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            return@Column
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = MidnightSurface, contentColor = CyberCyan) {
            listOf("Animes", "Episodios", "Usuarios", "Diagnóstico").forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("admin_tab_$idx"),
                    text = {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }
        }

        LaunchedEffect(selectedTab, isAdmin) {
            if (isAdmin && selectedTab == 3 && diagnosticsState == null) {
                viewModel.runAdminDiagnostics(playbackState)
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    editingAnime = null
                                    showAnimeDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                                modifier = Modifier.weight(1f).testTag("admin_add_anime_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Agregar anime")
                            }
                            OutlinedButton(
                                onClick = { viewModel.adminSeedCatalog() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Publish, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Poblar base")
                            }
                        }
                    }

                    items(catalogAnimes, key = { it.id }) { anime ->
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CardBorderGlow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(anime.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                    Text(
                                        "${anime.year} · ${anime.seasonsCount}T · ${anime.episodesCount}E · ★${anime.rating}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CyberCyan
                                    )
                                }
                                IconButton(onClick = {
                                    selectedAnimeForEpisodes = anime
                                    selectedTab = 1
                                }) {
                                    Icon(Icons.Default.VideoFile, contentDescription = "Gestionar episodios", tint = CyberCyan)
                                }
                                IconButton(onClick = {
                                    editingAnime = anime
                                    showAnimeDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar anime", tint = StarlightWhite)
                                }
                                IconButton(onClick = { viewModel.adminDeleteAnime(anime.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar anime", tint = ErrorCrimson)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val targetAnime = selectedAnimeForEpisodes ?: catalogAnimes.firstOrNull()
                if (targetAnime == null) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("Agrega o pobla un anime primero para administrar temporadas y episodios.", color = StarlightWhite)
                    }
                } else {
                    val epsFlow = remember(targetAnime.id) { viewModel.observeEpisodesForAnime(targetAnime.id) }
                    val episodes by epsFlow.collectAsStateWithLifecycle()

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text("Anime seleccionado: ${targetAnime.title}", style = MaterialTheme.typography.titleMedium, color = CyberCyan)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    editingEpisode = null
                                    showEpisodeDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                                modifier = Modifier.fillMaxWidth().testTag("admin_add_episode_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Agregar episodio / fuente / subtítulos")
                            }
                        }
                        items(episodes, key = { it.id }) { ep ->
                            Surface(
                                color = MidnightSurface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardBorderGlow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("T${ep.seasonNumber} E${ep.episodeNumber} · ${ep.title}", style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                        Text(
                                            "Idiomas: ${ep.languages.joinToString(", ")} · Subs: ${ep.subtitleUrls.keys.joinToString(", ").ifBlank { "Integrados/Ninguno" }}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        editingEpisode = ep
                                        showEpisodeDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar episodio", tint = StarlightWhite)
                                    }
                                    IconButton(onClick = { viewModel.adminDeleteEpisode(targetAnime.id, ep.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar episodio", tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(adminUsers, key = { it.userId }) { user ->
                        val userIsAdmin = user.role == "admin"
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CardBorderGlow),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.displayName, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                        Text(user.email, style = MaterialTheme.typography.bodyMedium, color = CyberCyan)
                                        Text("Rol: ${user.role.uppercase()}", style = MaterialTheme.typography.labelSmall, color = HyperMagenta)
                                    }
                                    Switch(
                                        checked = userIsAdmin,
                                        onCheckedChange = { checked -> viewModel.adminSetUserRole(user, checked) }
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.adminToggleUserMembership(user, true) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Activar Plus $2.000", color = CyberCyan, style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.adminToggleUserMembership(user, false) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Quitar Plus", color = StarlightWhite, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                AdminDiagnosticsTab(
                    diagnosticsState = diagnosticsState,
                    onRefresh = { viewModel.runAdminDiagnostics(playbackState) }
                )
            }
        }
    }

    if (showAnimeDialog) {
        AdminAnimeDialog(
            existing = editingAnime,
            onDismiss = { showAnimeDialog = false },
            onSave = { title, synopsis, cover, genres, year, status, seasons, episodes, rating, langs, featured, weekly, premiere ->
                viewModel.adminSaveAnime(
                    animeId = editingAnime?.id,
                    title = title,
                    synopsis = synopsis,
                    coverUrl = cover,
                    bannerUrl = cover,
                    genres = genres,
                    year = year,
                    status = status,
                    seasonsCount = seasons,
                    episodesCount = episodes,
                    rating = rating,
                    popularityRank = editingAnime?.popularityRank ?: 10,
                    languages = langs,
                    featured = featured,
                    weeklyPick = weekly,
                    premiere = premiere,
                    trailerUrl = null
                )
                showAnimeDialog = false
            }
        )
    }

    if (showEpisodeDialog) {
        val targetAnime = selectedAnimeForEpisodes ?: catalogAnimes.firstOrNull()
        if (targetAnime != null) {
            AdminEpisodeDialog(
                existing = editingEpisode,
                defaultCover = targetAnime.coverUrl,
                onDismiss = { showEpisodeDialog = false },
                onSave = { season, episode, title, synopsis, thumb, duration, videoUrl, langs, audioMap, subMap ->
                    viewModel.adminSaveEpisode(
                        animeId = targetAnime.id,
                        episodeId = editingEpisode?.id,
                        seasonNumber = season,
                        episodeNumber = episode,
                        title = title,
                        synopsis = synopsis,
                        thumbnailUrl = thumb,
                        durationSeconds = duration,
                        videoUrl = videoUrl,
                        languages = langs,
                        audioUrls = audioMap,
                        subtitleUrls = subMap
                    )
                    showEpisodeDialog = false
                }
            )
        }
    }
}

@Composable
private fun AdminAnimeDialog(
    existing: AnimeSummary?,
    onDismiss: () -> Unit,
    onSave: (
        title: String, synopsis: String, cover: String, genres: List<String>,
        year: Int, status: AnimeStatus, seasons: Int, episodes: Int,
        rating: Double, langs: List<String>, featured: Boolean, weekly: Boolean, premiere: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var synopsis by remember { mutableStateOf(existing?.synopsis.orEmpty()) }
    var coverUrl by remember { mutableStateOf(existing?.coverUrl.orEmpty()) }
    var genresText by remember { mutableStateOf(existing?.genres?.joinToString(", ") ?: "Acción, Fantasía") }
    var yearText by remember { mutableStateOf((existing?.year ?: 2025).toString()) }
    var seasonsText by remember { mutableStateOf((existing?.seasonsCount ?: 1).toString()) }
    var episodesText by remember { mutableStateOf((existing?.episodesCount ?: 12).toString()) }
    var ratingText by remember { mutableStateOf((existing?.rating ?: 8.5).toString()) }
    var langsText by remember { mutableStateOf(existing?.languages?.joinToString(", ") ?: "Español Latino, Japonés") }
    var featured by remember { mutableStateOf(existing?.featured ?: false) }
    var weekly by remember { mutableStateOf(existing?.weeklyPick ?: false) }
    var premiere by remember { mutableStateOf(existing?.premiere ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = { Text(if (existing == null) "Nuevo Anime" else "Editar Anime", color = StarlightWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, singleLine = true)
                OutlinedTextField(value = synopsis, onValueChange = { synopsis = it }, label = { Text("Sinopsis") })
                OutlinedTextField(value = coverUrl, onValueChange = { coverUrl = it }, label = { Text("URL Portada") }, singleLine = true)
                OutlinedTextField(value = genresText, onValueChange = { genresText = it }, label = { Text("Géneros (coma)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = yearText, onValueChange = { yearText = it }, label = { Text("Año") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = ratingText, onValueChange = { ratingText = it }, label = { Text("Nota") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = seasonsText, onValueChange = { seasonsText = it }, label = { Text("Temps") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = episodesText, onValueChange = { episodesText = it }, label = { Text("Eps") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = langsText, onValueChange = { langsText = it }, label = { Text("Idiomas (coma)") }, singleLine = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Destacado Hero", color = StarlightWhite)
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Anime de la semana", color = StarlightWhite)
                    Switch(checked = weekly, onCheckedChange = { weekly = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Estreno", color = StarlightWhite)
                    Switch(checked = premiere, onCheckedChange = { premiere = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            title,
                            synopsis,
                            coverUrl,
                            genresText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            yearText.toIntOrNull() ?: 2025,
                            AnimeStatus.Airing,
                            seasonsText.toIntOrNull() ?: 1,
                            episodesText.toIntOrNull() ?: 12,
                            ratingText.toDoubleOrNull() ?: 8.5,
                            langsText.split(",").map { it.trim() }.filter { it.isNotBlank() },
                            featured,
                            weekly,
                            premiere
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun AdminEpisodeDialog(
    existing: EpisodeUi?,
    defaultCover: String,
    onDismiss: () -> Unit,
    onSave: (
        season: Int, episode: Int, title: String, synopsis: String,
        thumb: String, duration: Int, videoUrl: String, langs: List<String>,
        audioMap: Map<String, String>, subMap: Map<String, String>
    ) -> Unit
) {
    var seasonText by remember { mutableStateOf((existing?.seasonNumber ?: 1).toString()) }
    var episodeText by remember { mutableStateOf((existing?.episodeNumber ?: 1).toString()) }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var synopsis by remember { mutableStateOf(existing?.synopsis.orEmpty()) }
    var thumb by remember { mutableStateOf(existing?.thumbnailUrl ?: defaultCover) }
    var durationText by remember { mutableStateOf((existing?.durationSeconds ?: 1440).toString()) }
    var videoUrl by remember { mutableStateOf(existing?.videoUrl.orEmpty()) }
    var latinoUrl by remember { mutableStateOf(existing?.audioUrls?.get("Español Latino").orEmpty()) }
    var japaneseUrl by remember { mutableStateOf(existing?.audioUrls?.get("Japonés").orEmpty()) }
    var subEsUrl by remember { mutableStateOf(existing?.subtitleUrls?.get("Español").orEmpty()) }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) videoUrl = uri.toString() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = { Text(if (existing == null) "Nuevo Episodio" else "Editar Episodio", color = StarlightWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = seasonText, onValueChange = { seasonText = it }, label = { Text("Temp") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = episodeText, onValueChange = { episodeText = it }, label = { Text("Ep #") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título del episodio") }, singleLine = true)
                OutlinedTextField(value = synopsis, onValueChange = { synopsis = it }, label = { Text("Sinopsis") })
                OutlinedTextField(value = durationText, onValueChange = { durationText = it }, label = { Text("Duración (segundos)") }, singleLine = true)
                OutlinedButton(
                    onClick = { pickVideoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.VideoFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Seleccionar video local")
                }
                OutlinedTextField(value = videoUrl, onValueChange = { videoUrl = it }, label = { Text("URL Video Principal (MP4/HLS)") }, singleLine = true)
                OutlinedTextField(value = latinoUrl, onValueChange = { latinoUrl = it }, label = { Text("URL Audio Español Latino (opcional)") }, singleLine = true)
                OutlinedTextField(value = japaneseUrl, onValueChange = { japaneseUrl = it }, label = { Text("URL Audio Japonés (opcional)") }, singleLine = true)
                OutlinedTextField(value = subEsUrl, onValueChange = { subEsUrl = it }, label = { Text("URL Subtítulos .vtt/.srt (opcional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val audioMap = buildMap {
                            if (latinoUrl.isNotBlank()) put("Español Latino", latinoUrl.trim())
                            if (japaneseUrl.isNotBlank()) put("Japonés", japaneseUrl.trim())
                        }
                        val subMap = buildMap {
                            if (subEsUrl.isNotBlank()) put("Español", subEsUrl.trim())
                        }
                        val langs = (listOf("Español Latino", "Japonés") + audioMap.keys).distinct()
                        onSave(
                            seasonText.toIntOrNull() ?: 1,
                            episodeText.toIntOrNull() ?: 1,
                            title,
                            synopsis,
                            thumb,
                            durationText.toIntOrNull() ?: 1440,
                            videoUrl,
                            langs,
                            audioMap,
                            subMap
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) { Text("Publicar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminDiagnosticsTab(
    diagnosticsState: UiState<AdminDiagnosticsReport>?,
    onRefresh: () -> Unit
) {
    val isLoading = diagnosticsState is UiState.Loading

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderGlow),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.MonitorHeart, contentDescription = null, tint = CyberCyan)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Diagnóstico técnico en tiempo real", style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                            val checkedLabel = when (diagnosticsState) {
                                is UiState.Success -> "Última verificación: ${diagnosticsState.data.checkedAtFormatted}"
                                is UiState.Loading -> "Verificando servidores, Firestore y APIs..."
                                is UiState.Error -> "Error en la última verificación"
                                null -> "Sin verificar todavía"
                            }
                            Text(checkedLabel, style = MaterialTheme.typography.bodySmall, color = LavenderMuted)
                        }
                    }
                    Button(
                        onClick = onRefresh,
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_run_diagnostics_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = StarlightWhite, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Comprobando sistema...")
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Ejecutar diagnóstico ahora")
                        }
                    }
                }
            }
        }

        when (diagnosticsState) {
            null, is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("Ejecutando pruebas de salud en vivo...", color = LavenderMuted)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ErrorCrimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = diagnosticsState.message,
                            color = ErrorCrimson,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            is UiState.Success -> {
                val report = diagnosticsState.data

                item {
                    Text("Servidores de Streaming", style = MaterialTheme.typography.titleSmall, color = CyberCyan)
                }
                items(report.servers, key = { "srv_${it.key}" }) { srv ->
                    DiagnosticStatusCard(
                        title = srv.name,
                        status = srv.status,
                        subtitle = "${srv.detail} · Host: ${srv.checkedHost}"
                    )
                }

                item {
                    Text("Base de datos y APIs externas", style = MaterialTheme.typography.titleSmall, color = CyberCyan)
                }
                item(key = "db_firestore") {
                    DiagnosticStatusCard(
                        title = report.database.name,
                        status = report.database.status,
                        subtitle = "${report.database.detail} (${report.database.latencyMs} ms)"
                    )
                }
                items(report.apis, key = { "api_${it.name}" }) { api ->
                    DiagnosticStatusCard(
                        title = api.name,
                        status = api.status,
                        subtitle = "${api.detail} (${api.latencyMs} ms)"
                    )
                }

                item {
                    Text("Reproductor integrado", style = MaterialTheme.typography.titleSmall, color = CyberCyan)
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorderGlow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(report.playerSummary, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                report.playerCapabilities.forEach { cap ->
                                    Surface(
                                        color = ElevatedViolet,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, CardBorderGlow)
                                    ) {
                                        Text(
                                            text = cap,
                                            color = CyberCyan,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            if (report.playerErrors.isNotEmpty()) {
                                report.playerErrors.forEach { err ->
                                    Text("• $err", color = NeonAmber, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Errores recientes (sanitizados)", style = MaterialTheme.typography.titleSmall, color = CyberCyan)
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorderGlow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (report.recentErrors.isEmpty()) {
                                Text("Sin errores recientes registrados.", style = MaterialTheme.typography.bodyMedium, color = NeonGreen)
                            } else {
                                report.recentErrors.forEach { err ->
                                    Text("• $err", style = MaterialTheme.typography.bodySmall, color = StarlightWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticStatusCard(
    title: String,
    status: DiagnosticHealthStatus,
    subtitle: String
) {
    val badgeColor: Color = when (status) {
        DiagnosticHealthStatus.OK -> NeonGreen
        DiagnosticHealthStatus.DEGRADED -> NeonAmber
        DiagnosticHealthStatus.ERROR -> ErrorCrimson
    }
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CardBorderGlow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = StarlightWhite, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = LavenderMuted)
            }
            Surface(
                color = badgeColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.65f))
            ) {
                Text(
                    text = status.labelEs,
                    color = badgeColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

