package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val role: String = "user",
    val activeProfileId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val name: String = "",
    val avatarKey: String = "cyber",
    val maturityLevel: String = "teen",
    val preferredAudio: String = "ja",
    val subtitlesOn: Boolean = true,
    val autoPlayNext: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteAnime(
    @DocumentId val id: String = "",
    val animeId: String = "",
    val title: String = "",
    val coverUrl: String = "",
    val score: Double = 0.0,
    val year: Int = 2024,
    val genres: List<String> = emptyList(),
    val totalEpisodes: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomList(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val animeIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchHistoryEntry(
    @DocumentId val id: String = "",
    val animeId: String = "",
    val animeTitle: String = "",
    val coverUrl: String = "",
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val episodeId: String = "",
    val episodeTitle: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val completed: Boolean = false,
    val audioLanguage: String = "ja",
    val subtitlesOn: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomVideoSource(
    @DocumentId val id: String = "",
    val animeId: String = "",
    val seasonNumber: Int = 1,
    val episodeNumber: Int = 1,
    val title: String = "",
    val videoUrl: String = "",
    val audioLanguage: String = "ja",
    val subtitleUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class ProfileAvatar(val key: String, val label: String) {
    CYBER("cyber", "Cyber Visor"),
    KITSUNE("kitsune", "Neon Kitsune"),
    MECHA("mecha", "Mecha Core"),
    STARLIGHT("starlight", "Starlight");

    companion object {
        fun fromKey(key: String?): ProfileAvatar =
            entries.firstOrNull { it.key == key } ?: CYBER
    }
}

@Keep
@IgnoreExtraProperties
data class MembershipSubscription(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planId: String = "free",
    val planName: String = "Plan Gratuito",
    val priceArs: Int = 0,
    val currency: String = "ARS",
    val active: Boolean = false,
    val paymentLabel: String = "Sin suscripción",
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun isValidAt(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!active) return false
        val exp = expiresAt ?: return true
        return exp.toDate().time > nowMillis
    }
}

@Keep
@IgnoreExtraProperties
data class AppCustomization(
    @DocumentId val id: String = "",
    val themeKey: String = "cyber_violet",
    val backgroundStyle: String = "void",
    val cardShapeStyle: String = "rounded",
    val gridColumnsMode: String = "auto",
    val neonGlowEnabled: Boolean = true,
    val seekIncrementSeconds: Int = 10,
    val customBadge: String = "",
    val showWeeklyPick: Boolean = true,
    val showGenresStrip: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class NeonThemePreset(val key: String, val labelEs: String, val subtitleEs: String) {
    CYBER_VIOLET("cyber_violet", "Violeta Cyber", "Neón violeta y cyan clásico"),
    SUPER_SAIYAN("super_saiyan", "Saiyan Dorado", "Aura dorada Ki y azul eléctrico"),
    CRIMSON_ECLIPSE("crimson_eclipse", "Eclipse Carmesí", "Rojo intenso y hielo neón"),
    EMERALD_MATRIX("emerald_matrix", "Matrix Esmeralda", "Verde cibernético y turquesa"),
    SAKURA_NEON("sakura_neon", "Sakura Neón", "Rosa cerezo y amatista");

    companion object {
        fun fromKey(key: String?): NeonThemePreset =
            entries.firstOrNull { it.key == key } ?: CYBER_VIOLET
    }
}

enum class BackgroundStylePreset(val key: String, val labelEs: String) {
    VOID("void", "Negro Abismo"),
    NEBULA("nebula", "Nebulosa Degradada"),
    AMOLED("amoled", "AMOLED Puro");

    companion object {
        fun fromKey(key: String?): BackgroundStylePreset =
            entries.firstOrNull { it.key == key } ?: VOID
    }
}

enum class CardShapePreset(val key: String, val labelEs: String) {
    ROUNDED("rounded", "Suave (16dp)"),
    SHARP("sharp", "Cyber Angular (6dp)"),
    PILL("pill", "Cápsula (26dp)");

    companion object {
        fun fromKey(key: String?): CardShapePreset =
            entries.firstOrNull { it.key == key } ?: ROUNDED
    }
}

enum class GridDensityPreset(val key: String, val labelEs: String) {
    AUTO("auto", "Adaptativo"),
    COMPACT("compact", "Compacto (3 col.)"),
    LARGE("large", "Póster Grande (2 col.)");

    companion object {
        fun fromKey(key: String?): GridDensityPreset =
            entries.firstOrNull { it.key == key } ?: AUTO
    }
}

