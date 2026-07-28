package com.zjyingshi.app.repository

import com.zjyingshi.app.data.database.dao.PlayHistoryDao
import com.zjyingshi.app.data.database.entity.PlayHistoryEntity
import com.zjyingshi.app.data.model.PageResponse
import com.zjyingshi.app.data.model.PlayHistoryItem
import com.zjyingshi.app.data.network.ApiResponse
import com.zjyingshi.app.data.network.HistorySyncRequest
import com.zjyingshi.app.data.network.HistorySyncResponse
import com.zjyingshi.app.data.network.ZjyApiService
import com.zjyingshi.app.data.network.BatchDeleteRequest
import com.zjyingshi.app.data.datastore.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 播放历史仓库
 */
@Singleton
class PlayHistoryRepository @Inject constructor(
    private val api: ZjyApiService,
    private val dao: PlayHistoryDao,
    private val prefs: UserPreferences
) {
    /** 同步进度到后端 */
    suspend fun syncProgress(
        seriesId: Long, episodeId: Long, progressSeconds: Int,
        durationSeconds: Int, isFinished: Boolean
    ): ApiResponse<HistorySyncResponse> {
        val request = HistorySyncRequest(seriesId, episodeId, progressSeconds, durationSeconds, isFinished)
        return api.syncHistory(request)
    }

    /** 获取播放历史列表 */
    suspend fun getHistoryList(page: Int = 1, size: Int = 20): ApiResponse<PageResponse<PlayHistoryItem>> =
        api.getHistoryList(page, size)

    /** 删除单条 */
    suspend fun deleteHistory(historyId: Long): ApiResponse<Unit> = api.deleteHistory(historyId)

    /** 批量删除 */
    suspend fun batchDelete(ids: List<Long>): ApiResponse<Unit> = api.batchDeleteHistory(BatchDeleteRequest(ids))

    /** 本地保存播放历史 */
    suspend fun saveLocalHistory(
        seriesId: Long, episodeId: Long, seriesTitle: String, episodeNumber: Int,
        coverUrl: String, progressSeconds: Int, durationSeconds: Int, isFinished: Boolean
    ) {
        val userId = prefs.userId.let { flow ->
            var uid = 0L
            flow.collect { uid = it ?: 0L; return@collect }
            uid
        }
        dao.upsert(PlayHistoryEntity(
            userId = userId, seriesId = seriesId, episodeId = episodeId,
            seriesTitle = seriesTitle, episodeNumber = episodeNumber,
            coverUrl = coverUrl, progressSeconds = progressSeconds,
            durationSeconds = durationSeconds, isFinished = isFinished,
            lastPlayAt = System.currentTimeMillis()
        ))
    }

    /** 观察本地播放历史 */
    fun observeLocalHistory(userId: Long): Flow<List<PlayHistoryEntity>> = dao.observeAll(userId)
}
