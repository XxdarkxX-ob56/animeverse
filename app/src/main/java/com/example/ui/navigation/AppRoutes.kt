package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class CatalogRoute(val initialGenre: String? = null)

@Serializable
object LibraryRoute

@Serializable
object NotificationsRoute

@Serializable
object ProfilesRoute

@Serializable
object AdminRoute

@Serializable
object MembershipRoute

@Serializable
data class AnimeDetailRoute(val animeId: String)

@Serializable
data class PlayerRoute(
    val animeId: String,
    val seasonNumber: Int,
    val episodeNumber: Int
)
