package com.zjyingshi.app.di

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.zjyingshi.app.data.network.ZjyApiService
import com.zjyingshi.app.data.database.dao.DownloadTaskDao
import com.zjyingshi.app.data.database.dao.FavoriteDao
import com.zjyingshi.app.data.database.dao.PlayHistoryDao
import com.zjyingshi.app.data.datastore.UserPreferences
import com.zjyingshi.app.repository.DownloadRepository
import com.zjyingshi.app.repository.FavoriteRepository
import com.zjyingshi.app.repository.PlayHistoryRepository
import com.zjyingshi.app.repository.SeriesRepository
import com.zjyingshi.app.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** DataStore 扩展属性 */
val Context.userPreferencesDataStore: androidx.datastore.core.DataStore<Preferences> by preferencesDataStore("user_prefs")

/**
 * 仓库模块（Hilt）
 * 提供 Repository 与 UserPreferences 单例
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences =
        UserPreferences(context.userPreferencesDataStore)

    @Provides
    @Singleton
    fun provideUserRepository(api: ZjyApiService, prefs: UserPreferences): UserRepository =
        UserRepository(api, prefs)

    @Provides
    @Singleton
    fun provideSeriesRepository(api: ZjyApiService): SeriesRepository =
        SeriesRepository(api)

    @Provides
    @Singleton
    fun providePlayHistoryRepository(
        api: ZjyApiService,
        dao: PlayHistoryDao,
        prefs: UserPreferences
    ): PlayHistoryRepository = PlayHistoryRepository(api, dao, prefs)

    @Provides
    @Singleton
    fun provideFavoriteRepository(api: ZjyApiService, dao: FavoriteDao, prefs: UserPreferences): FavoriteRepository =
        FavoriteRepository(api, dao, prefs)

    @Provides
    @Singleton
    fun provideDownloadRepository(api: ZjyApiService, dao: DownloadTaskDao, prefs: UserPreferences): DownloadRepository =
        DownloadRepository(api, dao, prefs)
}
