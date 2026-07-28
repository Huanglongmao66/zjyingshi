package com.zjyingshi.app.ui.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.model.PlayHistoryItem
import com.zjyingshi.app.repository.PlayHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyRepository: PlayHistoryRepository
) : ViewModel() {
    data class HistoryUiState(
        val loading: Boolean = true,
        val list: List<PlayHistoryItem> = emptyList(),
        val error: String? = null
    )
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init { loadHistory() }

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.value = HistoryUiState(loading = true)
            try {
                val resp = historyRepository.getHistoryList()
                if (resp.isSuccess() && resp.data != null) {
                    _uiState.value = HistoryUiState(loading = false, list = resp.data.list)
                } else {
                    _uiState.value = HistoryUiState(loading = false, error = resp.message)
                }
            } catch (e: Exception) {
                _uiState.value = HistoryUiState(loading = false, error = e.message)
            }
        }
    }

    fun deleteHistory(historyId: Long) {
        viewModelScope.launch {
            historyRepository.deleteHistory(historyId)
            loadHistory()
        }
    }
}
