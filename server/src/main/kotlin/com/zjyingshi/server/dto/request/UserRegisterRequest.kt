package com.zjyingshi.server.dto.request

import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

/**
 * 用户注册请求
 */
data class UserRegisterRequest(
    /** 设备标识 */
    @field:NotBlank(message = "设备标识不能为空")
    val deviceId: String,

    /** 用户昵称 */
    @field:Size(max = 64, message = "昵称长度不能超过64")
    val nickname: String? = null
)
