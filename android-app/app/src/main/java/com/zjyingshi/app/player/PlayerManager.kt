package com.zjyingshi.app.player

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 全局播放器管理器（单例）
 * 负责管理 ExoPlayer 的创建、复用、状态回调与资源释放
 */
@Singleton
class PlayerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var progressJob: Job? = null

    /** HTTP 数据源工厂（支持自定义请求头） */
    private val httpDataSourceFactory = DefaultHttpDataSource.Factory()
        .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/117.0.0.0 Safari/537.36")
        .setConnectTimeoutMs(15000)
        .setReadTimeoutMs(30000)

    /** ExoPlayer 实例 */
    private val _player: ExoPlayer by lazy {
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(context).setDataSourceFactory(httpDataSourceFactory))
            .build().apply {
                playWhenReady = false
                addListener(playerListener)
            }
    }

    val player: ExoPlayer get() = _player

    // ========== 状态流 ==========
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    private val _bufferPosition = MutableStateFlow(0L)
    val bufferPosition: StateFlow<Long> = _bufferPosition.asStateFlow()

    private val _playbackState = MutableStateFlow(Player.STATE_IDLE)
    val playbackState: StateFlow<Int> = _playbackState.asStateFlow()

    private val _speed = MutableStateFlow(1.0f)
    val speed: StateFlow<Float> = _speed.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** 控制栏是否可见 */
    private val _controlsVisible = MutableStateFlow(true)
    val controlsVisible: StateFlow<Boolean> = _controlsVisible.asStateFlow()

    // ========== 播放器监听器 ==========
    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _isPlaying.value = isPlaying
            if (isPlaying) startProgressUpdates() else stopProgressUpdates()
        }

        override fun onPlaybackStateChanged(state: Int) {
            _playbackState.value = state
            when (state) {
                Player.STATE_READY -> {
                    _duration.value = _player.duration.coerceAtLeast(0L)
                    _error.value = null
                }
                Player.STATE_ENDED -> {
                    _isPlaying.value = false
                }
            }
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            _error.value = error.localizedMessage ?: "播放错误"
        }
    }

    // ========== 核心操作 ==========

    /**
     * 播放视频
     * @param url 视频地址
     * @param title 视频标题
     * @param headers 自定义请求头（如 Referer）
     */
    fun play(url: String, title: String? = null, headers: Map<String, String>? = null) {
        // 设置自定义请求头（如 Bilibili 的 Referer）
        if (headers != null) {
            httpDataSourceFactory.setDefaultRequestProperties(headers)
        } else {
            httpDataSourceFactory.setDefaultRequestProperties(emptyMap())
        }
        val mediaMetadata = MediaMetadata.Builder()
            .setTitle(title ?: "")
            .build()
        val mediaItem = MediaItem.Builder()
            .setUri(Uri.parse(url))
            .setMediaMetadata(mediaMetadata)
            .build()
        _player.setMediaItem(mediaItem)
        _player.prepare()
        _player.playWhenReady = true
        showControls()
    }

    /**
     * 从指定位置播放
     */
    fun seekToAndPlay(positionMs: Long) {
        _player.seekTo(positionMs)
        _player.playWhenReady = true
    }

    /** 播放/暂停切换 */
    fun togglePlayPause() {
        if (_player.isPlaying) {
            _player.playWhenReady = false
        } else {
            _player.playWhenReady = true
        }
    }

    /** 暂停 */
    fun pause() {
        _player.playWhenReady = false
    }

    /** 播放 */
    fun play() {
        _player.playWhenReady = true
    }

    /** 跳转到指定位置 */
    fun seekTo(positionMs: Long) {
        _player.seekTo(positionMs)
    }

    /** 快进 */
    fun forward(stepMs: Long = 10_000L) {
        _player.seekTo((_player.currentPosition + stepMs).coerceAtMost(_player.duration))
    }

    /** 快退 */
    fun rewind(stepMs: Long = 10_000L) {
        _player.seekTo((_player.currentPosition - stepMs).coerceAtLeast(0L))
    }

    /** 设置倍速 */
    fun setSpeed(speed: Float) {
        _player.setPlaybackSpeed(speed)
        _speed.value = speed
    }

    /** 显示控制栏并自动隐藏 */
    fun showControls() {
        _controlsVisible.value = true
        scope.launch {
            delay(3000L)
            if (_isPlaying.value) _controlsVisible.value = false
        }
    }

    /** 隐藏控制栏 */
    fun hideControls() {
        _controlsVisible.value = false
    }

    /** 切换控制栏显隐 */
    fun toggleControls() {
        _controlsVisible.value = !_controlsVisible.value
        if (_controlsVisible.value) showControls()
    }

    // ========== 进度更新 ==========
    private fun startProgressUpdates() {
        stopProgressUpdates()
        progressJob = scope.launch {
            while (isActive && _player.isPlaying) {
                _currentPosition.value = _player.currentPosition
                _bufferPosition.value = _player.bufferedPosition
                _duration.value = _player.duration.coerceAtLeast(0L)
                delay(250L)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    // ========== 资源释放 ==========
    fun release() {
        stopProgressUpdates()
        _player.release()
        (this as? AutoCloseable)?.close()
    }

    /** 重置状态（切换播放源时调用） */
    fun reset() {
        stopProgressUpdates()
        _player.stop()
        _player.clearMediaItems()
        _currentPosition.value = 0L
        _duration.value = 0L
        _error.value = null
        _isPlaying.value = false
        _playbackState.value = Player.STATE_IDLE
    }
}
