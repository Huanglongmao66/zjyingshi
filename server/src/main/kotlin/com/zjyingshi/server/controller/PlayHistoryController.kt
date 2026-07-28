package com.zjyingshi.server.controller

import com.zjyingshi.server.common.ApiResponse
import com.zjyingshi.server.config.AppConstants
import com.zjyingshi.server.dto.request.BatchDeleteHistoryRequest
import com.zjyingshi.server.dto.request.PlayHistorySyncRequest
import com.zjyingshi.server.dto.response.PageResponse
import com.zjyingshi.server.dto.response.PlayHistoryResponse
import com.zjyingshi.server.dto.response.PlayHistorySyncResponse
import com.zjyingshi.server.service.PlayHistoryService
import com.zjyingshi.server.service.UserService
import org.springframework.web.bind.annotation.*

/**
 * 播放历史控制器
 */
@RestController
@RequestMapping("/api/v1/history")
class PlayHistoryController(
    private val playHistoryService: PlayHistoryService,
    private val userService: UserService
) {
    /**
     * 同步播放进度
     * POST /api/v1/history/sync
     */
    @PostMapping("/sync")
    fun syncProgress(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @RequestBody request: PlayHistorySyncRequest
    ): ApiResponse<PlayHistorySyncResponse> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        val result = playHistoryService.syncProgress(userId, request)
        return ApiResponse.success(result)
    }

    /**
     * 查询播放历史列表
     * GET /api/v1/history/list
     */
    @GetMapping("/list")
    fun getHistoryList(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @RequestParam(defaultValue = "1") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): ApiResponse<PageResponse<PlayHistoryResponse>> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        val clampedSize = size.coerceAtMost(AppConstants.MAX_PAGE_SIZE)
        val result = playHistoryService.getHistoryList(userId, page, clampedSize)
        return ApiResponse.success(result)
    }

    /**
     * 删除单条播放历史
     * DELETE /api/v1/history/{historyId}
     */
    @DeleteMapping("/{historyId}")
    fun deleteHistory(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @PathVariable historyId: Long
    ): ApiResponse<Nothing> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        playHistoryService.deleteHistory(userId, historyId)
        return ApiResponse.success()
    }

    /**
     * 批量删除播放历史
     * DELETE /api/v1/history/batch
     */
    @DeleteMapping("/batch")
    fun batchDeleteHistory(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @RequestBody request: BatchDeleteHistoryRequest
    ): ApiResponse<Nothing> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        playHistoryService.batchDeleteHistory(userId, request.historyIds)
        return ApiResponse.success()
    }
}
