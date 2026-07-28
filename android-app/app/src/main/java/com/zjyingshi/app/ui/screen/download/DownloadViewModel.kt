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
import kotlinx.coroutines.flow.first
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
            val userId = userPreferences.userId.first() ?: 0L
            downloadRepository.observeLocalTasks(userId).collect { tasks ->
                _uiState.value = DownloadUiState(loading = false, tasks = tasks)
            }
        }
    }

    /** 暂停下载 */
    fun pauseTask(taskId: Long) {
        viewModelScope.launch {
            downloadRepository.updateTaskStatus(taskId, TASK_PAUSED)
        }
    }

    /** 恢复下载 */
    fun resumeTask(taskId: Long) {
        viewModelScope.launch {
            downloadRepository.updateTaskStatus(taskId, TASK_DOWNLOADING)
        }
    }

    /** 删除下载任务 */
    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            downloadRepository.deleteTask(taskId)
        }
    }

    companion object {
        const val TASK_DOWNLOADING = 1
        const val TASK_PAUSED = 2
        const val TASK_COMPLETED = 3
        const val TASK_FAILED = 4
    }
}
