package com.zjyingshi.server.repository

import com.zjyingshi.server.entity.DownloadTask
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

/**
 * 下载任务 Repository
 */
@Repository
interface DownloadTaskRepository : JpaRepository<DownloadTask, Long> {
    /** 根据用户ID和集数ID查找下载任务 */
    fun findByUserIdAndEpisodeId(userId: Long, episodeId: Long): DownloadTask?
}
