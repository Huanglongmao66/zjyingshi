package com.zjyingshi.server.service

import com.zjyingshi.server.common.BusinessException
import com.zjyingshi.server.dto.response.FavoriteResponse
import com.zjyingshi.server.dto.response.PageResponse
import com.zjyingshi.server.entity.Favorite
import com.zjyingshi.server.repository.FavoriteRepository
import com.zjyingshi.server.repository.SeriesRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 收藏服务
 */
@Service
class FavoriteService(
    private val favoriteRepository: FavoriteRepository,
    private val seriesRepository: SeriesRepository
) {
    /**
     * 收藏剧集
     */
    @Transactional
    fun addFavorite(userId: Long, seriesId: Long) {
        seriesRepository.findById(seriesId)
            .orElseThrow { BusinessException.notFound("剧集不存在") }

        val existing = favoriteRepository.findByUserIdAndSeriesId(userId, seriesId)
        if (existing != null) {
            return // 已收藏，幂等操作
        }

        val favorite = Favorite(userId = userId, seriesId = seriesId)
        favoriteRepository.save(favorite)
    }

    /**
     * 取消收藏
     */
    @Transactional
    fun removeFavorite(userId: Long, seriesId: Long) {
        favoriteRepository.deleteByUserIdAndSeriesId(userId, seriesId)
    }

    /**
     * 查询收藏列表
     */
    fun getFavoriteList(userId: Long, page: Int, size: Int): PageResponse<FavoriteResponse> {
        val pageable = PageRequest.of(page - 1, size)
        val favoritePage = favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)

        return PageResponse(
            total = favoritePage.totalElements,
            page = page,
            size = size,
            list = favoritePage.content.map { f ->
                val series = seriesRepository.findById(f.seriesId).orElse(null)
                FavoriteResponse(
                    favoriteId = f.id!!,
                    seriesId = f.seriesId,
                    title = series?.title ?: "",
                    coverUrl = series?.coverUrl ?: "",
                    totalEpisodes = series?.totalEpisodes ?: 0,
                    rating = series?.rating?.toDouble() ?: 0.0,
                    createdAt = f.createdAt
                )
            }
        )
    }
}
