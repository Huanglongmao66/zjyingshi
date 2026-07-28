package com.zjyingshi.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 播放历史本地实体
 */
@Entity(tableName = "play_history")
data class PlayHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val seriesId: Long,
    val episodeId: Long,
    val seriesTitle: String,
    val episodeNumber: Int,
    val coverUrl: String,
    val progressSeconds: Int,
    val durationSeconds: Int,
    val isFinished: Boolean,
    val lastPlayAt: Long
)
