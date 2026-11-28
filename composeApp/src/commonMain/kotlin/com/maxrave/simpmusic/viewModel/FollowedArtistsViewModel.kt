package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.data.repository.NeteaseRepositoryImpl
import com.maxrave.domain.repository.ArtistRepository
import com.maxrave.logger.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 云端"已关注"艺人列表页的行(统一双源形状) */
data class FollowedArtistRow(
    val id: String,
    val name: String,
    val imageUrl: String?,
)

sealed interface FollowedArtistsUIState {
    data object Loading : FollowedArtistsUIState

    data class Success(
        val rows: List<FollowedArtistRow>,
    ) : FollowedArtistsUIState

    data class Error(
        val message: String?,
    ) : FollowedArtistsUIState
}

/**
 * 云端"已关注"艺人列表(两侧库页顶区已关注卡的落地页):网易=/artist/sublist 一次全量,
 * YT=getLibraryArtists(repo 内已翻完 continuation)。均一次性加载,无近底分页——
 * 关注量级几十个,整页一屏数据。
 */
class FollowedArtistsViewModel(
    private val neteaseRepository: NeteaseRepositoryImpl,
    private val artistRepository: ArtistRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<FollowedArtistsUIState>(FollowedArtistsUIState.Loading)
    val uiState: StateFlow<FollowedArtistsUIState> get() = _uiState.asStateFlow()

    fun load(source: String) {
        _uiState.value = FollowedArtistsUIState.Loading
        viewModelScope.launch {
            when (source) {
                SOURCE_NETEASE -> {
                    neteaseRepository.getSubscribedArtists().fold(
                        onSuccess = { list ->
                            _uiState.value =
                                FollowedArtistsUIState.Success(
                                    list.map { FollowedArtistRow(it.browseId, it.artist, it.thumbnails.lastOrNull()?.url) },
                                )
                        },
                        onFailure = {
                            Logger.w("FollowedArtists", "netease subscribed artists error: ${it.message}")
                            _uiState.value = FollowedArtistsUIState.Error(it.message)
                        },
                    )
                }

                else -> {
                    artistRepository.getYouTubeLibraryArtists().collect { artists ->
                        if (artists != null) {
                            _uiState.value =
                                FollowedArtistsUIState.Success(
                                    artists.map { FollowedArtistRow(it.channelId, it.name, it.thumbnails) },
                                )
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val SOURCE_NETEASE = "NETEASE"
        const val SOURCE_YOUTUBE = "YOUTUBE"
    }
}
