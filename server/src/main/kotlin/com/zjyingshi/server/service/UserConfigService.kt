package com.zjyingshi.server.service

import com.zjyingshi.server.common.BusinessException
import com.zjyingshi.server.config.RedisKeyConfig
import com.zjyingshi.server.dto.request.UserConfigUpdateRequest
import com.zjyingshi.server.dto.response.UserConfigResponse
import com.zjyingshi.server.entity.UserConfig
import com.zjyingshi.server.repository.UserConfigRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserConfigService(
    private val userConfigRepository: UserConfigRepository,
    @Autowired(required = false) private val redisTemplate: RedisTemplate<String, Any>?
) {
    fun getConfig(userId: Long): UserConfigResponse {
        redisTemplate?.let {
            val cacheKey = RedisKeyConfig.userConfigKey(userId)
            val cached = it.opsForValue().get(cacheKey)
            if (cached is UserConfigResponse) {
                return cached
            }
        }

        val config = userConfigRepository.findByUserId(userId)
            ?: createDefaultConfig(userId)

        val response = UserConfigResponse(
            playSpeed = config.playSpeed,
            defaultQuality = config.defaultQuality,
            autoPlay = config.autoPlay,
            muteDefault = config.muteDefault
        )

        redisTemplate?.let {
            it.opsForValue().set(RedisKeyConfig.userConfigKey(userId), response)
        }
        return response
    }

    @Transactional
    fun updateConfig(userId: Long, request: UserConfigUpdateRequest): UserConfigResponse {
        val config = userConfigRepository.findByUserId(userId)
            ?: createDefaultConfig(userId)

        request.playSpeed?.let { config.playSpeed = it }
        request.defaultQuality?.let { config.defaultQuality = it }
        request.autoPlay?.let { config.autoPlay = it }
        request.muteDefault?.let { config.muteDefault = it }

        userConfigRepository.save(config)

        redisTemplate?.delete(RedisKeyConfig.userConfigKey(userId))

        return UserConfigResponse(
            playSpeed = config.playSpeed,
            defaultQuality = config.defaultQuality,
            autoPlay = config.autoPlay,
            muteDefault = config.muteDefault
        )
    }

    private fun createDefaultConfig(userId: Long): UserConfig {
        val config = UserConfig(userId = userId)
        return userConfigRepository.save(config)
    }
}
