package com.zjyingshi.app.player

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 全局播放器管理器（单例）
 * 负责管理 ExoPlayer 的创建、复用与释放
 */
@Singleton
class PlayerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /** ExoPlayer 实例，懒加载 */
    val player: ExoPlayer by lazy {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    /** 是否已初始化 */
    fun isInitialized(): Boolean = ::player.isInitialized

    /**
     * 释放播放器资源
     * 在 Activity onDestroy 或播放页销毁时调用
     */
    fun release() {
        if (::player.isInitialized) {
            player.release()
        }
    }
}
