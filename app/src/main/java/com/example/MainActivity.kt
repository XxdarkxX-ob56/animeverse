package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import coil.Coil
import coil.ImageLoader
import com.example.data.firebase.AnimeRepository
import com.example.data.firebase.ProfileRepository
import okhttp3.OkHttpClient
import com.example.ui.navigation.AdminRoute
import com.example.ui.navigation.AnimeDetailRoute
import com.example.ui.navigation.CatalogRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LibraryRoute
import com.example.ui.navigation.MembershipRoute
import com.example.ui.navigation.NotificationsRoute
import com.example.ui.navigation.PlayerRoute
import com.example.ui.navigation.ProfilesRoute
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AnimeDetailScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MembershipAndCustomizationScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.components.PersistentMiniPlayerBar
import com.example.ui.player.PlaybackSessionController
import com.example.ui.theme.AnimeVerseTheme
import com.example.ui.theme.LavenderMuted
import com.example.ui.theme.LocalAnimeVerseStyle
import com.example.ui.viewmodel.AnimeVerseViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val coilClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "AnimeVerse/1.0 (Android)")
                    .build()
                chain.proceed(req)
            }
            .build()
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .okHttpClient(coilClient)
                .crossfade(true)
                .build()
        )
        enableEdgeToEdge()
        setContent {
            AnimeVerseTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AnimeVerseRoot(
                currentUserId = user.uid,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

private data class TopNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any
)

@Composable
fun AnimeVerseRoot(
    currentUserId: String,
    onSignedOut: () -> Unit
) {
    val viewModel: AnimeVerseViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AnimeVerseViewModel(
                    animeRepo = AnimeRepository(db),
                    profileRepo = ProfileRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val context = LocalContext.current.applicationContext
    val isMembershipActive by viewModel.isMembershipActive.collectAsStateWithLifecycle()
    val syncedPlaybackPrefs by viewModel.playbackPreferences.collectAsStateWithLifecycle()
    val controllerRef = remember(currentUserId) { arrayOfNulls<PlaybackSessionController>(1) }
    val playbackController = remember(currentUserId) {
        PlaybackSessionController(
            context = context,
            userId = currentUserId,
            onVerifyMembershipServerSide = { viewModel.verifyMembershipForOmegaServer() },
            onSourceFailed = { aId, sNum, eNum, failedUrl ->
                viewModel.reportPlaybackFailureAndRefresh(aId, sNum, eNum, failedUrl) { refreshed ->
                    controllerRef[0]?.applySmartSources(refreshed)
                }
            },
            onPersistPlaybackPrefs = { prefs ->
                viewModel.savePlaybackPreferences(prefs)
            },
            onPersistProgress = { aId, aTitle, cov, sNum, eNum, eId, eTitle, pos, dur, done, audio, subs ->
                viewModel.saveWatchProgress(
                    animeId = aId,
                    animeTitle = aTitle,
                    coverUrl = cov,
                    seasonNumber = sNum,
                    episodeNumber = eNum,
                    episodeId = eId,
                    episodeTitle = eTitle,
                    positionMs = pos,
                    durationMs = dur,
                    completed = done,
                    audioLanguage = audio,
                    subtitlesOn = subs
                )
            }
        ).also { controllerRef[0] = it }
    }
    LaunchedEffect(isMembershipActive, syncedPlaybackPrefs) {
        playbackController.enforceMembershipStatus(isMembershipActive)
        playbackController.restoreSavedServerIfEligible(isMembershipActive)
        playbackController.applySyncedPlaybackPreferences(syncedPlaybackPrefs, isMembershipActive)
    }
    DisposableEffect(playbackController) {
        onDispose { playbackController.release() }
    }
    val playbackState by playbackController.state.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isOnPlayerRoute = currentDest?.hasRoute<PlayerRoute>() == true
    val snackbarHostState = remember { SnackbarHostState() }
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val effectiveCustomization by viewModel.effectiveCustomization.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navItems = remember {
        listOf(
            TopNavItem("Inicio", Icons.Filled.Home, Icons.Outlined.Home, HomeRoute),
            TopNavItem("Catálogo", Icons.Filled.Explore, Icons.Outlined.Explore, CatalogRoute(null)),
            TopNavItem("Biblioteca", Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, LibraryRoute),
            TopNavItem("Perfiles", Icons.Filled.Person, Icons.Outlined.Person, ProfilesRoute)
        )
    }

    val showChrome = currentDest?.let { dest ->
        dest.hasRoute<HomeRoute>() ||
            dest.hasRoute<CatalogRoute>() ||
            dest.hasRoute<LibraryRoute>()
    } ?: true

    AnimeVerseTheme(customization = effectiveCustomization) {
        val style = LocalAnimeVerseStyle.current

        BoxWithConstraints(modifier = Modifier.fillMaxSize().background(style.backgroundBrush)) {
            val isWide = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = style.backgroundPrimary,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showChrome && !isWide) {
                        NavigationBar(
                            containerColor = style.surfaceCard,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            navItems.forEach { item ->
                                val selected = when (item.route) {
                                    is HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
                                    is CatalogRoute -> currentDest?.hasRoute<CatalogRoute>() == true
                                    is LibraryRoute -> currentDest?.hasRoute<LibraryRoute>() == true
                                    is ProfilesRoute -> currentDest?.hasRoute<ProfilesRoute>() == true
                                    else -> false
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo<HomeRoute> { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = style.secondaryAccent,
                                        selectedTextColor = style.secondaryAccent,
                                        indicatorColor = style.primaryAccent.copy(alpha = 0.25f),
                                        unselectedIconColor = LavenderMuted,
                                        unselectedTextColor = LavenderMuted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (showChrome && isWide) {
                        NavigationRail(
                            containerColor = style.surfaceCard,
                            modifier = Modifier.statusBarsPadding()
                        ) {
                            navItems.forEach { item ->
                                val selected = when (item.route) {
                                    is HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
                                    is CatalogRoute -> currentDest?.hasRoute<CatalogRoute>() == true
                                    is LibraryRoute -> currentDest?.hasRoute<LibraryRoute>() == true
                                    is ProfilesRoute -> currentDest?.hasRoute<ProfilesRoute>() == true
                                    else -> false
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo<HomeRoute> { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = style.secondaryAccent,
                                        selectedTextColor = style.secondaryAccent,
                                        indicatorColor = style.primaryAccent.copy(alpha = 0.25f),
                                        unselectedIconColor = LavenderMuted,
                                        unselectedTextColor = LavenderMuted
                                    )
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .then(if (showChrome) Modifier.padding(innerPadding) else Modifier)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = HomeRoute
                            ) {
                                composable<HomeRoute> {
                                    HomeScreen(
                                        viewModel = viewModel,
                                        onOpenAnime = { animeId -> navController.navigate(AnimeDetailRoute(animeId)) },
                                        onPlayEpisode = { animeId, season, ep ->
                                            navController.navigate(PlayerRoute(animeId, season, ep))
                                        },
                                        onOpenCatalog = { genre -> navController.navigate(CatalogRoute(genre)) },
                                        onOpenProfiles = { navController.navigate(ProfilesRoute) },
                                        onOpenNotifications = { navController.navigate(NotificationsRoute) },
                                        onOpenAdmin = { navController.navigate(AdminRoute) },
                                        onOpenMembership = { navController.navigate(MembershipRoute) }
                                    )
                                }
                                composable<CatalogRoute> { entry ->
                                    val args = entry.toRoute<CatalogRoute>()
                                    CatalogScreen(
                                        initialGenre = args.initialGenre,
                                        viewModel = viewModel,
                                        onOpenAnime = { animeId -> navController.navigate(AnimeDetailRoute(animeId)) }
                                    )
                                }
                                composable<LibraryRoute> {
                                    LibraryScreen(
                                        viewModel = viewModel,
                                        onOpenAnime = { animeId -> navController.navigate(AnimeDetailRoute(animeId)) },
                                        onPlayEpisode = { animeId, season, ep ->
                                            navController.navigate(PlayerRoute(animeId, season, ep))
                                        }
                                    )
                                }
                                composable<NotificationsRoute> {
                                    NotificationsScreen(
                                        viewModel = viewModel,
                                        onBack = { navController.popBackStack() },
                                        onOpenAnime = { animeId -> navController.navigate(AnimeDetailRoute(animeId)) }
                                    )
                                }
                                composable<ProfilesRoute> {
                                    ProfilesScreen(
                                        viewModel = viewModel,
                                        onBack = { navController.popBackStack() },
                                        onSignedOut = onSignedOut,
                                        onOpenMembership = { navController.navigate(MembershipRoute) }
                                    )
                                }
                                composable<MembershipRoute> {
                                    MembershipAndCustomizationScreen(
                                        viewModel = viewModel,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable<AdminRoute> {
                                    AdminScreen(
                                        viewModel = viewModel,
                                        playbackState = playbackState,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable<AnimeDetailRoute> { entry ->
                                    val args = entry.toRoute<AnimeDetailRoute>()
                                    AnimeDetailScreen(
                                        animeId = args.animeId,
                                        viewModel = viewModel,
                                        onBack = { navController.popBackStack() },
                                        onPlayEpisode = { season, ep ->
                                            navController.navigate(PlayerRoute(args.animeId, season, ep))
                                        }
                                    )
                                }
                                composable<PlayerRoute> { entry ->
                                    val args = entry.toRoute<PlayerRoute>()
                                    PlayerScreen(
                                        animeId = args.animeId,
                                        initialSeason = args.seasonNumber,
                                        initialEpisode = args.episodeNumber,
                                        viewModel = viewModel,
                                        playbackController = playbackController,
                                        onBack = { navController.popBackStack() },
                                        onOpenMembership = { navController.navigate(MembershipRoute) },
                                        onOpenAnime = { relatedId ->
                                            navController.navigate(AnimeDetailRoute(relatedId))
                                        }
                                    )
                                }
                            }
                        }

                        if (playbackState.isActive && !isOnPlayerRoute) {
                            PersistentMiniPlayerBar(
                                animeTitle = playbackState.animeTitle,
                                episodeLabel = "T${playbackState.seasonNumber}·E${playbackState.episodeNumber} · ${playbackState.episodeTitle}",
                                coverUrl = playbackState.coverUrl,
                                isPlaying = playbackState.isPlaying,
                                positionMs = playbackState.positionMs,
                                durationMs = playbackState.durationMs,
                                onExpand = {
                                    navController.navigate(
                                        PlayerRoute(
                                            playbackState.animeId,
                                            playbackState.seasonNumber,
                                            playbackState.episodeNumber
                                        )
                                    ) {
                                        launchSingleTop = true
                                    }
                                },
                                onTogglePlayPause = { playbackController.togglePlayPause() },
                                onClose = { playbackController.closeSession() },
                                modifier = if (!showChrome) Modifier.navigationBarsPadding() else Modifier
                            )
                        }
                    }
                }
            }
        }
    }
}
