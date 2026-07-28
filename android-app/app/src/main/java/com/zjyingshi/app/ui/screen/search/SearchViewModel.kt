package com.zjyingshi.app.ui.screen.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.model.Series
import com.zjyingshi.app.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository
) : ViewModel() {
    data class SearchUiState(
        val keyword: String = "",
        val loading: Boolean = false,
        val results: List<Series> = emptyList(),
        val hasSearched: Boolean = false,
        val error: String? = null
    )
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onKeywordChange(keyword: String) {
        _uiState.value = _uiState.value.copy(keyword = keyword)
    }

    fun search() {
        val keyword = _uiState.value.keyword.trim()
        if (keyword.isEmpty()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, hasSearched = true)
            try {
                val resp = seriesRepository.searchSeries(keyword)
                if (resp.isSuccess() && resp.data != null) {
                    _uiState.value = _uiState.value.copy(loading = false, results = resp.data.list)
                } else {
                    _uiState.value = _uiState.value.copy(loading = false, error = resp.message)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(loading = false, error = e.message)
            }
        }
    }
}
