package com.zjyingshi.server.config

/**
 * Redis Key 常量与过期时间定义
 */
object RedisKeyConfig {
    /** 全局前缀 */
    const val PREFIX = "zjy"
    /** 首页热门 */
    const val HOME_HOT = "zjy:home:hot"
    /** 首页最新 */
    const val HOME_NEW = "zjy:home:new"
    /** 首页推荐 */
    const val HOME_RECOMMEND = "zjy:home:recommend"
    /** 分类缓存前缀 */
    const val CATEGORY_PREFIX = "zjy:category:"
    /** 剧集详情缓存前缀 */
    const val SERIES_PREFIX = "zjy:series:"
    /** 搜索缓存前缀 */
    const val SEARCH_PREFIX = "zjy:search:"
    /** 用户配置缓存前缀 */
    const val USER_CONFIG_PREFIX = "zjy:user:config:"

    /** 首页缓存过期时间（秒）：10分钟 */
    const val EXPIRE_HOME = 600L
    /** 分类缓存过期时间（秒）：15分钟 */
    const val EXPIRE_CATEGORY = 900L
    /** 剧集详情缓存过期时间（秒）：30分钟 */
    const val EXPIRE_SERIES = 1800L
    /** 搜索缓存过期时间（秒）：5分钟 */
    const val EXPIRE_SEARCH = 300L

    /**
     * 构建分类缓存Key
     */
    fun categoryKey(categoryId: Long, page: Int, size: Int, sort: String): String =
        "$CATEGORY_PREFIX$categoryId:$page:$size:$sort"

    /**
     * 构建剧集详情缓存Key
     */
    fun seriesKey(seriesId: Long): String = "$SERIES_PREFIX$seriesId"

    /**
     * 构建搜索缓存Key
     */
    fun searchKey(keyword: String, page: Int, size: Int): String =
        "$SEARCH_PREFIX$keyword:$page:$size"

    /**
     * 构建用户配置缓存Key
     */
    fun userConfigKey(userId: Long): String = "$USER_CONFIG_PREFIX$userId"
}
