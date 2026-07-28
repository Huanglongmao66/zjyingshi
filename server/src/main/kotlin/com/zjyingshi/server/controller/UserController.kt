package com.zjyingshi.server.controller

import com.zjyingshi.server.common.ApiResponse
import com.zjyingshi.server.config.AppConstants
import com.zjyingshi.server.dto.request.UserConfigUpdateRequest
import com.zjyingshi.server.dto.request.UserRegisterRequest
import com.zjyingshi.server.dto.response.UserConfigResponse
import com.zjyingshi.server.dto.response.UserResponse
import com.zjyingshi.server.service.UserConfigService
import com.zjyingshi.server.service.UserService
import org.springframework.web.bind.annotation.*

/**
 * 用户控制器
 * 提供用户注册与配置管理接口
 */
@RestController
@RequestMapping("/api/v1/user")
class UserController(
    private val userService: UserService,
    private val userConfigService: UserConfigService
) {
    /**
     * 用户注册
     * POST /api/v1/user/register
     */
    @PostMapping("/register")
    fun register(@RequestBody request: UserRegisterRequest): ApiResponse<UserResponse> {
        val result = userService.register(request)
        return ApiResponse.success(result)
    }

    /**
     * 获取用户配置
     * GET /api/v1/user/config
     */
    @GetMapping("/config")
    fun getConfig(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String
    ): ApiResponse<UserConfigResponse> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        val result = userConfigService.getConfig(userId)
        return ApiResponse.success(result)
    }

    /**
     * 更新用户配置
     * PUT /api/v1/user/config
     */
    @PutMapping("/config")
    fun updateConfig(
        @RequestHeader(AppConstants.HEADER_DEVICE_ID) deviceId: String,
        @RequestBody request: UserConfigUpdateRequest
    ): ApiResponse<UserConfigResponse> {
        val userId = userService.getUserIdByDeviceId(deviceId)
        val result = userConfigService.updateConfig(userId, request)
        return ApiResponse.success(result)
    }
}
