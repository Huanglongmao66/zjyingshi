package com.zjyingshi.app.repository

import com.zjyingshi.app.data.database.dao.DownloadTaskDao
import com.zjyingshi.app.data.database.entity.DownloadTaskEntity
import com.zjyingshi.app.data.network.ApiResponse
import com.zjyingshi.app.data.network.DownloadSyncRequest
import com.zjyingshi.app.data.network.ZjyApiService
import com.zjyingshi.app.data.datastore.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 下载仓库
 */
@Singleton
class DownloadRepository @Inject constructor(
    private val api: ZjyApiService,
    private val dao: DownloadTaskDao,
    private val prefs: UserPreferences
) {
    /** 同步下载任务到后端 */
    suspend fun syncDownload(
        episodeId: Long, taskStatus: Int, totalBytes: Long, downloadedBytes: Long
    ): ApiResponse<Unit> = api.syncDownload(DownloadSyncRequest(episodeId, taskStatus, totalBytes, downloadedBytes))

    /** 本地保存下载任务 */
    suspend fun saveLocalTask(
        seriesId: Long, episodeId: Long, seriesTitle: String, episodeNumber: Int,
        taskStatus: Int, totalBytes: Long, downloadedBytes: Long
    ) {
        val userId = prefs.userId.let { flow ->
            var uid = 0L
            flow.collect { uid = it ?: 0L; return@collect }
            uid
        }
        dao.upsert(DownloadTaskEntity(
            userId = userId, seriesId = seriesId, episodeId = episodeId,
            seriesTitle = seriesTitle, episodeNumber = episodeNumber,
            taskStatus = taskStatus, localPath = null,
            totalBytes = totalBytes, downloadedBytes = downloadedBytes,
            createdAt = System.currentTimeMillis()
        ))
    }

    /** 更新任务状态 */
    suspend fun updateTaskStatus(taskId: Long, status: Int) = dao.updateStatus(taskId, status)

    /** 删除任务 */
    suspend fun deleteTask(taskId: Long) = dao.deleteById(taskId)

    /** 观察本地下载任务 */
    fun observeLocalTasks(userId: Long): Flow<List<DownloadTaskEntity>> = dao.observeAll(userId)
}
