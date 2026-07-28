package com.zjyingshi.app.ui.navigation

/**
 * 页面路由定义
 */
object ScreenRoute {
    /** 首页 */
    const val HOME = "home"
    /** 分类 */
    const val CATEGORY = "category"
    /** 我的 */
    const val PROFILE = "profile"
    /** 搜索 */
    const val SEARCH = "search"
    /** 剧集详情 */
    const val SERIES_DETAIL = "series_detail/{seriesId}"
    /** 播放页 */
    const val PLAYER = "player/{episodeId}"
    /** 设置 */
    const val SETTINGS = "settings"
    /** 下载管理 */
    const val DOWNLOADS = "downloads"
    /** 播放历史 */
    const val HISTORY = "history"
    /** 收藏列表 */
    const val FAVORITES = "favorites"

    fun seriesDetail(seriesId: Long) = "series_detail/$seriesId"
    fun player(episodeId: Long) = "player/$episodeId"
}
