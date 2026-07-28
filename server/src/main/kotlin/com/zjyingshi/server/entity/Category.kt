package com.zjyingshi.server.entity

import java.time.LocalDateTime
import javax.persistence.*

/**
 * 分类实体类
 * 对应数据库 category 表
 */
@Entity
@Table(name = "category")
data class Category(
    /** 分类ID */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /** 分类名称 */
    @Column(nullable = false, length = 32)
    val name: String,

    /** 排序权重 */
    @Column(name = "sort_order", nullable = false)
    var sortOrder: Int = 0,

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
