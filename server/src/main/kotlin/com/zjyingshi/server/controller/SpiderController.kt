package com.zjyingshi.server.controller

import com.zjyingshi.server.common.ApiResponse
import com.zjyingshi.server.service.SpiderService
import org.springframework.web.bind.annotation.*

/**
 * 视频源爬虫控制器
 */
@RestController
@RequestMapping("/api/v1/spider")
class SpiderController(
    private val spiderService: SpiderService
) {
    /** 获取分类列表 */
    @GetMapping("/categories")
    fun getCategories(
        @RequestParam(defaultValue = "https://madou.club") url: String
    ): ApiResponse<List<SpiderService.SpiderCategory>> {
        return try {
            ApiResponse.success(spiderService.getClassList(url))
        } catch (e: Exception) {
            ApiResponse.error(500, "获取分类失败: ${e.message}")
        }
    }

    /** 获取分类视频列表 */
    @GetMapping("/list")
    fun getVideoList(
        @RequestParam url: String,
        @RequestParam(defaultValue = "1") page: Int
    ): ApiResponse<List<SpiderService.SpiderVideo>> {
        return try {
            ApiResponse.success(spiderService.getVideoList(url, page))
        } catch (e: Exception) {
            ApiResponse.error(500, "获取列表失败: ${e.message}")
        }
    }

    /** 获取视频详情 */
    @GetMapping("/detail")
    fun getVideoDetail(
        @RequestParam url: String
    ): ApiResponse<SpiderService.SpiderDetail> {
        return try {
            ApiResponse.success(spiderService.getVideoDetail(url))
        } catch (e: Exception) {
            ApiResponse.error(500, "获取详情失败: ${e.message}")
        }
    }

    /** 获取播放地址 */
    @GetMapping("/play")
    fun getPlayUrl(
        @RequestParam url: String
    ): ApiResponse<SpiderService.SpiderPlayUrl> {
        return try {
            ApiResponse.success(spiderService.getVideoPlayUrl(url))
        } catch (e: Exception) {
            ApiResponse.error(500, "获取播放地址失败: ${e.message}")
        }
    }

    /** 搜索视频 */
    @GetMapping("/search")
    fun searchVideo(
        @RequestParam keyword: String,
        @RequestParam(defaultValue = "1") page: Int
    ): ApiResponse<List<SpiderService.SpiderVideo>> {
        return try {
            ApiResponse.success(spiderService.searchVideo(keyword, page))
        } catch (e: Exception) {
            ApiResponse.error(500, "搜索失败: ${e.message}")
        }
    }
}
