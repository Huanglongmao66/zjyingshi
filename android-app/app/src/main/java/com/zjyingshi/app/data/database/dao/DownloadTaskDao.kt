package com.zjyingshi.app.data.database.dao

import androidx.room.*
import com.zjyingshi.app.data.database.entity.DownloadTaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * 下载任务 DAO
 */
@Dao
interface DownloadTaskDao {
    /** 插入或更新任务 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DownloadTaskEntity)

    /** 查询全部任务 */
    @Query("SELECT * FROM download_task WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeAll(userId: Long): Flow<List<DownloadTaskEntity>>

    /** 更新任务状态 */
    @Query("UPDATE download_task SET taskStatus = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: Int)

    /** 删除任务 */
    @Query("DELETE FROM download_task WHERE id = :id")
    suspend fun deleteById(id: Long)
}
