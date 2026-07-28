package com.zjyingshi.server.repository

import com.zjyingshi.server.entity.Favorite
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 收藏 Repository
 */
@Repository
interface FavoriteRepository : JpaRepository<Favorite, Long> {
    /** 根据用户ID和剧集ID查找收藏 */
    fun findByUserIdAndSeriesId(userId: Long, seriesId: Long): Favorite?

    /** 按用户ID分页查询收藏（按收藏时间倒序） */
    fun findByUserIdOrderByCreatedAtDesc(userId: Long, pageable: Pageable): Page<Favorite>

    /** 删除指定用户的收藏 */
    fun deleteByUserIdAndSeriesId(userId: Long, seriesId: Long): Long
}
