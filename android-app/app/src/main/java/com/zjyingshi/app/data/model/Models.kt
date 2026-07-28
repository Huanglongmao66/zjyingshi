package com.zjyingshi.app.data.model

import kotlinx.serialization.Serializable

/** 剧集列表项 */
@Serializable
data class Series(
    val seriesId: Long,
    val title: String,
    val coverUrl: String,
    val region: String? = null,
    val year: Int? = null,
    val rating: Double = 0.0,
    val totalEpisodes: Int = 0
)

/** 集数 */
@Serializable
data class Episode(
    val episodeId: Long,
    val episodeNumber: Int,
    val title: String? = null,
    val duration: Int = 0,
    val videoUrl: String,
    val videoUrlHd: String? = null
)

/** 剧集详情（含集数） */
@Serializable
data class SeriesDetail(
    val seriesId: Long,
    val title: String,
    val coverUrl: String,
    val description: String? = null,
    val region: String? = null,
    val year: Int? = null,
    val rating: Double = 0.0,
    val totalEpisodes: Int = 0,
    val isFavorite: Boolean = false,
    val episodes: List<Episode> = emptyList()
)

/** 分类 */
@Serializable
data class Category(
    val categoryId: Long,
    val name: String,
    val sortOrder: Int = 0
)

/** 首页推荐聚合 */
@Serializable
data class HomeRecommend(
    val hotList: List<Series> = emptyList(),
    val newList: List<Series> = emptyList(),
    val recommendList: List<Series> = emptyList()
)

/** 用户配置 */
@Serializable
data class UserConfigResponse(
    val playSpeed: String = "1.0",
    val defaultQuality: String = "sd",
    val autoPlay: Int = 1,
    val muteDefault: Int = 0
)

/** 用户响应 */
@Serializable
data class UserResponse(
    val userId: Long,
    val deviceId: String,
    val nickname: String? = null,
    val createdAt: String
)

/** 播放历史项 */
@Serializable
data class PlayHistoryItem(
    val historyId: Long,
    val seriesId: Long,
    val episodeId: Long,
    val seriesTitle: String,
    val episodeNumber: Int,
    val coverUrl: String,
    val progressSeconds: Int,
    val durationSeconds: Int,
    val isFinished: Boolean,
    val lastPlayAt: String
)

/** 收藏项 */
@Serializable
data class FavoriteItem(
    val favoriteId: Long,
    val seriesId: Long,
    val title: String,
    val coverUrl: String,
    val totalEpisodes: Int,
    val rating: Double,
    val createdAt: String
)

/** 分页响应 */
@Serializable
data class PageResponse<T>(
    val total: Long = 0,
    val page: Int = 1,
    val size: Int = 20,
    val list: List<T> = emptyList()
)

// ========== 视频源（Spider）数据模型 ==========

/** 视频源分类 */
@Serializable
data class SpiderCategory(
    val typeId: String,
    val typeName: String
)

/** 视频源视频列表项 */
@Serializable
data class SpiderVideo(
    val vodId: String,
    val vodPic: String = "",
    val vodName: String = "",
    val vodRemarks: String = ""
)

/** 视频源详情 */
@Serializable
data class SpiderDetail(
    val vodId: String,
    val vodName: String = "",
    val vodPic: String = "",
    val typeName: String = "",
    val vodContent: String = "",
    val playUrl: String = ""
)

/** 视频源播放地址 */
@Serializable
data class SpiderPlayUrl(
    val playUrl: String = "",
    val referer: String = ""
)
