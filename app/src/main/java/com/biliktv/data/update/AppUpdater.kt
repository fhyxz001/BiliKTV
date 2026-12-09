package com.biliktv.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit

data class ReleaseUpdateInfo(
    val tagName: String,
    val displayVersion: String,
    val apkFileName: String,
    val downloadUrl: String,
    val releasePageUrl: String,
    val hasNewVersion: Boolean
)

class AppUpdater(private val context: Context) {

    fun getCurrentVersionName(): String {
        return try {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            info.versionName ?: "1.0.0"
        } catch (_: Throwable) {
            "1.0.0"
        }
    }

    private fun buildClient(proxyEnabled: Boolean, proxyAddress: String): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)

        if (proxyEnabled) {
            val proxy = parseHttpProxy(proxyAddress)
                ?: error("代理地址格式无效，请使用 IP:端口 格式（例如 192.168.1.13:7890）")
            builder.proxy(proxy)
        } else {
            builder.proxy(Proxy.NO_PROXY)
        }
        return builder.build()
    }

    private fun parseHttpProxy(rawAddress: String): Proxy? {
        val cleaned = rawAddress.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore('/')
        val colonIdx = cleaned.lastIndexOf(':')
        if (colonIdx <= 0 || colonIdx >= cleaned.length - 1) return null
        val host = cleaned.substring(0, colonIdx).trim()
        val port = cleaned.substring(colonIdx + 1).trim().toIntOrNull() ?: return null
        if (host.isBlank() || port !in 1..65535) return null
        return Proxy(Proxy.Type.HTTP, InetSocketAddress(host, port))
    }

    suspend fun checkLatestRelease(
        proxyEnabled: Boolean,
        proxyAddress: String
    ): Result<ReleaseUpdateInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val client = buildClient(proxyEnabled, proxyAddress)
            val currentVersion = getCurrentVersionName()

            // 1. Follow GitHub releases/latest redirect to discover the latest tag
            val latestReq = Request.Builder()
                .url("$REPO_BASE_URL/releases/latest")
                .header("User-Agent", USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml")
                .build()

            var tagName = ""
            var latestHtml = ""
            client.newCall(latestReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("访问 GitHub 发布页面失败 (HTTP ${resp.code})")
                }
                val finalUrl = resp.request.url.toString()
                if (finalUrl.contains("/releases/tag/")) {
                    tagName = finalUrl.substringAfter("/releases/tag/")
                        .substringBefore('?')
                        .substringBefore('#')
                        .trim()
                }
                latestHtml = resp.body?.string().orEmpty()
            }

            if (tagName.isBlank()) {
                val tagMatch = Regex("""/fhyxz001/BiliKTV/releases/tag/([^"/?#]+)""")
                    .find(latestHtml)
                tagName = tagMatch?.groupValues?.getOrNull(1)?.trim().orEmpty()
            }
            if (tagName.isBlank()) {
                error("暂未在 GitHub Releases 页面找到可用版本")
            }

            // 2. Fetch expanded_assets HTML for the tag to locate the exact .apk download link
            var apkHref = ""
            val assetsReq = Request.Builder()
                .url("$REPO_BASE_URL/releases/expanded_assets/$tagName")
                .header("User-Agent", USER_AGENT)
                .header("Accept", "text/html")
                .build()

            runCatching {
                client.newCall(assetsReq).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val assetsHtml = resp.body?.string().orEmpty()
                        apkHref = extractApkHref(assetsHtml).orEmpty()
                    }
                }
            }

            if (apkHref.isBlank()) {
                apkHref = extractApkHref(latestHtml).orEmpty()
            }

            val downloadUrl = when {
                apkHref.startsWith("http") -> apkHref
                apkHref.startsWith("/") -> "https://github.com$apkHref"
                else -> "$REPO_BASE_URL/releases/download/$tagName/BiliKTV-$tagName-release.apk"
            }
            val apkFileName = downloadUrl.substringAfterLast('/')
                .substringBefore('?')
                .ifBlank { "BiliKTV-$tagName-release.apk" }

            val remoteVer = normalizeVersionLabel(tagName)
            val hasNew = compareVersionStrings(remoteVer, currentVersion) > 0

            ReleaseUpdateInfo(
                tagName = tagName,
                displayVersion = remoteVer,
                apkFileName = apkFileName,
                downloadUrl = downloadUrl,
                releasePageUrl = "$REPO_BASE_URL/releases/tag/$tagName",
                hasNewVersion = hasNew
            )
        }
    }

    suspend fun downloadApk(
        downloadUrl: String,
        proxyEnabled: Boolean,
        proxyAddress: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val client = buildClient(proxyEnabled, proxyAddress)
            val req = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", USER_AGENT)
                .build()

            val updateDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val tempFile = File(updateDir, "BiliKTV-update.apk.tmp")
            val targetFile = File(updateDir, "BiliKTV-update.apk")
            if (tempFile.exists()) tempFile.delete()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("下载更新包失败 (HTTP ${resp.code})")
                }
                val body = resp.body ?: error("更新包响应为空")
                val totalBytes = body.contentLength()
                var downloaded = 0L
                var lastReportTime = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportTime >= 120L || (totalBytes > 0 && downloaded >= totalBytes)) {
                                lastReportTime = now
                                onProgress(downloaded, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            targetFile
        }
    }

    fun installApk(apkFile: File): Result<Unit> {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        }
    }

    private fun extractApkHref(html: String): String? {
        val match = Regex("""href="((?:https://github\.com)?/fhyxz001/BiliKTV/releases/download/[^"]+\.apk)"""")
            .find(html)
        return match?.groupValues?.getOrNull(1)
    }

    private fun normalizeVersionLabel(tagName: String): String {
        val trimmed = tagName.trim().removePrefix("v").removePrefix("V")
        val numericPrefix = Regex("""^(\d+(?:\.\d+)*)""").find(trimmed)?.groupValues?.getOrNull(1)
        return numericPrefix ?: trimmed
    }

    private fun compareVersionStrings(remote: String, local: String): Int {
        val remoteParts = Regex("""\d+""").findAll(remote.substringBefore('-'))
            .mapNotNull { it.value.toIntOrNull() }
            .toList()
        val localParts = Regex("""\d+""").findAll(local.substringBefore('-'))
            .mapNotNull { it.value.toIntOrNull() }
            .toList()
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r != l) return r.compareTo(l)
        }
        return 0
    }

    companion object {
        private const val REPO_BASE_URL = "https://github.com/fhyxz001/BiliKTV"
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    }
}
