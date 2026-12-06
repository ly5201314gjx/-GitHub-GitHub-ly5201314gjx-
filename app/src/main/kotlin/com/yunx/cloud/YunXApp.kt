package com.yunx.cloud

import android.app.Application
import android.content.Context
import com.yunx.cloud.crash.CrashHandler
import com.yunx.cloud.data.db.AppDatabase
import com.yunx.cloud.data.download.ChunkDownloader
import com.yunx.cloud.data.download.DownloadManager
import com.yunx.cloud.data.download.DownloadNotifier
import com.yunx.cloud.data.network.HttpClients
import com.yunx.cloud.data.prefs.SettingsRepository

class YunXApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Thread.setDefaultUncaughtExceptionHandler(CrashHandler(this))
        // 迅雷动态设备指纹：首次启动生成并持久化（开源分发后每台设备独立指纹）
        com.yunx.cloud.data.network.XunleiDeviceFingerprint.init(this)
    }

    companion object {
        @Volatile
        private var sharedDownloadManager: DownloadManager? = null

        /**
         * 进程级唯一 DownloadManager 实例：
         * 防止 MainScreen 重组/配置变更（如横竖屏、主题切换、登录返回）时创建出第二个实例，
         * 导致 ViewModel 与下载页状态分裂或后台下载任务失联。
         */
        fun getDownloadManager(context: Context): DownloadManager {
            sharedDownloadManager?.let { return it }
            return synchronized(this) {
                sharedDownloadManager?.let { return it }
                val appCtx = context.applicationContext
                val db = AppDatabase.get(appCtx)
                val settings = SettingsRepository(appCtx)
                DownloadManager(
                    context = appCtx,
                    dao = db.downloadTaskDao(),
                    downloader = ChunkDownloader({ HttpClients.downloadClient() }),
                    threadProvider = { platform -> settings.downloadThreadsFor(platform) },
                    saveDirProvider = { settings.downloadDirUri },
                    concurrencyProvider = { settings.maxConcurrentDownloads },
                    speedLimitProvider = { settings.downloadSpeedLimit },
                    retryCountProvider = { settings.downloadRetryCount },
                    keepWhenLockedProvider = { settings.keepDownloadWhenLocked },
                    showSpeedProvider = { settings.notificationShowSpeed },
                    wifiOnlyProvider = { settings.wifiOnlyDownload },
                    completeNotifier = { success, name, err ->
                        DownloadNotifier.notify(appCtx, success, name, err)
                    }
                ).also { sharedDownloadManager = it }
            }
        }
    }
}