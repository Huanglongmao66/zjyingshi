package com.zjyingshi.app.ui.screen.category

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
fun CategoryScreen(
    navController: NavController,
    viewModel: CategoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        // 仅在分类列表加载完成后再渲染 TabRow，避免 ScrollableTabRow 在 selectedTabIndex=0
        // 但 tabList 为空时抛出 IndexOutOfBoundsException
        if (uiState.categories.isNotEmpty()) {
            ScrollableTabRow(
                selectedTabIndex = uiState.categories.indexOfFirst { it.categoryId == uiState.selectedCategoryId }.coerceAtLeast(0)
            ) {
                uiState.categories.forEach { category ->
                    Tab(
                        selected = category.categoryId == uiState.selectedCategoryId,
                        onClick = { viewModel.selectCategory(category.categoryId) },
                        text = { Text(category.name) }
                    )
                }
            }
        }
        if (uiState.loading) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Loading)
        } else if (uiState.error != null) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Error, onRetry = {
                viewModel.loadSeries(uiState.selectedCategoryId, 1)
            })
        } else if (uiState.seriesList.isEmpty()) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Empty)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.seriesList) { series ->
                    SeriesCard(
                        series = series,
                        onClick = { navController.navigate(ScreenRoute.seriesDetail(series.seriesId)) }
                    )
                }
            }
        }
    }
}
