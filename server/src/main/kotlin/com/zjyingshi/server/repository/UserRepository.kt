package com.zjyingshi.server.repository

import com.zjyingshi.server.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 用户 Repository
 */
@Repository
interface UserRepository : JpaRepository<User, Long> {
    /** 根据设备标识查找用户 */
    fun findByDeviceId(deviceId: String): User?
}
