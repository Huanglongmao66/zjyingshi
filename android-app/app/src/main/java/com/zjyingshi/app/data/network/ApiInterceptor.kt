package com.zjyingshi.app.data.network

import com.zjyingshi.app.data.datastore.UserPreferences
import com.zjyingshi.app.util.Constants
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * API 拦截器
 * 自动添加 X-Device-Id 请求头
 */
@Singleton
class ApiInterceptor @Inject constructor(
    private val userPreferences: UserPreferences
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val deviceId = runBlocking { userPreferences.getDeviceId() } ?: ""
        val request = chain.request().newBuilder()
            .addHeader(Constants.HEADER_DEVICE_ID, deviceId)
            .build()
        return chain.proceed(request)
    }
}
