package com.zjyingshi.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zjyingshi.app.data.database.dao.DownloadTaskDao
import com.zjyingshi.app.data.database.dao.FavoriteDao
import com.zjyingshi.app.data.database.dao.PlayHistoryDao
import com.zjyingshi.app.data.database.entity.DownloadTaskEntity
import com.zjyingshi.app.data.database.entity.FavoriteEntity
import com.zjyingshi.app.data.database.entity.PlayHistoryEntity

/**
 * 应用 Room 数据库
 */
@Database(
    entities = [PlayHistoryEntity::class, FavoriteEntity::class, DownloadTaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playHistoryDao(): PlayHistoryDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun downloadTaskDao(): DownloadTaskDao
}
