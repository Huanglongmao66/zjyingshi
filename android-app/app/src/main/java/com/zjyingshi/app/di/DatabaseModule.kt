package com.zjyingshi.app.di

import android.content.Context
import androidx.room.Room
import com.zjyingshi.app.data.database.AppDatabase
import com.zjyingshi.app.data.database.dao.DownloadTaskDao
import com.zjyingshi.app.data.database.dao.FavoriteDao
import com.zjyingshi.app.data.database.dao.PlayHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 数据库模块（Hilt）
 * 提供 Room 数据库与各 DAO 单例
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * 提供 Room 数据库
     */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "zjyingshi.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun providePlayHistoryDao(db: AppDatabase): PlayHistoryDao = db.playHistoryDao()
    @Provides fun provideFavoriteDao(db: AppDatabase): FavoriteDao = db.favoriteDao()
    @Provides fun provideDownloadTaskDao(db: AppDatabase): DownloadTaskDao = db.downloadTaskDao()
}
