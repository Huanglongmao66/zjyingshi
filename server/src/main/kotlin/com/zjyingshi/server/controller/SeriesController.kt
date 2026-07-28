package com.zjyingshi.server.controller

import com.zjyingshi.server.common.ApiResponse
import com.zjyingshi.server.config.AppConstants
import com.zjyingshi.server.dto.response.PageResponse
import com.zjyingshi.server.dto.response.SeriesDetailResponse
import com.zjyingshi.server.dto.response.SeriesResponse
import com.zjyingshi.server.service.SeriesService
import com.zjyingshi.server.service.UserService
import org.springframework.web.bind.annotation.*

/**
 * 剧集控制器
 */
@RestController
@RequestMapping("/api/v1/series")
class SeriesController(
    private val seriesService: SeriesService,
    private val userService: UserService
) {
    /**
     * 按分类查询剧集列表
     * GET /api/v1/series/category/{categoryId}
     */
    @GetMapping("/category/{categoryId}")
    fun getSeriesByCategory(
        @PathVariable categoryId: Long,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
        @RequestParam(defaultValue = "newest") sort: String
    ): ApiResponse<PageResponse<SeriesResponse>> {
        val clampedSize = size.coerceAtMost(AppConstants.MAX_PAGE_SIZE)
        val result = seriesService.getSeriesByCategory(categoryId, page, clampedSize, sort)
        return ApiResponse.success(result)
    }

    /**
     * 搜索剧集
     * GET /api/v1/series/search
     */
    @GetMapping("/search")
    fun search(
        @RequestParam keyword: String,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ApiResponse<PageResponse<SeriesResponse>> {
        val clampedSize = size.coerceAtMost(AppConstants.MAX_PAGE_SIZE)
        val result = seriesService.searchSeries(keyword, page, clampedSize)
        return ApiResponse.success(result)
    }

    /**
     * 获取剧集详情
     * GET /api/v1/series/{seriesId}
     */
    @GetMapping("/{seriesId}")
    fun getSeriesDetail(
        @PathVariable seriesId: Long,
        @RequestHeader(value = AppConstants.HEADER_DEVICE_ID, required = false) deviceId: String?
    ): ApiResponse<SeriesDetailResponse> {
        val userId = deviceId?.let { userService.getUserIdByDeviceId(it) }
        val result = seriesService.getSeriesDetail(seriesId, userId)
        return ApiResponse.success(result)
    }
}
