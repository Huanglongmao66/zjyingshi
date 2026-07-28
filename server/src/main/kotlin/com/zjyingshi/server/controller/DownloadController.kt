package com.zjyingshi.server.controller

import com.zjyingshi.server.common.ApiResponse
import com.zjyingshi.server.config.AppConstants
import com.zjyingshi.server.dto.request.DownloadSyncRequest
import com.zjyingshi.server.service.DownloadTaskService
import com.zjyingshi.server.service.UserService
import org.springframework.web.bind.annotation.*

/**
 * 下载任务控制器
 */
@RestController
@RequestMapping("/api/v1/download")
class DownloadController(
    private val downloadTaskService: DownloadTaskService,
    private val userService: UserService
) {
    /**
     * 同步下载任务状态
     * POST /api/v1/download/sync
     */
    @PostMapping("/sync")
    fun syncDownloadTask(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @RequestBody request: DownloadSyncRequest
    ): ApiResponse<Nothing> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        downloadTaskService.syncDownloadTask(userId, request)
        return ApiResponse.success()
    }
}
