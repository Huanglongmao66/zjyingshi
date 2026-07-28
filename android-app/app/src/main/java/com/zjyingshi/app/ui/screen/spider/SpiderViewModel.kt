package com.zjyingshi.app.ui.screen.spider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyingshi.app.data.model.SpiderCategory
import com.zjyingshi.app.data.model.SpiderVideo
import com.zjyingshi.app.repository.SpiderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 视频源 ViewModel
 */
@HiltViewModel
class SpiderViewModel @Inject constructor(
    private val repository: SpiderRepository
) : ViewModel() {

    data class SpiderUiState(
        val categories: List<SpiderCategory> = emptyList(),
        val selectedCategoryUrl: String = "",
        val videos: List<SpiderVideo> = emptyList(),
        val page: Int = 1,
        val isLoading: Boolean = false,
        val isInitializing: Boolean = true,
        val error: String? = null,
        val isSearching: Boolean = false,
        val searchKeyword: String = ""
    )

    private val _uiState = MutableStateFlow(SpiderUiState())
    val uiState: StateFlow<SpiderUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    /** 加载分类列表 */
    fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val resp = repository.getCategories()
                if (resp.isSuccess() && resp.data != null && resp.data.isNotEmpty()) {
                    val categories = resp.data
                    val firstUrl = categories.first().typeId
                    _uiState.value = _uiState.value.copy(
                        categories = categories,
                        selectedCategoryUrl = firstUrl,
                        isLoading = false,
                        isInitializing = false,
                        page = 1,
                        videos = emptyList()
                    )
                    loadVideos(firstUrl, 1)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isInitializing = false,
                        error = resp.message.ifEmpty { "未获取到分类" }
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isInitializing = false,
                    error = e.message ?: "网络错误"
                )
            }
        }
    }

    /** 选择分类 */
    fun selectCategory(url: String) {
        if (url == _uiState.value.selectedCategoryUrl) return
        _uiState.value = _uiState.value.copy(
            selectedCategoryUrl = url,
            page = 1,
            videos = emptyList(),
            isSearching = false,
            searchKeyword = ""
        )
        loadVideos(url, 1)
    }

    /** 加载视频列表 */
    fun loadVideos(url: String, page: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val resp = repository.getVideoList(url, page)
                if (resp.isSuccess() && resp.data != null) {
                    val currentVideos = if (page == 1) emptyList() else _uiState.value.videos
                    _uiState.value = _uiState.value.copy(
                        videos = currentVideos + resp.data,
                        page = page,
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = resp.message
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

    /** 加载更多 */
    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isSearching) return
        if (state.searchKeyword.isNotEmpty()) {
            search(state.searchKeyword, state.page + 1)
        } else {
            loadVideos(state.selectedCategoryUrl, state.page + 1)
        }
    }

    /** 搜索 */
    fun search(keyword: String, page: Int = 1) {
        if (keyword.isBlank()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                isSearching = page == 1,
                searchKeyword = keyword,
                error = null,
                videos = if (page == 1) emptyList() else _uiState.value.videos
            )
            try {
                val resp = repository.search(keyword, page)
                if (resp.isSuccess() && resp.data != null) {
                    _uiState.value = _uiState.value.copy(
                        videos = resp.data,
                        page = page,
                        isLoading = false,
                        isSearching = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSearching = false,
                        error = resp.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSearching = false,
                    error = e.message ?: "搜索失败"
                )
            }
        }
    }

    /** 清除搜索 */
    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchKeyword = "",
            isSearching = false,
            page = 1,
            videos = emptyList()
        )
        loadVideos(_uiState.value.selectedCategoryUrl, 1)
    }
}
