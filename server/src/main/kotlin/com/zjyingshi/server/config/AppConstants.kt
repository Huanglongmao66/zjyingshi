package com.zjyingshi.server.config

/**
 * 全局常量定义
 */
object AppConstants {
    /** 成功状态码 */
    const val CODE_SUCCESS = 200
    /** 请求参数错误 */
    const val CODE_BAD_REQUEST = 400
    /** 未授权 */
    const val CODE_UNAUTHORIZED = 401
    /** 禁止访问 */
    const val CODE_FORBIDDEN = 403
    /** 资源不存在 */
    const val CODE_NOT_FOUND = 404
    /** 请求过于频繁 */
    const val CODE_TOO_MANY_REQUESTS = 429
    /** 服务器内部错误 */
    const val CODE_INTERNAL_ERROR = 500

    /** 默认页码 */
    const val DEFAULT_PAGE = 1
    /** 默认每页条数 */
    const val DEFAULT_PAGE_SIZE = 20
    /** 单页最大条数 */
    const val MAX_PAGE_SIZE = 50

    /** 请求头-设备标识 */
    const val HEADER_DEVICE_ID = "X-Device-Id"
    /** 请求头-内容类型 */
    const val HEADER_CONTENT_TYPE = "Content-Type"
    /** JSON内容类型 */
    const val CONTENT_TYPE_JSON = "application/json"

    /** 用户状态-禁用 */
    const val USER_STATUS_DISABLED = 0
    /** 用户状态-正常 */
    const val USER_STATUS_NORMAL = 1

    /** 内容状态-下架 */
    const val CONTENT_STATUS_OFFLINE = 0
    /** 内容状态-上架 */
    const val CONTENT_STATUS_ONLINE = 1

    /** 下载状态-等待 */
    const val DOWNLOAD_PENDING = 0
    /** 下载状态-下载中 */
    const val DOWNLOAD_DOWNLOADING = 1
    /** 下载状态-暂停 */
    const val DOWNLOAD_PAUSED = 2
    /** 下载状态-完成 */
    const val DOWNLOAD_COMPLETED = 3
    /** 下载状态-失败 */
    const val DOWNLOAD_FAILED = 4
}
