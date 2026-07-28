package com.zjyingshi.server.entity

import java.time.LocalDateTime
import javax.persistence.*

/**
 * 收藏实体类
 * 对应数据库 favorite 表
 */
@Entity
@Table(name = "favorite", uniqueConstraints = [UniqueConstraint(name = "uk_user_series", columnNames = ["user_id", "series_id"])])
data class Favorite(
    /** 收藏ID */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /** 用户ID */
    @Column(name = "user_id", nullable = false)
    val userId: Long,

    /** 剧集ID */
    @Column(name = "series_id", nullable = false)
    val seriesId: Long,

    /** 收藏时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
