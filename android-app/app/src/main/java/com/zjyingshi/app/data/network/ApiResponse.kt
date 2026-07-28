package com.zjyingshi.app.data.network

import kotlinx.serialization.Serializable

/**
 * 统一API返回体
 * @param code 业务状态码，200为成功
 * @param message 提示信息
 * @param data 实际业务数据
 */
@Serializable
data class ApiResponse<T>(
    val code: Int = 0,
    val message: String = "",
    val data: T? = null
) {
    /** 是否成功 */
    fun isSuccess(): Boolean = code == 200
}
