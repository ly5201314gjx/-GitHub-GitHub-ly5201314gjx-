package com.yunx.cloud.data.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.yunx.cloud.MainActivity
import com.yunx.cloud.R

/**
 * 下载前台服务：下载进行中保持前台运行。
 * - 使用单色矢量图标 ic_stat_yunx，避免 Android 13-16 / 定制 ROM 拒绝非单色图标。
 * - 进度更新优先走 NotificationManager.notify()，避免每 2 秒重复调用 startForegroundService 触发后台启动限制异常。
 * - 所有前台启动/更新均安全容错：即使系统限制前台服务启动，也绝不阻断或导致下载任务失败。
 */
class DownloadService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                isRunning = false
                stopSelf()
            }
            else -> {
                val title = intent?.getStringExtra(EXTRA_TITLE) ?: "下载中…"
                val progress = intent?.getIntExtra(EXTRA_PROGRESS, -1) ?: -1
                val speed = intent?.getStringExtra(EXTRA_SPEED) ?: ""
                val showSpeed = intent?.getBooleanExtra(EXTRA_SHOW_SPEED, true) ?: true
                startAsForeground(title, progress, speed, showSpeed)
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        }
        super.onDestroy()
    }

    private fun startAsForeground(title: String, progress: Int, speed: String, showSpeed: Boolean) {
        runCatching {
            ensureChannel(this)
            val notification = buildNotification(this, title, progress, speed, showSpeed)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            isRunning = true
        }.onFailure { e ->
            Log.w(TAG, "startAsForeground fallback: ${e.message}")
            isRunning = false
            stopSelf()
        }
    }

    companion object {
        private const val TAG = "YunX-DL"
        private const val CHANNEL_ID = "yunx_download"
        private const val NOTIFICATION_ID = 1001
        private const val ACTION_STOP = "com.yunx.cloud.action.STOP_DOWNLOAD"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_PROGRESS = "progress"
        private const val EXTRA_SPEED = "speed"
        private const val EXTRA_SHOW_SPEED = "show_speed"

        @Volatile
        private var isRunning = false

        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    nm.createNotificationChannel(
                        NotificationChannel(CHANNEL_ID, "下载任务", NotificationManager.IMPORTANCE_LOW)
                    )
                }
            }
        }

        private fun buildNotification(
            context: Context,
            title: String,
            progress: Int,
            speed: String,
            showSpeed: Boolean
        ): Notification {
            val contentIntent = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
            )
            val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(context, CHANNEL_ID)
            } else {
                @Suppress("DEPRECATION")
                Notification.Builder(context)
            }
            builder
                .setSmallIcon(R.drawable.ic_stat_yunx)
                .setContentTitle(title)
                .setContentText(
                    if (showSpeed && speed.isNotBlank()) "下载速度 $speed"
                    else "正在后台下载，完成前请勿关闭应用"
                )
                .setContentIntent(contentIntent)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
            if (showSpeed && progress in 0..100) {
                builder.setProgress(100, progress, false)
            }
            return builder.build()
        }

        /** 下载任务开始时调用（安全容错：前台服务启动受限时静默降级，绝不中断下载） */
        fun start(context: Context, title: String, progress: Int = 0) {
            runCatching {
                val appCtx = context.applicationContext
                val intent = Intent(appCtx, DownloadService::class.java)
                    .putExtra(EXTRA_TITLE, title)
                    .putExtra(EXTRA_PROGRESS, progress)
                    .putExtra(EXTRA_SPEED, "")
                    .putExtra(EXTRA_SHOW_SPEED, true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appCtx.startForegroundService(intent)
                } else {
                    appCtx.startService(intent)
                }
            }.onFailure { e ->
                Log.w(TAG, "DownloadService.start ignored: ${e.message}")
            }
        }

        /** 更新前台通知进度：服务已运行时直接 notify 刷新，避免反复 startForegroundService 触发 Android 14+ 限制 */
        fun update(context: Context, title: String, progress: Int, speed: String, showSpeed: Boolean) {
            runCatching {
                val appCtx = context.applicationContext
                if (isRunning) {
                    ensureChannel(appCtx)
                    val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                    nm.notify(NOTIFICATION_ID, buildNotification(appCtx, title, progress, speed, showSpeed))
                } else {
                    val intent = Intent(appCtx, DownloadService::class.java)
                        .putExtra(EXTRA_TITLE, title)
                        .putExtra(EXTRA_PROGRESS, progress)
                        .putExtra(EXTRA_SPEED, speed)
                        .putExtra(EXTRA_SHOW_SPEED, showSpeed)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        appCtx.startForegroundService(intent)
                    } else {
                        appCtx.startService(intent)
                    }
                }
            }.onFailure { e ->
                Log.w(TAG, "DownloadService.update ignored: ${e.message}")
            }
        }

        /** 全部任务结束：停止前台服务并清理通知 */
        fun stop(context: Context) {
            isRunning = false
            runCatching {
                val appCtx = context.applicationContext
                appCtx.stopService(Intent(appCtx, DownloadService::class.java))
                val nm = appCtx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.cancel(NOTIFICATION_ID)
            }
        }
    }
}