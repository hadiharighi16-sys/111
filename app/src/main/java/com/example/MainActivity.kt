package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import com.example.util.LocalAppLanguage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.MiniPlayer
import com.example.ui.components.VibeatBottomBar
import com.example.ui.components.VibeatTopBar
import com.example.ui.dialogs.EqualizerDialog
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AlbumsScreen
import com.example.ui.screens.ArtistsScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FoldersScreen
import com.example.ui.screens.GenresScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LyricsScreen
import com.example.ui.screens.MixScreen
import com.example.ui.screens.MostPlayedScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.QueueScreen
import com.example.ui.screens.RecentlyPlayedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.VibeatTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MixViewModel
import com.example.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val musicViewModel: MusicViewModel by viewModels()
    private val mixViewModel: MixViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by mainViewModel.themeMode.collectAsState()
            val isDarkTheme = when (themeMode) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemInDarkTheme()
            }

            VibeatTheme(darkTheme = isDarkTheme) {
                VibeatAppContent(
                    mainViewModel = mainViewModel,
                    musicViewModel = musicViewModel,
                    mixViewModel = mixViewModel
                )
            }
        }
    }
}

@Composable
fun VibeatAppContent(
    mainViewModel: MainViewModel,
    musicViewModel: MusicViewModel,
    mixViewModel: MixViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "splash"

    val currentSong by mainViewModel.currentSong.collectAsState()
    val isPlaying by mainViewModel.isPlaying.collectAsState()
    val positionMs by mainViewModel.currentPositionMs.collectAsState()
    val durationMs by mainViewModel.durationMs.collectAsState()
    val appLanguage by mainViewModel.appLanguage.collectAsState()
    val resolvedLang = if (appLanguage == "system") java.util.Locale.getDefault().language else appLanguage

    var showEqualizer by remember { mutableStateOf(false) }

    val hideBarsRoutes = listOf("splash", "now_playing")

    CompositionLocalProvider(LocalAppLanguage provides resolvedLang) {
        Scaffold(
        topBar = {
            if (currentRoute !in hideBarsRoutes) {
                VibeatTopBar(
                    onSearchClick = { navController.navigate("search") },
                    onMixClick = { navController.navigate("mix") },
                    onSettingsClick = { navController.navigate("settings") },
                    onAboutClick = { navController.navigate("about") }
                )
            }
        },
        bottomBar = {
            if (currentRoute !in hideBarsRoutes) {
                VibeatBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (currentRoute != route) {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NavHost(
                navController = navController,
                startDestination = "splash"
            ) {
                composable("splash") {
                    SplashScreen(
                        mainViewModel = mainViewModel,
                        onNavigateHome = {
                            navController.navigate("home") {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    )
                }

                composable("home") {
                    HomeScreen(
                        mainViewModel = mainViewModel,
                        musicViewModel = musicViewModel,
                        onNavigateToMix = { navController.navigate("mix") },
                        onNavigateToFavorites = { navController.navigate("favorites") },
                        onNavigateToRecentlyPlayed = { navController.navigate("recently_played") },
                        onNavigateToMostPlayed = { navController.navigate("most_played") },
                        onNavigateToFolders = { navController.navigate("folders") }
                    )
                }

                composable("search") {
                    SearchScreen(mainViewModel, musicViewModel)
                }

                composable("mix") {
                    MixScreen(
                        mainViewModel = mainViewModel,
                        mixViewModel = mixViewModel,
                        musicViewModel = musicViewModel,
                        onOpenEqualizer = { showEqualizer = true }
                    )
                }

                composable("albums") {
                    AlbumsScreen(mainViewModel, musicViewModel)
                }

                composable("artists") {
                    ArtistsScreen(mainViewModel, musicViewModel)
                }

                composable("genres") {
                    GenresScreen(mainViewModel, musicViewModel)
                }

                composable("folders") {
                    FoldersScreen(mainViewModel, musicViewModel)
                }

                composable("playlists") {
                    PlaylistsScreen(mainViewModel, musicViewModel)
                }

                composable("favorites") {
                    FavoritesScreen(mainViewModel, musicViewModel)
                }

                composable("recently_played") {
                    RecentlyPlayedScreen(mainViewModel, musicViewModel)
                }

                composable("most_played") {
                    MostPlayedScreen(mainViewModel, musicViewModel)
                }

                composable(
                    route = "now_playing",
                    enterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(380, easing = FastOutSlowInEasing)) + fadeIn(tween(300)) },
                    exitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(380, easing = FastOutSlowInEasing)) + fadeOut(tween(300)) },
                    popEnterTransition = { slideInVertically(initialOffsetY = { it }, animationSpec = tween(380, easing = FastOutSlowInEasing)) + fadeIn(tween(300)) },
                    popExitTransition = { slideOutVertically(targetOffsetY = { it }, animationSpec = tween(380, easing = FastOutSlowInEasing)) + fadeOut(tween(300)) }
                ) {
                    NowPlayingScreen(
                        mainViewModel = mainViewModel,
                        musicViewModel = musicViewModel,
                        onBack = { navController.popBackStack() },
                        onNavigateToLyrics = { navController.navigate("lyrics") },
                        onNavigateToQueue = { navController.navigate("queue") },
                        onOpenEqualizer = { showEqualizer = true }
                    )
                }

                composable("queue") {
                    QueueScreen(mainViewModel)
                }

                composable("lyrics") {
                    LyricsScreen(mainViewModel, musicViewModel)
                }

                composable("settings") {
                    SettingsScreen(mainViewModel)
                }

                composable("about") {
                    AboutScreen()
                }
            }

            // Floating MiniPlayer
            if (currentRoute !in hideBarsRoutes && currentSong != null) {
                MiniPlayer(
                    song = currentSong,
                    isPlaying = isPlaying,
                    currentPositionMs = positionMs,
                    durationMs = durationMs,
                    onPlayPause = { mainViewModel.playPause() },
                    onNext = { mainViewModel.next() },
                    onClick = { navController.navigate("now_playing") },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        if (showEqualizer) {
            EqualizerDialog(
                mainViewModel = mainViewModel,
                onDismiss = { showEqualizer = false }
            )
        }
    }
}
}
