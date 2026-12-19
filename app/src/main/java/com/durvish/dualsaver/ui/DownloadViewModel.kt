package com.durvish.dualsaver.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.durvish.dualsaver.DualSaverApp
import com.durvish.dualsaver.EngineInitState
import com.durvish.dualsaver.data.StorageHelper
import com.durvish.dualsaver.model.DownloadQuality
import com.durvish.dualsaver.model.DownloadUiState
import com.durvish.dualsaver.model.DownloadedMediaItem
import com.durvish.dualsaver.model.StatusBanner
import com.durvish.dualsaver.model.UrlPlatformParser
import com.durvish.dualsaver.notification.NotificationHelper
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class DownloadViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DualSaverApp
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var activeProcessId: String? = null

    private val _uiState = MutableStateFlow(
        DownloadUiState(
            hasCookiesFile = StorageHelper.hasCookiesFile(application),
            useCookies = prefs.getBoolean(KEY_USE_COOKIES, false) &&
                StorageHelper.hasCookiesFile(application)
        )
    )
    val uiState: StateFlow<DownloadUiState> = _uiState.asStateFlow()

    init {
        observeEngineState()
        refreshRecentDownloads()
    }

    private fun observeEngineState() {
        viewModelScope.launch {
            app.engineState.collect { engine ->
                when (engine) {
                    is EngineInitState.Initializing -> {
                        _uiState.update {
                            it.copy(isEngineReady = false, engineError = null)
                        }
                    }

                    is EngineInitState.Ready -> {
                        _uiState.update {
                            it.copy(
                                isEngineReady = true,
                                ytDlpVersion = engine.ytDlpVersion,
                                engineError = null
                            )
                        }
                    }

                    is EngineInitState.Failed -> {
                        _uiState.update {
                            it.copy(isEngineReady = false, engineError = engine.errorMessage)
                        }
                    }
                }
            }
        }
    }

    fun onUrlChanged(input: String) {
        _uiState.update {
            it.copy(
                urlInput = input,
                detectedPlatform = UrlPlatformParser.detectPlatform(input)
            )
        }
    }

    fun onSharedOrPastedText(rawText: String) {
        val extracted = UrlPlatformParser.extractFirstUrl(rawText)
        _uiState.update {
            it.copy(
                urlInput = extracted,
                detectedPlatform = UrlPlatformParser.detectPlatform(extracted),
                statusBanner = null
            )
        }
    }

    fun clearUrl() {
        _uiState.update {
            it.copy(
                urlInput = "",
                detectedPlatform = UrlPlatformParser.detectPlatform(""),
                statusBanner = null
            )
        }
    }

    fun selectQuality(quality: DownloadQuality) {
        _uiState.update { it.copy(selectedQuality = quality) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun setBannerMessage(banner: StatusBanner) {
        _uiState.update { it.copy(statusBanner = banner) }
    }

    fun toggleUseCookies(enabled: Boolean) {
        val hasFile = StorageHelper.hasCookiesFile(app)
        val effective = enabled && hasFile
        prefs.edit().putBoolean(KEY_USE_COOKIES, effective).apply()
        _uiState.update {
            it.copy(
                hasCookiesFile = hasFile,
                useCookies = effective
            )
        }
    }

    fun importCookies(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = StorageHelper.importCookiesFromUri(app, uri)
            result.fold(
                onSuccess = {
                    prefs.edit().putBoolean(KEY_USE_COOKIES, true).apply()
                    _uiState.update {
                        it.copy(
                            hasCookiesFile = true,
                            useCookies = true,
                            statusBanner = StatusBanner.Success("cookies.txt imported and enabled")
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            statusBanner = StatusBanner.Error(
                                error.message ?: "Failed to import cookies.txt"
                            )
                        )
                    }
                }
            )
        }
    }

    fun removeCookies() {
        viewModelScope.launch(Dispatchers.IO) {
            StorageHelper.deleteCookiesFile(app)
            prefs.edit().putBoolean(KEY_USE_COOKIES, false).apply()
            _uiState.update {
                it.copy(
                    hasCookiesFile = false,
                    useCookies = false,
                    statusBanner = StatusBanner.Info("Removed imported cookies.txt")
                )
            }
        }
    }

    fun refreshRecentDownloads() {
        viewModelScope.launch(Dispatchers.IO) {
            val items = StorageHelper.listRecentDownloads()
            _uiState.update { it.copy(recentDownloads = items) }
        }
    }

    fun openDownloadedFile(item: DownloadedMediaItem) {
        val result = StorageHelper.openMediaFile(app, item)
        result.onFailure { error ->
            _uiState.update {
                it.copy(
                    statusBanner = StatusBanner.Error(
                        error.message ?: "Unable to open ${item.name}"
                    )
                )
            }
        }
    }

    fun updateYtDlp() {
        if (_uiState.value.isUpdatingYtDlp) return

        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update {
                it.copy(
                    isUpdatingYtDlp = true,
                    statusBanner = StatusBanner.Info("Checking for yt-dlp updates...")
                )
            }

            try {
                app.ensureInitialized().getOrThrow()
                val status = YoutubeDL.getInstance().updateYoutubeDL(
                    app,
                    YoutubeDL.UpdateChannel.STABLE
                )
                app.refreshVersion()
                val version = runCatching { YoutubeDL.getInstance().version(app) }.getOrNull()
                val banner = when (status) {
                    YoutubeDL.UpdateStatus.DONE -> StatusBanner.Success(
                        "yt-dlp updated" + (version?.let { " to $it" } ?: "")
                    )

                    YoutubeDL.UpdateStatus.ALREADY_UP_TO_DATE -> StatusBanner.Info(
                        "yt-dlp is already up to date" + (version?.let { " ($it)" } ?: "")
                    )

                    null -> StatusBanner.Info("yt-dlp update check completed")
                }
                _uiState.update {
                    it.copy(
                        isUpdatingYtDlp = false,
                        ytDlpVersion = version,
                        statusBanner = banner
                    )
                }
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isUpdatingYtDlp = false,
                        statusBanner = StatusBanner.Error(
                            "Update failed: ${t.message ?: "Check internet connection"}"
                        )
                    )
                }
            }
        }
    }

    fun startDownload() {
        val currentState = _uiState.value
        if (currentState.isDownloading) return

        val cleanUrl = UrlPlatformParser.extractFirstUrl(currentState.urlInput)
        if (!UrlPlatformParser.isValidSupportedUrl(cleanUrl)) {
            _uiState.update {
                it.copy(
                    statusBanner = StatusBanner.Error(
                        "Paste a valid YouTube or Facebook video URL"
                    )
                )
            }
            return
        }

        val quality = currentState.selectedQuality
        val useCookies = currentState.useCookies
        val processId = "dualsaver_${UUID.randomUUID()}"
        activeProcessId = processId

        _uiState.update {
            it.copy(
                urlInput = cleanUrl,
                detectedPlatform = UrlPlatformParser.detectPlatform(cleanUrl),
                isDownloading = true,
                isCancelling = false,
                progressPercent = -1f,
                etaSeconds = -1L,
                progressStageText = "Initializing engine...",
                statusBanner = null
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                app.ensureInitialized().getOrThrow()

                _uiState.update {
                    it.copy(progressStageText = "Fetching stream info...")
                }

                val beforeSnapshot = StorageHelper.snapshotFilePaths()
                val request = buildRequest(cleanUrl, quality, useCookies)

                YoutubeDL.getInstance().execute(request, processId) { progress, etaSeconds, line ->
                    val stageText = formatProgressStage(line, progress, quality.isAudio)
                    _uiState.update { state ->
                        if (!state.isDownloading) {
                            state
                        } else {
                            state.copy(
                                progressPercent = if (progress >= 0f) {
                                    progress.coerceIn(0f, 100f)
                                } else {
                                    state.progressPercent
                                },
                                etaSeconds = etaSeconds,
                                progressStageText = stageText
                            )
                        }
                    }
                }

                val newFiles = StorageHelper.scanNewOrUpdatedMedia(app, beforeSnapshot)
                val updatedList = StorageHelper.listRecentDownloads()
                val savedLabel = newFiles.firstOrNull()?.name ?: "Saved to Downloads/DualSaver"

                NotificationHelper.notifyResult(
                    app,
                    "Download complete",
                    savedLabel
                )

                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        isCancelling = false,
                        progressPercent = 100f,
                        etaSeconds = 0L,
                        progressStageText = "Completed",
                        recentDownloads = updatedList,
                        statusBanner = StatusBanner.Success("Saved: $savedLabel")
                    )
                }
            } catch (_: YoutubeDL.CanceledException) {
                val updatedList = StorageHelper.listRecentDownloads()
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        isCancelling = false,
                        progressPercent = -1f,
                        etaSeconds = -1L,
                        progressStageText = "",
                        recentDownloads = updatedList,
                        statusBanner = StatusBanner.Info("Download cancelled")
                    )
                }
            } catch (t: Throwable) {
                val friendlyMessage = buildFriendlyError(t)
                NotificationHelper.notifyResult(
                    app,
                    "Download failed",
                    friendlyMessage
                )
                val updatedList = StorageHelper.listRecentDownloads()
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        isCancelling = false,
                        progressPercent = -1f,
                        etaSeconds = -1L,
                        progressStageText = "",
                        recentDownloads = updatedList,
                        statusBanner = StatusBanner.Error(friendlyMessage)
                    )
                }
            } finally {
                activeProcessId = null
            }
        }
    }

    fun cancelDownload() {
        val processId = activeProcessId ?: return
        _uiState.update {
            it.copy(
                isCancelling = true,
                progressStageText = "Cancelling download..."
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                YoutubeDL.getInstance().destroyProcessById(processId)
            }
        }
    }

    private fun buildRequest(
        url: String,
        quality: DownloadQuality,
        useCookies: Boolean
    ): YoutubeDLRequest {
        val request = YoutubeDLRequest(url)
        request.addOption("--newline")
        request.addOption("--no-mtime")

        if (UrlPlatformParser.isSingleVideoWithPlaylistParam(url)) {
            request.addOption("--no-playlist")
        }

        if (useCookies && StorageHelper.hasCookiesFile(app)) {
            request.addOption("--cookies", StorageHelper.getCookiesFile(app).absolutePath)
        }

        if (quality.isAudio) {
            request.addOption("-x")
            request.addOption("--audio-format", "mp3")
            request.addOption("--audio-quality", "0")
        } else {
            val formatSelector = quality.buildVideoFormatSelector()
            if (formatSelector != null) {
                request.addOption("-f", formatSelector)
            }
            request.addOption("--merge-output-format", "mp4")
        }

        request.addOption("-o", StorageHelper.buildOutputTemplate())
        return request
    }

    private fun formatProgressStage(line: String, progress: Float, isAudio: Boolean): String {
        val trimmed = line.trim()
        return when {
            trimmed.contains("[ExtractAudio]", ignoreCase = true) -> "Converting to MP3..."
            trimmed.contains("[Merger]", ignoreCase = true) -> "Merging video & audio..."
            trimmed.contains("[Fixup", ignoreCase = true) -> "Finalizing container..."
            trimmed.contains("[download]", ignoreCase = true) && progress >= 0f ->
                if (isAudio) "Downloading audio stream..." else "Downloading media..."
            trimmed.isNotEmpty() -> trimmed.take(72)
            else -> "Processing..."
        }
    }

    private fun buildFriendlyError(t: Throwable): String {
        val raw = t.message?.trim().orEmpty()
        return when {
            raw.contains("Sign in", ignoreCase = true) ||
                raw.contains("cookies", ignoreCase = true) ||
                raw.contains("Private video", ignoreCase = true) ||
                raw.contains("login", ignoreCase = true) ->
                "Login/cookies required. Import cookies.txt for private or age-restricted videos."

            raw.contains("HTTP Error 403", ignoreCase = true) ->
                "Access denied (403). Try tapping Update yt-dlp or enabling cookies.txt."

            raw.contains("Unsupported URL", ignoreCase = true) ->
                "Unsupported link. Check that the YouTube or Facebook URL is valid."

            raw.isNotEmpty() -> raw.lineSequence().lastOrNull()?.take(180) ?: raw.take(180)
            else -> "Download failed"
        }
    }

    companion object {
        private const val PREFS_NAME = "dualsaver_prefs"
        private const val KEY_USE_COOKIES = "use_cookies"
    }
}
