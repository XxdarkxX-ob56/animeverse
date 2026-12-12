package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AnimeSummary
import com.example.data.model.ProfileAvatar
import com.example.data.model.WatchHistoryEntry
import com.example.ui.theme.LocalAnimeVerseStyle
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.VoidBlack

@Composable
fun AnimeVerseTopBar(
    activeProfileName: String,
    activeAvatarKey: String,
    unreadNotificationsCount: Int,
    isAdmin: Boolean,
    onProfilesClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onAdminClick: () -> Unit,
    isMembershipActive: Boolean = false,
    customBadge: String = "",
    onMembershipClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val style = LocalAnimeVerseStyle.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_animeverse_logo),
            contentDescription = "Logo AnimeVerse",
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, style.secondaryAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ANIMEVERSE",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = StarlightWhite
            )
            Text(
                text = if (isMembershipActive && customBadge.isNotBlank()) customBadge.uppercase() else "STREAMING NEXUS",
                style = MaterialTheme.typography.labelSmall,
                color = if (isMembershipActive && customBadge.isNotBlank()) NeonAmber else style.secondaryAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            onClick = onMembershipClick,
            color = if (isMembershipActive) NeonAmber.copy(alpha = 0.16f) else style.surfaceCard,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, if (isMembershipActive) NeonAmber else style.primaryAccent.copy(alpha = 0.6f)),
            modifier = Modifier.testTag("top_membership_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "Membresía Plus",
                    tint = if (isMembershipActive) NeonAmber else style.secondaryAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isMembershipActive) "PLUS" else "$2.000",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isMembershipActive) NeonAmber else StarlightWhite
                )
            }
        }
        if (isAdmin) {
            IconButton(
                onClick = onAdminClick,
                modifier = Modifier.testTag("top_admin_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Panel Admin",
                    tint = style.tertiaryAccent
                )
            }
        }
        IconButton(
            onClick = onNotificationsClick,
            modifier = Modifier.testTag("top_notifications_button")
        ) {
            BadgedBox(
                badge = {
                    if (unreadNotificationsCount > 0) {
                        Badge(containerColor = style.tertiaryAccent) {
                            Text(unreadNotificationsCount.coerceAtMost(99).toString())
                        }
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notificaciones",
                    tint = StarlightWhite
                )
            }
        }
        Spacer(Modifier.width(2.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(style.surfaceCard)
                .border(1.dp, style.primaryAccent.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                .clickable(onClick = onProfilesClick)
                .padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                .testTag("top_profile_button"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileAvatarBadge(avatarKey = activeAvatarKey, size = 28.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                text = activeProfileName.ifBlank { "Perfil" },
                style = MaterialTheme.typography.labelLarge,
                color = StarlightWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ProfileAvatarBadge(
    avatarKey: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val style = LocalAnimeVerseStyle.current
    val avatar = ProfileAvatar.fromKey(avatarKey)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(style.primaryAccent, style.secondaryAccent))
            )
            .border(1.5.dp, style.secondaryAccent.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when (avatar) {
            ProfileAvatar.CYBER -> Image(
                painter = painterResource(id = R.drawable.img_avatar_cyber),
                contentDescription = avatar.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            ProfileAvatar.KITSUNE -> Image(
                painter = painterResource(id = R.drawable.img_avatar_kitsune),
                contentDescription = avatar.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            ProfileAvatar.MECHA -> Icon(
                imageVector = Icons.Default.RocketLaunch,
                contentDescription = avatar.label,
                tint = Color.White,
                modifier = Modifier.size(size * 0.55f)
            )
            ProfileAvatar.STARLIGHT -> Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = avatar.label,
                tint = Color.White,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

@Composable
fun AnimePosterCard(
    anime: AnimeSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 148.dp
) {
    val style = LocalAnimeVerseStyle.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(),
        label = "poster_scale"
    )

    val borderColor = when {
        style.neonGlowEnabled && anime.hasPlayableSource -> style.secondaryAccent.copy(alpha = 0.65f)
        style.neonGlowEnabled -> style.primaryAccent.copy(alpha = 0.35f)
        else -> style.borderGlow
    }

    Surface(
        modifier = modifier
            .width(cardWidth)
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .testTag("anime_card_${anime.id}"),
        color = style.surfaceCard,
        shape = RoundedCornerShape(style.cardCornerDp),
        border = BorderStroke(if (style.neonGlowEnabled) 1.2.dp else 1.dp, borderColor)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
                    .background(style.surfaceElevated)
            ) {
                if (anime.coverUrl.isNotBlank()) {
                    AsyncImage(
                        model = anime.coverUrl,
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
                                listOf(Color.Transparent, VoidBlack.copy(alpha = 0.82f)),
                                startY = 180f
                            )
                        )
                )

                // Rating Badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidBlack.copy(alpha = 0.8f))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = NeonAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = String.format("%.1f", anime.rating),
                        style = MaterialTheme.typography.labelSmall,
                        color = StarlightWhite
                    )
                }

                // Availability Status Badge
                val avail = anime.availabilityStatus
                val hasTrailer = !anime.trailerYoutubeId.isNullOrBlank()
                val badgeBg = when {
                    avail == com.example.data.model.AvailabilityStatus.DIRECT_STREAM -> NeonGreen.copy(alpha = 0.92f)
                    hasTrailer -> style.secondaryAccent.copy(alpha = 0.92f)
                    else -> VoidBlack.copy(alpha = 0.84f)
                }
                val badgeTextColor = when {
                    avail == com.example.data.model.AvailabilityStatus.DIRECT_STREAM || hasTrailer -> VoidBlack
                    else -> StarlightWhite.copy(alpha = 0.85f)
                }
                val badgeText = when {
                    avail == com.example.data.model.AvailabilityStatus.DIRECT_STREAM -> "VER"
                    hasTrailer -> "TRÁILER"
                    else -> "NO DISP."
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (avail == com.example.data.model.AvailabilityStatus.DIRECT_STREAM || hasTrailer) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = avail.labelEs,
                            tint = badgeTextColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor
                    )
                }

                Text(
                    text = "${anime.mediaCategory.labelEs} · ${anime.year} · ${anime.episodesCount} ep",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.secondaryAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = anime.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = anime.genres.take(2).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    entry: WatchHistoryEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAnimeVerseStyle.current
    val progress = if (entry.durationMs > 0) {
        (entry.positionMs.toFloat() / entry.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0.15f

    Surface(
        modifier = modifier
            .width(230.dp)
            .clickable(onClick = onClick)
            .testTag("continue_card_${entry.animeId}"),
        color = style.surfaceCard,
        shape = RoundedCornerShape(style.cardCornerDp),
        border = BorderStroke(1.dp, style.primaryAccent.copy(alpha = 0.5f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
            ) {
                if (entry.coverUrl.isNotBlank()) {
                    AsyncImage(
                        model = entry.coverUrl,
                        contentDescription = entry.animeTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_animeverse),
                        contentDescription = entry.animeTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidBlack.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(style.primaryAccent.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Continuar", tint = Color.White)
                    }
                }
                Surface(
                    color = VoidBlack.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                ) {
                    Text(
                        text = "T${entry.seasonNumber} · E${entry.episodeNumber} · ${formatDurationCompact(entry.positionMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.secondaryAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = style.secondaryAccent,
                trackColor = style.surfaceElevated
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = entry.animeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = StarlightWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.episodeTitle} (${formatDurationCompact(entry.positionMs)} / ${formatDurationCompact(entry.durationMs)})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PersistentMiniPlayerBar(
    animeTitle: String,
    episodeLabel: String,
    coverUrl: String,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalAnimeVerseStyle.current
    val progress = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onExpand)
            .testTag("persistent_mini_player"),
        color = style.surfaceElevated,
        shape = RoundedCornerShape(style.cardCornerDp),
        border = BorderStroke(1.dp, style.secondaryAccent.copy(alpha = 0.7f)),
        tonalElevation = 6.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 52.dp, height = 38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidBlack)
                ) {
                    if (coverUrl.isNotBlank()) {
                        AsyncImage(
                            model = coverUrl,
                            contentDescription = animeTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_animeverse),
                            contentDescription = animeTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = animeTitle,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = StarlightWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$episodeLabel · ${formatDurationCompact(positionMs)} / ${formatDurationCompact(durationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.secondaryAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.size(48.dp).testTag("mini_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) {
                            com.example.ui.components.MiniPlayerIcons.Pause
                        } else {
                            Icons.Default.PlayArrow
                        },
                        contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                        tint = style.secondaryAccent
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(48.dp).testTag("mini_player_close")
                ) {
                    Icon(
                        imageVector = com.example.ui.components.MiniPlayerIcons.Close,
                        contentDescription = "Cerrar reproductor",
                        tint = StarlightWhite.copy(alpha = 0.85f)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(3.dp),
                color = style.secondaryAccent,
                trackColor = VoidBlack
            )
        }
    }
}

private object MiniPlayerIcons {
    val Pause = androidx.compose.material.icons.Icons.Filled.Pause
    val Close = androidx.compose.material.icons.Icons.Filled.Close
}

fun formatDurationCompact(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val style = LocalAnimeVerseStyle.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(listOf(style.primaryAccent, style.secondaryAccent)))
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = StarlightWhite
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = style.secondaryAccent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}
