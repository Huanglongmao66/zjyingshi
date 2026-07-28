package com.zjyingshi.app.repository

import com.zjyingshi.app.data.datastore.UserPreferences
import com.zjyingshi.app.data.network.ApiResponse
import com.zjyingshi.app.data.network.RegisterRequest
import com.zjyingshi.app.data.network.ZjyApiService
import com.zjyingshi.app.data.model.UserConfigResponse
import com.zjyingshi.app.data.model.UserResponse
import com.zjyingshi.app.data.network.UserConfigUpdate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户仓库
 */
@Singleton
class UserRepository @Inject constructor(
    private val api: ZjyApiService,
    private val prefs: UserPreferences
) {
    /**
     * 注册用户（首次启动时调用）
     */
    suspend fun register(deviceId: String): ApiResponse<UserResponse> {
        val request = RegisterRequest(deviceId = deviceId)
        val response = api.register(request)
        if (response.isSuccess() && response.data != null) {
            prefs.setUserId(response.data.userId)
            response.data.nickname?.let { prefs.setNickname(it) }
        }
        return response
    }

    /** 获取用户配置 */
    suspend fun getUserConfig(): ApiResponse<UserConfigResponse> = api.getUserConfig()

    /** 更新用户配置 */
    suspend fun updateUserConfig(request: UserConfigUpdate): ApiResponse<UserConfigResponse> =
        api.updateUserConfig(request)
}
