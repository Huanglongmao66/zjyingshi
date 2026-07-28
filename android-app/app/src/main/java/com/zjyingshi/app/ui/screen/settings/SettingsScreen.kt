package com.zjyingshi.app.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.zjyingshi.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.menu_settings)) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, contentDescription = "返回") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            // 默认倍速
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_play_speed)) },
                trailingContent = {
                    var expanded by remember { mutableStateOf(false) }
                    val speeds = listOf("0.5", "1.0", "1.25", "1.5", "2.0")
                    Box {
                        TextButton(onClick = { expanded = true }) { Text("${uiState.playSpeed}x") }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            speeds.forEach { speed ->
                                DropdownMenuItem(text = { Text("${speed}x") }, onClick = { viewModel.setPlaySpeed(speed); expanded = false })
                            }
                        }
                    }
                }
            )
            Divider()
            // 默认画质
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_quality)) },
                trailingContent = {
                    Row {
                        FilterChip(selected = uiState.defaultQuality == "sd", onClick = { viewModel.setDefaultQuality("sd") }, label = { Text("标清") })
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(selected = uiState.defaultQuality == "hd", onClick = { viewModel.setDefaultQuality("hd") }, label = { Text("高清") })
                    }
                }
            )
            Divider()
            // 自动播放
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_auto_play)) },
                trailingContent = { Switch(checked = uiState.autoPlay, onCheckedChange = { viewModel.setAutoPlay(it) }) }
            )
            Divider()
            // 默认静音
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_mute)) },
                trailingContent = { Switch(checked = uiState.muteDefault, onCheckedChange = { viewModel.setMuteDefault(it) }) }
            )
            Divider()
            // 关于
            ListItem(
                headlineContent = { Text(stringResource(R.string.settings_about)) },
                trailingContent = { Text("v1.0.0") }
            )
        }
    }
}
