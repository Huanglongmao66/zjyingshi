package com.zjyingshi.app.repository

import com.zjyingshi.app.data.database.dao.FavoriteDao
import com.zjyingshi.app.data.database.entity.FavoriteEntity
import com.zjyingshi.app.data.model.FavoriteItem
import com.zjyingshi.app.data.model.PageResponse
import com.zjyingshi.app.data.network.ApiResponse
import com.zjyingshi.app.data.network.FavoriteRequest
import com.zjyingshi.app.data.network.ZjyApiService
import com.zjyingshi.app.data.datastore.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 收藏仓库
 */
@Singleton
class FavoriteRepository @Inject constructor(
    private val api: ZjyApiService,
    private val dao: FavoriteDao,
    private val prefs: UserPreferences
) {
    /** 收藏剧集 */
    suspend fun addFavorite(seriesId: Long): ApiResponse<Unit> =
        api.addFavorite(FavoriteRequest(seriesId))

    /** 取消收藏 */
    suspend fun removeFavorite(seriesId: Long): ApiResponse<Unit> =
        api.removeFavorite(seriesId)

    /** 获取收藏列表 */
    suspend fun getFavoriteList(page: Int = 1, size: Int = 20): ApiResponse<PageResponse<FavoriteItem>> =
        api.getFavoriteList(page, size)

    /** 检查是否已收藏 */
    suspend fun isFavorite(seriesId: Long): Boolean {
        val userId = prefs.userId.let { flow ->
            var uid = 0L
            flow.collect { uid = it ?: 0L; return@collect }
            uid
        }
        return dao.isFavorite(userId, seriesId) > 0
    }

    /** 本地保存收藏 */
    suspend fun saveLocalFavorite(
        seriesId: Long, title: String, coverUrl: String, totalEpisodes: Int, rating: Double
    ) {
        val userId = prefs.userId.let { flow ->
            var uid = 0L
            flow.collect { uid = it ?: 0L; return@collect }
            uid
        }
        dao.insert(FavoriteEntity(
            userId = userId, seriesId = seriesId, title = title,
            coverUrl = coverUrl, totalEpisodes = totalEpisodes,
            rating = rating, createdAt = System.currentTimeMillis()
        ))
    }

    /** 观察本地收藏 */
    fun observeLocalFavorites(userId: Long): Flow<List<FavoriteEntity>> = dao.observeAll(userId)
}
