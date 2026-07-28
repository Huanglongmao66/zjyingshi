package com.zjyingshi.app.util

/**
 * 全局常量
 */
object Constants {
    /** 请求头-设备标识 */
    const val HEADER_DEVICE_ID = "X-Device-Id"
    /** 默认页码 */
    const val DEFAULT_PAGE = 1
    /** 默认每页条数 */
    const val DEFAULT_PAGE_SIZE = 20
    /** 搜索历史最大保留条数 */
    const val SEARCH_HISTORY_MAX = 10
    /** 播放进度同步间隔（毫秒） */
    const val PLAY_PROGRESS_SYNC_INTERVAL_MS = 5000L
    /** 播放完成判断阈值 */
    const val PLAY_FINISH_THRESHOLD = 0.95f
    /** 播放器控制栏自动隐藏延迟（毫秒） */
    const val PLAYER_CONTROLLER_HIDE_DELAY_MS = 3000L
    /** 快进/快退步长（毫秒） */
    const val PLAYER_SEEK_STEP_MS = 10000L
}
