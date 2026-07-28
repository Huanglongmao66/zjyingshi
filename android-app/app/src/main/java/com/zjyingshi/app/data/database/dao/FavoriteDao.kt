package com.zjyingshi.app.data.database.dao

import androidx.room.*
import com.zjyingshi.app.data.database.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

/**
 * 收藏 DAO
 */
@Dao
interface FavoriteDao {
    /** 插入收藏 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteEntity)

    /** 删除收藏 */
    @Query("DELETE FROM favorite WHERE userId = :userId AND seriesId = :seriesId")
    suspend fun delete(userId: Long, seriesId: Long)

    /** 查询全部收藏 */
    @Query("SELECT * FROM favorite WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeAll(userId: Long): Flow<List<FavoriteEntity>>

    /** 检查是否已收藏 */
    @Query("SELECT COUNT(*) FROM favorite WHERE userId = :userId AND seriesId = :seriesId")
    suspend fun isFavorite(userId: Long, seriesId: Long): Int
}
