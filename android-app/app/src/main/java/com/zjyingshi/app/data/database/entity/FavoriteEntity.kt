package com.zjyingshi.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 收藏本地实体
 */
@Entity(tableName = "favorite")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val seriesId: Long,
    val title: String,
    val coverUrl: String,
    val totalEpisodes: Int,
    val rating: Double,
    val createdAt: Long
)
