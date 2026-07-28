package com.zjyingshi.app.ui.navigation

import android.net.Uri

/**
 * 页面路由定义
 */
object ScreenRoute {
    const val HOME = "home"
    const val CATEGORY = "category"
    const val PROFILE = "profile"
    const val SEARCH = "search"
    const val SERIES_DETAIL = "series_detail/{seriesId}"
    const val PLAYER = "player/{seriesId}/{episodeId}"
    const val SETTINGS = "settings"
    const val DOWNLOADS = "downloads"
    const val HISTORY = "history"
    const val FAVORITES = "favorites"
    const val SPIDER = "spider"
    const val SPIDER_PLAYER = "spider_player/{videoUrl}/{title}"

    fun seriesDetail(seriesId: Long) = "series_detail/$seriesId"
    fun player(seriesId: Long, episodeId: Long) = "player/$seriesId/$episodeId"
    fun spiderPlayer(videoUrl: String, title: String) = "spider_player/${Uri.encode(videoUrl)}/${Uri.encode(title)}"
}
