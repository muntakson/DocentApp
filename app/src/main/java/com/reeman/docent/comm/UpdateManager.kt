package com.reeman.docent.comm

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

/**
 * Manages OTA updates via GitHub Releases.
 *
 * Usage:
 * 1. Create a GitHub Release with tag like "v1.0", "v1.1", etc.
 * 2. Attach the APK file to the release
 * 3. The app checks for new releases and downloads if newer version exists
 */
class UpdateManager(private val context: Context) {

    companion object {
        // Configure your GitHub repository here
        const val GITHUB_OWNER = "muntakson"
        const val GITHUB_REPO = "DocentApp"

        // GitHub API endpoint for latest release
        private const val RELEASES_URL = "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    data class GitHubRelease(
        @SerializedName("tag_name") val tagName: String,
        @SerializedName("name") val name: String,
        @SerializedName("body") val body: String?,
        @SerializedName("published_at") val publishedAt: String,
        @SerializedName("assets") val assets: List<GitHubAsset>
    )

    data class GitHubAsset(
        @SerializedName("name") val name: String,
        @SerializedName("browser_download_url") val downloadUrl: String,
        @SerializedName("size") val size: Long,
        @SerializedName("content_type") val contentType: String
    )

    data class UpdateInfo(
        val hasUpdate: Boolean,
        val currentVersion: String,
        val latestVersion: String,
        val releaseNotes: String?,
        val downloadUrl: String?,
        val apkSize: Long
    )

    /**
     * Check GitHub Releases for a newer version.
     * @param currentVersionName Current app version (e.g., "1.0")
     * @param githubPat Optional GitHub Personal Access Token for private repos
     */
    suspend fun checkForUpdate(
        currentVersionName: String,
        githubPat: String? = null
    ): Result<UpdateInfo> = withContext(Dispatchers.IO) {
        try {
            val requestBuilder = Request.Builder()
                .url(RELEASES_URL)
                .header("Accept", "application/vnd.github.v3+json")
                .header("User-Agent", "DocentApp-Updater")

            // Add auth header for private repos
            if (!githubPat.isNullOrBlank()) {
                requestBuilder.header("Authorization", "token $githubPat")
            }

            val request = requestBuilder.build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    if (response.code == 404) {
                        return@withContext Result.success(
                            UpdateInfo(
                                hasUpdate = false,
                                currentVersion = currentVersionName,
                                latestVersion = currentVersionName,
                                releaseNotes = null,
                                downloadUrl = null,
                                apkSize = 0
                            )
                        )
                    }
                    throw Exception("GitHub API error: ${response.code} ${response.message}")
                }

                val body = response.body?.string() ?: throw Exception("Empty response")
                val release = gson.fromJson(body, GitHubRelease::class.java)

                // Parse version from tag (e.g., "v1.1" -> "1.1")
                val latestVersion = release.tagName.removePrefix("v").removePrefix("V")

                // Find APK asset
                val apkAsset = release.assets.find {
                    it.name.endsWith(".apk") && it.contentType == "application/vnd.android.package-archive"
                } ?: release.assets.find { it.name.endsWith(".apk") }

                val hasUpdate = compareVersions(latestVersion, currentVersionName) > 0

                Result.success(
                    UpdateInfo(
                        hasUpdate = hasUpdate,
                        currentVersion = currentVersionName,
                        latestVersion = latestVersion,
                        releaseNotes = release.body,
                        downloadUrl = apkAsset?.downloadUrl,
                        apkSize = apkAsset?.size ?: 0
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Download APK from URL with progress callback.
     * @param downloadUrl URL to download from
     * @param onProgress Progress callback (0-100)
     * @return File path of downloaded APK
     */
    suspend fun downloadApk(
        downloadUrl: String,
        githubPat: String? = null,
        onProgress: (Int) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val requestBuilder = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "DocentApp-Updater")

            if (!githubPat.isNullOrBlank()) {
                requestBuilder.header("Authorization", "token $githubPat")
            }

            val request = requestBuilder.build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("Download failed: ${response.code} ${response.message}")
                }

                val body = response.body ?: throw Exception("Empty response body")
                val contentLength = body.contentLength()

                // Save to app's external files directory
                val apkFile = File(context.getExternalFilesDir(null), "update.apk")

                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(8192)
                    var bytesRead: Int
                    var totalBytesRead = 0L
                    val inputStream = body.byteStream()

                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead

                        if (contentLength > 0) {
                            val progress = ((totalBytesRead * 100) / contentLength).toInt()
                            onProgress(progress)
                        }
                    }
                }

                onProgress(100)
                Result.success(apkFile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Launch the package installer to install the APK.
     * Requires REQUEST_INSTALL_PACKAGES permission.
     */
    fun installApk(apkFile: File): Result<Unit> {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                val uri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        apkFile
                    )
                } else {
                    Uri.fromFile(apkFile)
                }

                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Compare two version strings (e.g., "1.0" vs "1.1").
     * @return positive if v1 > v2, negative if v1 < v2, 0 if equal
     */
    private fun compareVersions(v1: String, v2: String): Int {
        val parts1 = v1.split(".").map { it.toIntOrNull() ?: 0 }
        val parts2 = v2.split(".").map { it.toIntOrNull() ?: 0 }

        val maxLength = maxOf(parts1.size, parts2.size)

        for (i in 0 until maxLength) {
            val p1 = parts1.getOrElse(i) { 0 }
            val p2 = parts2.getOrElse(i) { 0 }

            if (p1 != p2) {
                return p1 - p2
            }
        }

        return 0
    }

    /**
     * Clean up downloaded APK file.
     */
    fun cleanupDownload() {
        val apkFile = File(context.getExternalFilesDir(null), "update.apk")
        if (apkFile.exists()) {
            apkFile.delete()
        }
    }
}
