package com.maxrave.simpmusic.ui.navigation.destination.list

import kotlinx.serialization.Serializable

/** 云端"已关注"艺人列表页(两侧库页顶区已关注卡入口):按音源拉云端订阅列表 */
@Serializable
data class FollowedArtistsDestination(
    val source: String,
)
