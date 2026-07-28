package com.zjyingshi.server.controller

import com.zjyingshi.server.common.ApiResponse
import com.zjyingshi.server.dto.response.HomeRecommendResponse
import com.zjyingshi.server.service.SeriesService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * 首页控制器
 */
@RestController
@RequestMapping("/api/v1/home")
class HomeController(
    private val seriesService: SeriesService
) {
    /**
     * 首页推荐（热门 + 最新 + 推荐）
     * GET /api/v1/home/recommend
     */
    @GetMapping("/recommend")
    fun recommend(): ApiResponse<HomeRecommendResponse> {
        val result = seriesService.getHomeRecommend()
        return ApiResponse.success(result)
    }
}
