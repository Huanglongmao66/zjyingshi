package com.zjyingshi.app.ui.screen.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.zjyingshi.app.ui.components.SeriesCard
import com.zjyingshi.app.ui.components.StatePage
import com.zjyingshi.app.ui.navigation.ScreenRoute

@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        // 搜索栏
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "返回")
            }
            OutlinedTextField(
                value = uiState.keyword,
                onValueChange = { viewModel.onKeywordChange(it) },
                modifier = Modifier.weight(1f),
                placeholder = { Text("搜索剧集…") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { viewModel.search() }) {
                        Icon(Icons.Default.Search, contentDescription = "搜索")
                    }
                }
            )
        }
        // 结果区域
        if (uiState.loading) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Loading)
        } else if (uiState.hasSearched && uiState.results.isEmpty()) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Empty)
        } else if (uiState.error != null) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Error, onRetry = { viewModel.search() })
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.results) { series ->
                    SeriesCard(
                        series = series,
                        onClick = { navController.navigate(ScreenRoute.seriesDetail(series.seriesId)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
