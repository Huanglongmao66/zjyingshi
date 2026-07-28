package com.zjyingshi.app.ui.screen.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.model.Episode
import com.zjyingshi.app.data.model.SeriesDetail
import com.zjyingshi.app.player.PlayerManager
import com.zjyingshi.app.repository.PlayHistoryRepository
import com.zjyingshi.app.repository.SeriesRepository
import com.zjyingshi.app.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 播放页 ViewModel
 * 负责管理播放器状态与播放进度同步
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerManager: PlayerManager,
    private val seriesRepository: SeriesRepository,
    private val historyRepository: PlayHistoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val seriesId: Long = savedStateHandle.get<Long>("seriesId") ?: 0L
    private val episodeId: Long = savedStateHandle.get<Long>("episodeId") ?: 0L

    data class PlayerUiState(
        val seriesDetail: SeriesDetail? = null,
        val currentEpisode: Episode? = null,
        val currentPositionMs: Long = 0L,
        val durationMs: Long = 0L,
        val isPlaying: Boolean = false,
        val isLoading: Boolean = true,
        val error: String? = null,
        val speed: Float = 1.0f,
        val quality: String = "sd",
        val isFullscreen: Boolean = false
    )
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var syncJob: Job? = null
    private var lastSyncedMs: Long = 0L

    init {
        loadEpisodeInfo()
        observePlayerState()
    }

    /** 加载剧集与集数信息 */
    private fun loadEpisodeInfo() {
        viewModelScope.launch {
            try {
                val resp = seriesRepository.getSeriesDetail(seriesId)
                if (resp.isSuccess() && resp.data != null) {
                    val detail = resp.data
                    val episode = detail.episodes.find { it.episodeId == episodeId }
                    _uiState.value = _uiState.value.copy(
                        seriesDetail = detail,
                        currentEpisode = episode,
                        isLoading = false
                    )
                    // 自动播放视频
                    episode?.let {
                        playVideo(it.videoUrl, it.title, 0L)
                    }
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = resp.message)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    /** 观察播放器状态并同步到UI */
    private fun observePlayerState() {
        viewModelScope.launch {
            launch { playerManager.currentPosition.collect { pos ->
                _uiState.value = _uiState.value.copy(currentPositionMs = pos)
                // 每5秒或超过10秒时同步进度
                if (pos - lastSyncedMs > 10_000L || pos > _uiState.value.durationMs * Constants.PLAY_FINISH_THRESHOLD) {
                    syncProgressToServer()
                    lastSyncedMs = pos
                }
            }}
            launch { playerManager.duration.collect { dur ->
                _uiState.value = _uiState.value.copy(durationMs = dur)
            }}
            launch { playerManager.isPlaying.collect { playing ->
                _uiState.value = _uiState.value.copy(isPlaying = playing)
            }}
            launch { playerManager.speed.collect { s ->
                _uiState.value = _uiState.value.copy(speed = s)
            }}
        }
    }

    /** 播放指定视频 */
    fun playVideo(url: String, title: String? = null, positionMs: Long = 0L) {
        playerManager.reset()
        playerManager.play(url, title)
        if (positionMs > 0L) playerManager.seekTo(positionMs)
        _uiState.value = _uiState.value.copy(isLoading = false, error = null)
    }

    /** 暂停 */
    fun pause() = playerManager.pause()

    /** 播放 */
    fun play() = playerManager.play()

    /** 切换播放/暂停 */
    fun togglePlayPause() {
        playerManager.togglePlayPause()
    }

    /** 跳转到指定位置 */
    fun seekTo(ms: Long) {
        playerManager.seekTo(ms)
    }

    /** 快进10秒 */
    fun forward() {
        playerManager.forward(Constants.PLAYER_SEEK_STEP_MS)
    }

    /** 快退10秒 */
    fun rewind() {
        playerManager.rewind(Constants.PLAYER_SEEK_STEP_MS)
    }

    /** 设置倍速 */
    fun setSpeed(speed: Float) {
        playerManager.setSpeed(speed)
        _uiState.value = _uiState.value.copy(speed = speed)
    }

    /** 切换全屏 */
    fun toggleFullscreen() {
        _uiState.value = _uiState.value.copy(isFullscreen = !_uiState.value.isFullscreen)
    }

    /** 同步进度到服务器 */
    private fun syncProgressToServer() {
        val state = _uiState.value
        val episode = state.currentEpisode ?: return
        val seriesId = state.seriesDetail?.seriesId ?: return
        viewModelScope.launch {
            try {
                val progressSec = (state.currentPositionMs / 1000L).toInt()
                val durationSec = (state.durationMs / 1000L).toInt()
                val isFinished = state.currentPositionMs >= state.durationMs * Constants.PLAY_FINISH_THRESHOLD
                historyRepository.syncProgress(seriesId, episodeId, progressSec, durationSec, isFinished)
            } catch (_: Exception) { /* 忽略同步失败 */ }
        }
    }

    /** 页面销毁时保存进度 */
    fun onPageDestroy() {
        syncProgressToServer()
        playerManager.pause()
    }

    /** 获取PlayerManager实例 */
    fun getPlayerManager(): PlayerManager = playerManager
}
