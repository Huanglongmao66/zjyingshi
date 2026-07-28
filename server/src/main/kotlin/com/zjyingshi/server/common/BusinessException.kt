package com.zjyingshi.server.common

import com.zjyingshi.server.config.AppConstants

/**
 * 业务异常类
 * 用于在Service层抛出带有错误码的异常
 * @param code 错误码
 * @param message 错误信息
 */
class BusinessException(
    val code: Int,
    override val message: String
) : RuntimeException(message) {

    companion object {
        /** 参数错误异常 */
        fun badRequest(message: String) = BusinessException(AppConstants.CODE_BAD_REQUEST, message)

        /** 未授权异常 */
        fun unauthorized(message: String = "设备标识缺失或无效") = BusinessException(AppConstants.CODE_UNAUTHORIZED, message)

        /** 禁止访问异常 */
        fun forbidden(message: String = "无权限访问") = BusinessException(AppConstants.CODE_FORBIDDEN, message)

        /** 资源不存在异常 */
        fun notFound(message: String = "资源不存在") = BusinessException(AppConstants.CODE_NOT_FOUND, message)

        /** 请求过于频繁异常 */
        fun tooManyRequests(message: String = "请求过于频繁") = BusinessException(AppConstants.CODE_TOO_MANY_REQUESTS, message)

        /** 服务器内部错误异常 */
        fun internalError(message: String = "服务器内部错误") = BusinessException(AppConstants.CODE_INTERNAL_ERROR, message)
    }
}
