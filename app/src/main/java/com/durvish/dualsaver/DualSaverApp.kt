package com.durvish.dualsaver

import android.app.Application
import android.util.Log
import com.durvish.dualsaver.notification.NotificationHelper
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface EngineInitState {
    data object Initializing : EngineInitState
    data class Ready(val ytDlpVersion: String?) : EngineInitState
    data class Failed(val errorMessage: String) : EngineInitState
}

class DualSaverApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val initMutex = Mutex()

    @Volatile
    private var initialized = false

    private val _engineState = MutableStateFlow<EngineInitState>(EngineInitState.Initializing)
    val engineState: StateFlow<EngineInitState> = _engineState.asStateFlow()

    override fun onCreate() {
        super.onCreate()
        runCatching { NotificationHelper.createChannel(this) }
            .onFailure { Log.w(TAG, "Failed to create notification channel", it) }

        appScope.launch {
            ensureInitialized()
        }
    }

    suspend fun ensureInitialized(): Result<Unit> {
        if (initialized) return Result.success(Unit)

        return withContext(Dispatchers.IO) {
            initMutex.withLock {
                if (initialized) return@withContext Result.success(Unit)

                _engineState.value = EngineInitState.Initializing
                try {
                    YoutubeDL.getInstance().init(this@DualSaverApp)
                    FFmpeg.getInstance().init(this@DualSaverApp)
                    initialized = true
                    val version = runCatching {
                        YoutubeDL.getInstance().version(this@DualSaverApp)
                    }.getOrNull()
                    _engineState.value = EngineInitState.Ready(version)
                    Result.success(Unit)
                } catch (t: Throwable) {
                    Log.e(TAG, "Failed to initialize yt-dlp / FFmpeg engine", t)
                    _engineState.value = EngineInitState.Failed(
                        t.message ?: "Failed to initialize download engine"
                    )
                    Result.failure(t)
                }
            }
        }
    }

    fun refreshVersion() {
        if (!initialized) return
        val version = runCatching { YoutubeDL.getInstance().version(this) }.getOrNull()
        _engineState.value = EngineInitState.Ready(version)
    }

    companion object {
        private const val TAG = "DualSaverApp"
    }
}
