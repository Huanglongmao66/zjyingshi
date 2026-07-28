package com.zjyingshi.app.ui.navigation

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

    fun seriesDetail(seriesId: Long) = "series_detail/$seriesId"
    fun player(seriesId: Long, episodeId: Long) = "player/$seriesId/$episodeId"
}
