package com.zjyingshi.app.ui.screen.spider

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.player.PlayerManager
import com.zjyingshi.app.repository.SpiderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 视频源播放 ViewModel
 * 接收视频页面URL，调用后端获取播放地址，用 PlayerManager 播放
 */
@HiltViewModel
class SpiderPlayerViewModel @Inject constructor(
    private val repository: SpiderRepository,
    private val playerManager: PlayerManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val videoUrl: String = savedStateHandle.get<String>("videoUrl") ?: ""
    private val videoTitle: String = savedStateHandle.get<String>("title") ?: ""

    data class PlayerUiState(
        val title: String = "",
        val playUrl: String = "",
        val isLoading: Boolean = true,
        val isPlaying: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(PlayerUiState(title = videoTitle))
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        loadPlayUrl()
    }

    /** 从后端获取播放地址并播放 */
    fun loadPlayUrl() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val resp = repository.getPlayUrl(videoUrl)
                if (resp.isSuccess() && resp.data != null && resp.data.playUrl.isNotEmpty()) {
                    val playUrl = resp.data.playUrl
                    val headers = if (resp.data.referer.isNotEmpty()) {
                        mapOf("Referer" to resp.data.referer, "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/117.0.0.0 Safari/537.36")
                    } else null
                    _uiState.value = _uiState.value.copy(
                        playUrl = playUrl,
                        isLoading = false,
                        isPlaying = true
                    )
                    playerManager.reset()
                    playerManager.play(playUrl, videoTitle, headers)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resp.message.ifEmpty { "获取播放地址失败" }
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "网络错误"
                )
            }
        }
    }

    fun retry() = loadPlayUrl()

    fun getPlayerManager(): PlayerManager = playerManager

    override fun onCleared() {
        playerManager.pause()
    }
}
