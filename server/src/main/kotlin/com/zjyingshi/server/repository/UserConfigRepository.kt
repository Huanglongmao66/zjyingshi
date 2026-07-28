package com.zjyingshi.server.repository

import com.zjyingshi.server.entity.UserConfig
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 用户配置 Repository
 */
@Repository
interface UserConfigRepository : JpaRepository<UserConfig, Long> {
    /** 根据用户ID查找配置 */
    fun findByUserId(userId: Long): UserConfig?
}
