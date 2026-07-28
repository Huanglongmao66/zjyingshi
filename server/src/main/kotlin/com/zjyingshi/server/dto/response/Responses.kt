package com.zjyingshi.server.dto.response

import java.time.LocalDateTime

/**
 * 用户响应
 */
data class UserResponse(
    val userId: Long,
    val deviceId: String,
    val nickname: String?,
    val createdAt: LocalDateTime
)

/**
 * 用户配置响应
 */
data class UserConfigResponse(
    val playSpeed: String,
    val defaultQuality: String,
    val autoPlay: Int,
    val muteDefault: Int
)

/**
 * 分类响应
 */
data class CategoryResponse(
    val categoryId: Long,
    val name: String,
    val sortOrder: Int
)

/**
 * 剧集列表项响应
 */
data class SeriesResponse(
    val seriesId: Long,
    val title: String,
    val coverUrl: String,
    val region: String?,
    val year: Int?,
    val rating: Double,
    val totalEpisodes: Int
)

/**
 * 集数响应
 */
data class EpisodeResponse(
    val episodeId: Long,
    val episodeNumber: Int,
    val title: String?,
    val duration: Int,
    val videoUrl: String,
    val videoUrlHd: String?
)

/**
 * 剧集详情响应（含集数列表）
 */
data class SeriesDetailResponse(
    val seriesId: Long,
    val title: String,
    val coverUrl: String,
    val description: String?,
    val region: String?,
    val year: Int?,
    val rating: Double,
    val totalEpisodes: Int,
    val isFavorite: Boolean,
    val episodes: List<EpisodeResponse>
)

/**
 * 播放历史响应
 */
data class PlayHistoryResponse(
    val historyId: Long,
    val seriesId: Long,
    val episodeId: Long,
    val seriesTitle: String,
    val episodeNumber: Int,
    val coverUrl: String,
    val progressSeconds: Int,
    val durationSeconds: Int,
    val isFinished: Boolean,
    val lastPlayAt: LocalDateTime
)

/**
 * 收藏响应
 */
data class FavoriteResponse(
    val favoriteId: Long,
    val seriesId: Long,
    val title: String,
    val coverUrl: String,
    val totalEpisodes: Int,
    val rating: Double,
    val createdAt: LocalDateTime
)

/**
 * 首页推荐聚合响应
 */
data class HomeRecommendResponse(
    val hotList: List<SeriesResponse>,
    val newList: List<SeriesResponse>,
    val recommendList: List<SeriesResponse>
)

/**
 * 分页响应
 */
data class PageResponse<T>(
    val total: Long,
    val page: Int,
    val size: Int,
    val list: List<T>
)

/**
 * 播放进度同步响应
 */
data class PlayHistorySyncResponse(
    val historyId: Long,
    val lastPlayAt: LocalDateTime
)
