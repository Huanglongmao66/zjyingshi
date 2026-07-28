package com.zjyingshi.server.service

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType

/**
 * 视频源爬虫服务
 * 基于 Bilibili 公开 API 实现
 */
@Service
class SpiderService {

    private val restTemplate = RestTemplate()
    private val bilibiliHeaders = HttpHeaders().apply {
        set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/117.0.0.0 Safari/537.36")
        set("Referer", "https://www.bilibili.com")
    }

    /** Bilibili 分区列表 */
    private val categories = listOf(
        SpiderCategory(typeId = "1", typeName = "动画"),
        SpiderCategory(typeId = "2", typeName = "音乐"),
        SpiderCategory(typeId = "3", typeName = "游戏"),
        SpiderCategory(typeId = "4", typeName = "科技"),
        SpiderCategory(typeId = "5", typeName = "娱乐"),
        SpiderCategory(typeId = "13", typeName = "美食"),
        SpiderCategory(typeId = "36", typeName = "知识"),
        SpiderCategory(typeId = "119", typeName = "鬼畜"),
        SpiderCategory(typeId = "129", typeName = "舞蹈"),
        SpiderCategory(typeId = "155", typeName = "时尚"),
        SpiderCategory(typeId = "181", typeName = "影视"),
        SpiderCategory(typeId = "188", typeName = "科普")
    )

    data class SpiderCategory(
        val typeId: String,
        val typeName: String
    )

    data class SpiderVideo(
        val vodId: String,
        val vodPic: String,
        val vodName: String,
        val vodRemarks: String
    )

    data class SpiderDetail(
        val vodId: String,
        val vodName: String = "",
        val vodPic: String = "",
        val typeName: String = "",
        val vodContent: String = "",
        val playUrl: String = ""
    )

    data class SpiderPlayUrl(
        val playUrl: String,
        val referer: String = ""
    )

    /** 获取分类列表 */
    fun getClassList(url: String = ""): List<SpiderCategory> = categories

    /** 获取分类视频列表（Bilibili 排行榜） */
    fun getVideoList(rid: String, page: Int = 1): List<SpiderVideo> {
        val apiUrl = "https://api.bilibili.com/x/web-interface/ranking?rid=$rid&type=all"
        val entity = HttpEntity<String>(bilibiliHeaders)
        val resp = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, Map::class.java)
        val data = resp.body?.get("data") as? Map<*, *> ?: return emptyList()
        @Suppress("UNCHECKED_CAST")
        val list = data["list"] as? List<Map<*, *>> ?: return emptyList()

        // 分页：每页20条
        val pageSize = 20
        val start = (page - 1) * pageSize
        val end = minOf(start + pageSize, list.size)
        if (start >= list.size) return emptyList()

        return list.subList(start, end).map { v ->
            SpiderVideo(
                vodId = v["bvid"] as? String ?: "",
                vodPic = v["pic"] as? String ?: "",
                vodName = v["title"] as? String ?: "",
                vodRemarks = "播放: ${formatCount((v["play"] as? Number)?.toInt() ?: 0)}"
            )
        }
    }

    /** 获取视频详情 */
    fun getVideoDetail(bvid: String): SpiderDetail {
        val apiUrl = "https://api.bilibili.com/x/web-interface/view?bvid=$bvid"
        val entity = HttpEntity<String>(bilibiliHeaders)
        val resp = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, Map::class.java)
        val data = resp.body?.get("data") as? Map<*, *> ?: throw RuntimeException("获取详情失败")

        val title = data["title"] as? String ?: ""
        val pic = data["pic"] as? String ?: ""
        val desc = data["desc"] as? String ?: ""
        val tname = data["tname"] as? String ?: ""

        return SpiderDetail(
            vodId = bvid,
            vodName = title,
            vodPic = pic,
            typeName = tname,
            vodContent = desc,
            playUrl = bvid
        )
    }

    /** 获取播放地址（MP4直链） */
    fun getVideoPlayUrl(bvid: String): SpiderPlayUrl {
        // 1. 获取 cid
        val viewUrl = "https://api.bilibili.com/x/web-interface/view?bvid=$bvid"
        val entity = HttpEntity<String>(bilibiliHeaders)
        val viewResp = restTemplate.exchange(viewUrl, HttpMethod.GET, entity, Map::class.java)
        val viewData = viewResp.body?.get("data") as? Map<*, *> ?: throw RuntimeException("获取视频信息失败")
        val cid = (viewData["cid"] as? Number)?.toLong() ?: throw RuntimeException("未找到 cid")

        // 2. 获取播放地址（MP4格式，360P）
        val playUrl = "https://api.bilibili.com/x/player/playurl?bvid=$bvid&cid=$cid&fnval=0&qn=32"
        val playResp = restTemplate.exchange(playUrl, HttpMethod.GET, entity, Map::class.java)
        val playData = playResp.body?.get("data") as? Map<*, *> ?: throw RuntimeException("获取播放地址失败")
        @Suppress("UNCHECKED_CAST")
        val durl = playData["durl"] as? List<Map<*, *>> ?: throw RuntimeException("未找到播放地址")
        val url = durl.firstOrNull()?.get("url") as? String ?: throw RuntimeException("播放地址为空")

        return SpiderPlayUrl(playUrl = url, referer = "https://www.bilibili.com")
    }

    /** 搜索视频 */
    fun searchVideo(keyword: String, page: Int = 1): List<SpiderVideo> {
        val apiUrl = "https://api.bilibili.com/x/web-interface/search/type?search_type=video&keyword=$keyword&page=$page&ps=20"
        val entity = HttpEntity<String>(bilibiliHeaders)
        val resp = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, Map::class.java)
        val data = resp.body?.get("data") as? Map<*, *> ?: return emptyList()
        @Suppress("UNCHECKED_CAST")
        val list = data["result"] as? List<Map<*, *>> ?: return emptyList()

        return list.map { v ->
            SpiderVideo(
                vodId = v["bvid"] as? String ?: "",
                vodPic = (v["pic"] as? String ?: "").replace("http://", "https://"),
                vodName = (v["title"] as? String ?: "").replace("<em class=\"keyword\">", "").replace("</em>", ""),
                vodRemarks = "UP: ${v["author"] as? String ?: ""}"
            )
        }
    }

    private fun formatCount(count: Int): String {
        return when {
            count >= 10000 -> String.format("%.1f万", count / 10000.0)
            else -> count.toString()
        }
    }
}
