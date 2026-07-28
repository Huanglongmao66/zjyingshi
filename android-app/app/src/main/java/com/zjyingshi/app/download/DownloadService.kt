package com.zjyingshi.app.download

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.zjyingshi.app.MainActivity
import com.zjyingshi.app.R
import com.zjyingshi.app.data.datastore.UserPreferences
import com.zjyingshi.app.data.database.dao.DownloadTaskDao
import com.zjyingshi.app.data.database.entity.DownloadTaskEntity
import com.zjyingshi.app.repository.DownloadRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * 下载管理器
 * 负责管理所有下载任务的执行、暂停、恢复、取消
 */
@AndroidEntryPoint
class DownloadService : Service() {

    @Inject
    lateinit var downloadRepository: DownloadRepository

    @Inject
    lateinit var userPreferences: UserPreferences

    @Inject
    lateinit var downloadTaskDao: DownloadTaskDao

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val tasks = ConcurrentHashMap<Long, DownloadJob>()

    private val _progressUpdates = MutableStateFlow<Map<Long, DownloadProgress>>(emptyMap())
    internal val progressUpdates: StateFlow<Map<Long, DownloadProgress>> = _progressUpdates.asStateFlow()

    companion object {
        private const val CHANNEL_ID = "zjy_download_channel"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_START = "action_start_download"
        const val ACTION_PAUSE = "action_pause_download"
        const val ACTION_CANCEL = "action_cancel_download"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_URL = "extra_url"
        const val EXTRA_SERIES_ID = "extra_series_id"
        const val EXTRA_EPISODE_ID = "extra_episode_id"
        const val EXTRA_SERIES_TITLE = "extra_series_title"
        const val EXTRA_EPISODE_NUMBER = "extra_episode_number"

        /** 启动下载 */
        fun start(context: Context, taskId: Long, url: String, seriesId: Long, episodeId: Long, seriesTitle: String, episodeNumber: Int) {
            val intent = Intent(context, DownloadService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_TASK_ID, taskId)
                putExtra(EXTRA_URL, url)
                putExtra(EXTRA_SERIES_ID, seriesId)
                putExtra(EXTRA_EPISODE_ID, episodeId)
                putExtra(EXTRA_SERIES_TITLE, seriesTitle)
                putExtra(EXTRA_EPISODE_NUMBER, episodeNumber)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        /** 暂停下载 */
        fun pause(context: Context, taskId: Long) {
            val intent = Intent(context, DownloadService::class.java).apply {
                action = ACTION_PAUSE
                putExtra(EXTRA_TASK_ID, taskId)
            }
            context.startService(intent)
        }

        /** 取消下载 */
        fun cancel(context: Context, taskId: Long) {
            val intent = Intent(context, DownloadService::class.java).apply {
                action = ACTION_CANCEL
                putExtra(EXTRA_TASK_ID, taskId)
            }
            context.startService(intent)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("下载服务运行中"))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> handleStart(intent)
            ACTION_PAUSE -> handlePause(intent)
            ACTION_CANCEL -> handleCancel(intent)
        }
        return START_STICKY
    }

    private fun handleStart(intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        val url = intent.getStringExtra(EXTRA_URL) ?: return
        val seriesId = intent.getLongExtra(EXTRA_SERIES_ID, 0L)
        val episodeId = intent.getLongExtra(EXTRA_EPISODE_ID, 0L)
        val seriesTitle = intent.getStringExtra(EXTRA_SERIES_TITLE) ?: ""
        val episodeNumber = intent.getIntExtra(EXTRA_EPISODE_NUMBER, 0)

        downloadFile(taskId, url, seriesId, episodeId, seriesTitle, episodeNumber)
    }

    private fun handlePause(intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        tasks[taskId]?.job?.cancel()
        tasks.remove(taskId)
        serviceScope.launch {
            downloadTaskDao.updateStatus(taskId, 2)
        }
    }

    private fun handleCancel(intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        tasks[taskId]?.job?.cancel()
        tasks.remove(taskId)
        serviceScope.launch {
            downloadTaskDao.deleteById(taskId)
        }
    }

    /** 执行文件下载 */
    private fun downloadFile(
        taskId: Long, url: String, seriesId: Long, episodeId: Long,
        seriesTitle: String, episodeNumber: Int
    ) {
        val job = serviceScope.launch {
            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    updateTaskStatus(taskId, 4) // 失败
                    return@launch
                }

                val body = response.body ?: run {
                    updateTaskStatus(taskId, 4)
                    return@launch
                }

                val totalBytes = body.contentLength()
                val fileName = "${seriesTitle}_第${episodeNumber}集.mp4"
                val dir = File(getExternalFilesDir(android.os.Environment.DIRECTORY_MOVIES), "zjyingshi")
                if (!dir.exists()) dir.mkdirs()
                val outputFile = File(dir, fileName)

                body.byteStream().use { input ->
                    FileOutputStream(outputFile).use { output ->
                        val buffer = ByteArray(8192)
                        var downloaded = 0L
                        var lastProgress = 0

                        var bytesRead = input.read(buffer)
                        while (bytesRead > 0) {
                            output.write(buffer, 0, bytesRead)
                            downloaded += bytesRead

                            // 更新进度
                            val progress = if (totalBytes > 0) {
                                ((downloaded * 100) / totalBytes).toInt()
                            } else {
                                ((downloaded.toFloat() / (1024 * 1024)).toInt()) // 无大小时以MB显示
                            }

                            if (progress != lastProgress && progress % 5 == 0) {
                                lastProgress = progress
                                _progressUpdates.value = _progressUpdates.value +
                                    (taskId to DownloadProgress(taskId, downloaded, totalBytes, progress))
                                downloadTaskDao.updateStatus(taskId, 1)
                            }
                            bytesRead = input.read(buffer)
                        }

                        // 下载完成
                        updateTaskComplete(taskId, outputFile.absolutePath, downloaded, totalBytes)
                    }
                }
            } catch (e: CancellationException) {
                // 暂停
                updateTaskStatus(taskId, 2)
            } catch (e: Exception) {
                updateTaskStatus(taskId, 4)
            } finally {
                tasks.remove(taskId)
            }
        }
        tasks[taskId] = DownloadJob(job)
    }

    private suspend fun updateTaskStatus(taskId: Long, status: Int) {
        downloadTaskDao.updateStatus(taskId, status)
    }

    private suspend fun updateTaskComplete(taskId: Long, path: String, downloaded: Long, total: Long) {
        val userId = userPreferences.userId.let { flow ->
            var uid = 0L
            flow.collect { uid = it ?: 0L; return@collect }
            uid
        }
        val existing = downloadTaskDao.observeAll(userId)
        // 更新完成状态
        downloadTaskDao.upsert(
            DownloadTaskEntity(
                id = taskId,
                userId = userId,
                seriesId = 0,
                episodeId = 0,
                seriesTitle = "",
                episodeNumber = 0,
                taskStatus = 3,
                localPath = path,
                totalBytes = total,
                downloadedBytes = downloaded,
                createdAt = System.currentTimeMillis()
            )
        )
        downloadRepository.syncDownload(episodeId = 0, taskStatus = 3, totalBytes = total, downloadedBytes = downloaded)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.app_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "追剧影视下载服务"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): android.app.Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        tasks.values.forEach { it.job.cancel() }
        tasks.clear()
        serviceScope.cancel()
    }

    private data class DownloadJob(val job: Job)
    internal data class DownloadProgress(val taskId: Long, val downloaded: Long, val total: Long, val progress: Int)
}
