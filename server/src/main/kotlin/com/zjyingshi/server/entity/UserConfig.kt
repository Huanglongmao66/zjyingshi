package com.zjyingshi.server.entity

import java.time.LocalDateTime
import javax.persistence.*

/**
 * 用户配置实体类
 * 对应数据库 user_config 表
 */
@Entity
@Table(name = "user_config")
data class UserConfig(
    /** 配置ID */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /** 用户ID（唯一） */
    @Column(name = "user_id", nullable = false, unique = true)
    val userId: Long,

    /** 默认倍速 */
    @Column(name = "play_speed", nullable = false, length = 8)
    var playSpeed: String = "1.0",

    /** 默认画质：sd/hd */
    @Column(name = "default_quality", nullable = false, length = 16)
    var defaultQuality: String = "sd",

    /** 自动播放：0关 1开 */
    @Column(name = "auto_play", nullable = false)
    var autoPlay: Int = 1,

    /** 默认静音：0关 1开 */
    @Column(name = "mute_default", nullable = false)
    var muteDefault: Int = 0,

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
