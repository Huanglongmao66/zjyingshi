package com.zjyingshi.app.ui.screen.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.network.ZjyApiService
import com.zjyingshi.app.repository.PlayHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val apiService: ZjyApiService,
    private val historyRepository: PlayHistoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val episodeId: Long = savedStateHandle.get<Long>("episodeId") ?: 0L
    data class PlayerUiState(
        val videoUrl: String = "",
        val title: String = "",
        val isPlaying: Boolean = false,
        val progressMs: Long = 0L,
        val durationMs: Long = 0L,
        val speed: Float = 1.0f,
        val quality: String = "sd"
    )
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    fun onProgressChanged(progressMs: Long, durationMs: Long) {
        _uiState.value = _uiState.value.copy(progressMs = progressMs, durationMs = durationMs)
    }

    fun onPlayStateChanged(isPlaying: Boolean) {
        _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
    }

    fun setSpeed(speed: Float) {
        _uiState.value = _uiState.value.copy(speed = speed)
    }

    fun syncProgress(seriesId: Long, episodeId: Long, progressSeconds: Int, durationSeconds: Int) {
        viewModelScope.launch {
            try {
                val isFinished = progressSeconds.toFloat() / durationSeconds.toFloat() >= 0.95f
                historyRepository.syncProgress(seriesId, episodeId, progressSeconds, durationSeconds, isFinished)
            } catch (e: Exception) { /* 忽略同步错误 */ }
        }
    }
}
