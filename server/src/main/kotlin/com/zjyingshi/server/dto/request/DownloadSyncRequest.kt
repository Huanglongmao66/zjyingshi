package com.zjyingshi.server.dto.request

import javax.validation.constraints.Min
import javax.validation.constraints.NotNull

/**
 * 下载任务同步请求
 */
data class DownloadSyncRequest(
    /** 集数ID */
    @field:NotNull(message = "集数ID不能为空")
    val episodeId: Long,

    /** 任务状态：0等待 1下载中 2暂停 3完成 4失败 */
    val taskStatus: Int = 0,

    /** 总字节数 */
    @field:Min(0, message = "总字节数不能为负")
    val totalBytes: Long = 0,

    /** 已下载字节数 */
    @field:Min(0, message = "已下载字节数不能为负")
    val downloadedBytes: Long = 0
)
