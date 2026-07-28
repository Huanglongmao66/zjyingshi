package com.zjyingshi.server.controller

import com.zjyingshi.server.common.ApiResponse
import com.zjyingshi.server.config.AppConstants
import com.zjyingshi.server.dto.request.FavoriteRequest
import com.zjyingshi.server.dto.response.FavoriteResponse
import com.zjyingshi.server.dto.response.PageResponse
import com.zjyingshi.server.service.FavoriteService
import com.zjyingshi.server.service.UserService
import org.springframework.web.bind.annotation.*

/**
 * 收藏控制器
 */
@RestController
@RequestMapping("/api/v1/favorite")
class FavoriteController(
    private val favoriteService: FavoriteService,
    private val userService: UserService
) {
    /**
     * 收藏剧集
     * POST /api/v1/favorite
     */
    @PostMapping
    fun addFavorite(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @RequestBody request: FavoriteRequest
    ): ApiResponse<Nothing> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        favoriteService.addFavorite(userId, request.seriesId)
        return ApiResponse.success()
    }

    /**
     * 取消收藏
     * DELETE /api/v1/favorite/{seriesId}
     */
    @DeleteMapping("/{seriesId}")
    fun removeFavorite(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @PathVariable seriesId: Long
    ): ApiResponse<Nothing> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        favoriteService.removeFavorite(userId, seriesId)
        return ApiResponse.success()
    }

    /**
     * 收藏列表
     * GET /api/v1/favorite/list
     */
    @GetMapping("/list")
    fun getFavoriteList(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ApiResponse<PageResponse<FavoriteResponse>> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        val clampedSize = size.coerceAtMost(AppConstants.MAX_PAGE_SIZE)
        val result = favoriteService.getFavoriteList(userId, page, clampedSize)
        return ApiResponse.success(result)
    }
}
