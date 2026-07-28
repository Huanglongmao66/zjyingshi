package com.zjyingshi.app.di

import com.zjyingshi.app.util.NetworkManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 应用核心模块（Hilt）
 * 提供全局单例：NetworkManager 等
 * PlayerManager 使用 @Inject constructor 自动注入
 */
@Module
@InstallIn(SingletonComponent::class)
object PlayerModule {

    @Provides
    @Singleton
    fun provideNetworkManager(@ApplicationContext context: android.content.Context): NetworkManager =
        NetworkManager(context)
}
