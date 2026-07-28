package com.zjyingshi.server.dto.request

import javax.validation.constraints.NotEmpty

/**
 * 批量删除播放历史请求
 */
data class BatchDeleteHistoryRequest(
    /** 历史记录ID列表 */
    @field:NotEmpty(message = "历史记录ID列表不能为空")
    val historyIds: List<Long>
)
