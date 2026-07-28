package com.zjyingshi.server.repository

import com.zjyingshi.server.entity.PlayHistory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 播放记录 Repository
 */
@Repository
interface PlayHistoryRepository : JpaRepository<PlayHistory, Long> {
    /** 根据用户ID和集数ID查找记录（用于upsert） */
    fun findByUserIdAndEpisodeId(userId: Long, episodeId: Long): PlayHistory?

    /** 按用户ID分页查询播放历史（按最后播放时间倒序） */
    fun findByUserIdOrderByLastPlayAtDesc(userId: Long, pageable: Pageable): Page<PlayHistory>

    /** 批量删除指定用户的播放记录 */
    fun deleteByIdInAndUserId(ids: List<Long>, userId: Long): Long
}
