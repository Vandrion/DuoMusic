package com.maxrave.simpmusic.di

import com.maxrave.simpmusic.viewModel.AlbumViewModel
import com.maxrave.simpmusic.utils.VersionManager
import com.maxrave.simpmusic.viewModel.AnalyticsViewModel
import com.maxrave.simpmusic.viewModel.BlockedContentViewModel
import com.maxrave.simpmusic.viewModel.ListenTogetherSettingsViewModel
import com.maxrave.simpmusic.viewModel.ListenTogetherViewModel
import com.maxrave.simpmusic.viewModel.ArtistViewModel
import com.maxrave.simpmusic.viewModel.BrowseViewModel
import com.maxrave.simpmusic.viewModel.BrowserLoginViewModel
import com.maxrave.simpmusic.viewModel.CommentsViewModel
import com.maxrave.simpmusic.viewModel.FindLyricsViewModel
import com.maxrave.simpmusic.viewModel.LyricsSourcesViewModel
import com.maxrave.simpmusic.viewModel.RadioBuilderViewModel
import com.maxrave.simpmusic.viewModel.RecognitionHistoryViewModel
import com.maxrave.simpmusic.viewModel.SoundCloudPlayerViewModel
import com.maxrave.simpmusic.viewModel.HomeViewModel
import com.maxrave.simpmusic.viewModel.LibraryDynamicPlaylistViewModel
import com.maxrave.simpmusic.viewModel.LibraryMutationBus
import com.maxrave.simpmusic.viewModel.LibrarySidebarViewModel
import com.maxrave.simpmusic.viewModel.LibraryViewModel
import com.maxrave.simpmusic.viewModel.LocalPlaylistViewModel
import com.maxrave.simpmusic.viewModel.LibrarySyncHostViewModel
import com.maxrave.simpmusic.viewModel.LibrarySyncPhoneViewModel
import com.maxrave.simpmusic.viewModel.LogInViewModel
import com.maxrave.simpmusic.viewModel.LoginSyncHostViewModel
import com.maxrave.simpmusic.viewModel.LoginSyncSenderViewModel
import com.maxrave.simpmusic.viewModel.NeteaseHomeViewModel
import com.maxrave.simpmusic.viewModel.NeteaseLoginViewModel
import com.maxrave.simpmusic.viewModel.NeteaseMixViewModel
import com.maxrave.simpmusic.viewModel.NeteasePodcastCategoryViewModel
import com.maxrave.simpmusic.viewModel.NeteasePodcastViewModel
import com.maxrave.simpmusic.viewModel.NeteaseRadioDetailViewModel
import com.maxrave.simpmusic.viewModel.NeteaseHqViewModel
import com.maxrave.simpmusic.viewModel.NeteaseNewAlbumsViewModel
import com.maxrave.simpmusic.viewModel.NeteaseTagViewModel
import com.maxrave.simpmusic.viewModel.NeteaseToplistViewModel
import com.maxrave.simpmusic.viewModel.NeteaseMvViewModel
import com.maxrave.simpmusic.viewModel.NeteaseRadarViewModel
import com.maxrave.simpmusic.viewModel.NeteaseRadioListViewModel
import com.maxrave.simpmusic.viewModel.MoodViewModel
import com.maxrave.simpmusic.viewModel.MoreAlbumsViewModel
import com.maxrave.simpmusic.viewModel.MoreSongsViewModel
import com.maxrave.simpmusic.viewModel.MvListViewModel
import com.maxrave.simpmusic.viewModel.SimilarSongsViewModel
import com.maxrave.simpmusic.viewModel.FollowedArtistsViewModel
import com.maxrave.simpmusic.viewModel.NotificationViewModel
import com.maxrave.simpmusic.viewModel.NowPlayingBottomSheetViewModel
import com.maxrave.simpmusic.viewModel.PlaylistViewModel
import com.maxrave.simpmusic.viewModel.PodcastViewModel
import com.maxrave.simpmusic.viewModel.SearchViewModel
import com.maxrave.simpmusic.viewModel.AutoEqViewModel
import com.maxrave.simpmusic.viewModel.SettingsViewModel
import com.maxrave.simpmusic.viewModel.SharedViewModel
import com.maxrave.simpmusic.viewModel.SongSelectionViewModel
import com.maxrave.simpmusic.viewModel.TasteViewModel
import com.maxrave.simpmusic.viewModel.WrappedViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import com.maxrave.simpmusic.viewModel.MediaQualityViewModel

