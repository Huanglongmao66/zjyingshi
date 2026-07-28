package com.zjyingshi.server.dto.request

import javax.validation.constraints.Pattern
import javax.validation.constraints.Size

/**
 * 用户配置更新请求
 */
data class UserConfigUpdateRequest(
    /** 默认倍速 */
    @field:Pattern(regexp = "^(0\\.5|1\\.0|1\\.25|1\\.5|2\\.0)$", message = "倍速值非法")
    val playSpeed: String? = null,

    /** 默认画质 */
    @field:Pattern(regexp = "^(sd|hd)$", message = "画质值非法")
    val defaultQuality: String? = null,

    /** 自动播放：0关 1开 */
    val autoPlay: Int? = null,

    /** 默认静音：0关 1开 */
    val muteDefault: Int? = null
)
