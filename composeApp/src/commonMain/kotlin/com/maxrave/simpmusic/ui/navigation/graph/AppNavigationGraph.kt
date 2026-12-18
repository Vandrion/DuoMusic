package com.maxrave.simpmusic.ui.navigation.graph

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.maxrave.simpmusic.Platform
import com.maxrave.simpmusic.getPlatform
import com.maxrave.simpmusic.ui.navigation.destination.home.AnalyticsDestination
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maxrave.domain.source.MusicSource
import com.maxrave.simpmusic.ui.navigation.destination.home.NeteaseHQDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.NeteaseMvGridDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.NeteaseRadarDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.NeteaseNewAlbumsDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.NeteaseRadioListDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.NeteaseTagDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.NeteaseToplistDestination
import com.maxrave.simpmusic.ui.screen.home.NeteaseHQScreen
import com.maxrave.simpmusic.ui.screen.home.NeteaseNewAlbumsScreen
import com.maxrave.simpmusic.ui.screen.home.NeteaseHomeScreen
import com.maxrave.simpmusic.ui.screen.home.NeteaseMixScreen
import com.maxrave.simpmusic.ui.screen.home.NeteaseArtistVideosScreen
import com.maxrave.simpmusic.ui.screen.home.NeteaseMvGridScreen
import com.maxrave.simpmusic.ui.screen.home.NeteaseRadarScreen
import com.maxrave.simpmusic.ui.screen.home.NeteaseTagScreen
import com.maxrave.simpmusic.ui.screen.home.NeteaseToplistScreen
import com.maxrave.simpmusic.viewModel.SharedViewModel
import org.koin.compose.koinInject
import androidx.navigation.toRoute
import com.maxrave.simpmusic.ui.navigation.destination.home.HomeDestination
import com.maxrave.simpmusic.ui.navigation.destination.home.WrappedDestination
import com.maxrave.simpmusic.ui.theme.ForceDarkContent
import com.maxrave.simpmusic.ui.navigation.destination.library.LibraryDestination
import com.maxrave.simpmusic.ui.navigation.destination.library.MixForYouDestination
import com.maxrave.simpmusic.ui.navigation.destination.player.FullscreenDestination
import com.maxrave.simpmusic.ui.navigation.destination.search.SearchDestination
import com.maxrave.simpmusic.ui.screen.home.HomeScreen
import com.maxrave.simpmusic.ui.screen.home.analytics.AnalyticsScreen
import com.maxrave.simpmusic.ui.screen.home.wrapped.WrappedScreen
import com.maxrave.simpmusic.ui.screen.library.LibraryScreen
import com.maxrave.simpmusic.ui.screen.library.NeteaseRadioListScreen
import com.maxrave.simpmusic.ui.screen.library.MixForYouScreen
import com.maxrave.simpmusic.ui.screen.other.SearchScreen
import com.maxrave.simpmusic.ui.screen.player.FullscreenPlayer

internal inline fun <reified T : Any> NavGraphBuilder.screen(
    crossinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable<T> { entry ->
        if (getPlatform() == Platform.Android) {
            // Predictive back scales the destination. Its background must move with it.
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                content(entry)
            }
        } else {
            content(entry)
        }
    }
}

