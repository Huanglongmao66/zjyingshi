package com.zjyingshi.app.ui.screen.detail

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.zjyingshi.app.ui.components.EpisodeItem
import com.zjyingshi.app.ui.components.StatePage
import com.zjyingshi.app.ui.navigation.ScreenRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeriesDetailScreen(
    navController: NavController,
    viewModel: SeriesDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    if (uiState.loading) {
        StatePage(state = com.zjyingshi.app.ui.components.PageState.Loading)
        return
    }
    if (uiState.error != null || uiState.detail == null) {
        StatePage(state = com.zjyingshi.app.ui.components.PageState.Error, onRetry = { viewModel.loadDetail() })
        return
    }
    val detail = uiState.detail!!
    Scaffold { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            // 封面图 + 操作栏
            item {
                Box {
                    AsyncImage(
                        model = detail.coverUrl,
                        contentDescription = detail.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "返回", tint = androidx.compose.ui.graphics.Color.White)
                        }
                        Row {
                            IconButton(onClick = {
                                Toast.makeText(context, "下载功能开发中", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.Download, contentDescription = "下载", tint = androidx.compose.ui.graphics.Color.White)
                            }
                            IconButton(onClick = { viewModel.toggleFavorite() }) {
                                Icon(
                                    if (detail.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "收藏",
                                    tint = if (detail.isFavorite) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.White
                                )
                            }
                        }
                    }
                }
            }
            // 剧集信息
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(detail.title, style = MaterialTheme.typography.headlineLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    val metaText = listOfNotNull(
                        detail.region, detail.year?.toString(), "${detail.rating}分"
                    ).joinToString(" · ")
                    Text(metaText, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        detail.description ?: "",
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            // 集数列表标题
            item {
                Text(
                    "剧集列表",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            // 集数列表
            items(detail.episodes) { episode ->
                EpisodeItem(
                    episode = episode,
                    onClick = { navController.navigate(ScreenRoute.player(detail.seriesId, episode.episodeId)) }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}
