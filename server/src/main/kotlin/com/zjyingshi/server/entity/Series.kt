package com.zjyingshi.server.entity

import java.math.BigDecimal
import java.time.LocalDateTime
import javax.persistence.*

/**
 * 剧集实体类
 * 对应数据库 series 表
 */
@Entity
@Table(name = "series")
data class Series(
    /** 剧集ID */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /** 所属分类ID */
    @Column(name = "category_id", nullable = false)
    val categoryId: Long,

    /** 剧集名称 */
    @Column(nullable = false, length = 128)
    val title: String,

    /** 封面图URL */
    @Column(name = "cover_url", nullable = false, length = 512)
    val coverUrl: String,

    /** 剧集简介 */
    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    /** 地区 */
    @Column(length = 32)
    var region: String? = null,

    /** 年份 */
    var year: Int? = null,

    /** 评分 0.0~9.9 */
    @Column(precision = 2, scale = 1)
    var rating: BigDecimal = BigDecimal("0.0"),

    /** 总集数 */
    @Column(name = "total_episodes", nullable = false)
    var totalEpisodes: Int = 0,

    /** 状态：0下架 1上架 */
    @Column(nullable = false)
    var status: Int = 1,

    /** 是否热门：0否 1是 */
    @Column(name = "is_hot", nullable = false)
    var isHot: Int = 0,

    /** 是否最新：0否 1是 */
    @Column(name = "is_new", nullable = false)
    var isNew: Int = 0,

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