val viewModelModule =
    module {
        // 库页本地回写事件总线:子页写操作成功 → 库页原地更新(不做返回网络刷新)
        single { LibraryMutationBus() }
        single {
            SharedViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        single {
            SearchViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            SongSelectionViewModel(
                get(),
                get(),
            )
        }
        // Only one of these resolves on a given platform: Desktop binds the host repository, Android the
        // sender. Koin resolves dependencies when a ViewModel is created, not when it is declared.
        viewModel { LoginSyncHostViewModel(get()) }
        viewModel { LoginSyncSenderViewModel(get(), get()) }
        viewModel { LibrarySyncHostViewModel(get()) }
        viewModel { LibrarySyncPhoneViewModel(get()) }
        viewModel { BrowserLoginViewModel(get()) }
        viewModel { CommentsViewModel(get(), get()) }
        viewModel { LyricsSourcesViewModel(get()) }
        viewModel { BlockedContentViewModel(get(), get()) }
        viewModel { RecognitionHistoryViewModel(get()) }
        viewModel { FindLyricsViewModel(get(), get()) }
        viewModel { SoundCloudPlayerViewModel(get()) }
        viewModel {
            NowPlayingBottomSheetViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryDynamicPlaylistViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            AlbumViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            HomeViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            AutoEqViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            SettingsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ArtistViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            PlaylistViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LogInViewModel(
                get(),
            )
        }
        viewModel {
            NeteaseLoginViewModel(
                get(),
                get(),
            )
        }
        // single 而非 viewModel:{}——koinViewModel() 会把实例 scope 到导航栈条目,
        // 底栏 tab 每次切走再回来都重建 VM,整页行/分区全部回 Loading 占位重拉
        // (就是"切个 tab 回来满屏转圈"的根因)。single 让 tab 往返零重拉,兑现
        // "tab 切换往返靠 VM 状态"的设计;进程重启自然重来。
        single {
            NeteaseHomeViewModel(
                get(),
            )
        }
        viewModel {
            NeteaseTagViewModel(
                get(),
            )
        }
        viewModel {
            NeteaseHqViewModel(
                get(),
            )
        }
        viewModel {
            NeteaseToplistViewModel(
                get(),
            )
        }
        viewModel {
            NeteaseNewAlbumsViewModel(
                get(),
            )
        }
        // MV/私人雷达/播客电台列表二级页:各自 backstack entry 私有(entry-scoped,参数经 load() 注入)
        viewModel {
            NeteaseMvViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            NeteaseRadarViewModel(
                get(),
            )
        }
        viewModel {
            NeteaseRadioListViewModel(
                get(),
            )
        }
        single {
            NeteaseMixViewModel(
                get(),
            )
        }
        // 网易云播客 chip 页:single——tab 往返零重拉(NeteaseHome/Mix 同款理由)
        single {
            NeteasePodcastViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            NeteaseRadioDetailViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            NeteasePodcastCategoryViewModel(
                get(),
            )
        }
        viewModel {
            PodcastViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            MoreAlbumsViewModel(
                get(),
            )
        }
        viewModel {
            MoreSongsViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            SimilarSongsViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            FollowedArtistsViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            MvListViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            BrowseViewModel(
                get(),
            )
        }
        viewModel {
            RadioBuilderViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibrarySidebarViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LocalPlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            NotificationViewModel(
                get(),
            )
        }
        viewModel {
            MoodViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            AnalyticsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            WrappedViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            TasteViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ListenTogetherSettingsViewModel(get())
        }
        viewModel {
            MediaQualityViewModel(get())
        }
        viewModel {
            ListenTogetherViewModel(
                repository = get(),
                dataStore = get(),
                bridge = get(),
            )
        }

    }
