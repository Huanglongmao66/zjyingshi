package com.zjyingshi.app.repository

import com.zjyingshi.app.data.model.Category
import com.zjyingshi.app.data.model.HomeRecommend
import com.zjyingshi.app.data.model.PageResponse
import com.zjyingshi.app.data.model.Series
import com.zjyingshi.app.data.model.SeriesDetail
import com.zjyingshi.app.data.network.ApiResponse
import com.zjyingshi.app.data.network.ZjyApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 剧集仓库
 */
@Singleton
class SeriesRepository @Inject constructor(
    private val api: ZjyApiService
) {
    /** 首页推荐 */
    suspend fun getHomeRecommend(): ApiResponse<HomeRecommend> = api.getHomeRecommend()

    /** 分类列表 */
    suspend fun getCategories(): ApiResponse<List<Category>> = api.getCategories()

    /** 按分类查询 */
    suspend fun getSeriesByCategory(
        categoryId: Long, page: Int = 1, size: Int = 20, sort: String = "newest"
    ): ApiResponse<PageResponse<Series>> = api.getSeriesByCategory(categoryId, page, size, sort)

    /** 搜索 */
    suspend fun searchSeries(keyword: String, page: Int = 1, size: Int = 20
    ): ApiResponse<PageResponse<Series>> = api.searchSeries(keyword, page, size)

    /** 剧集详情 */
    suspend fun getSeriesDetail(seriesId: Long): ApiResponse<SeriesDetail> = api.getSeriesDetail(seriesId)
}
