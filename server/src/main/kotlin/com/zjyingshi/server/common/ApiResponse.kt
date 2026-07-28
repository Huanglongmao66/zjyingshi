package com.zjyingshi.server.common

/**
 * 统一API返回体
 * @param code 业务状态码，200为成功
 * @param message 提示信息
 * @param data 实际业务数据
 */
data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
) {
    companion object {
        /**
         * 成功返回（带数据）
         */
        fun <T> success(data: T): ApiResponse<T> = ApiResponse(200, "success", data)

        /**
         * 成功返回（无数据）
         */
        fun <T> success(): ApiResponse<T> = ApiResponse(200, "success", null)

        /**
         * 失败返回
         */
        fun <T> error(code: Int, message: String): ApiResponse<T> = ApiResponse(code, message, null)
    }
}
