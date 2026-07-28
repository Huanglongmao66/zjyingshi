package com.zjyingshi.app.ui.screen.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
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
import com.zjyingshi.app.util.toDurationText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.menu_history)) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, contentDescription = "返回") } }
            )
        }
    ) { padding ->
        if (uiState.loading) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Loading)
        } else if (uiState.error != null) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Error, onRetry = { viewModel.loadHistory() })
        } else if (uiState.list.isEmpty()) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Empty)
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(uiState.list) { item ->
                    ListItem(
                        headlineContent = { Text(item.seriesTitle) },
                        supportingContent = {
                            Text("第${item.episodeNumber}集 · ${item.progressSeconds.toDurationText()} / ${item.durationSeconds.toDurationText()}")
                        },
                        trailingContent = {
                            Row {
                                IconButton(onClick = {
                                    navController.navigate(ScreenRoute.player(item.seriesId, item.episodeId))
                                }) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "继续播放")
                                }
                                IconButton(onClick = { viewModel.deleteHistory(item.historyId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "删除")
                                }
                            }
                        },
                        modifier = Modifier.clickable {
                            navController.navigate(ScreenRoute.player(item.seriesId, item.episodeId))
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
