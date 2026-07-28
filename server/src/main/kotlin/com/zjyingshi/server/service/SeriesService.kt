package com.zjyingshi.server.service

import com.zjyingshi.server.common.BusinessException
import com.zjyingshi.server.config.AppConstants
import com.zjyingshi.server.config.RedisKeyConfig
import com.zjyingshi.server.dto.response.*
import com.zjyingshi.server.repository.EpisodeRepository
import com.zjyingshi.server.repository.FavoriteRepository
import com.zjyingshi.server.repository.SeriesRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service

/**
 * 剧集服务
 * 处理首页推荐、分类浏览、搜索、详情等业务
 */
@Service
class SeriesService(
    private val seriesRepository: SeriesRepository,
    private val episodeRepository: EpisodeRepository,
    private val favoriteRepository: FavoriteRepository,
    private val redisTemplate: RedisTemplate<String, Any>
) {
    /**
     * 首页推荐（热门 + 最新 + 推荐）
     */
    fun getHomeRecommend(): HomeRecommendResponse {
        // 尝试读缓存
        val cacheKey = RedisKeyConfig.HOME_RECOMMEND
        val cached = redisTemplate.opsForValue().get(cacheKey)
        if (cached is HomeRecommendResponse) {
            return cached
        }

        val pageable = PageRequest.of(0, 10)
        val hotList = seriesRepository
            .findByStatusAndIsHot(AppConstants.CONTENT_STATUS_ONLINE, 1, pageable)
            .map { it.toResponse() }

        val newList = seriesRepository
            .findByStatusAndIsNew(AppConstants.CONTENT_STATUS_ONLINE, 1, pageable)
            .map { it.toResponse() }

        // 推荐列表一期复用热门数据
        val recommendList = hotList.take(5)

        val response = HomeRecommendResponse(hotList, newList, recommendList)

        // 写入缓存
        redisTemplate.opsForValue().set(cacheKey, response)
        return response
    }

    /**
     * 按分类查询剧集列表
     */
    fun getSeriesByCategory(
        categoryId: Long,
        page: Int,
        size: Int,
        sort: String
    ): PageResponse<SeriesResponse> {
        val sortObj = when (sort) {
            "rating" -> Sort.by(Sort.Direction.DESC, "rating")
            "year" -> Sort.by(Sort.Direction.DESC, "year")
            else -> Sort.by(Sort.Direction.DESC, "createdAt")
        }
        val pageable = PageRequest.of(page - 1, size, sortObj)
        val seriesPage = seriesRepository.findByCategoryIdAndStatus(
            categoryId, AppConstants.CONTENT_STATUS_ONLINE, pageable
        )

        return PageResponse(
            total = seriesPage.totalElements,
            page = page,
            size = size,
            list = seriesPage.content.map { it.toResponse() }
        )
    }

    /**
     * 搜索剧集
     */
    fun searchSeries(keyword: String, page: Int, size: Int): PageResponse<SeriesResponse> {
        val pageable = PageRequest.of(page - 1, size)
        val seriesPage = seriesRepository.findByTitleContainingAndStatus(
            keyword, AppConstants.CONTENT_STATUS_ONLINE, pageable
        )

        return PageResponse(
            total = seriesPage.totalElements,
            page = page,
            size = size,
            list = seriesPage.content.map { it.toResponse() }
        )
    }

    /**
     * 获取剧集详情（含集数列表和收藏状态）
     */
    fun getSeriesDetail(seriesId: Long, userId: Long?): SeriesDetailResponse {
        val series = seriesRepository.findById(seriesId)
            .orElseThrow { BusinessException.notFound("剧集不存在") }

        if (series.status != AppConstants.CONTENT_STATUS_ONLINE) {
            throw BusinessException.notFound("剧集已下架")
        }

        val episodes = episodeRepository
            .findBySeriesIdOrderByEpisodeNumberAsc(seriesId)
            .filter { it.status == AppConstants.CONTENT_STATUS_ONLINE }
            .map {
                EpisodeResponse(
                    episodeId = it.id!!,
                    episodeNumber = it.episodeNumber,
                    title = it.title,
                    duration = it.duration,
                    videoUrl = it.videoUrl,
                    videoUrlHd = it.videoUrlHd
                )
            }

        val isFavorite = userId?.let {
            favoriteRepository.findByUserIdAndSeriesId(it, seriesId) != null
        } ?: false

        return SeriesDetailResponse(
            seriesId = series.id!!,
            title = series.title,
            coverUrl = series.coverUrl,
            description = series.description,
            region = series.region,
            year = series.year,
            rating = series.rating.toDouble(),
            totalEpisodes = series.totalEpisodes,
            isFavorite = isFavorite,
            episodes = episodes
        )
    }

    /**
     * 扩展函数：Series 转 SeriesResponse
     */
    private fun com.zjyingshi.server.entity.Series.toResponse() = SeriesResponse(
        seriesId = this.id!!,
        title = this.title,
        coverUrl = this.coverUrl,
        region = this.region,
        year = this.year,
        rating = this.rating.toDouble(),
        totalEpisodes = this.totalEpisodes
    )
}
