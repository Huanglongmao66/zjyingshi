package com.zjyingshi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.zjyingshi.app.ui.navigation.AppNavigation
import com.zjyingshi.app.ui.theme.ZjyingshiTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 主 Activity
 * 使用 Compose 构建UI，Hilt 注入依赖
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZjyingshiTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }
}
