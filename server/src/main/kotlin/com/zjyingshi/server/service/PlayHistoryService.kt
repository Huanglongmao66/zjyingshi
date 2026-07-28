package com.zjyingshi.server.service

import com.zjyingshi.server.common.BusinessException
import com.zjyingshi.server.dto.request.PlayHistorySyncRequest
import com.zjyingshi.server.dto.response.PageResponse
import com.zjyingshi.server.dto.response.PlayHistoryResponse
import com.zjyingshi.server.dto.response.PlayHistorySyncResponse
import com.zjyingshi.server.entity.PlayHistory
import com.zjyingshi.server.repository.EpisodeRepository
import com.zjyingshi.server.repository.PlayHistoryRepository
import com.zjyingshi.server.repository.SeriesRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * 播放历史服务
 */
@Service
class PlayHistoryService(
    private val playHistoryRepository: PlayHistoryRepository,
    private val seriesRepository: SeriesRepository,
    private val episodeRepository: EpisodeRepository
) {
    /**
     * 同步播放进度
     * 若已存在记录则更新，否则新建
     */
    @Transactional
    fun syncProgress(userId: Long, request: PlayHistorySyncRequest): PlayHistorySyncResponse {
        // 校验剧集和集数是否存在
        val series = seriesRepository.findById(request.seriesId)
            .orElseThrow { BusinessException.notFound("剧集不存在") }
        val episode = episodeRepository.findById(request.episodeId)
            .orElseThrow { BusinessException.notFound("集数不存在") }

        val existing = playHistoryRepository.findByUserIdAndEpisodeId(userId, request.episodeId)
        val now = LocalDateTime.now()

        if (existing != null) {
            existing.progressSeconds = request.progressSeconds
            existing.durationSeconds = request.durationSeconds
            existing.isFinished = if (request.isFinished) 1 else 0
            existing.lastPlayAt = now
            playHistoryRepository.save(existing)
            return PlayHistorySyncResponse(existing.id!!, now)
        }

        val history = PlayHistory(
            userId = userId,
            seriesId = request.seriesId,
            episodeId = request.episodeId,
            progressSeconds = request.progressSeconds,
            durationSeconds = request.durationSeconds,
            isFinished = if (request.isFinished) 1 else 0,
            lastPlayAt = now
        )
        val saved = playHistoryRepository.save(history)
        return PlayHistorySyncResponse(saved.id!!, now)
    }

    /**
     * 查询播放历史列表
     */
    fun getHistoryList(userId: Long, page: Int, size: Int): PageResponse<PlayHistoryResponse> {
        val pageable = PageRequest.of(page - 1, size)
        val historyPage = playHistoryRepository.findByUserIdOrderByLastPlayAtDesc(userId, pageable)

        return PageResponse(
            total = historyPage.totalElements,
            page = page,
            size = size,
            list = historyPage.content.map { h ->
                val series = seriesRepository.findById(h.seriesId).orElse(null)
                val episode = episodeRepository.findById(h.episodeId).orElse(null)
                PlayHistoryResponse(
                    historyId = h.id!!,
                    seriesId = h.seriesId,
                    episodeId = h.episodeId,
                    seriesTitle = series?.title ?: "",
                    episodeNumber = episode?.episodeNumber ?: 0,
                    coverUrl = series?.coverUrl ?: "",
                    progressSeconds = h.progressSeconds,
                    durationSeconds = h.durationSeconds,
                    isFinished = h.isFinished == 1,
                    lastPlayAt = h.lastPlayAt
                )
            }
        )
    }

    /**
     * 删除单条播放历史
     */
    @Transactional
    fun deleteHistory(userId: Long, historyId: Long) {
        val history = playHistoryRepository.findById(historyId)
            .orElseThrow { BusinessException.notFound("播放记录不存在") }
        if (history.userId != userId) {
            throw BusinessException.forbidden("无权删除此记录")
        }
        playHistoryRepository.delete(history)
    }

    /**
     * 批量删除播放历史
     */
    @Transactional
    fun batchDeleteHistory(userId: Long, historyIds: List<Long>) {
        playHistoryRepository.deleteAllByIdInBatch(
            playHistoryRepository.findAllById(historyIds)
                .filter { it.userId == userId }
        )
    }
}
