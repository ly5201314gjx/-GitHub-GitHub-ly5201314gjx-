package com.yunx.cloud.data.tools

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.yunx.cloud.data.network.HttpClients
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.net.URLDecoder
import java.security.MessageDigest

data class DirectLinkProbeResult(
    val url: String,
    val finalUrl: String,
    val statusCode: Int,
    val latencyMs: Long,
    val supportsRange: Boolean,
    val contentLength: Long,
    val contentType: String,
    val suggestedFileName: String
)

data class FileHashResult(
    val md5: String,
    val sha256: String,
    val bytesProcessed: Long
)

data class DeviceStorageSnapshot(
    val totalBytes: Long,
    val availableBytes: Long
) {
    val usedBytes: Long get() = (totalBytes - availableBytes).coerceAtLeast(0L)
    val usedRatio: Float get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

object NetworkDiagnostics {

    /**
     * 真实直链探测：优先发送 Range: bytes=0-0 检测 206 分片能力、响应延迟、文件总大小与文件名。
     */
    suspend fun probeDirectLink(rawUrl: String): Result<DirectLinkProbeResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = rawUrl.trim()
            require(cleanUrl.startsWith("http://", true) || cleanUrl.startsWith("https://", true)) {
                "请输入 http:// 或 https:// 开头的直链地址"
            }
            val client = HttpClients.apiClient()
            val startNs = System.nanoTime()
            val rangeReq = Request.Builder()
                .url(cleanUrl)
                .header("Range", "bytes=0-0")
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36")
                .build()

            client.newCall(rangeReq).execute().use { resp ->
                val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)
                val code = resp.code
                val contentRange = resp.header("Content-Range")
                val acceptRanges = resp.header("Accept-Ranges")
                val supportsRange = code == 206 || acceptRanges?.contains("bytes", ignoreCase = true) == true
                val totalFromRange = contentRange?.substringAfter('/', "")?.toLongOrNull() ?: -1L
                val headerLength = resp.header("Content-Length")?.toLongOrNull() ?: -1L
                val totalSize = when {
                    totalFromRange > 0L -> totalFromRange
                    code == 200 && headerLength > 0L -> headerLength
                    else -> -1L
                }
                val contentType = resp.header("Content-Type")?.substringBefore(';')?.trim().orEmpty()
                    .ifBlank { "application/octet-stream" }
                val finalUrl = resp.request.url.toString()
                val fileName = parseFileNameFromHeaders(resp.header("Content-Disposition"), finalUrl)

                DirectLinkProbeResult(
                    url = cleanUrl,
                    finalUrl = finalUrl,
                    statusCode = code,
                    latencyMs = elapsedMs,
                    supportsRange = supportsRange,
                    contentLength = totalSize,
                    contentType = contentType,
                    suggestedFileName = fileName
                )
            }
        }
    }

    private fun parseFileNameFromHeaders(disposition: String?, url: String): String {
        if (!disposition.isNullOrBlank()) {
            val utf8Match = Regex("""filename\*\s*=\s*UTF-8''([^;]+)""", RegexOption.IGNORE_CASE)
                .find(disposition)?.groupValues?.getOrNull(1)
            if (!utf8Match.isNullOrBlank()) {
                return runCatching { URLDecoder.decode(utf8Match.trim(), "UTF-8") }.getOrDefault(utf8Match.trim())
            }
            val plainMatch = Regex("""filename\s*=\s*"?([^";]+)"?""", RegexOption.IGNORE_CASE)
                .find(disposition)?.groupValues?.getOrNull(1)
            if (!plainMatch.isNullOrBlank()) {
                return plainMatch.trim()
            }
        }
        val pathSeg = url.substringBefore('?').substringBefore('#').substringAfterLast('/')
        return runCatching { URLDecoder.decode(pathSeg, "UTF-8") }.getOrDefault(pathSeg)
            .ifBlank { "download_${System.currentTimeMillis()}" }
    }

    /**
     * 真实流式计算文件 MD5 与 SHA-256 哈希，同时兼容文件路径与 MediaStore / SAF content:// URI。
     */
    suspend fun computeFileHashes(
        context: Context,
        pathOrUri: String,
        onProgress: (Float) -> Unit = {}
    ): Result<FileHashResult> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = pathOrUri.trim()
            require(trimmed.isNotBlank()) { "文件路径为空" }

            var totalBytes = -1L
            val stream: InputStream = if (trimmed.startsWith("content://", ignoreCase = true)) {
                val uri = Uri.parse(trimmed)
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    if (afd.length > 0) totalBytes = afd.length
                }
                context.contentResolver.openInputStream(uri)
                    ?: throw IllegalStateException("无法读取所选文件内容")
            } else {
                val file = File(trimmed)
                require(file.exists() && file.isFile) { "本地文件不存在或已被移除" }
                totalBytes = file.length()
                FileInputStream(file)
            }

            val md5 = MessageDigest.getInstance("MD5")
            val sha256 = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(64 * 1024)
            var processed = 0L
            var lastEmit = 0L

            stream.use { input ->
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    md5.update(buffer, 0, read)
                    sha256.update(buffer, 0, read)
                    processed += read
                    val now = System.currentTimeMillis()
                    if (totalBytes > 0L && now - lastEmit >= 60L) {
                        lastEmit = now
                        onProgress((processed.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            onProgress(1f)
            FileHashResult(
                md5 = md5.digest().toHexString(),
                sha256 = sha256.digest().toHexString(),
                bytesProcessed = processed
            )
        }
    }

    private fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }

    /**
     * 通过系统分享面板分享已下载完成的文件（兼容 MediaStore URI 与 FileProvider）。
     */
    fun shareDownloadedFile(context: Context, savePath: String, fileName: String): Boolean {
        if (savePath.isBlank()) return false
        return runCatching {
            val uri: Uri = if (savePath.startsWith("content://", ignoreCase = true)) {
                Uri.parse(savePath)
            } else {
                val file = File(savePath)
                if (!file.exists()) return false
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            }
            val ext = fileName.substringAfterLast('.', "").lowercase()
            val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TITLE, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "分享 $fileName").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    /** 读取设备内部存储实时空间快照（StatFs） */
    fun readDeviceStorage(): DeviceStorageSnapshot {
        return runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            DeviceStorageSnapshot(
                totalBytes = stat.totalBytes,
                availableBytes = stat.availableBytes
            )
        }.getOrDefault(DeviceStorageSnapshot(0L, 0L))
    }
}
