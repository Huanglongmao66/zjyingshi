package com.zjyingshi.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.zjyingshi.app.data.datastore.UserPreferences
import com.zjyingshi.app.data.network.ApiInterceptor
import com.zjyingshi.app.repository.UserRepository
import com.zjyingshi.app.ui.navigation.AppNavigation
import com.zjyingshi.app.ui.theme.ZjyingshiTheme
import com.zjyingshi.app.util.NetworkManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 主 Activity
 * 使用 Compose 构建UI，Hilt 注入依赖
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var userPreferences: UserPreferences
    @Inject lateinit var userRepository: UserRepository
    @Inject lateinit var apiInterceptor: ApiInterceptor
    @Inject lateinit var networkManager: NetworkManager

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 首次启动：获取或生成 deviceId，注册用户
        scope.launch {
            var deviceId = userPreferences.getDeviceId()
            if (deviceId.isNullOrEmpty()) {
                deviceId = android.provider.Settings.Secure.getString(
                    contentResolver, android.provider.Settings.Secure.ANDROID_ID
                ) ?: java.util.UUID.randomUUID().toString()
                userPreferences.setDeviceId(deviceId)
            }
            // 更新拦截器缓存
            apiInterceptor.updateCachedDeviceId(deviceId)

            // 如果未注册则自动注册
            val userId = userPreferences.userId.first()
            if (userId == null) {
                try {
                    userRepository.register(deviceId)
                } catch (e: Exception) { Log.w("MainActivity", "register failed", e) }
            }
        }

        setContent {
            ZjyingshiTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        networkManager.register()
    }

    override fun onDestroy() {
        super.onDestroy()
        networkManager.unregister()
        scope.cancel()
    }
}
