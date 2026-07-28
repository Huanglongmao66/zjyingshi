package com.zjyingshi.server.entity

import java.time.LocalDateTime
import javax.persistence.*

/**
 * 播放记录实体类
 * 对应数据库 play_history 表
 */
@Entity
@Table(name = "play_history", uniqueConstraints = [UniqueConstraint(name = "uk_user_episode", columnNames = ["user_id", "episode_id"])])
data class PlayHistory(
    /** 记录ID */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /** 用户ID */
    @Column(name = "user_id", nullable = false)
    val userId: Long,

    /** 剧集ID */
    @Column(name = "series_id", nullable = false)
    val seriesId: Long,

    /** 集数ID */
    @Column(name = "episode_id", nullable = false)
    val episodeId: Long,

    /** 当前播放进度（秒） */
    @Column(name = "progress_seconds", nullable = false)
    var progressSeconds: Int = 0,

    /** 总时长（秒） */
    @Column(name = "duration_seconds", nullable = false)
    var durationSeconds: Int = 0,

    /** 是否已看完：0否 1是 */
    @Column(name = "is_finished", nullable = false)
    var isFinished: Int = 0,

    /** 最后播放时间 */
    @Column(name = "last_play_at", nullable = false)
    var lastPlayAt: LocalDateTime = LocalDateTime.now(),

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
