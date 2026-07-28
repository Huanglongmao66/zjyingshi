package com.zjyingshi.app.data.network

import com.zjyingshi.app.data.datastore.UserPreferences
import com.zjyingshi.app.util.Constants
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * API 拦截器
 * 自动添加 X-Device-Id 请求头
 * 使用内存缓存避免每次请求都 runBlocking 读取 DataStore
 */
@Singleton
class ApiInterceptor @Inject constructor(
    private val userPreferences: UserPreferences
) : Interceptor {

    /** 内存缓存的 deviceId，避免每次请求都阻塞读 DataStore */
    private val cachedDeviceId = AtomicReference<String?>(null)

    override fun intercept(chain: Interceptor.Chain): Response {
        var deviceId = cachedDeviceId.get()
        if (deviceId == null) {
            deviceId = runBlocking { userPreferences.getDeviceId() } ?: ""
            cachedDeviceId.set(deviceId)
        }
        val request = chain.request().newBuilder()
            .addHeader(Constants.HEADER_DEVICE_ID, deviceId)
            .build()
        return chain.proceed(request)
    }

    /** 当 deviceId 变更时更新缓存 */
    fun updateCachedDeviceId(deviceId: String) {
        cachedDeviceId.set(deviceId)
    }
}
