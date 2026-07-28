package com.zjyingshi.server.service

import com.zjyingshi.server.dto.response.CategoryResponse
import com.zjyingshi.server.repository.CategoryRepository
import org.springframework.stereotype.Service

/**
 * 分类服务
 */
@Service
class CategoryService(
    private val categoryRepository: CategoryRepository
) {
    /**
     * 获取全部分类列表（按排序权重排序）
     */
    fun getAllCategories(): List<CategoryResponse> {
        return categoryRepository.findAllByOrderBySortOrderAsc().map {
            CategoryResponse(
                categoryId = it.id!!,
                name = it.name,
                sortOrder = it.sortOrder
            )
        }
    }
}
