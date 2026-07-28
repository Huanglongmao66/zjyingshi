package com.zjyingshi.server.common

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

/**
 * 全局异常处理器
 * 统一捕获并处理各类异常，返回标准 ApiResponse
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException::class)
    fun handleBusinessException(e: BusinessException): ApiResponse<Nothing> {
        logger.warn("业务异常: code={}, message={}", e.code, e.message)
        return ApiResponse(e.code, e.message, null)
    }

    /**
     * 处理参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleValidationException(e: MethodArgumentNotValidException): ApiResponse<Nothing> {
        val message = e.bindingResult.fieldErrors
            .joinToString("; ") { "${it.field}: ${it.defaultMessage}" }
        logger.warn("参数校验失败: {}", message)
        return ApiResponse(400, message, null)
    }

    /**
     * 处理缺失请求头异常
     */
    @ExceptionHandler(MissingRequestHeaderException::class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    fun handleMissingHeaderException(e: MissingRequestHeaderException): ApiResponse<Nothing> {
        logger.warn("缺失请求头: {}", e.headerName)
        return ApiResponse(401, "设备标识缺失或无效", null)
    }

    /**
     * 处理未知异常
     */
    @ExceptionHandler(Exception::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleException(e: Exception): ApiResponse<Nothing> {
        logger.error("服务器内部错误", e)
        return ApiResponse(500, "服务器内部错误", null)
    }
}
