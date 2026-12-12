package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.SeedCatalog
import com.example.data.model.AnimeSummary
import com.example.data.model.NeonThemePreset
import com.example.ui.components.AnimePosterCard
import com.example.ui.components.AnimeVerseTopBar
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalAnimeVerseStyle
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.AnimeVerseViewModel

@Composable
fun HomeScreen(
    viewModel: AnimeVerseViewModel,
    onOpenAnime: (String) -> Unit,
    onPlayEpisode: (animeId: String, season: Int, episode: Int) -> Unit,
    onOpenCatalog: (genre: String?) -> Unit,
    onOpenProfiles: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenMembership: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val style = LocalAnimeVerseStyle.current
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val allAnimes by viewModel.allCatalogAnimes.collectAsStateWithLifecycle()
    val recommended by viewModel.recommendedAnimes.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isMembershipActive by viewModel.isMembershipActive.collectAsStateWithLifecycle()
    val customization by viewModel.effectiveCustomization.collectAsStateWithLifecycle()

    val featured = allAnimes.firstOrNull { it.featured } ?: allAnimes.firstOrNull()
    val weeklyPick = allAnimes.firstOrNull { it.weeklyPick } ?: allAnimes.getOrNull(1)
    val playableNow = allAnimes.filter { it.hasPlayableSource }
    val dragonBallSaga = allAnimes
        .filter { it.franchiseTag == "Dragon Ball" || it.title.contains("Dragon Ball", ignoreCase = true) }
        .sortedWith(compareBy<AnimeSummary> { it.year }.thenBy { it.popularityRank })
    val simpsonsSaga = allAnimes
        .filter { it.franchiseTag == "Los Simpson" || it.title.contains("Simpson", ignoreCase = true) }
        .sortedWith(compareBy<AnimeSummary> { it.year }.thenBy { it.popularityRank })
    val popular = allAnimes.sortedBy { it.popularityRank }.take(12)
    val premieres = allAnimes.filter { it.premiere || it.year >= 2024 }.take(12)
    val continueWatching = watchHistory.filter { !it.completed && it.positionMs > 0L }
    val favAnimeSummaries = favorites.map { fav ->
        allAnimes.firstOrNull { it.id == fav.animeId } ?: AnimeSummary(
            id = fav.animeId,
            title = fav.title,
            synopsis = "",
            coverUrl = fav.coverUrl,
            bannerUrl = fav.coverUrl,
            genres = fav.genres,
            year = fav.year,
            status = com.example.data.model.AnimeStatus.Finished,
            seasonsCount = 1,
            episodesCount = fav.totalEpisodes,
            rating = fav.score,
            popularityRank = 999,
            languages = listOf("Japonés")
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(style.backgroundBrush),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            AnimeVerseTopBar(
                activeProfileName = activeProfile?.name.orEmpty(),
                activeAvatarKey = activeProfile?.avatarKey ?: "cyber",
                unreadNotificationsCount = notifications.size,
                isAdmin = isAdmin,
                onProfilesClick = onOpenProfiles,
                onNotificationsClick = onOpenNotifications,
                onAdminClick = onOpenAdmin,
                isMembershipActive = isMembershipActive,
                customBadge = customization.customBadge,
                onMembershipClick = onOpenMembership
            )
        }

        // Quick Search Bar Entry
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenCatalog(null) }
                    .testTag("home_search_bar"),
                color = style.surfaceCard,
                shape = RoundedCornerShape(style.cardCornerDp),
                border = BorderStroke(1.dp, style.borderGlow)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = style.secondaryAccent)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Buscar anime, Dragon Ball, Los Simpson, películas...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // AnimeVerse Plus ($2.000 ARS/mes) Personalization Banner
        item {
            val activePresetLabel = NeonThemePreset.fromKey(customization.themeKey).labelEs
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenMembership() }
                    .testTag("home_membership_banner"),
                color = style.surfaceCard,
                shape = RoundedCornerShape(style.cardCornerDp),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(listOf(style.primaryAccent, style.secondaryAccent))
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isMembershipActive) "AnimeVerse Plus Activa · $activePresetLabel" else "AnimeVerse Plus · $2.000 ARS/mes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = StarlightWhite
                        )
                        Text(
                            text = if (isMembershipActive) {
                                "Tocá para cambiar paleta, fondo, tarjetas y más"
                            } else {
                                "Personalizá colores Saiyan, fondos AMOLED, tarjetas e insignia"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = style.secondaryAccent
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = style.primaryAccent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isMembershipActive) "Editar" else "Ver Plus",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF110A1E),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Hero Featured Showcase
        if (featured != null) {
            val isFav = favorites.any { it.animeId == featured.id }
            item {
                HeroBannerCard(
                    anime = featured,
                    isFavorite = isFav,
                    onPlayClick = {
                        if (featured.hasPlayableSource) onPlayEpisode(featured.id, 1, 1)
                        else onOpenAnime(featured.id)
                    },
                    onDetailClick = { onOpenAnime(featured.id) },
                    onToggleFavorite = { viewModel.toggleFavorite(featured) }
                )
            }
        }

        // Continue Watching
        if (continueWatching.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Continuar viendo")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(continueWatching, key = { it.id }) { entry ->
                            ContinueWatchingCard(
                                entry = entry,
                                onClick = {
                                    onPlayEpisode(entry.animeId, entry.seasonNumber, entry.episodeNumber)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Playable Streams Ready Now (always pre-loaded in app)
        if (playableNow.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Episodios listos para ver ahora",
                        actionLabel = "Ver todo",
                        onActionClick = { onOpenCatalog(null) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(playableNow, key = { it.id }) { anime ->
                            AnimePosterCard(
                                anime = anime,
                                onClick = { onOpenAnime(anime.id) }
                            )
                        }
                    }
                }
            }
        }

        // Saga Dragon Ball Completa (Cronológica: Series, Películas, Especiales y OVAs)
        if (dragonBallSaga.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Dragon Ball: Saga Completa (${dragonBallSaga.size})",
                        actionLabel = "Cronología",
                        onActionClick = {
                            viewModel.selectFranchise("Dragon Ball")
                            viewModel.selectSort(com.example.data.model.SortOption.CHRONOLOGICAL)
                            onOpenCatalog(null)
                        }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(dragonBallSaga, key = { "db_${it.id}" }) { anime ->
                            AnimePosterCard(
                                anime = anime,
                                onClick = { onOpenAnime(anime.id) }
                            )
                        }
                    }
                }
            }
        }

        // Los Simpson: Series, Película y Especiales
        if (simpsonsSaga.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Los Simpson: Temporadas, Película y Especiales",
                        actionLabel = "Ver todo",
                        onActionClick = {
                            viewModel.selectFranchise("Los Simpson")
                            viewModel.selectSort(com.example.data.model.SortOption.CHRONOLOGICAL)
                            onOpenCatalog(null)
                        }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(simpsonsSaga, key = { "simp_${it.id}" }) { anime ->
                            AnimePosterCard(
                                anime = anime,
                                onClick = { onOpenAnime(anime.id) }
                            )
                        }
                    }
                }
            }
        }

        // Anime of the Week
        if (customization.showWeeklyPick && weeklyPick != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Anime de la semana")
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { onOpenAnime(weeklyPick.id) },
                        color = style.surfaceCard,
                        shape = RoundedCornerShape(style.cardCornerDp),
                        border = BorderStroke(1.dp, style.secondaryAccent.copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = weeklyPick.coverUrl,
                                contentDescription = weeklyPick.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 92.dp, height = 128.dp)
                                    .clip(RoundedCornerShape(style.cardCornerDp))
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Whatshot, contentDescription = null, tint = style.tertiaryAccent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("SELECCIÓN DESTACADA", style = MaterialTheme.typography.labelSmall, color = style.tertiaryAccent)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(weeklyPick.title, style = MaterialTheme.typography.titleLarge, color = StarlightWhite, maxLines = 2)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    weeklyPick.synopsis,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${weeklyPick.rating} · ${weeklyPick.genres.take(2).joinToString(", ")}", style = MaterialTheme.typography.labelMedium, color = style.secondaryAccent)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Categories & Genres
        if (customization.showGenresStrip) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Categorías y géneros")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SeedCatalog.allGenresEs) { genre ->
                            AssistChip(
                                onClick = { onOpenCatalog(genre) },
                                label = { Text(genre, color = StarlightWhite) },
                                colors = AssistChipDefaults.assistChipColors(containerColor = style.surfaceCard),
                                border = BorderStroke(1.dp, style.primaryAccent.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }
        }

        // Popular Animes
        if (popular.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "Animes populares",
                        actionLabel = "Explorar",
                        onActionClick = { onOpenCatalog(null) }
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(popular, key = { "pop_${it.id}" }) { anime ->
                            AnimePosterCard(anime = anime, onClick = { onOpenAnime(anime.id) })
                        }
                    }
                }
            }
        }

        // Premieres & Latest Episodes
        if (premieres.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Estrenos y últimos episodios")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(premieres, key = { "prem_${it.id}" }) { anime ->
                            AnimePosterCard(anime = anime, onClick = { onOpenAnime(anime.id) })
                        }
                    }
                }
            }
        }

        // Recommended
        if (recommended.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Recomendados para ${activeProfile?.name ?: "ti"}")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recommended, key = { "rec_${it.id}" }) { anime ->
                            AnimePosterCard(anime = anime, onClick = { onOpenAnime(anime.id) })
                        }
                    }
                }
            }
        }

        // Favorites strip
        if (favAnimeSummaries.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Tus favoritos")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(favAnimeSummaries, key = { "fav_${it.id}" }) { anime ->
                            AnimePosterCard(anime = anime, onClick = { onOpenAnime(anime.id) })
                        }
                    }
                }
            }
        }

        // Popularity Ranking Top 5
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Ranking de popularidad", modifier = Modifier.padding(0.dp))
                allAnimes.sortedByDescending { it.rating }.take(5).forEachIndexed { idx, anime ->
                    Surface(
                        color = style.surfaceCard,
                        shape = RoundedCornerShape(style.cardCornerDp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAnime(anime.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (idx == 0) NeonAmber else style.secondaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(42.dp)
                            )
                            AsyncImage(
                                model = anime.coverUrl,
                                contentDescription = anime.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(48.dp, 64.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(anime.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(anime.genres.take(3).joinToString(" · "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(String.format("%.1f", anime.rating), style = MaterialTheme.typography.labelLarge, color = StarlightWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    anime: AnimeSummary,
    isFavorite: Boolean,
    onPlayClick: () -> Unit,
    onDetailClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val style = LocalAnimeVerseStyle.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(260.dp)
            .clickable(onClick = onDetailClick),
        shape = RoundedCornerShape(style.cardCornerDp + 4.dp),
        border = BorderStroke(1.dp, style.primaryAccent.copy(alpha = 0.65f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                                Color.Transparent,
                                VoidBlack.copy(alpha = 0.65f),
                                VoidBlack.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp)
            ) {
                Text(
                    text = anime.genres.take(3).joinToString(" · ").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = style.secondaryAccent
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = anime.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarlightWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = anime.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPlayClick,
                        colors = ButtonDefaults.buttonColors(containerColor = style.primaryAccent),
                        shape = RoundedCornerShape(style.cardCornerDp),
                        modifier = Modifier.testTag("hero_play_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFF110A1E))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (anime.hasPlayableSource) "Ver ahora" else "Explorar",
                            color = Color(0xFF110A1E),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onDetailClick,
                        shape = RoundedCornerShape(style.cardCornerDp),
                        border = BorderStroke(1.dp, style.secondaryAccent.copy(alpha = 0.7f))
                    ) {
                        Text("Detalles", color = StarlightWhite)
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (isFavorite) style.tertiaryAccent else StarlightWhite
                        )
                    }
                }
            }
        }
    }
}
