package com.zjyingshi.app.ui.screen.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.model.Category
import com.zjyingshi.app.data.model.PageResponse
import com.zjyingshi.app.data.model.Series
import com.zjyingshi.app.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository
) : ViewModel() {
    data class CategoryUiState(
        val loading: Boolean = true,
        val categories: List<Category> = emptyList(),
        val selectedCategoryId: Long = 0,
        val seriesList: List<Series> = emptyList(),
        val page: Int = 1,
        val total: Long = 0,
        val error: String? = null
    )
    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init { loadCategories() }

    fun loadCategories() {
        viewModelScope.launch {
            try {
                val resp = seriesRepository.getCategories()
                if (resp.isSuccess() && resp.data != null && resp.data.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(categories = resp.data, selectedCategoryId = resp.data[0].categoryId)
                    loadSeries(resp.data[0].categoryId, 1)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(loading = false, error = e.message)
            }
        }
    }

    fun selectCategory(categoryId: Long) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
        loadSeries(categoryId, 1)
    }

    fun loadSeries(categoryId: Long, page: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true)
            try {
                val resp = seriesRepository.getSeriesByCategory(categoryId, page)
                if (resp.isSuccess() && resp.data != null) {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        seriesList = resp.data.list,
                        page = page,
                        total = resp.data.total
                    )
                } else {
                    _uiState.value = _uiState.value.copy(loading = false, error = resp.message)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(loading = false, error = e.message)
            }
        }
    }
}
