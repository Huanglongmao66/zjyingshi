package com.zjyingshi.server.dto.request

import javax.validation.constraints.NotNull

/**
 * 收藏请求
 */
data class FavoriteRequest(
    /** 剧集ID */
    @field:NotNull(message = "剧集ID不能为空")
    val seriesId: Long
)
