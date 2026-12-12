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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.firebase.signOut
import com.example.data.model.ProfileAvatar
import com.example.data.model.UserProfile
import com.example.ui.components.ProfileAvatarBadge
import com.example.ui.theme.CardBorderGlow
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElevatedViolet
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.LocalAnimeVerseStyle
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.AnimeVerseViewModel

@Composable
fun LibraryScreen(
    viewModel: AnimeVerseViewModel,
    onOpenAnime: (String) -> Unit,
    onPlayEpisode: (animeId: String, season: Int, episode: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val customLists by viewModel.customLists.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val allAnimes by viewModel.allCatalogAnimes.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateListDialog by remember { mutableStateOf(false) }

    val style = LocalAnimeVerseStyle.current
    val pendingHistory = watchHistory.filter { !it.completed }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(style.backgroundBrush)
            .padding(top = 12.dp)
    ) {
        Text(
            text = "Biblioteca de ${activeProfile?.name ?: "Perfil"}",
            style = MaterialTheme.typography.headlineLarge,
            color = StarlightWhite,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(10.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = style.surfaceCard,
            contentColor = style.secondaryAccent
        ) {
            listOf("Favoritos", "Listas", "Pendientes", "Historial").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                if (favorites.isEmpty()) {
                    EmptyLibraryState(
                        title = "Aún no tienes favoritos",
                        subtitle = "Explora el catálogo y toca el corazón para guardar tus animes preferidos."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(favorites, key = { it.id }) { fav ->
                            Surface(
                                color = MidnightSurface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CardBorderGlow),
                                modifier = Modifier.fillMaxWidth().clickable { onOpenAnime(fav.animeId) }
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = fav.coverUrl,
                                        contentDescription = fav.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(56.dp, 80.dp).clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(fav.title, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                        Text("${fav.year} · ${fav.genres.take(2).joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("★ ${fav.score}", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                                    }
                                    IconButton(onClick = {
                                        val summary = allAnimes.firstOrNull { it.id == fav.animeId }
                                        if (summary != null) viewModel.toggleFavorite(summary)
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Quitar favorito", tint = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Button(
                            onClick = { showCreateListDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                            modifier = Modifier.fillMaxWidth().testTag("create_custom_list_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Crear lista personalizada")
                        }
                    }
                    if (customLists.isEmpty()) {
                        item {
                            EmptyLibraryState(
                                title = "Sin listas personalizadas",
                                subtitle = "Organiza tus maratones creando listas temáticas por género o temporada."
                            )
                        }
                    } else {
                        items(customLists, key = { it.id }) { list ->
                            Surface(
                                color = MidnightSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, CardBorderGlow),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(list.name, style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                                            if (list.description.isNotBlank()) {
                                                Text(list.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text("${list.animeIds.size} títulos", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                                        }
                                        IconButton(onClick = { viewModel.deleteCustomList(list.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Eliminar lista", tint = ErrorCrimson)
                                        }
                                    }
                                    if (list.animeIds.isNotEmpty()) {
                                        Spacer(Modifier.height(8.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(list.animeIds) { aId ->
                                                val item = allAnimes.firstOrNull { it.id == aId }
                                                Surface(
                                                    color = ElevatedViolet,
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.clickable { onOpenAnime(aId) }
                                                ) {
                                                    Text(
                                                        text = item?.title ?: aId,
                                                        color = StarlightWhite,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (pendingHistory.isEmpty()) {
                    EmptyLibraryState(
                        title = "No tienes episodios pendientes",
                        subtitle = "Cuando pauses un episodio a mitad de camino aparecerá aquí para retomarlo."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(pendingHistory, key = { it.id }) { entry ->
                            HistoryRowCard(entry = entry, onClick = {
                                onPlayEpisode(entry.animeId, entry.seasonNumber, entry.episodeNumber)
                            })
                        }
                    }
                }
            }

            else -> {
                if (watchHistory.isEmpty()) {
                    EmptyLibraryState(
                        title = "Historial vacío",
                        subtitle = "Cada episodio que reproduzcas se registrará automáticamente en este perfil."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(watchHistory, key = { "hist_${it.id}" }) { entry ->
                            HistoryRowCard(entry = entry, onClick = {
                                onPlayEpisode(entry.animeId, entry.seasonNumber, entry.episodeNumber)
                            })
                        }
                    }
                }
            }
        }
    }

    if (showCreateListDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateListDialog = false },
            containerColor = MidnightSurface,
            title = { Text("Nueva lista", color = StarlightWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripción") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createCustomList(name, desc)
                        showCreateListDialog = false
                    },
                    enabled = name.isNotBlank()
                ) { Text("Crear") }
            },
            dismissButton = { TextButton(onClick = { showCreateListDialog = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun HistoryRowCard(
    entry: com.example.data.model.WatchHistoryEntry,
    onClick: () -> Unit
) {
    val progress = if (entry.durationMs > 0) (entry.positionMs.toFloat() / entry.durationMs).coerceIn(0f, 1f) else 0f
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CardBorderGlow),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = entry.coverUrl,
                    contentDescription = entry.animeTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp, 48.dp).clip(RoundedCornerShape(8.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.animeTitle, style = MaterialTheme.typography.titleMedium, color = StarlightWhite, maxLines = 1)
                    Text("T${entry.seasonNumber} · E${entry.episodeNumber} — ${entry.episodeTitle}", style = MaterialTheme.typography.bodyMedium, color = CyberCyan, maxLines = 1)
                    Text(
                        text = if (entry.completed) {
                            "Completado (${com.example.ui.components.formatDurationCompact(entry.durationMs)})"
                        } else {
                            "Minuto ${com.example.ui.components.formatDurationCompact(entry.positionMs)} / ${com.example.ui.components.formatDurationCompact(entry.durationMs)} (${(progress * 100).toInt()}%)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entry.completed) NeonGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Default.PlayArrow, contentDescription = "Reproducir", tint = NeonViolet)
            }
            LinearProgressIndicator(
                progress = { if (entry.completed) 1f else progress },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = if (entry.completed) NeonGreen else CyberCyan,
                trackColor = ElevatedViolet
            )
        }
    }
}

@Composable
private fun EmptyLibraryState(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_watchlist),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(220.dp, 160.dp).clip(RoundedCornerShape(20.dp))
        )
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun NotificationsScreen(
    viewModel: AnimeVerseViewModel,
    onBack: () -> Unit,
    onOpenAnime: (String) -> Unit
) {
    val style = LocalAnimeVerseStyle.current
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(style.backgroundBrush)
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
            Text("Notificaciones de estrenos", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
        }

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Sin notificaciones nuevas", style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                    Text("Cuando el administrador publique nuevos episodios aparecerán aquí.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notifications, key = { it.id }) { notif ->
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorderGlow),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenAnime(notif.animeId) }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = notif.coverUrl,
                                contentDescription = notif.animeTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, style = MaterialTheme.typography.labelLarge, color = CyberCyan)
                                Text(notif.message, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfilesScreen(
    viewModel: AnimeVerseViewModel,
    onBack: () -> Unit,
    onSignedOut: () -> Unit,
    onOpenMembership: () -> Unit = {}
) {
    val context = LocalContext.current
    val style = LocalAnimeVerseStyle.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val isMembershipActive by viewModel.isMembershipActive.collectAsStateWithLifecycle()

    var editingProfile by remember { mutableStateOf<UserProfile?>(null) }
    var showProfileDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(style.backgroundBrush)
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
            Column(modifier = Modifier.weight(1f)) {
                Text("Perfiles y Cuenta", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                Text(userAccount?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = style.secondaryAccent)
            }
            OutlinedButton(
                onClick = { signOut(credentialManager, scope, onSignedOut) },
                modifier = Modifier.testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Salir")
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = style.surfaceCard,
                    shape = RoundedCornerShape(style.cardCornerDp),
                    border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(style.primaryAccent, style.secondaryAccent))),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMembership() }
                        .testTag("profiles_membership_card")
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isMembershipActive) "AnimeVerse Plus · ACTIVA" else "Membresía Plus ($2.000 ARS/mes)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = StarlightWhite
                            )
                            Text(
                                text = if (isMembershipActive) "Personalizar colores, fondo, tarjetas e insignia" else "Desbloqueá la personalización completa de la app",
                                style = MaterialTheme.typography.bodySmall,
                                color = style.secondaryAccent
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        editingProfile = null
                        showProfileDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = style.primaryAccent),
                    shape = RoundedCornerShape(style.cardCornerDp),
                    modifier = Modifier.fillMaxWidth().testTag("add_profile_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF110A1E))
                    Spacer(Modifier.width(8.dp))
                    Text("Crear nuevo perfil", color = Color(0xFF110A1E), fontWeight = FontWeight.Bold)
                }
            }

            items(profiles, key = { it.id }) { prof ->
                val isActive = prof.id == activeProfile?.id
                Surface(
                    color = if (isActive) style.surfaceElevated else style.surfaceCard,
                    shape = RoundedCornerShape(style.cardCornerDp),
                    border = BorderStroke(1.dp, if (isActive) style.secondaryAccent else style.borderGlow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectProfile(prof.id) }
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        ProfileAvatarBadge(avatarKey = prof.avatarKey, size = 54.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(prof.name, style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                                if (isActive) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(Icons.Default.Check, contentDescription = "Activo", tint = CyberCyan, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                "Audio: ${prof.preferredAudio} · Subtítulos: ${if (prof.subtitlesOn) "Sí" else "No"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            editingProfile = prof
                            showProfileDialog = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar perfil", tint = StarlightWhite)
                        }
                        if (profiles.size > 1) {
                            IconButton(onClick = { viewModel.deleteProfile(prof.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar perfil", tint = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        ProfileEditorDialog(
            existing = editingProfile,
            onDismiss = { showProfileDialog = false },
            onSave = { name, avatarKey, audio, subs, autoPlay ->
                viewModel.saveProfile(
                    profileId = editingProfile?.id,
                    name = name,
                    avatarKey = avatarKey,
                    maturityLevel = editingProfile?.maturityLevel ?: "teen",
                    preferredAudio = audio,
                    subtitlesOn = subs,
                    autoPlayNext = autoPlay
                )
                showProfileDialog = false
            }
        )
    }
}

@Composable
private fun ProfileEditorDialog(
    existing: UserProfile?,
    onDismiss: () -> Unit,
    onSave: (name: String, avatarKey: String, audio: String, subs: Boolean, autoPlay: Boolean) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var avatarKey by remember { mutableStateOf(existing?.avatarKey ?: ProfileAvatar.CYBER.key) }
    var preferredAudio by remember { mutableStateOf(existing?.preferredAudio ?: "Español Latino") }
    var subsOn by remember { mutableStateOf(existing?.subtitlesOn ?: true) }
    var autoPlay by remember { mutableStateOf(existing?.autoPlayNext ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        title = { Text(if (existing == null) "Nuevo perfil" else "Editar perfil", color = StarlightWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del perfil") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Avatar", style = MaterialTheme.typography.labelLarge, color = CyberCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileAvatar.entries.forEach { av ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (avatarKey == av.key) NeonViolet.copy(alpha = 0.35f) else VoidBlack)
                                .clickable { avatarKey = av.key }
                                .padding(6.dp)
                        ) {
                            ProfileAvatarBadge(avatarKey = av.key, size = 44.dp)
                        }
                    }
                }
                OutlinedTextField(
                    value = preferredAudio,
                    onValueChange = { preferredAudio = it },
                    label = { Text("Idioma de audio preferido") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Subtítulos por defecto", color = StarlightWhite)
                    Switch(checked = subsOn, onCheckedChange = { subsOn = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Reproducción automática", color = StarlightWhite)
                    Switch(checked = autoPlay, onCheckedChange = { autoPlay = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name, avatarKey, preferredAudio, subsOn, autoPlay) },
                enabled = name.isNotBlank()
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
