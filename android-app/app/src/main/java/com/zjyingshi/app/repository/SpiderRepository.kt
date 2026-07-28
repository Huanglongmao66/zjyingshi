package com.zjyingshi.app.repository

import com.zjyingshi.app.data.model.SpiderCategory
import com.zjyingshi.app.data.model.SpiderDetail
import com.zjyingshi.app.data.model.SpiderPlayUrl
import com.zjyingshi.app.data.model.SpiderVideo
import com.zjyingshi.app.data.network.ApiResponse
import com.zjyingshi.app.data.network.ZjyApiService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 视频源仓库
 */
@Singleton
class SpiderRepository @Inject constructor(
    private val api: ZjyApiService
) {
    suspend fun getCategories(url: String = "https://madou.club"): ApiResponse<List<SpiderCategory>> =
        api.getSpiderCategories(url)

    suspend fun getVideoList(url: String, page: Int = 1): ApiResponse<List<SpiderVideo>> =
        api.getSpiderVideoList(url, page)

    suspend fun getDetail(url: String): ApiResponse<SpiderDetail> =
        api.getSpiderDetail(url)

    suspend fun getPlayUrl(url: String): ApiResponse<SpiderPlayUrl> =
        api.getSpiderPlayUrl(url)

    suspend fun search(keyword: String, page: Int = 1): ApiResponse<List<SpiderVideo>> =
        api.searchSpider(keyword, page)
}
