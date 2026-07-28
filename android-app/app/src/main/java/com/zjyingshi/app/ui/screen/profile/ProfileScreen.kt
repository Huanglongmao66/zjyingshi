package com.zjyingshi.app.ui.screen.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
    val userInfo by viewModel.userInfo.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部用户信息卡片
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "头像",
                    modifier = Modifier.size(64.dp).clip(CircleShape),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = userInfo.nickname,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ID: ${userInfo.userId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }
        HorizontalDivider()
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
