package com.zjyingshi.app.ui.screen.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.zjyingshi.app.R
import com.zjyingshi.app.ui.navigation.ScreenRoute

@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部用户信息
        ListItem(
            headlineContent = { Text("追剧用户") },
            leadingContent = { Icon(Icons.Default.Person, contentDescription = null) }
        )
        Divider()
        // 菜单项
        ListItem(
            headlineContent = { Text(stringResource(R.string.menu_history)) },
            leadingContent = { Icon(Icons.Default.History, contentDescription = null) },
            modifier = Modifier.clickable { navController.navigate(ScreenRoute.HISTORY) }
        )
        ListItem(
            headlineContent = { Text(stringResource(R.string.menu_favorites)) },
            leadingContent = { Icon(Icons.Default.Favorite, contentDescription = null) },
            modifier = Modifier.clickable { navController.navigate(ScreenRoute.FAVORITES) }
        )
        ListItem(
            headlineContent = { Text(stringResource(R.string.menu_downloads)) },
            leadingContent = { Icon(Icons.Default.Download, contentDescription = null) },
            modifier = Modifier.clickable { navController.navigate(ScreenRoute.DOWNLOADS) }
        )
        ListItem(
            headlineContent = { Text(stringResource(R.string.menu_settings)) },
            leadingContent = { Icon(Icons.Default.Settings, contentDescription = null) },
            modifier = Modifier.clickable { navController.navigate(ScreenRoute.SETTINGS) }
        )
    }
}
