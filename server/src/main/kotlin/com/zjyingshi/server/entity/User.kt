package com.zjyingshi.server.entity

import java.time.LocalDateTime
import javax.persistence.*

/**
 * 用户实体类
 * 对应数据库 user 表
 */
@Entity
@Table(name = "user")
data class User(
    /** 用户ID */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /** 设备标识（唯一） */
    @Column(name = "device_id", nullable = false, unique = true, length = 64)
    val deviceId: String,

    /** 用户昵称 */
    @Column(name = "nickname", length = 64)
    var nickname: String? = null,

    /** 头像URL */
    @Column(name = "avatar_url", length = 512)
    var avatarUrl: String? = null,

    /** 状态：0禁用 1正常 */
    @Column(nullable = false)
    var status: Int = 1,

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
