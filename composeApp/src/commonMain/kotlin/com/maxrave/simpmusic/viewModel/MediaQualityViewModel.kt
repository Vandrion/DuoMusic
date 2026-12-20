package com.maxrave.simpmusic.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maxrave.common.QUALITY
import com.maxrave.common.VIDEO_QUALITY
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.domain.manager.DataStoreManager.Values.FALSE
import com.maxrave.domain.manager.DataStoreManager.Values.TRUE
import com.maxrave.domain.manager.NetworkPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The Media quality page, as a matrix: audio per source (YouTube Music, NetEase) for Wi-Fi and
 * mobile data; video for Wi-Fi, mobile data and downloads, one setting shared by YouTube videos and
 * NetEase MVs; the download audio tier, shared by both sources; and smaller artwork on mobile data.
 * The Wi-Fi and download settings keep the keys they always had; the mobile-data ones are empty for
 * "Same as Wi-Fi".
 */
class MediaQualityViewModel(
    private val dataStoreManager: DataStoreManager,
) : ViewModel() {
    /** YouTube audio on Wi-Fi, a `QUALITY` label. */
    private val _audio = MutableStateFlow(QUALITY.items.first().toString())
    val audio: StateFlow<String> = _audio

    /** YouTube audio on mobile data; empty for "Same as Wi-Fi". */
    private val _audioMobile = MutableStateFlow("")
    val audioMobile: StateFlow<String> = _audioMobile

    /** NetEase audio on Wi-Fi, a `NeteaseQuality` name. */
    private val _neteaseAudio = MutableStateFlow("EXHIGH")
    val neteaseAudio: StateFlow<String> = _neteaseAudio

    /** NetEase audio on mobile data; empty for "Same as Wi-Fi". */
    private val _neteaseAudioMobile = MutableStateFlow("")
    val neteaseAudioMobile: StateFlow<String> = _neteaseAudioMobile

    /** Signed in to NetEase. The page has a NetEase row only then, as Settings gates its NetEase items. */
    private val _neteaseLoggedIn = MutableStateFlow(false)
    val neteaseLoggedIn: StateFlow<Boolean> = _neteaseLoggedIn

    /** The download audio tier for both sources, a `NeteaseQuality` name. */
    private val _audioDownload = MutableStateFlow("EXHIGH")
    val audioDownload: StateFlow<String> = _audioDownload

    /** Video on Wi-Fi, a `VIDEO_QUALITY` label. */
    private val _video = MutableStateFlow(VIDEO_QUALITY.items[1].toString())
    val video: StateFlow<String> = _video

    /** Video on mobile data; empty for "Same as Wi-Fi". */
    private val _videoMobile = MutableStateFlow("")
    val videoMobile: StateFlow<String> = _videoMobile

    /** Video for downloads, a `VIDEO_QUALITY` label. */
    private val _videoDownload = MutableStateFlow(VIDEO_QUALITY.items[1].toString())
    val videoDownload: StateFlow<String> = _videoDownload

    private val _smallerArtwork = MutableStateFlow(false)
    val smallerArtwork: StateFlow<Boolean> = _smallerArtwork

    init {
        viewModelScope.launch { dataStoreManager.quality.collect { _audio.value = QUALITY.normalize(it) } }
        viewModelScope.launch {
            dataStoreManager.getString(NetworkPrefs.MOBILE_QUALITY).collect {
                _audioMobile.value = it?.takeIf { label -> label.isNotEmpty() }?.let(QUALITY::normalize).orEmpty()
            }
        }
        viewModelScope.launch { dataStoreManager.neteaseQuality.collect { _neteaseAudio.value = it } }
        viewModelScope.launch {
            dataStoreManager.getString(NetworkPrefs.NETEASE_MOBILE_QUALITY).collect { _neteaseAudioMobile.value = it.orEmpty() }
        }
        viewModelScope.launch {
            dataStoreManager.neteaseCookie
                .map { it.isNotEmpty() }
                .distinctUntilChanged()
                .collect { _neteaseLoggedIn.value = it }
        }
        viewModelScope.launch { dataStoreManager.audioDownloadQuality.collect { _audioDownload.value = it } }
        viewModelScope.launch { dataStoreManager.videoQuality.collect { _video.value = it } }
        viewModelScope.launch { dataStoreManager.videoDownloadQuality.collect { _videoDownload.value = it } }
        viewModelScope.launch { dataStoreManager.getString(NetworkPrefs.MOBILE_VIDEO_QUALITY).collect { _videoMobile.value = it.orEmpty() } }
        viewModelScope.launch { dataStoreManager.getString(NetworkPrefs.SMALLER_ARTWORK_MOBILE).collect { _smallerArtwork.value = it == TRUE } }
    }

    fun setAudio(label: String) {
        viewModelScope.launch { dataStoreManager.setQuality(label) }
    }

    /** A `QUALITY` label, or empty for "Same as Wi-Fi". */
    fun setAudioMobile(label: String) {
        viewModelScope.launch { dataStoreManager.putString(NetworkPrefs.MOBILE_QUALITY, label) }
    }

    /** A `NeteaseQuality` name. */
    fun setNeteaseAudio(level: String) {
        viewModelScope.launch { dataStoreManager.setNeteaseQuality(level) }
    }

    /** A `NeteaseQuality` name, or empty for "Same as Wi-Fi". */
    fun setNeteaseAudioMobile(level: String) {
        viewModelScope.launch { dataStoreManager.putString(NetworkPrefs.NETEASE_MOBILE_QUALITY, level) }
    }

    fun setAudioDownload(label: String) {
        viewModelScope.launch { dataStoreManager.setAudioDownloadQuality(label) }
    }

    fun setVideo(label: String) {
        if (!VIDEO_QUALITY.items.any { it.toString() == label }) return
        viewModelScope.launch { dataStoreManager.setVideoQuality(label) }
    }

    /** A `VIDEO_QUALITY` label, or empty for "Same as Wi-Fi". */
    fun setVideoMobile(label: String) {
        viewModelScope.launch { dataStoreManager.putString(NetworkPrefs.MOBILE_VIDEO_QUALITY, label) }
    }

    fun setVideoDownload(label: String) {
        if (!VIDEO_QUALITY.items.any { it.toString() == label }) return
        viewModelScope.launch { dataStoreManager.setVideoDownloadQuality(label) }
    }

    fun setSmallerArtwork(enabled: Boolean) {
        viewModelScope.launch { dataStoreManager.putString(NetworkPrefs.SMALLER_ARTWORK_MOBILE, if (enabled) TRUE else FALSE) }
    }
}
