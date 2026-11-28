package com.maxrave.simpmusic.ui.screen.other

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.maxrave.simpmusic.expect.ui.DesktopMiniPlayerClearance
import com.maxrave.simpmusic.expect.ui.VerticalScrollBar
import dev.chrisbanes.haze.blur.hazeBlur
import com.maxrave.simpmusic.extension.ultraThinBarStyle
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.maxrave.simpmusic.ui.component.CenterLoadingBox
import com.maxrave.simpmusic.ui.component.EndOfPage
import com.maxrave.simpmusic.ui.component.RippleIconButton
import com.maxrave.simpmusic.ui.icon.ArrowBackIosNew
import com.maxrave.simpmusic.ui.icon.SimpIcons
import com.maxrave.simpmusic.ui.navigation.destination.list.ArtistDestination
import com.maxrave.simpmusic.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.maxrave.simpmusic.viewModel.FollowedArtistsUIState
import com.maxrave.simpmusic.viewModel.FollowedArtistsViewModel
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.error
import simpmusic.composeapp.generated.resources.followed

/**
 * 云端"已关注"艺人列表页(两侧库页顶区已关注卡的落地页):圆头像行,点击进艺人页。
 * 数据源按路由 source 分流(网易 /artist/sublist 全量 / YT getLibraryArtists 全量),
 * MoreAlbums 同款骨架(玻璃标题栏+列表+页尾+滚动条)。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowedArtistsScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    source: String,
    viewModel: FollowedArtistsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hazeState = rememberHazeState()
    val listState = rememberLazyListState()

    LaunchedEffect(source) {
        viewModel.load(source)
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .hazeBlur(HazeInput.Sources(hazeState), ultraThinBarStyle()),
                title = {
                    Text(
                        text = stringResource(Res.string.followed),
                        style = typo().titleMedium,
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    Box(Modifier.padding(horizontal = 5.dp)) {
                        RippleIconButton(
                            SimpIcons.ArrowBackIosNew,
                            Modifier.size(32.dp),
                            true,
                            tint = MaterialTheme.colorScheme.onSurface,
                        ) {
                            navController.navigateUp()
                        }
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        Color.Transparent,
                        Color.Unspecified,
                        Color.Unspecified,
                        Color.Unspecified,
                        Color.Unspecified,
                    ),
            )
            HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 0.5.dp)
            when (val state = uiState) {
                is FollowedArtistsUIState.Loading -> {
                    CenterLoadingBox(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(15.dp),
                    )
                }

                is FollowedArtistsUIState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = state.message ?: stringResource(Res.string.error),
                            style = typo().bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                is FollowedArtistsUIState.Success -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().hazeSource(hazeState),
                        contentPadding = PaddingValues(bottom = 0.dp),
                    ) {
                        items(state.rows.size) { index ->
                            val row = state.rows[index]
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            navController.navigate(ArtistDestination(row.id))
                                        }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AsyncImage(
                                    model =
                                        ImageRequest
                                            .Builder(LocalPlatformContext.current)
                                            .data(row.imageUrl)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .diskCacheKey(row.imageUrl)
                                            .crossfade(550)
                                            .build(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier =
                                        Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                )
                                Text(
                                    text = row.name,
                                    style = typo().bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = 12.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        item(key = "followed_end") {
                            EndOfPage()
                        }
                    }
                    VerticalScrollBar(
                        scrollState = listState,
                        modifier = Modifier.padding(top = innerPadding.calculateTopPadding() + 64.dp, bottom = DesktopMiniPlayerClearance),
                    )
                }
            }
        }
    }
}
