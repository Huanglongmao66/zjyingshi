package com.zjyingshi.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 下载任务本地实体
 */
@Entity(tableName = "download_task")
data class DownloadTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val seriesId: Long,
    val episodeId: Long,
    val seriesTitle: String,
    val episodeNumber: Int,
    val taskStatus: Int,
    val localPath: String?,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val createdAt: Long
)
