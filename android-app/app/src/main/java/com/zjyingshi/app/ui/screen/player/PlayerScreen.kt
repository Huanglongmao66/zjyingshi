package com.zjyingshi.app.ui.screen.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.zjyingshi.app.player.PlayerManager

/**
 * 播放页
 * 完整的视频播放界面，包含进度控制、倍速、全屏等功能
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    navController: NavController,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp
    val lifecycleOwner = LocalLifecycleOwner.current

    // 从ViewModel获取PlayerManager并绑定
    val playerManager = viewModel.getPlayerManager()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onPageDestroy()
                Lifecycle.Event.ON_RESUME -> { }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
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
                color = MaterialTheme.colorScheme.primary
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
            }
        }

        // 控制栏
        AnimatedVisibility(
            visible = uiState.isPlaying || uiState.isLoading,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize().clickable(
                interactionSource = MutableInteractionSource(),
                indication = null,
                onClick = { playerManager.toggleControls() }
            )
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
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
                        text = uiState.currentEpisode?.let { "第${it.episodeNumber}集" }
                            ?: uiState.currentEpisode?.title
                            ?: "",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    // 倍速
                    Box {
                        var showSpeedMenu by remember { mutableStateOf(false) }
                        TextButton(onClick = { showSpeedMenu = true }) {
                            Text("${uiState.speed}x", color = Color.White)
                        }
                        DropdownMenu(expanded = showSpeedMenu, onDismissRequest = { showSpeedMenu = false }) {
                            listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                                DropdownMenuItem(
                                    text = { Text("${speed}x") },
                                    onClick = { viewModel.setSpeed(speed); showSpeedMenu = false }
                                )
                            }
                        }
                    }
                    // 全屏
                    IconButton(onClick = { viewModel.toggleFullscreen() }) {
                        Icon(
                            if (isLandscape) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                            contentDescription = "全屏",
                            tint = Color.White
                        )
                    }
                }

                // 中央播放/暂停
                IconButton(
                    onClick = { viewModel.togglePlayPause() },
                    modifier = Modifier.align(Alignment.Center).size(72.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (uiState.isPlaying) "暂停" else "播放",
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
                    val progress = if (uiState.durationMs > 0L) {
                        (uiState.currentPositionMs.toFloat() / uiState.durationMs.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    var isDragging by remember { mutableStateOf(false) }
                    var dragPosition by remember { mutableStateOf(0f) }

                    Slider(
                        value = if (isDragging) dragPosition else progress,
                        onValueChange = { dragPosition = it; isDragging = true },
                        onValueChangeFinished = {
                            viewModel.seekTo((dragPosition * uiState.durationMs).toLong())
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
                        IconButton(onClick = { viewModel.rewind() }) {
                            Icon(Icons.Default.Replay10, contentDescription = "快退", tint = Color.White)
                        }
                        IconButton(onClick = { viewModel.togglePlayPause() }) {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null, tint = Color.White
                            )
                        }
                        IconButton(onClick = { viewModel.forward() }) {
                            Icon(Icons.Default.Forward10, contentDescription = "快进", tint = Color.White)
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "${formatTime(uiState.currentPositionMs)} / ${formatTime(uiState.durationMs)}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

/** 格式化时间 */
private fun formatTime(ms: Long): String {
    val seconds = (ms / 1000L)
    val minutes = seconds / 60
    val remain = seconds % 60
    return "${String.format("%02d", minutes)}:${String.format("%02d", remain)}"
}
