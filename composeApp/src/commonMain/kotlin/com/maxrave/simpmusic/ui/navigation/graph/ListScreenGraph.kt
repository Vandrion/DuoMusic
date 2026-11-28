package com.maxrave.simpmusic.ui.navigation.graph

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.maxrave.simpmusic.ui.navigation.destination.list.AlbumDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.BrowseDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.LocalPlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.MoreAlbumsDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.MoreSongsDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PlaylistDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.PodcastDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.NeteasePodcastCategoryDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.NeteaseRadioDetailDestination
import com.maxrave.simpmusic.ui.screen.library.LocalPlaylistScreen
import com.maxrave.simpmusic.ui.screen.library.NeteasePodcastCategoryScreen
import com.maxrave.simpmusic.ui.screen.library.NeteaseRadioDetailScreen
import com.maxrave.simpmusic.ui.screen.other.AlbumScreen
import com.maxrave.simpmusic.ui.screen.other.ArtistScreen
import com.maxrave.simpmusic.ui.screen.other.BrowseScreen
import com.maxrave.simpmusic.ui.screen.other.MoreAlbumsScreen
import com.maxrave.simpmusic.ui.screen.other.MoreSongsScreen
import com.maxrave.simpmusic.ui.navigation.destination.list.MvListDestination
import com.maxrave.simpmusic.ui.screen.other.MvListScreen
import com.maxrave.simpmusic.ui.screen.other.SimilarSongsScreen
import com.maxrave.simpmusic.ui.screen.other.FollowedArtistsScreen
import com.maxrave.simpmusic.ui.navigation.destination.list.SimilarSongsDestination
import com.maxrave.simpmusic.ui.navigation.destination.list.FollowedArtistsDestination
import com.maxrave.simpmusic.ui.screen.other.PlaylistScreen
import com.maxrave.simpmusic.ui.screen.other.PodcastScreen
import com.maxrave.simpmusic.ui.theme.ForceDarkContent

@ExperimentalMaterial3Api
@ExperimentalFoundationApi
fun NavGraphBuilder.listScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
) {
    composable<AlbumDestination> { entry ->
        val data = entry.toRoute<AlbumDestination>()
        ForceDarkContent {
            AlbumScreen(
                browseId = data.browseId,
                navController = navController,
            )
        }
    }
    composable<ArtistDestination> { entry ->
        val data = entry.toRoute<ArtistDestination>()
        ForceDarkContent {
            ArtistScreen(
                channelId = data.channelId,
                navController = navController,
            )
        }
    }
    composable<LocalPlaylistDestination> { entry ->
        val data = entry.toRoute<LocalPlaylistDestination>()
        ForceDarkContent {
            LocalPlaylistScreen(
                id = data.id,
                navController = navController,
            )
        }
    }
    composable<MoreAlbumsDestination> { entry ->
        val data = entry.toRoute<MoreAlbumsDestination>()
        MoreAlbumsScreen(
            innerPadding = innerPadding,
            navController = navController,
            type = data.type,
            id = data.id,
        )
    }
    composable<MoreSongsDestination> { entry ->
        val data = entry.toRoute<MoreSongsDestination>()
        MoreSongsScreen(
            innerPadding = innerPadding,
            navController = navController,
            id = data.artistId,
            artistName = data.artistName,
        )
    }
    composable<MvListDestination> {
        MvListScreen(
            innerPadding = innerPadding,
            navController = navController,
        )
    }
    composable<SimilarSongsDestination> { entry ->
        val data = entry.toRoute<SimilarSongsDestination>()
        SimilarSongsScreen(
            innerPadding = innerPadding,
            navController = navController,
            id = data.songId,
            songTitle = data.songTitle,
        )
    }
    composable<FollowedArtistsDestination> { entry ->
        val data = entry.toRoute<FollowedArtistsDestination>()
        FollowedArtistsScreen(
            innerPadding = innerPadding,
            navController = navController,
            source = data.source,
        )
    }

    composable<NeteaseRadioDetailDestination> { entry ->
        val data = entry.toRoute<NeteaseRadioDetailDestination>()
        NeteaseRadioDetailScreen(
            innerPadding = innerPadding,
            navController = navController,
            radioId = data.radioId,
            radioName = data.radioName,
        )
    }
    composable<NeteasePodcastCategoryDestination> { entry ->
        val data = entry.toRoute<NeteasePodcastCategoryDestination>()
        NeteasePodcastCategoryScreen(
            innerPadding = innerPadding,
            navController = navController,
            categoryId = data.categoryId,
            categoryName = data.categoryName,
        )
    }
    composable<BrowseDestination> { entry ->
        val data = entry.toRoute<BrowseDestination>()
        BrowseScreen(
            innerPadding = innerPadding,
            navController = navController,
            browseId = data.browseId,
            params = data.params,
            title = data.title,
        )
    }
    composable<PlaylistDestination> { entry ->
        val data = entry.toRoute<PlaylistDestination>()
        ForceDarkContent {
            PlaylistScreen(
                playlistId = data.playlistId,
                isYourYouTubePlaylist = data.isYourYouTubePlaylist,
                navController = navController,
            )
        }
    }
    composable<PodcastDestination> { entry ->
        val data = entry.toRoute<PodcastDestination>()
        ForceDarkContent {
            PodcastScreen(
                podcastId = data.podcastId,
                navController = navController,
            )
        }
    }
}