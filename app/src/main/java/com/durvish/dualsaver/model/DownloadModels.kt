package com.durvish.dualsaver.model

import java.net.URI
import java.util.Locale

enum class Platform(val displayName: String) {
    YOUTUBE("YouTube"),
    FACEBOOK("Facebook"),
    UNKNOWN("Unsupported")
}

enum class DownloadQuality(
    val label: String,
    val isAudio: Boolean,
    val maxHeight: Int?
) {
    BEST_MP4("Best MP4", false, null),
    MP4_1080("1080p", false, 1080),
    MP4_720("720p", false, 720),
    MP4_480("480p", false, 480),
    MP3("MP3", true, null);

    fun buildVideoFormatSelector(): String? {
        if (isAudio) return null
        return if (maxHeight == null) {
            "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"
        } else {
            "bestvideo[height<=${maxHeight}][ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"
        }
    }
}

data class DownloadedMediaItem(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val extension: String
)

sealed interface StatusBanner {
    val message: String

    data class Success(override val message: String) : StatusBanner
    data class Error(override val message: String) : StatusBanner
    data class Info(override val message: String) : StatusBanner
}

data class DownloadUiState(
    val urlInput: String = "",
    val detectedPlatform: Platform = Platform.UNKNOWN,
    val selectedQuality: DownloadQuality = DownloadQuality.BEST_MP4,
    val isDownloading: Boolean = false,
    val isCancelling: Boolean = false,
    val progressPercent: Float = -1f,
    val etaSeconds: Long = -1L,
    val progressStageText: String = "",
    val isUpdatingYtDlp: Boolean = false,
    val ytDlpVersion: String? = null,
    val isEngineReady: Boolean = false,
    val engineError: String? = null,
    val hasCookiesFile: Boolean = false,
    val useCookies: Boolean = false,
    val recentDownloads: List<DownloadedMediaItem> = emptyList(),
    val statusBanner: StatusBanner? = null
)

object UrlPlatformParser {

    private val urlRegex = Regex("""https?://[^\s<>"]+""", RegexOption.IGNORE_CASE)
    private val trailingPunctuation = charArrayOf('.', ',', ';', ')', ']', '>', '"', '\'')

    fun extractFirstUrl(rawText: String): String {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return ""
        val match = urlRegex.find(trimmed)?.value ?: return trimmed
        return match.trimEnd(*trailingPunctuation)
    }

    fun detectPlatform(rawInput: String): Platform {
        val extracted = extractFirstUrl(rawInput)
        if (extracted.isEmpty()) return Platform.UNKNOWN

        val host = runCatching {
            URI(extracted).host?.lowercase(Locale.ROOT)?.removePrefix("www.")
        }.getOrNull() ?: return Platform.UNKNOWN

        return when {
            isHostMatch(host, "youtube.com") ||
                isHostMatch(host, "youtu.be") ||
                isHostMatch(host, "youtube-nocookie.com") -> Platform.YOUTUBE

            isHostMatch(host, "facebook.com") ||
                isHostMatch(host, "fb.watch") ||
                isHostMatch(host, "fb.com") -> Platform.FACEBOOK

            else -> Platform.UNKNOWN
        }
    }

    fun isValidSupportedUrl(rawInput: String): Boolean {
        val extracted = extractFirstUrl(rawInput)
        if (!extracted.startsWith("http://", ignoreCase = true) &&
            !extracted.startsWith("https://", ignoreCase = true)
        ) {
            return false
        }
        return detectPlatform(extracted) != Platform.UNKNOWN
    }

    fun isSingleVideoWithPlaylistParam(url: String): Boolean {
        val lower = url.lowercase(Locale.ROOT)
        return lower.contains("list=") &&
            (lower.contains("v=") || lower.contains("/shorts/") || lower.contains("youtu.be/"))
    }

    private fun isHostMatch(host: String, domain: String): Boolean {
        return host == domain || host.endsWith(".$domain")
    }
}