@Composable
@ExperimentalMaterial3Api
@ExperimentalFoundationApi
fun AppNavigationGraph(
    innerPadding: PaddingValues,
    navController: NavHostController,
    startDestination: Any = HomeDestination,
    hideNavBar: () -> Unit = { },
    showNavBar: (shouldShowNowPlayingSheet: Boolean) -> Unit = { },
    showNowPlayingSheet: () -> Unit = {},
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    NavHost(
        navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn() + slideInHorizontally { -it }
        },
        exitTransition = {
            fadeOut() + slideOutHorizontally { it }
        },
        popEnterTransition = {
            fadeIn() + slideInHorizontally { -it }
        },
        popExitTransition = {
            fadeOut() + slideOutHorizontally { it }
        },
    ) {
        // Bottom bar destinations
        screen<HomeDestination> {
            // YT 用 YT 的页面,网易用网易的(独立页,上游 HomeScreen 零改动)
            val sharedViewModel: SharedViewModel = koinInject()
            val selectedSource by sharedViewModel.selectedSource.collectAsStateWithLifecycle()
            if (selectedSource == MusicSource.NETEASE.name) {
                NeteaseHomeScreen(
                    onScrolling = onScrolling,
                    navController = navController,
                )
            } else {
                HomeScreen(
                    onScrolling = onScrolling,
                    navController = navController,
                )
            }
        }
        composable<NeteaseTagDestination> { entry ->
            NeteaseTagScreen(
                navController = navController,
                tag = entry.toRoute<NeteaseTagDestination>().tag,
            )
        }
        composable<NeteaseHQDestination> { entry ->
            NeteaseHQScreen(
                navController = navController,
                title = entry.toRoute<NeteaseHQDestination>().title,
            )
        }
        composable<NeteaseToplistDestination> { entry ->
            NeteaseToplistScreen(
                navController = navController,
                title = entry.toRoute<NeteaseToplistDestination>().title,
            )
        }
        composable<NeteaseMvGridDestination> { entry ->
            val data = entry.toRoute<NeteaseMvGridDestination>()
            if (data.source == com.maxrave.simpmusic.viewModel.NeteaseMvGridSource.ARTIST) {
                NeteaseArtistVideosScreen(
                    navController = navController,
                    artistId = data.artistId,
                    artistName = data.artistName,
                )
            } else {
                NeteaseMvGridScreen(
                    navController = navController,
                    source = data.source,
                    artistId = data.artistId,
                    title = data.title,
                )
            }
        }
        composable<NeteaseRadarDestination> { entry ->
            NeteaseRadarScreen(
                navController = navController,
                title = entry.toRoute<NeteaseRadarDestination>().title,
            )
        }
        composable<NeteaseNewAlbumsDestination> { entry ->
            val data = entry.toRoute<NeteaseNewAlbumsDestination>()
            NeteaseNewAlbumsScreen(
                navController = navController,
                title = data.title,
                initialArea = data.area,
            )
        }
        composable<NeteaseRadioListDestination> { entry ->
            val data = entry.toRoute<NeteaseRadioListDestination>()
            NeteaseRadioListScreen(
                navController = navController,
                source = data.source,
                title = data.title,
            )
        }
        screen<SearchDestination> {
            SearchScreen(
                navController = navController,
            )
        }
        screen<LibraryDestination> {
            LibraryScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        // Reachable as a tab while signed in to YouTube (YT mixes) or NetEase (私人FM);
        // 按音源分流,与 HomeDestination 同款
        screen<MixForYouDestination> {
            val sharedViewModel: SharedViewModel = koinInject()
            val selectedSource by sharedViewModel.selectedSource.collectAsStateWithLifecycle()
            if (selectedSource == MusicSource.NETEASE.name) {
                NeteaseMixScreen(
                    onScrolling = onScrolling,
                )
            } else {
                MixForYouScreen(
                    innerPadding = innerPadding,
                    navController = navController,
                    onScrolling = onScrolling,
                )
            }
        }
        // Only reachable as a tab while local tracking is enabled.
        // ForceDarkContent for the same reason as album/playlist/artist: the page background comes
        // from the artwork via toImmersiveBackground(), which always lands dark, so the light
        // theme's dark-on-light text and icons would be unreadable on it.
        screen<AnalyticsDestination> {
            ForceDarkContent {
                AnalyticsScreen(
                    navController = navController,
                    innerPadding = innerPadding,
                )
            }
        }
        // Reached only from the Analytics screen's entry banner, so it inherits that screen's
        // gate on local tracking. ForceDarkContent for a different reason than Analytics: the reel
        // is drawn on its own near-black ground whatever the user's theme is, because it is an
        // event and because every card is also a share image that has to survive leaving the app.
        screen<WrappedDestination> {
            ForceDarkContent {
                WrappedScreen(
                    navController = navController,
                    hideNavBar = hideNavBar,
                    // Deliberately not the fullscreen player's `showNavBar(true)` + open sheet:
                    // leaving the reel goes back to Analytics, and raising the Now Playing sheet
                    // over it would be a screen the user never asked for.
                    showNavBar = { showNavBar(false) },
                )
            }
        }
        screen<FullscreenDestination> {
            ForceDarkContent {
                FullscreenPlayer(
                    navController,
                    hideNavBar = hideNavBar,
                    showNavBar = {
                        showNavBar.invoke(true)
                        showNowPlayingSheet.invoke()
                    },
                )
            }
        }
        // Home screen graph
        homeScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Library screen graph
        libraryScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // List screen graph
        listScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Login screen graph
        loginScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomBar = hideNavBar,
            showBottomBar = {
                showNavBar(false)
            },
        )
    }
}
