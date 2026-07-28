package com.zjyingshi.server.entity

import java.time.LocalDateTime
import javax.persistence.*

/**
 * 下载任务实体类
 * 对应数据库 download_task 表
 */
@Entity
@Table(name = "download_task", uniqueConstraints = [UniqueConstraint(name = "uk_user_episode", columnNames = ["user_id", "episode_id"])])
data class DownloadTask(
    /** 任务ID */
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

    /** 任务状态：0等待 1下载中 2暂停 3完成 4失败 */
    @Column(name = "task_status", nullable = false)
    var taskStatus: Int = 0,

    /** 本地存储路径 */
    @Column(name = "local_path", length = 512)
    var localPath: String? = null,

    /** 总字节数 */
    @Column(name = "total_bytes", nullable = false)
    var totalBytes: Long = 0,

    /** 已下载字节数 */
    @Column(name = "downloaded_bytes", nullable = false)
    var downloadedBytes: Long = 0,

    /** 创建时间 */
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    /** 更新时间 */
    @Column(name = "updated_at", nullable = false)
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
