package com.zjyingshi.app.ui.screen.spider

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController

/**
 * 视频源播放页面
 * 从后端获取 m3u8 播放地址，直接用 ExoPlayer 播放
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpiderPlayerScreen(
    navController: NavController,
    viewModel: SpiderPlayerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val playerManager = viewModel.getPlayerManager()

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        playerManager.pause()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // 视频播放器
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = playerManager.player
                    keepScreenOn = true
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // 加载状态
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )
        }

        // 错误提示
        uiState.error?.let { error ->
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Error, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(16.dp))
                Text(error, color = Color.White, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                TextButton(onClick = { viewModel.retry() }) {
                    Text("重试", color = Color.White)
                }
            }
        }

        // 控制栏
        if (uiState.isPlaying && uiState.error == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = MutableInteractionSource(),
                        indication = null,
                        onClick = { playerManager.toggleControls() }
                    )
            ) {
                // 顶部栏
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Color(0x99000000))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = Color.White)
                    }
                    Text(
                        text = uiState.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 中央播放/暂停
                IconButton(
                    onClick = { playerManager.togglePlayPause() },
                    modifier = Modifier.align(Alignment.Center).size(72.dp)
                ) {
                    Icon(
                        imageVector = if (playerManager.isPlaying.value) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }

                // 底部控制栏
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0x99000000))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    val progress = if (playerManager.duration.value > 0L) {
                        (playerManager.currentPosition.value.toFloat() / playerManager.duration.value.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    var isDragging by remember { mutableStateOf(false) }
                    var dragPosition by remember { mutableStateOf(0f) }

                    Slider(
                        value = if (isDragging) dragPosition else progress,
                        onValueChange = { dragPosition = it; isDragging = true },
                        onValueChangeFinished = {
                            playerManager.seekTo((dragPosition * playerManager.duration.value).toLong())
                            isDragging = false
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { playerManager.rewind() }) {
                            Icon(Icons.Default.Replay10, contentDescription = "快退", tint = Color.White)
                        }
                        IconButton(onClick = { playerManager.togglePlayPause() }) {
                            Icon(
                                imageVector = if (playerManager.isPlaying.value) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null, tint = Color.White
                            )
                        }
                        IconButton(onClick = { playerManager.forward() }) {
                            Icon(Icons.Default.Forward10, contentDescription = "快进", tint = Color.White)
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "${formatTime(playerManager.currentPosition.value)} / ${formatTime(playerManager.duration.value)}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val seconds = (ms / 1000L)
    val minutes = seconds / 60
    val remain = seconds % 60
    return "${String.format("%02d", minutes)}:${String.format("%02d", remain)}"
}
