package com.zjyingshi.server.service

import com.zjyingshi.server.common.BusinessException
import com.zjyingshi.server.dto.request.DownloadSyncRequest
import com.zjyingshi.server.entity.DownloadTask
import com.zjyingshi.server.repository.DownloadTaskRepository
import com.zjyingshi.server.repository.EpisodeRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 下载任务服务
 */
@Service
class DownloadTaskService(
    private val downloadTaskRepository: DownloadTaskRepository,
    private val episodeRepository: EpisodeRepository
) {
    /**
     * 同步下载任务状态
     */
    @Transactional
    fun syncDownloadTask(userId: Long, request: DownloadSyncRequest) {
        val episode = episodeRepository.findById(request.episodeId)
            .orElseThrow { BusinessException.notFound("集数不存在") }

        val existing = downloadTaskRepository.findByUserIdAndEpisodeId(userId, request.episodeId)

        if (existing != null) {
            existing.taskStatus = request.taskStatus
            existing.totalBytes = request.totalBytes
            existing.downloadedBytes = request.downloadedBytes
            downloadTaskRepository.save(existing)
        } else {
            val task = DownloadTask(
                userId = userId,
                seriesId = episode.seriesId,
                episodeId = request.episodeId,
                taskStatus = request.taskStatus,
                totalBytes = request.totalBytes,
                downloadedBytes = request.downloadedBytes
            )
            downloadTaskRepository.save(task)
        }
    }
}
