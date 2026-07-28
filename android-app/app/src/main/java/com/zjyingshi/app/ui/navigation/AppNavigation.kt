package com.zjyingshi.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zjyingshi.app.R
import com.zjyingshi.app.ui.screen.category.CategoryScreen
import com.zjyingshi.app.ui.screen.detail.SeriesDetailScreen
import com.zjyingshi.app.ui.screen.download.DownloadScreen
import com.zjyingshi.app.ui.screen.favorite.FavoriteScreen
import com.zjyingshi.app.ui.screen.history.HistoryScreen
import com.zjyingshi.app.ui.screen.home.HomeScreen
import com.zjyingshi.app.ui.screen.player.PlayerScreen
import com.zjyingshi.app.ui.screen.profile.ProfileScreen
import com.zjyingshi.app.ui.screen.search.SearchScreen
import com.zjyingshi.app.ui.screen.settings.SettingsScreen
import com.zjyingshi.app.ui.screen.spider.SpiderPlayerScreen
import com.zjyingshi.app.ui.screen.spider.SpiderScreen

/** 底部导航Tab项 */
data class BottomItem(val route: String, val labelRes: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector)

val bottomItems = listOf(
    BottomItem(ScreenRoute.HOME, R.string.tab_home, Icons.Default.Home),
    BottomItem(ScreenRoute.CATEGORY, R.string.tab_category, Icons.Default.Category),
    BottomItem(ScreenRoute.SPIDER, R.string.tab_spider, Icons.Default.Explore),
    BottomItem(ScreenRoute.PROFILE, R.string.tab_profile, Icons.Default.Person)
)

/**
 * 应用主导航
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(ScreenRoute.HOME, ScreenRoute.CATEGORY, ScreenRoute.SPIDER, ScreenRoute.PROFILE)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(ScreenRoute.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ScreenRoute.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ScreenRoute.HOME) { HomeScreen(navController) }
            composable(ScreenRoute.CATEGORY) { CategoryScreen(navController) }
            composable(ScreenRoute.SPIDER) { SpiderScreen(navController) }
            composable(ScreenRoute.PROFILE) { ProfileScreen(navController) }
            composable(ScreenRoute.SEARCH) { SearchScreen(navController) }
            composable(
                ScreenRoute.SERIES_DETAIL,
                arguments = listOf(navArgument("seriesId") { type = NavType.LongType })
            ) { SeriesDetailScreen(navController) }
            composable(
                ScreenRoute.PLAYER,
                arguments = listOf(
                    navArgument("seriesId") { type = NavType.LongType },
                    navArgument("episodeId") { type = NavType.LongType }
                )
            ) { PlayerScreen(navController) }
            composable(ScreenRoute.SETTINGS) { SettingsScreen(navController) }
            composable(ScreenRoute.DOWNLOADS) { DownloadScreen(navController) }
            composable(ScreenRoute.HISTORY) { HistoryScreen(navController) }
            composable(ScreenRoute.FAVORITES) { FavoriteScreen(navController) }
            composable(
                ScreenRoute.SPIDER_PLAYER,
                arguments = listOf(
                    navArgument("videoUrl") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType }
                )
            ) { SpiderPlayerScreen(navController) }
        }
    }
}
