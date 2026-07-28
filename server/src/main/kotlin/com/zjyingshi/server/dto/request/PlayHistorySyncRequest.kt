package com.zjyingshi.server.dto.request

import javax.validation.constraints.Min
import javax.validation.constraints.NotNull

/**
 * 播放进度同步请求
 */
data class PlayHistorySyncRequest(
    /** 剧集ID */
    @field:NotNull(message = "剧集ID不能为空")
    val seriesId: Long,

    /** 集数ID */
    @field:NotNull(message = "集数ID不能为空")
    val episodeId: Long,

    /** 当前播放进度（秒） */
    @field:Min(0, message = "进度不能为负")
    val progressSeconds: Int = 0,

    /** 总时长（秒） */
    @field:Min(0, message = "时长不能为负")
    val durationSeconds: Int = 0,

    /** 是否已看完 */
    val isFinished: Boolean = false
)
