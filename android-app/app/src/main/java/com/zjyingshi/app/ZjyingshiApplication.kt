package com.zjyingshi.app

import android.app.Application
import com.zjyingshi.app.util.NetworkManager
import dagger.hilt.android.HiltAndroidApp

/**
 * 追剧影视 Application
 * @HiltAndroidApp 启用 Hilt 依赖注入
 */
@HiltAndroidApp
class ZjyingshiApplication : Application() {

    lateinit var networkManager: NetworkManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        @Volatile
        private var instance: ZjyingshiApplication? = null

        fun getInstance(): ZjyingshiApplication =
            instance ?: throw IllegalStateException("Application not created yet")
    }
}
