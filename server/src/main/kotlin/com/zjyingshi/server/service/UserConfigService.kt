package com.zjyingshi.server.service

import com.zjyingshi.server.common.BusinessException
import com.zjyingshi.server.config.RedisKeyConfig
import com.zjyingshi.server.dto.request.UserConfigUpdateRequest
import com.zjyingshi.server.dto.response.UserConfigResponse
import com.zjyingshi.server.entity.UserConfig
import com.zjyingshi.server.repository.UserConfigRepository
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration

/**
 * 用户配置服务
 */
@Service
class UserConfigService(
    private val userConfigRepository: UserConfigRepository,
    private val redisTemplate: RedisTemplate<String, Any>
) {
    /**
     * 获取用户配置（优先读缓存）
     */
    fun getConfig(userId: Long): UserConfigResponse {
        val cacheKey = RedisKeyConfig.userConfigKey(userId)
        val cached = redisTemplate.opsForValue().get(cacheKey)
        if (cached is UserConfigResponse) {
            return cached
        }

        val config = userConfigRepository.findByUserId(userId)
            ?: createDefaultConfig(userId)

        val response = UserConfigResponse(
            playSpeed = config.playSpeed,
            defaultQuality = config.defaultQuality,
            autoPlay = config.autoPlay,
            muteDefault = config.muteDefault
        )

        // 写入缓存
        redisTemplate.opsForValue().set(cacheKey, response)
        return response
    }

    /**
     * 更新用户配置（写后删除缓存）
     */
    @Transactional
    fun updateConfig(userId: Long, request: UserConfigUpdateRequest): UserConfigResponse {
        val config = userConfigRepository.findByUserId(userId)
            ?: createDefaultConfig(userId)

        request.playSpeed?.let { config.playSpeed = it }
        request.defaultQuality?.let { config.defaultQuality = it }
        request.autoPlay?.let { config.autoPlay = it }
        request.muteDefault?.let { config.muteDefault = it }

        userConfigRepository.save(config)

        // 写后删除缓存
        redisTemplate.delete(RedisKeyConfig.userConfigKey(userId))

        return UserConfigResponse(
            playSpeed = config.playSpeed,
            defaultQuality = config.defaultQuality,
            autoPlay = config.autoPlay,
            muteDefault = config.muteDefault
        )
    }

    /**
     * 创建默认配置
     */
    private fun createDefaultConfig(userId: Long): UserConfig {
        val config = UserConfig(userId = userId)
        return userConfigRepository.save(config)
    }
}
