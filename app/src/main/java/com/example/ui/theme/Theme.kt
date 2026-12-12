package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCustomization
import com.example.data.model.BackgroundStylePreset
import com.example.data.model.CardShapePreset
import com.example.data.model.NeonThemePreset

@Immutable
data class AnimeVerseVisualStyle(
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val tertiaryAccent: Color,
    val backgroundPrimary: Color,
    val backgroundSecondary: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val borderGlow: Color,
    val cardCornerDp: Dp,
    val neonGlowEnabled: Boolean,
    val backgroundBrush: Brush,
    val customization: AppCustomization
)

fun themePreviewColors(preset: NeonThemePreset): Triple<Color, Color, Color> = when (preset) {
    NeonThemePreset.CYBER_VIOLET -> Triple(NeonViolet, CyberCyan, HyperMagenta)
    NeonThemePreset.SUPER_SAIYAN -> Triple(SaiyanGold, SaiyanElectricBlue, SaiyanBlazeOrange)
    NeonThemePreset.CRIMSON_ECLIPSE -> Triple(CrimsonNeon, EclipseIce, EclipseAmber)
    NeonThemePreset.EMERALD_MATRIX -> Triple(MatrixEmerald, MatrixTeal, MatrixLime)
    NeonThemePreset.SAKURA_NEON -> Triple(SakuraPink, SakuraAmethyst, SakuraGold)
}

fun resolveAnimeVerseStyle(customization: AppCustomization): AnimeVerseVisualStyle {
    val preset = NeonThemePreset.fromKey(customization.themeKey)
    val bgStyle = BackgroundStylePreset.fromKey(customization.backgroundStyle)
    val shapeStyle = CardShapePreset.fromKey(customization.cardShapeStyle)

    val (primary, secondary, tertiary) = themePreviewColors(preset)

    val (bgPrimary, bgSecondary, cardSurf, elevatedSurf, borderBase) = when (bgStyle) {
        BackgroundStylePreset.AMOLED -> listOf(
            PureAmoled,
            PureAmoled,
            AmoledSurface,
            AmoledElevated,
            primary.copy(alpha = 0.28f)
        )
        BackgroundStylePreset.NEBULA -> {
            val topTint = when (preset) {
                NeonThemePreset.CYBER_VIOLET -> Color(0xFF1A0F35)
                NeonThemePreset.SUPER_SAIYAN -> Color(0xFF1F1606)
                NeonThemePreset.CRIMSON_ECLIPSE -> Color(0xFF230A14)
                NeonThemePreset.EMERALD_MATRIX -> Color(0xFF061E19)
                NeonThemePreset.SAKURA_NEON -> Color(0xFF240E24)
            }
            listOf(
                topTint,
                NebulaBottom,
                MidnightSurface,
                ElevatedViolet,
                primary.copy(alpha = 0.36f)
            )
        }
        BackgroundStylePreset.VOID -> listOf(
            VoidBlack,
            DeepObsidian,
            MidnightSurface,
            ElevatedViolet,
            CardBorderGlow
        )
    }

    val cornerDp = when (shapeStyle) {
        CardShapePreset.SHARP -> 6.dp
        CardShapePreset.ROUNDED -> 16.dp
        CardShapePreset.PILL -> 26.dp
    }

    val brush = when (bgStyle) {
        BackgroundStylePreset.NEBULA -> Brush.verticalGradient(listOf(bgPrimary, bgSecondary, VoidBlack))
        BackgroundStylePreset.AMOLED -> Brush.verticalGradient(listOf(PureAmoled, PureAmoled))
        BackgroundStylePreset.VOID -> Brush.verticalGradient(listOf(VoidBlack, DeepObsidian))
    }

    return AnimeVerseVisualStyle(
        primaryAccent = primary,
        secondaryAccent = secondary,
        tertiaryAccent = tertiary,
        backgroundPrimary = bgPrimary,
        backgroundSecondary = bgSecondary,
        surfaceCard = cardSurf,
        surfaceElevated = elevatedSurf,
        borderGlow = if (customization.neonGlowEnabled) borderBase else borderBase.copy(alpha = 0.55f),
        cardCornerDp = cornerDp,
        neonGlowEnabled = customization.neonGlowEnabled,
        backgroundBrush = brush,
        customization = customization
    )
}

val LocalAnimeVerseStyle = staticCompositionLocalOf {
    resolveAnimeVerseStyle(AppCustomization())
}

@Composable
fun AnimeVerseTheme(
    customization: AppCustomization = AppCustomization(),
    content: @Composable () -> Unit
) {
    val style = resolveAnimeVerseStyle(customization)

    val colorScheme = darkColorScheme(
        primary = style.primaryAccent,
        onPrimary = Color(0xFF110A1E),
        primaryContainer = style.primaryAccent.copy(alpha = 0.25f),
        onPrimaryContainer = StarlightWhite,
        secondary = style.secondaryAccent,
        onSecondary = Color(0xFF00201C),
        secondaryContainer = style.secondaryAccent.copy(alpha = 0.22f),
        onSecondaryContainer = StarlightWhite,
        tertiary = style.tertiaryAccent,
        onTertiary = Color(0xFF2B0015),
        tertiaryContainer = style.tertiaryAccent.copy(alpha = 0.22f),
        onTertiaryContainer = StarlightWhite,
        background = style.backgroundPrimary,
        onBackground = StarlightWhite,
        surface = style.backgroundSecondary,
        onSurface = StarlightWhite,
        surfaceVariant = style.surfaceCard,
        onSurfaceVariant = LavenderMuted,
        surfaceContainerLow = style.backgroundSecondary,
        surfaceContainer = style.surfaceCard,
        surfaceContainerHigh = style.surfaceElevated,
        outline = style.borderGlow,
        outlineVariant = style.surfaceElevated,
        error = ErrorCrimson,
        onError = Color(0xFF2D0009)
    )

    val shapes = Shapes(
        small = RoundedCornerShape((style.cardCornerDp - 4.dp).coerceAtLeast(4.dp)),
        medium = RoundedCornerShape(style.cardCornerDp),
        large = RoundedCornerShape(style.cardCornerDp + 4.dp),
        extraLarge = RoundedCornerShape(style.cardCornerDp + 10.dp)
    )

    CompositionLocalProvider(LocalAnimeVerseStyle provides style) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AnimeVerseTypography,
            shapes = shapes,
            content = content
        )
    }
}
