package com.zjyingshi.app.player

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
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 媒体播放前台服务
 * 用于后台播放时显示通知栏控制
 */
@AndroidEntryPoint
class PlaybackService : Service() {

    @Inject
    lateinit var playerManager: PlayerManager

    companion object {
        private const val CHANNEL_ID = "zjy_playback_channel"
        private const val NOTIFICATION_ID = 1002

        const val ACTION_PLAY = "action_play"
        const val ACTION_PAUSE = "action_pause"
        const val ACTION_NEXT = "action_next"
        const val ACTION_PREV = "action_prev"
        const val ACTION_STOP = "action_stop"
        const val ACTION_START = "action_start_playback"

        const val EXTRA_URL = "extra_url"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_EPISODE_NUMBER = "extra_episode_number"

        fun startPlayback(context: Context, url: String, title: String?, episodeNumber: Int) {
            val intent = Intent(context, PlaybackService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_URL, url)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_EPISODE_NUMBER, episodeNumber)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, PlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> handleStart(intent)
            ACTION_PLAY -> playerManager.play()
            ACTION_PAUSE -> playerManager.pause()
            ACTION_STOP -> stopSelf()
        }
        return START_STICKY
    }

    private fun handleStart(intent: Intent) {
        val url = intent.getStringExtra(EXTRA_URL) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE)
        val episodeNumber = intent.getIntExtra(EXTRA_EPISODE_NUMBER, 0)

        startForeground(NOTIFICATION_ID, buildNotification(title, episodeNumber))
        playerManager.play(url, title)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "追剧影视播放",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "追剧影视正在播放"
                setShowBadge(false)
                setSound(null, android.media.AudioAttributes.Builder().build())
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String?, episodeNumber: Int): android.app.Notification {
        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pauseIntent = PendingIntent.getService(
            this, 1,
            Intent(this, PlaybackService::class.java).apply { action = ACTION_PAUSE },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playIntent = PendingIntent.getService(
            this, 2,
            Intent(this, PlaybackService::class.java).apply { action = ACTION_PLAY },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title ?: getString(R.string.app_name))
            .setContentText(if (episodeNumber > 0) "第${episodeNumber}集" else "正在播放")
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .addAction(
                R.drawable.ic_launcher, "暂停", pauseIntent
            )
            .addAction(
                R.drawable.ic_launcher, "播放", playIntent
            )

        return builder.build()
    }

    override fun onDestroy() {
        super.onDestroy()
        playerManager.pause()
    }
}
