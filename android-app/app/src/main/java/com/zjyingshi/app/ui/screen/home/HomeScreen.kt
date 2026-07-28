package com.zjyingshi.app.ui.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.zjyingshi.app.ui.components.SearchBar
import com.zjyingshi.app.ui.components.SeriesCard
import com.zjyingshi.app.ui.components.SectionHeader
import com.zjyingshi.app.ui.components.StatePage
import com.zjyingshi.app.ui.navigation.ScreenRoute

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        SearchBar(onClick = { navController.navigate(ScreenRoute.SEARCH) })
        if (uiState.loading) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Loading)
        } else if (uiState.error != null) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Error, onRetry = { viewModel.loadRecommend() })
        } else {
            val recommend = uiState.recommend
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                if (recommend?.hotList?.isNotEmpty() == true) {
                    item { SectionHeader("热门剧集") }
                    item {
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp)) {
                            items(recommend.hotList.size) { index ->
                                val series = recommend.hotList[index]
                                SeriesCard(
                                    series = series,
                                    onClick = { navController.navigate(ScreenRoute.seriesDetail(series.seriesId)) },
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                        }
                    }
                }
                if (recommend?.newList?.isNotEmpty() == true) {
                    item { SectionHeader("最新上线") }
                    item {
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp)) {
                            items(recommend.newList.size) { index ->
                                val series = recommend.newList[index]
                                SeriesCard(
                                    series = series,
                                    onClick = { navController.navigate(ScreenRoute.seriesDetail(series.seriesId)) },
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                        }
                    }
                }
                if (recommend?.recommendList?.isNotEmpty() == true) {
                    item { SectionHeader("编辑推荐") }
                    item {
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp)) {
                            items(recommend.recommendList.size) { index ->
                                val series = recommend.recommendList[index]
                                SeriesCard(
                                    series = series,
                                    onClick = { navController.navigate(ScreenRoute.seriesDetail(series.seriesId)) },
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
