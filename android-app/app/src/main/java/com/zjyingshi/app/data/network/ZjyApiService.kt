package com.zjyingshi.app.data.network

import com.zjyingshi.app.data.model.*
import kotlinx.serialization.Serializable
import retrofit2.http.*

/**
 * API 服务接口
 * 对应后端全部接口
 */
interface ZjyApiService {

    // ========== 用户模块 ==========

    /** 用户注册 */
    @POST("user/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<UserResponse>

    /** 获取用户配置 */
    @GET("user/config")
    suspend fun getUserConfig(): ApiResponse<UserConfigResponse>

    /** 更新用户配置 */
    @PUT("user/config")
    suspend fun updateUserConfig(@Body request: UserConfigUpdate): ApiResponse<UserConfigResponse>

    // ========== 首页与内容模块 ==========

    /** 首页推荐 */
    @GET("home/recommend")
    suspend fun getHomeRecommend(): ApiResponse<HomeRecommend>

    /** 分类列表 */
    @GET("categories")
    suspend fun getCategories(): ApiResponse<List<Category>>

    /** 按分类查询剧集 */
    @GET("series/category/{categoryId}")
    suspend fun getSeriesByCategory(
        @Path("categoryId") categoryId: Long,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20,
        @Query("sort") sort: String = "newest"
    ): ApiResponse<PageResponse<Series>>

    /** 搜索剧集 */
    @GET("series/search")
    suspend fun searchSeries(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<Series>>

    /** 剧集详情 */
    @GET("series/{seriesId}")
    suspend fun getSeriesDetail(@Path("seriesId") seriesId: Long): ApiResponse<SeriesDetail>

    // ========== 播放历史模块 ==========

    /** 同步播放进度 */
    @POST("history/sync")
    suspend fun syncHistory(@Body request: HistorySyncRequest): ApiResponse<HistorySyncResponse>

    /** 播放历史列表 */
    @GET("history/list")
    suspend fun getHistoryList(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<PlayHistoryItem>>

    /** 删除单条历史 */
    @DELETE("history/{historyId}")
    suspend fun deleteHistory(@Path("historyId") historyId: Long): ApiResponse<Unit>

    /** 批量删除历史 */
    @DELETE("history/batch")
    suspend fun batchDeleteHistory(@Body request: BatchDeleteRequest): ApiResponse<Unit>

    // ========== 收藏模块 ==========

    /** 收藏 */
    @POST("favorite")
    suspend fun addFavorite(@Body request: FavoriteRequest): ApiResponse<Unit>

    /** 取消收藏 */
    @DELETE("favorite/{seriesId}")
    suspend fun removeFavorite(@Path("seriesId") seriesId: Long): ApiResponse<Unit>

    /** 收藏列表 */
    @GET("favorite/list")
    suspend fun getFavoriteList(
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<FavoriteItem>>

    // ========== 下载同步 ==========

    /** 同步下载任务 */
    @POST("download/sync")
    suspend fun syncDownload(@Body request: DownloadSyncRequest): ApiResponse<Unit>

    // ========== 视频源（Spider）模块 ==========

    /** 获取视频源分类列表 */
    @GET("spider/categories")
    suspend fun getSpiderCategories(
        @Query("url") url: String = "https://madou.club"
    ): ApiResponse<List<SpiderCategory>>

    /** 获取视频源分类视频列表 */
    @GET("spider/list")
    suspend fun getSpiderVideoList(
        @Query("url") url: String,
        @Query("page") page: Int = 1
    ): ApiResponse<List<SpiderVideo>>

    /** 获取视频源详情 */
    @GET("spider/detail")
    suspend fun getSpiderDetail(
        @Query("url") url: String
    ): ApiResponse<SpiderDetail>

    /** 获取播放地址 */
    @GET("spider/play")
    suspend fun getSpiderPlayUrl(
        @Query("url") url: String
    ): ApiResponse<SpiderPlayUrl>

    /** 搜索视频源 */
    @GET("spider/search")
    suspend fun searchSpider(
        @Query("keyword") keyword: String,
        @Query("page") page: Int = 1
    ): ApiResponse<List<SpiderVideo>>
}

// ========== 请求体定义 ==========

@Serializable
data class RegisterRequest(val deviceId: String, val nickname: String? = null)

@Serializable
data class UserConfigUpdate(
    val playSpeed: String? = null,
    val defaultQuality: String? = null,
    val autoPlay: Int? = null,
    val muteDefault: Int? = null
)

@Serializable
data class HistorySyncRequest(
    val seriesId: Long,
    val episodeId: Long,
    val progressSeconds: Int,
    val durationSeconds: Int,
    val isFinished: Boolean
)

@Serializable
data class FavoriteRequest(val seriesId: Long)

@Serializable
data class BatchDeleteRequest(val historyIds: List<Long>)

@Serializable
data class DownloadSyncRequest(
    val episodeId: Long,
    val taskStatus: Int,
    val totalBytes: Long,
    val downloadedBytes: Long
)

// ========== 辅助响应体 ==========

@Serializable
data class HistorySyncResponse(val historyId: Long, val lastPlayAt: String)
