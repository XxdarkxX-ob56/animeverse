package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppCustomization
import com.example.data.model.BackgroundStylePreset
import com.example.data.model.CardShapePreset
import com.example.data.model.GridDensityPreset
import com.example.data.model.NeonThemePreset
import com.example.ui.theme.LocalAnimeVerseStyle
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.StarlightWhite
import com.example.ui.theme.themePreviewColors
import com.example.ui.viewmodel.AnimeVerseViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MembershipAndCustomizationScreen(
    viewModel: AnimeVerseViewModel,
    onBack: () -> Unit
) {
    val style = LocalAnimeVerseStyle.current
    val isPlusActive by viewModel.isMembershipActive.collectAsStateWithLifecycle()
    val membership by viewModel.membership.collectAsStateWithLifecycle()
    val savedCustomization by viewModel.customization.collectAsStateWithLifecycle()

    val currentCustom = if (isPlusActive) savedCustomization else style.customization
    var badgeInput by remember(currentCustom.customBadge) { mutableStateOf(currentCustom.customBadge) }
    var showActivateDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    fun applyChange(transform: (AppCustomization) -> AppCustomization) {
        if (!isPlusActive) {
            showActivateDialog = true
        } else {
            viewModel.updateCustomization(transform(currentCustom))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(style.backgroundBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("membership_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = StarlightWhite)
            }
            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = NeonAmber)
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("AnimeVerse Plus", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                Text(
                    text = if (isPlusActive) "Activa · Personalización desbloqueada" else "Membresía $2.000 ARS/mes",
                    style = MaterialTheme.typography.labelMedium,
                    color = style.secondaryAccent
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Plan card ($2.000 ARS / mes)
            item {
                Surface(
                    shape = RoundedCornerShape(style.cardCornerDp),
                    color = style.surfaceCard,
                    border = BorderStroke(
                        width = if (isPlusActive) 1.5.dp else 1.dp,
                        brush = Brush.linearGradient(listOf(style.primaryAccent, style.secondaryAccent))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonAmber)
                                Spacer(Modifier.width(8.dp))
                                Text("ANIMEVERSE PLUS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = StarlightWhite)
                            }
                            Surface(
                                color = if (isPlusActive) NeonGreen.copy(alpha = 0.2f) else style.primaryAccent.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = if (isPlusActive) "ACTIVA" else "$2.000 ARS/mes",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPlusActive) NeonGreen else style.secondaryAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "$2.000 ARS / mes",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = StarlightWhite
                        )

                        Text(
                            text = "Personalizá la app a tu gusto: 5 paletas neón (incluye Saiyan Dorado), 3 fondos (AMOLED y Nebulosa), formas de tarjetas, densidad del catálogo, salto del reproductor, insignia exclusiva y secciones de inicio.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            text = if (isPlusActive) {
                                "Plan sincronizado en tu cuenta (${membership?.paymentLabel ?: "$2.000 ARS/mes"})."
                            } else {
                                "Activación de prueba en la app con respaldo en Firestore (sin cobros reales ni tarjetas)."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = style.secondaryAccent
                        )

                        if (!isPlusActive) {
                            Button(
                                onClick = { viewModel.activatePlusMembership() },
                                colors = ButtonDefaults.buttonColors(containerColor = style.primaryAccent),
                                shape = RoundedCornerShape(style.cardCornerDp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("activate_plus_membership_button")
                            ) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color(0xFF110A1E))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Activar Membresía Plus ($2.000 ARS/mes)",
                                    color = Color(0xFF110A1E),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showCancelDialog = true },
                                    border = BorderStroke(1.dp, style.tertiaryAccent.copy(alpha = 0.7f)),
                                    shape = RoundedCornerShape(style.cardCornerDp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("cancel_plus_membership_button")
                                ) {
                                    Text("Cancelar plan", color = StarlightWhite)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.resetCustomizationToDefault() },
                                    shape = RoundedCornerShape(style.cardCornerDp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp), tint = style.secondaryAccent)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Restablecer", color = style.secondaryAccent)
                                }
                            }
                        }
                    }
                }
            }

            // Section header for Customization Studio
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = style.secondaryAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Estudio de Personalización", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                    }
                    if (!isPlusActive) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Requiere Plus", style = MaterialTheme.typography.labelMedium, color = NeonAmber)
                        }
                    }
                }
            }

            // 1. Theme Palette
            item {
                CustomizationSectionCard(title = "1. Paleta de color neón", styleCardColor = style.surfaceCard, cornerDp = style.cardCornerDp, borderColor = style.borderGlow) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeonThemePreset.entries.forEach { preset ->
                            val selected = currentCustom.themeKey == preset.key
                            val (c1, c2, c3) = themePreviewColors(preset)
                            Surface(
                                color = if (selected) style.surfaceElevated else style.backgroundPrimary.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) c1 else style.borderGlow),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { applyChange { it.copy(themeKey = preset.key) } }
                                    .testTag("theme_preset_${preset.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.size(18.dp).clip(CircleShape).background(c1))
                                        Box(Modifier.size(18.dp).clip(CircleShape).background(c2))
                                        Box(Modifier.size(18.dp).clip(CircleShape).background(c3))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(preset.labelEs, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                        Text(preset.subtitleEs, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Seleccionado", tint = c2)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Background Style
            item {
                CustomizationSectionCard(title = "2. Fondo de pantalla", styleCardColor = style.surfaceCard, cornerDp = style.cardCornerDp, borderColor = style.borderGlow) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BackgroundStylePreset.entries.forEach { bg ->
                            val selected = currentCustom.backgroundStyle == bg.key
                            FilterChip(
                                selected = selected,
                                onClick = { applyChange { it.copy(backgroundStyle = bg.key) } },
                                label = { Text(bg.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = style.primaryAccent.copy(alpha = 0.25f),
                                    selectedLabelColor = style.secondaryAccent,
                                    containerColor = style.backgroundPrimary,
                                    labelColor = StarlightWhite
                                )
                            )
                        }
                    }
                }
            }

            // 3. Card Shape Style
            item {
                CustomizationSectionCard(title = "3. Forma de tarjetas y botones", styleCardColor = style.surfaceCard, cornerDp = style.cardCornerDp, borderColor = style.borderGlow) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CardShapePreset.entries.forEach { shape ->
                            val selected = currentCustom.cardShapeStyle == shape.key
                            FilterChip(
                                selected = selected,
                                onClick = { applyChange { it.copy(cardShapeStyle = shape.key) } },
                                label = { Text(shape.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = style.primaryAccent.copy(alpha = 0.25f),
                                    selectedLabelColor = style.secondaryAccent,
                                    containerColor = style.backgroundPrimary,
                                    labelColor = StarlightWhite
                                )
                            )
                        }
                    }
                }
            }

            // 4. Catalog Density
            item {
                CustomizationSectionCard(title = "4. Densidad del catálogo", styleCardColor = style.surfaceCard, cornerDp = style.cardCornerDp, borderColor = style.borderGlow) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GridDensityPreset.entries.forEach { density ->
                            val selected = currentCustom.gridColumnsMode == density.key
                            FilterChip(
                                selected = selected,
                                onClick = { applyChange { it.copy(gridColumnsMode = density.key) } },
                                label = { Text(density.labelEs) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = style.primaryAccent.copy(alpha = 0.25f),
                                    selectedLabelColor = style.secondaryAccent,
                                    containerColor = style.backgroundPrimary,
                                    labelColor = StarlightWhite
                                )
                            )
                        }
                    }
                }
            }

            // 5. Player Seek Increment
            item {
                CustomizationSectionCard(title = "5. Salto rápido del reproductor", styleCardColor = style.surfaceCard, cornerDp = style.cardCornerDp, borderColor = style.borderGlow) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 30).forEach { sec ->
                            val selected = currentCustom.seekIncrementSeconds == sec
                            FilterChip(
                                selected = selected,
                                onClick = { applyChange { it.copy(seekIncrementSeconds = sec) } },
                                label = { Text("${sec}s") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = style.secondaryAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = style.secondaryAccent,
                                    containerColor = style.backgroundPrimary,
                                    labelColor = StarlightWhite
                                )
                            )
                        }
                    }
                }
            }

            // 6. Custom Badge
            item {
                CustomizationSectionCard(title = "6. Insignia visible en tu barra superior", styleCardColor = style.surfaceCard, cornerDp = style.cardCornerDp, borderColor = style.borderGlow) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("" to "Ninguna", "Super Saiyan" to "Super Saiyan", "Otaku Plus" to "Otaku Plus", "Nakama" to "Nakama", "Shinobi" to "Shinobi").forEach { (value, label) ->
                                FilterChip(
                                    selected = currentCustom.customBadge == value,
                                    onClick = {
                                        badgeInput = value
                                        applyChange { it.copy(customBadge = value) }
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = badgeInput,
                                onValueChange = { badgeInput = it.take(20) },
                                label = { Text("Texto personalizado (máx. 20)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { applyChange { it.copy(customBadge = badgeInput.trim().take(20)) } },
                                colors = ButtonDefaults.buttonColors(containerColor = style.primaryAccent)
                            ) {
                                Text("Aplicar", color = Color(0xFF110A1E), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 7. Toggles (Glow + Home modules)
            item {
                CustomizationSectionCard(title = "7. Efectos y módulos de Inicio", styleCardColor = style.surfaceCard, cornerDp = style.cardCornerDp, borderColor = style.borderGlow) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToggleRow(
                            label = "Borde neón brillante en portadas",
                            checked = currentCustom.neonGlowEnabled,
                            onCheckedChange = { checked -> applyChange { it.copy(neonGlowEnabled = checked) } }
                        )
                        ToggleRow(
                            label = "Mostrar sección \"Anime de la semana\"",
                            checked = currentCustom.showWeeklyPick,
                            onCheckedChange = { checked -> applyChange { it.copy(showWeeklyPick = checked) } }
                        )
                        ToggleRow(
                            label = "Mostrar tira rápida de géneros",
                            checked = currentCustom.showGenresStrip,
                            onCheckedChange = { checked -> applyChange { it.copy(showGenresStrip = checked) } }
                        )
                    }
                }
            }
        }
    }

    if (showActivateDialog) {
        AlertDialog(
            onDismissRequest = { showActivateDialog = false },
            containerColor = style.surfaceCard,
            title = { Text("Desbloquear con AnimeVerse Plus", color = StarlightWhite) },
            text = {
                Text(
                    "Esta opción de personalización forma parte de la membresía AnimeVerse Plus ($2.000 ARS/mes). ¿Querés activarla ahora en tu cuenta (modo prueba)?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.activatePlusMembership()
                        showActivateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = style.primaryAccent)
                ) {
                    Text("Activar ($2.000 ARS)", color = Color(0xFF110A1E), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showActivateDialog = false }) { Text("Ahora no") }
            }
        )
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = style.surfaceCard,
            title = { Text("Cancelar membresía Plus", color = StarlightWhite) },
            text = {
                Text(
                    "Si cancelás tu membresía ($2.000 ARS/mes), la app volverá al estilo predeterminado Violeta Cyber hasta que la reactives.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelMembership()
                        showCancelDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = style.tertiaryAccent)
                ) {
                    Text("Confirmar cancelación", color = StarlightWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Mantener Plus") }
            }
        )
    }
}

@Composable
private fun CustomizationSectionCard(
    title: String,
    styleCardColor: Color,
    cornerDp: androidx.compose.ui.unit.Dp,
    borderColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        color = styleCardColor,
        shape = RoundedCornerShape(cornerDp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = StarlightWhite)
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
