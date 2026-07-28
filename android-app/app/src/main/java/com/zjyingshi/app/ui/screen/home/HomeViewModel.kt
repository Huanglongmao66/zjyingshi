package com.zjyingshi.app.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.model.HomeRecommend
import com.zjyingshi.app.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository
) : ViewModel() {
    // UI状态
    data class HomeUiState(
        val loading: Boolean = true,
        val recommend: HomeRecommend? = null,
        val error: String? = null
    )
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { loadRecommend() }

    fun loadRecommend() {
        viewModelScope.launch {
            _uiState.value = HomeUiState(loading = true)
            try {
                val resp = seriesRepository.getHomeRecommend()
                if (resp.isSuccess() && resp.data != null) {
                    _uiState.value = HomeUiState(loading = false, recommend = resp.data)
                } else {
                    _uiState.value = HomeUiState(loading = false, error = resp.message)
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState(loading = false, error = e.message)
            }
        }
    }
}
