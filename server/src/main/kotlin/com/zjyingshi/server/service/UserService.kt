package com.zjyingshi.server.service

import com.zjyingshi.server.common.BusinessException
import com.zjyingshi.server.config.AppConstants
import com.zjyingshi.server.dto.request.UserRegisterRequest
import com.zjyingshi.server.dto.response.UserResponse
import com.zjyingshi.server.entity.User
import com.zjyingshi.server.entity.UserConfig
import com.zjyingshi.server.repository.UserRepository
import com.zjyingshi.server.repository.UserConfigRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 用户服务
 * 处理用户注册、配置管理等业务逻辑
 */
@Service
class UserService(
    private val userRepository: UserRepository,
    private val userConfigRepository: UserConfigRepository
) {
    /**
     * 用户注册（设备首次使用时调用）
     * 若设备已存在则直接返回已有用户
     */
    @Transactional
    fun register(request: UserRegisterRequest): UserResponse {
        val existingUser = userRepository.findByDeviceId(request.deviceId)
        if (existingUser != null) {
            return UserResponse(
                userId = existingUser.id!!,
                deviceId = existingUser.deviceId,
                nickname = existingUser.nickname,
                createdAt = existingUser.createdAt
            )
        }

        val user = User(
            deviceId = request.deviceId,
            nickname = request.nickname
        )
        val savedUser = userRepository.save(user)

        // 初始化用户配置
        val config = UserConfig(userId = savedUser.id!!)
        userConfigRepository.save(config)

        return UserResponse(
            userId = savedUser.id!!,
            deviceId = savedUser.deviceId,
            nickname = savedUser.nickname,
            createdAt = savedUser.createdAt
        )
    }

    /**
     * 根据设备标识获取用户ID（用于Controller中获取当前用户）
     */
    fun getUserIdByDeviceId(deviceId: String): Long {
        val user = userRepository.findByDeviceId(deviceId)
            ?: throw BusinessException.unauthorized()
        if (user.status == AppConstants.USER_STATUS_DISABLED) {
            throw BusinessException.forbidden("用户已被禁用")
        }
        return user.id!!
    }
}
