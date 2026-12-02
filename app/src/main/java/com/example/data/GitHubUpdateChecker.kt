package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

data class AppUpdateInfo(
    val currentVersionLabel: String,
    val currentVersionCode: Int,
    val remoteTag: String = "latest-apk",
    val remoteTitle: String = "",
    val remoteBuildNumber: Int? = null,
    val publishedAt: String = "",
    val apkAssetName: String = "PSU-Pulse-Universal.apk",
    val apkSizeBytes: Long = 0L,
    val downloadUrl: String = GitHubUpdateChecker.DEFAULT_APK_DOWNLOAD_URL,
    val releasePageUrl: String = GitHubUpdateChecker.DEFAULT_RELEASE_PAGE_URL,
    val releaseNotes: String = "",
    val updateAvailable: Boolean = false
)

data class AppUpdateCheckState(
    val checking: Boolean = false,
    val checkedOnce: Boolean = false,
    val info: AppUpdateInfo? = null,
    val statusMessage: String = "Tap to check free GitHub Releases (Y900K/pss) for a newer APK.",
    val errorMessage: String? = null
)

/**
 * Checks the free public GitHub Releases endpoint for `Y900K/pss` (`latest-apk`)
 * so the owner can verify and download newer APKs without Google Play Store.
 */
object GitHubUpdateChecker {

    const val REPO_OWNER = "Y900K"
    const val REPO_NAME = "pss"
    const val LATEST_RELEASE_API_URL =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/tags/latest-apk"
    const val DEFAULT_RELEASE_PAGE_URL =
        "https://github.com/$REPO_OWNER/$REPO_NAME/releases/tag/latest-apk"
    const val DEFAULT_APK_DOWNLOAD_URL =
        "https://github.com/$REPO_OWNER/$REPO_NAME/releases/download/latest-apk/PSU-Pulse-Universal.apk"
    const val NEW_ISSUE_URL =
        "https://github.com/$REPO_OWNER/$REPO_NAME/issues/new?template=bug_report.md"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    suspend fun checkLatestRelease(
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionLabel: String = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
    ): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(LATEST_RELEASE_API_URL)
                .get()
                .addHeader("Accept", "application/vnd.github+json")
                .addHeader("User-Agent", "PSU-Pulse-Android")
                .build()

            client.newCall(req).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IllegalStateException("GitHub Releases returned HTTP ${resp.code}")
                }
                parseLatestReleaseJson(
                    rawJson = raw,
                    currentVersionCode = currentVersionCode,
                    currentVersionLabel = currentVersionLabel
                )
            }
        }
    }

    fun parseLatestReleaseJson(
        rawJson: String,
        currentVersionCode: Int,
        currentVersionLabel: String
    ): AppUpdateInfo {
        val json = JSONObject(rawJson)
        val tagName = json.optString("tag_name", "latest-apk").ifBlank { "latest-apk" }
        val title = json.optString("name", "PSU Pulse — Latest Direct APK")
        val body = json.optString("body", "")
        val publishedAt = json.optString("published_at", "")
        val htmlUrl = json.optString("html_url", DEFAULT_RELEASE_PAGE_URL)
            .ifBlank { DEFAULT_RELEASE_PAGE_URL }

        var assetName = "PSU-Pulse-Universal.apk"
        var assetSize = 0L
        var downloadUrl = DEFAULT_APK_DOWNLOAD_URL

        val assets = json.optJSONArray("assets")
        if (assets != null) {
            var chosenObj: JSONObject? = null
            for (i in 0 until assets.length()) {
                val obj = assets.optJSONObject(i) ?: continue
                val name = obj.optString("name", "")
                if (name.equals("PSU-Pulse-Universal.apk", ignoreCase = true)) {
                    chosenObj = obj
                    break
                }
                if (chosenObj == null && name.endsWith(".apk", ignoreCase = true)) {
                    chosenObj = obj
                }
            }
            if (chosenObj != null) {
                assetName = chosenObj.optString("name", assetName).ifBlank { assetName }
                assetSize = chosenObj.optLong("size", 0L)
                downloadUrl = chosenObj.optString("browser_download_url", downloadUrl)
                    .ifBlank { downloadUrl }
            }
        }

        val remoteBuild = extractBuildNumber(title, body)
        val updateAvailable = remoteBuild != null && remoteBuild > currentVersionCode

        return AppUpdateInfo(
            currentVersionLabel = currentVersionLabel,
            currentVersionCode = currentVersionCode,
            remoteTag = tagName,
            remoteTitle = title,
            remoteBuildNumber = remoteBuild,
            publishedAt = publishedAt,
            apkAssetName = assetName,
            apkSizeBytes = assetSize,
            downloadUrl = downloadUrl,
            releasePageUrl = htmlUrl,
            releaseNotes = body.trim(),
            updateAvailable = updateAvailable
        )
    }

    fun extractBuildNumber(title: String, body: String): Int? {
        val match = Regex("""(?i)build\s*#?\s*(\d+)""").find("$title\n$body")
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    fun formatSizeMb(bytes: Long): String {
        if (bytes <= 0L) return "Universal APK"
        val mb = bytes.toDouble() / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }
}
