package com.zjyingshi.server.config

import com.fasterxml.jackson.annotation.JsonAutoDetect
import com.fasterxml.jackson.annotation.PropertyAccessor
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.StringRedisSerializer

/**
 * Redis 配置类
 * 配置自定义的 RedisTemplate，使用 JSON 序列化
 */
@Configuration
class RedisConfig {

    /**
     * 配置 RedisTemplate
     * @param connectionFactory Redis连接工厂
     * @return 配置好的 RedisTemplate
     */
    @Bean
    fun redisTemplate(connectionFactory: RedisConnectionFactory): RedisTemplate<String, Any> {
        val template = RedisTemplate<String, Any>()
        template.connectionFactory = connectionFactory

        // Key 使用 String 序列化
        val stringSerializer = StringRedisSerializer()
        template.keySerializer = stringSerializer
        template.hashKeySerializer = stringSerializer

        // Value 使用 Jackson JSON 序列化
        val objectMapper = ObjectMapper()
            .registerKotlinModule()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY)

        val jacksonSerializer = Jackson2JsonRedisSerializer(Any::class.java)
        jacksonSerializer.setObjectMapper(objectMapper)

        template.valueSerializer = jacksonSerializer
        template.hashValueSerializer = jacksonSerializer

        template.afterPropertiesSet()
        return template
    }
}
