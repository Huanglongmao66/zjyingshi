package com.zjyingshi.app.ui.screen.download

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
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
import com.zjyingshi.app.util.toFileSizeText
import com.zjyingshi.app.util.toPercent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadScreen(
    navController: NavController,
    viewModel: DownloadViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadTasks() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.menu_downloads)) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, contentDescription = "返回") } }
            )
        }
    ) { padding ->
        if (uiState.loading) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Loading)
        } else if (uiState.tasks.isEmpty()) {
            StatePage(state = com.zjyingshi.app.ui.components.PageState.Empty)
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(uiState.tasks) { task ->
                    ListItem(
                        headlineContent = { Text("${task.seriesTitle} 第${task.episodeNumber}集") },
                        supportingContent = {
                            Column {
                                Text("${task.downloadedBytes.toFileSizeText()} / ${task.totalBytes.toFileSizeText()}")
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = task.downloadedBytes.toPercent(task.totalBytes) / 100f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        },
                        trailingContent = {
                            Row {
                                when (task.taskStatus) {
                                    DownloadViewModel.TASK_DOWNLOADING -> {
                                        IconButton(onClick = { viewModel.pauseTask(task.id) }) {
                                            Icon(Icons.Default.Pause, contentDescription = "暂停")
                                        }
                                    }
                                    DownloadViewModel.TASK_PAUSED, DownloadViewModel.TASK_FAILED -> {
                                        IconButton(onClick = { viewModel.resumeTask(task.id) }) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "继续")
                                        }
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteTask(task.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "删除")
                                }
                            }
                        }
                    )
                    Divider()
                }
            }
        }
    }
}
