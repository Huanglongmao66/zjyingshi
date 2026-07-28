package com.zjyingshi.server.repository

import com.zjyingshi.server.entity.Episode
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 集数 Repository
 */
@Repository
interface EpisodeRepository : JpaRepository<Episode, Long> {
    /** 按剧集ID查询全部集数（按集号排序） */
    fun findBySeriesIdOrderByEpisodeNumberAsc(seriesId: Long): List<Episode>
}
