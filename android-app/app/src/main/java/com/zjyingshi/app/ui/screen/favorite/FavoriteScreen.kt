package com.zjyingshi.app.ui.screen.favorite

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.zjyingshi.app.R
import com.zjyingshi.app.ui.components.StatePage
import com.zjyingshi.app.ui.navigation.ScreenRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(
    navController: NavController,
    viewModel: FavoriteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.menu_favorites)) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, contentDescription = "返回") } }
            )
        }
    ) { padding ->
        if (uiState.loading) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Loading)
        } else if (uiState.error != null) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Error, onRetry = { viewModel.loadFavorites() })
        } else if (uiState.list.isEmpty()) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Empty)
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(uiState.list) { item ->
                    ListItem(
                        headlineContent = { Text(item.title) },
                        supportingContent = { Text("${item.totalEpisodes}集 · ${item.rating}分") },
                        trailingContent = {
                            IconButton(onClick = { viewModel.removeFavorite(item.seriesId) }) {
                                Icon(Icons.Default.Favorite, contentDescription = "取消收藏", tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        modifier = Modifier.clickable { navController.navigate(ScreenRoute.seriesDetail(item.seriesId)) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
