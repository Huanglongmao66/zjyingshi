package com.zjyingshi.app.util

/**
 * 格式化扩展函数
 */

/** 秒数转时长文本（如 "45:30"） */
fun Int.toDurationText(): String {
    val h = this / 3600
    val m = (this % 3600) / 60
    val s = this % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
           else String.format("%02d:%02d", m, s)
}

/** 字节数转文件大小文本 */
fun Long.toFileSizeText(): String {
    if (this < 1024) return "${this}B"
    if (this < 1024 * 1024) return String.format("%.1fKB", this / 1024.0)
    if (this < 1024 * 1024 * 1024) return String.format("%.1fMB", this / (1024.0 * 1024))
    return String.format("%.2fGB", this / (1024.0 * 1024 * 1024))
}

/** 下载百分比 */
fun Long.toPercent(total: Long): Int {
    if (total <= 0) return 0
    return ((this * 100) / total).toInt().coerceIn(0, 100)
}
