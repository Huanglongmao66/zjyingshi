package com.zjyingshi.server.entity

import java.time.LocalDateTime
import javax.persistence.*

/**
 * 集数实体类
 * 对应数据库 episode 表
 */
@Entity
@Table(name = "episode")
data class Episode(
    /** 集数ID */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /** 所属剧集ID */
    @Column(name = "series_id", nullable = false)
    val seriesId: Long,

    /** 第几集 */
    @Column(name = "episode_number", nullable = false)
    val episodeNumber: Int,

    /** 本集标题 */
    @Column(length = 128)
    var title: String? = null,

    /** 时长（秒） */
    var duration: Int = 0,

    /** 标清视频地址 */
    @Column(name = "video_url", nullable = false, length = 512)
    val videoUrl: String,

    /** 高清视频地址 */
    @Column(name = "video_url_hd", length = 512)
    var videoUrlHd: String? = null,

    /** 状态：0下架 1上架 */
    @Column(nullable = false)
    var status: Int = 1,

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
