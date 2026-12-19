package com.durvish.dualsaver

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.durvish.dualsaver.model.StatusBanner
import com.durvish.dualsaver.ui.DownloadViewModel
import com.durvish.dualsaver.ui.DualSaverScreen
import com.durvish.dualsaver.ui.theme.DualSaverTheme

class MainActivity : ComponentActivity() {

    private val viewModel: DownloadViewModel by viewModels()

    private val cookiesPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importCookies(uri)
        }
    }

    private val legacyStoragePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.refreshRecentDownloads()
            requestNotificationPermissionIfNeeded()
            viewModel.startDownload()
        } else {
            viewModel.setBannerMessage(
                StatusBanner.Error("Storage permission is required to save downloads on Android 10 and below.")
            )
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // Notification permission is optional; downloads work regardless.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK)
        )
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            handleIncomingShareIntent(intent)
        }

        setContent {
            DualSaverTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                DualSaverScreen(
                    uiState = uiState,
                    onUrlChange = viewModel::onUrlChanged,
                    onPasteText = viewModel::onSharedOrPastedText,
                    onClearUrl = viewModel::clearUrl,
                    onSelectQuality = viewModel::selectQuality,
                    onDownloadClick = ::handleDownloadClick,
                    onCancelClick = viewModel::cancelDownload,
                    onUpdateYtDlpClick = viewModel::updateYtDlp,
                    onImportCookiesClick = {
                        cookiesPickerLauncher.launch(arrayOf("text/plain", "text/*", "*/*"))
                    },
                    onToggleCookies = viewModel::toggleUseCookies,
                    onRemoveCookiesClick = viewModel::removeCookies,
                    onRefreshDownloadsClick = viewModel::refreshRecentDownloads,
                    onOpenDownloadClick = viewModel::openDownloadedFile,
                    onDismissBanner = viewModel::dismissBanner
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingShareIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshRecentDownloads()
    }

    private fun handleIncomingShareIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                ?: intent.getStringExtra(Intent.EXTRA_SUBJECT)
            if (!sharedText.isNullOrBlank()) {
                viewModel.onSharedOrPastedText(sharedText)
            }
        }
    }

    private fun handleDownloadClick() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            val hasStorage = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasStorage) {
                legacyStoragePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                return
            }
        }

        requestNotificationPermissionIfNeeded()
        viewModel.startDownload()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
