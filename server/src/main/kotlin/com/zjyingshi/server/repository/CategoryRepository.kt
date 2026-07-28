package com.zjyingshi.server.repository

import com.zjyingshi.server.entity.Category
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 分类 Repository
 */
@Repository
interface CategoryRepository : JpaRepository<Category, Long> {
    /** 按排序权重排序查询全部 */
    fun findAllByOrderBySortOrderAsc(): List<Category>
}
