package com.zjyingshi.app.ui.screen.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.model.FavoriteItem
import com.zjyingshi.app.repository.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    data class FavoriteUiState(
        val loading: Boolean = true,
        val list: List<FavoriteItem> = emptyList(),
        val error: String? = null
    )
    private val _uiState = MutableStateFlow(FavoriteUiState())
    val uiState: StateFlow<FavoriteUiState> = _uiState.asStateFlow()

    init { loadFavorites() }

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = FavoriteUiState(loading = true)
            try {
                val resp = favoriteRepository.getFavoriteList()
                if (resp.isSuccess() && resp.data != null) {
                    _uiState.value = FavoriteUiState(loading = false, list = resp.data.list)
                } else {
                    _uiState.value = FavoriteUiState(loading = false, error = resp.message)
                }
            } catch (e: Exception) {
                _uiState.value = FavoriteUiState(loading = false, error = e.message)
            }
        }
    }

    /** 取消收藏 */
    fun removeFavorite(seriesId: Long) {
        viewModelScope.launch {
            try {
                favoriteRepository.removeFavorite(seriesId)
                // 从列表中移除
                _uiState.value = _uiState.value.copy(
                    list = _uiState.value.list.filterNot { it.seriesId == seriesId }
                )
            } catch (_: Exception) { /* 忽略 */ }
        }
    }
}
