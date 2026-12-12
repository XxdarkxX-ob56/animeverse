package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AvailabilityStatus
import com.example.data.model.SourceVerification
import com.example.ui.components.formatDurationCompact
import com.example.ui.theme.CardBorderGlow
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedViolet
import com.example.ui.theme.HyperMagenta
import com.example.ui.theme.LocalAnimeVerseStyle
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.AnimeVerseViewModel

@kotlin.OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AnimeDetailScreen(
    animeId: String,
    viewModel: AnimeVerseViewModel,
    onBack: () -> Unit,
    onPlayEpisode: (season: Int, episode: Int) -> Unit
) {
    val style = LocalAnimeVerseStyle.current
    val allAnimes by viewModel.allCatalogAnimes.collectAsStateWithLifecycle()
    val anime = remember(allAnimes, animeId) { allAnimes.firstOrNull { it.id == animeId } }
    LaunchedEffect(anime?.id, anime?.malId, anime?.anilistId) {
        anime?.let { viewModel.ensureMediaDetailsLoaded(it) }
    }
    val episodesFlow = remember(animeId) { viewModel.observeEpisodesForAnime(animeId) }
    val episodes by episodesFlow.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val customLists by viewModel.customLists.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()

    val isFavorite = favorites.any { it.animeId == animeId }
    val seasons = remember(episodes, anime) {
        val fromEps = episodes.map { it.seasonNumber }.distinct().sorted()
        if (fromEps.isNotEmpty()) fromEps else (1..(anime?.seasonsCount ?: 1)).toList()
    }
    var selectedSeason by remember(animeId) { mutableIntStateOf(1) }
    LaunchedEffect(seasons) {
        if (seasons.isNotEmpty() && selectedSeason !in seasons) {
            selectedSeason = seasons.first()
        }
    }
    val seasonEpisodes = remember(episodes, selectedSeason) {
        episodes.filter { it.seasonNumber == selectedSeason }
    }

    var showListSheet by remember { mutableStateOf(false) }

    val latestHistory = watchHistory.firstOrNull { it.animeId == animeId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(style.backgroundBrush)
            .navigationBarsPadding()
    ) {
        if (anime == null) {
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Título no encontrado", color = StarlightWhite, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onBack) { Text("Volver") }
                }
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Banner + Poster
            item {
                Box(modifier = Modifier.fillMaxWidth().height(330.dp)) {
                    if (anime.bannerUrl.isNotBlank()) {
                        AsyncImage(
                            model = anime.bannerUrl,
                            contentDescription = anime.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_animeverse),
                            contentDescription = anime.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        VoidBlack.copy(alpha = 0.45f),
                                        VoidBlack.copy(alpha = 0.75f),
                                        VoidBlack
                                    )
                                )
                            )
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(8.dp)
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(12.dp))
                            .background(VoidBlack.copy(alpha = 0.65f))
                            .testTag("detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = StarlightWhite)
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        AsyncImage(
                            model = anime.coverUrl,
                            contentDescription = anime.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 104.dp, height = 148.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = style.secondaryAccent.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = anime.mediaCategory.labelEs.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = style.secondaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (!anime.franchiseTag.isNullOrBlank()) {
                                    Surface(
                                        color = style.primaryAccent.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = anime.franchiseTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = style.primaryAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(anime.title, style = MaterialTheme.typography.headlineMedium, color = StarlightWhite, maxLines = 3)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${String.format("%.1f", anime.rating)} · ${anime.year} · ${anime.status.labelEs}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CyberCyan
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${anime.seasonsCount} temp. · ${anime.episodesCount} eps · ${anime.languages.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Availability Indicator Card
            item {
                val avail = anime.availabilityStatus
                val statusColor = when (avail) {
                    AvailabilityStatus.DIRECT_STREAM -> NeonGreen
                    AvailabilityStatus.OFFICIAL_PLATFORM, AvailabilityStatus.CATALOG_ONLY -> NeonAmber
                }
                val statusDescription = when (avail) {
                    AvailabilityStatus.DIRECT_STREAM ->
                        "Contiene episodios verificados para reproducción integrada dentro de AnimeVerse."
                    AvailabilityStatus.OFFICIAL_PLATFORM, AvailabilityStatus.CATALOG_ONLY ->
                        SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER
                }
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("detail_availability_indicator")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Disponibilidad: ${avail.shortBadge}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                            Text(
                                text = statusDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Actions Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val primarySeason = latestHistory?.seasonNumber ?: seasonEpisodes.firstOrNull()?.seasonNumber ?: selectedSeason
                    val primaryEp = latestHistory?.episodeNumber ?: seasonEpisodes.firstOrNull()?.episodeNumber ?: 1
                    val hasPlayableEpisodes = episodes.any { it.hasPlayableVideo }
                    val ctaLabel = when {
                        latestHistory != null -> "Continuar T$primarySeason·E$primaryEp (${formatDurationCompact(latestHistory.positionMs)})"
                        hasPlayableEpisodes -> "Ver T$primarySeason·E$primaryEp"
                        !anime.trailerYoutubeId.isNullOrBlank() -> "Ver Tráiler Oficial"
                        else -> "Abrir Reproductor / Fuente"
                    }
                    Button(
                        onClick = { onPlayEpisode(primarySeason, primaryEp) },
                        modifier = Modifier.weight(1f).testTag("detail_play_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(ctaLabel)
                    }
                    IconButton(
                        onClick = { viewModel.toggleFavorite(anime) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MidnightSurface)
                            .testTag("detail_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (isFavorite) HyperMagenta else StarlightWhite
                        )
                    }
                    IconButton(
                        onClick = { showListSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MidnightSurface)
                            .testTag("detail_add_list_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.PlaylistAdd, contentDescription = "Agregar a lista", tint = CyberCyan)
                    }
                }
            }

            // Genres + Synopsis
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        anime.genres.forEach { g ->
                            AssistChip(
                                onClick = {},
                                label = { Text(g, color = StarlightWhite) },
                                colors = AssistChipDefaults.assistChipColors(containerColor = MidnightSurface),
                                border = BorderStroke(1.dp, CardBorderGlow)
                            )
                        }
                    }
                    Text(
                        text = anime.synopsis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Season Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Temporadas y episodios (${episodes.size} registrados)",
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(seasons) { seasonNum ->
                            FilterChip(
                                selected = selectedSeason == seasonNum,
                                onClick = { selectedSeason = seasonNum },
                                label = { Text("Temporada $seasonNum") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonViolet,
                                    selectedLabelColor = StarlightWhite,
                                    containerColor = MidnightSurface
                                )
                            )
                        }
                    }
                }
            }

            if (seasonEpisodes.isEmpty()) {
                item {
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CardBorderGlow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER,
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "AnimeVerse verifica automáticamente fuentes autorizadas disponibles dentro del reproductor integrado.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(onClick = { onPlayEpisode(selectedSeason, 1) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Buscar en servidores inteligentes")
                            }
                        }
                    }
                }
            } else {
                // Episodes List
                items(seasonEpisodes, key = { it.id }) { ep ->
                    val historyEntry = watchHistory.firstOrNull {
                        it.animeId == animeId && it.seasonNumber == ep.seasonNumber && it.episodeNumber == ep.episodeNumber
                    }
                    val progress = if (historyEntry != null && historyEntry.durationMs > 0) {
                        (historyEntry.positionMs.toFloat() / historyEntry.durationMs.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (ep.hasPlayableVideo) CyberCyan.copy(alpha = 0.45f) else CardBorderGlow
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { onPlayEpisode(ep.seasonNumber, ep.episodeNumber) }
                            .testTag("episode_item_${ep.episodeNumber}")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 112.dp, height = 66.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ElevatedViolet)
                                ) {
                                    AsyncImage(
                                        model = ep.thumbnailUrl.ifBlank { anime.coverUrl },
                                        contentDescription = ep.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(VoidBlack.copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = if (ep.hasPlayableVideo) CyberCyan else StarlightWhite.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "T${ep.seasonNumber}·E${ep.episodeNumber} · ${ep.durationSeconds / 60} min",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CyberCyan
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        if (historyEntry?.completed == true) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = "Visto", tint = NeonGreen, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Visto", style = MaterialTheme.typography.labelSmall, color = NeonGreen)
                                        } else if (ep.hasPlayableVideo) {
                                            val countSuffix = if (ep.allPlayableUrls.size > 1) " (${ep.allPlayableUrls.size} fuentes)" else ""
                                            Text("Disponible$countSuffix", style = MaterialTheme.typography.labelSmall, color = NeonGreen, fontWeight = FontWeight.Bold)
                                        } else {
                                            Text("No disponible", style = MaterialTheme.typography.labelSmall, color = NeonAmber)
                                        }
                                    }
                                    Text(
                                        text = ep.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StarlightWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!ep.hasPlayableVideo) {
                                        Text(
                                            text = SourceVerification.MSG_EPISODE_UNAVAILABLE_IN_PLAYER,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(onClick = { onPlayEpisode(ep.seasonNumber, ep.episodeNumber) }) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Abrir en reproductor inteligente", tint = CyberCyan)
                                }
                            }
                            if (progress > 0f) {
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth().height(3.dp),
                                    color = CyberCyan,
                                    trackColor = ElevatedViolet
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showListSheet && anime != null) {
        var newListName by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showListSheet = false }, containerColor = MidnightSurface) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Guardar en tus listas", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                customLists.forEach { list ->
                    val checked = anime.id in list.animeIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleAnimeInList(list, anime.id) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { viewModel.toggleAnimeInList(list, anime.id) })
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(list.name, color = StarlightWhite, style = MaterialTheme.typography.titleMedium)
                            Text("${list.animeIds.size} títulos", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newListName,
                        onValueChange = { newListName = it },
                        label = { Text("Nueva lista") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newListName.isNotBlank()) {
                                viewModel.createCustomList(newListName.trim(), "Lista personalizada")
                                newListName = ""
                            }
                        },
                        enabled = newListName.isNotBlank()
                    ) {
                        Text("Crear")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
