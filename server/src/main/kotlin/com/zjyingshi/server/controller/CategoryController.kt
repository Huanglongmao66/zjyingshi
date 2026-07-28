package com.zjyingshi.server.controller

import com.zjyingshi.server.common.ApiResponse
import com.zjyingshi.server.dto.response.CategoryResponse
import com.zjyingshi.server.service.CategoryService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/api/v1")
class CategoryController(
    private val categoryService: CategoryService
) {
    /**
     * 获取分类列表
     * GET /api/v1/categories
     */
    @GetMapping("/categories")
    fun categories(): ApiResponse<List<CategoryResponse>> {
        val result = categoryService.getAllCategories()
        return ApiResponse.success(result)
    }
}
