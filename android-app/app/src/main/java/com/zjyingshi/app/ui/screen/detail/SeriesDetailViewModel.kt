package com.zjyingshi.app.ui.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.model.SeriesDetail
import com.zjyingshi.app.repository.FavoriteRepository
import com.zjyingshi.app.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeriesDetailViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository,
    private val favoriteRepository: FavoriteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val seriesId: Long = savedStateHandle.get<Long>("seriesId") ?: 0L

    data class DetailUiState(
        val loading: Boolean = true,
        val detail: SeriesDetail? = null,
        val error: String? = null
    )
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init { loadDetail() }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.value = DetailUiState(loading = true)
            try {
                val resp = seriesRepository.getSeriesDetail(seriesId)
                if (resp.isSuccess() && resp.data != null) {
                    _uiState.value = DetailUiState(loading = false, detail = resp.data)
                } else {
                    _uiState.value = DetailUiState(loading = false, error = resp.message)
                }
            } catch (e: Exception) {
                _uiState.value = DetailUiState(loading = false, error = e.message)
            }
        }
    }

    fun toggleFavorite() {
        val detail = _uiState.value.detail ?: return
        viewModelScope.launch {
            try {
                if (detail.isFavorite) {
                    favoriteRepository.removeFavorite(detail.seriesId)
                } else {
                    favoriteRepository.addFavorite(detail.seriesId)
                }
                _uiState.value = _uiState.value.copy(
                    detail = detail.copy(isFavorite = !detail.isFavorite)
                )
            } catch (e: Exception) {
                // 忽略错误
            }
        }
    }
}
