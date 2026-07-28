package com.zjyingshi.app.ui.screen.download

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.database.entity.DownloadTaskEntity
import com.zjyingshi.app.repository.DownloadRepository
import com.zjyingshi.app.data.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val downloadRepository: DownloadRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {
    data class DownloadUiState(
        val loading: Boolean = true,
        val tasks: List<DownloadTaskEntity> = emptyList()
    )
    private val _uiState = MutableStateFlow(DownloadUiState())
    val uiState: StateFlow<DownloadUiState> = _uiState.asStateFlow()

    fun loadTasks() {
        viewModelScope.launch {
            userPreferences.userId.collect { uid ->
                val userId = uid ?: 0L
                downloadRepository.observeLocalTasks(userId).collect { tasks ->
                    _uiState.value = DownloadUiState(loading = false, tasks = tasks)
                }
            }
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch { downloadRepository.deleteTask(taskId) }
    }
}
