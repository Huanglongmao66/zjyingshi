package com.zjyingshi.app.data.database.dao

import androidx.room.*
import com.zjyingshi.app.data.database.entity.PlayHistoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 播放历史 DAO
 */
@Dao
interface PlayHistoryDao {
    /** 插入或更新播放记录 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PlayHistoryEntity)

    /** 查询全部播放历史（按时间倒序） */
    @Query("SELECT * FROM play_history WHERE userId = :userId ORDER BY lastPlayAt DESC")
    fun observeAll(userId: Long): Flow<List<PlayHistoryEntity>>

    /** 删除指定记录 */
    @Query("DELETE FROM play_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** 清空用户历史 */
    @Query("DELETE FROM play_history WHERE userId = :userId")
    suspend fun clearAll(userId: Long)
}
