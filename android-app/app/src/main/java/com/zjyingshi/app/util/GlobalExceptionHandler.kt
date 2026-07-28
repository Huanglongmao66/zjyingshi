package com.zjyingshi.app.util

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException

/**
 * 全局异常处理器
 * 统一处理网络请求、业务逻辑等异常
 */
object GlobalExceptionHandler {

    data class ErrorUiState(
        val message: String = "",
        val code: Int = 0,
        val isVisible: Boolean = false,
        val canRetry: Boolean = false
    )

    private val _errorState = MutableStateFlow(ErrorUiState())
    val errorState: StateFlow<ErrorUiState> = _errorState.asStateFlow()

    /** 显示错误 */
    fun showError(message: String, code: Int = 0, canRetry: Boolean = false) {
        _errorState.value = ErrorUiState(
            message = message,
            code = code,
            isVisible = true,
            canRetry = canRetry
        )
    }

    /** 隐藏错误 */
    fun hideError() {
        _errorState.value = _errorState.value.copy(isVisible = false)
    }

    /** 处理异常 */
    fun handle(context: Context, throwable: Throwable, onRetry: (() -> Unit)? = null) {
        val (message, code, canRetry) = when (throwable) {
            is HttpException -> {
                when (throwable.code()) {
                    401 -> Triple("登录已过期，请重新登录", 401, true)
                    403 -> Triple("没有权限访问", 403, false)
                    404 -> Triple("资源不存在", 404, false)
                    500 -> Triple("服务器内部错误", 500, true)
                    in 500..599 -> Triple("服务器暂时不可用，请稍后重试", throwable.code(), true)
                    else -> Triple("请求失败：${throwable.message}", throwable.code(), true)
                }
            }
            is SocketTimeoutException -> Triple("连接超时，请检查网络", 0, true)
            is ConnectException -> Triple("无法连接服务器", 0, true)
            is IOException -> Triple("网络连接异常，请检查网络", 0, true)
            is IllegalStateException -> Triple(throwable.message ?: "数据解析错误", 0, false)
            else -> Triple(throwable.message ?: "未知错误", 0, false)
        }
        showError(message, code, onRetry != null)
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    /** 取消订阅错误（页面销毁时） */
    fun clear() {
        _errorState.value = ErrorUiState()
    }
}
