package com.zjyingshi.server.repository

import com.zjyingshi.server.entity.Series
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * 剧集 Repository
 */
@Repository
interface SeriesRepository : JpaRepository<Series, Long> {
    /** 按分类分页查询上架剧集 */
    fun findByCategoryIdAndStatus(categoryId: Long, status: Int, pageable: Pageable): Page<Series>

    /** 查询热门剧集 */
    fun findByStatusAndIsHot(status: Int, isHot: Int, pageable: Pageable): List<Series>

    /** 查询最新剧集 */
    fun findByStatusAndIsNew(status: Int, isNew: Int, pageable: Pageable): List<Series>

    /** 模糊搜索剧集（按状态过滤） */
    fun findByTitleContainingAndStatus(title: String, status: Int, pageable: Pageable): Page<Series>
}
