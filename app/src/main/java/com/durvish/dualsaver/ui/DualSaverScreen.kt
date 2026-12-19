package com.durvish.dualsaver.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.durvish.dualsaver.data.StorageHelper
import com.durvish.dualsaver.model.DownloadQuality
import com.durvish.dualsaver.model.DownloadUiState
import com.durvish.dualsaver.model.DownloadedMediaItem
import com.durvish.dualsaver.model.Platform
import com.durvish.dualsaver.model.StatusBanner
import com.durvish.dualsaver.ui.theme.DualSaverColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DualSaverScreen(
    uiState: DownloadUiState,
    onUrlChange: (String) -> Unit,
    onPasteText: (String) -> Unit,
    onClearUrl: () -> Unit,
    onSelectQuality: (DownloadQuality) -> Unit,
    onDownloadClick: () -> Unit,
    onCancelClick: () -> Unit,
    onUpdateYtDlpClick: () -> Unit,
    onImportCookiesClick: () -> Unit,
    onToggleCookies: (Boolean) -> Unit,
    onRemoveCookiesClick: () -> Unit,
    onRefreshDownloadsClick: () -> Unit,
    onOpenDownloadClick: (DownloadedMediaItem) -> Unit,
    onDismissBanner: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current

    Scaffold(
        containerColor = DualSaverColors.AmoledBlack,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(DualSaverColors.AmoledBlack)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                DualSaverHeader(
                    isEngineReady = uiState.isEngineReady,
                    ytDlpVersion = uiState.ytDlpVersion,
                    engineError = uiState.engineError
                )
            }

            item(key = "banner") {
                AnimatedVisibility(
                    visible = uiState.statusBanner != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    uiState.statusBanner?.let { banner ->
                        StatusBannerCard(
                            banner = banner,
                            onDismiss = onDismissBanner
                        )
                    }
                }
            }

            item(key = "url_card") {
                UrlInputCard(
                    urlInput = uiState.urlInput,
                    platform = uiState.detectedPlatform,
                    isDownloading = uiState.isDownloading,
                    onUrlChange = onUrlChange,
                    onPasteClick = {
                        val clip = clipboardManager.getText()?.text.orEmpty()
                        if (clip.isNotBlank()) {
                            onPasteText(clip)
                        }
                    },
                    onClearClick = {
                        focusManager.clearFocus()
                        onClearUrl()
                    },
                    onDone = {
                        focusManager.clearFocus()
                        onDownloadClick()
                    }
                )
            }

            item(key = "download_card") {
                QualityAndDownloadCard(
                    selectedQuality = uiState.selectedQuality,
                    isDownloading = uiState.isDownloading,
                    isCancelling = uiState.isCancelling,
                    progressPercent = uiState.progressPercent,
                    etaSeconds = uiState.etaSeconds,
                    progressStageText = uiState.progressStageText,
                    canStartDownload = uiState.urlInput.isNotBlank() && !uiState.isDownloading,
                    onSelectQuality = onSelectQuality,
                    onDownloadClick = {
                        focusManager.clearFocus()
                        onDownloadClick()
                    },
                    onCancelClick = onCancelClick
                )
            }

            item(key = "tools_card") {
                ToolsAndCookiesCard(
                    isUpdatingYtDlp = uiState.isUpdatingYtDlp,
                    isDownloading = uiState.isDownloading,
                    ytDlpVersion = uiState.ytDlpVersion,
                    hasCookiesFile = uiState.hasCookiesFile,
                    useCookies = uiState.useCookies,
                    onUpdateYtDlpClick = onUpdateYtDlpClick,
                    onImportCookiesClick = onImportCookiesClick,
                    onToggleCookies = onToggleCookies,
                    onRemoveCookiesClick = onRemoveCookiesClick
                )
            }

            item(key = "recent_header") {
                RecentDownloadsHeader(
                    count = uiState.recentDownloads.size,
                    onRefreshClick = onRefreshDownloadsClick
                )
            }

            if (uiState.recentDownloads.isEmpty()) {
                item(key = "recent_empty") {
                    EmptyDownloadsCard()
                }
            } else {
                items(
                    items = uiState.recentDownloads,
                    key = { it.path }
                ) { item ->
                    DownloadedFileCard(
                        item = item,
                        onClick = { onOpenDownloadClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DualSaverHeader(
    isEngineReady: Boolean,
    ytDlpVersion: String?,
    engineError: String?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DualSaverColors.CrimsonAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "DualSaver Logo",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DualSaver",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Surface(
                        color = DualSaverColors.CardSurface,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, DualSaverColors.CardBorder)
                    ) {
                        Text(
                            text = "Created by Durvish",
                            color = DualSaverColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = "YouTube & Facebook MP4 / MP3",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Surface(
            color = DualSaverColors.CardSurface,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, DualSaverColors.CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val dotColor = when {
                    engineError != null -> DualSaverColors.CrimsonAccent
                    isEngineReady -> DualSaverColors.EmeraldSuccess
                    else -> DualSaverColors.Mp3Accent
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = when {
                        engineError != null -> "Error"
                        isEngineReady -> ytDlpVersion?.take(10) ?: "Ready"
                        else -> "Init"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = DualSaverColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun StatusBannerCard(
    banner: StatusBanner,
    onDismiss: () -> Unit
) {
    val (bgColor, borderColor, accentColor, icon) = when (banner) {
        is StatusBanner.Success -> BannerStyle(
            DualSaverColors.EmeraldMuted,
            DualSaverColors.EmeraldSuccess.copy(alpha = 0.45f),
            DualSaverColors.EmeraldSuccess,
            Icons.Rounded.CheckCircle
        )

        is StatusBanner.Error -> BannerStyle(
            DualSaverColors.CrimsonMuted,
            DualSaverColors.CrimsonAccent.copy(alpha = 0.5f),
            DualSaverColors.CrimsonAccent,
            Icons.Rounded.ErrorOutline
        )

        is StatusBanner.Info -> BannerStyle(
            DualSaverColors.CardSurface,
            DualSaverColors.CardBorder,
            DualSaverColors.TextSecondary,
            Icons.Rounded.Info
        )
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = banner.message,
                color = DualSaverColors.TextPrimary,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss",
                    tint = DualSaverColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private data class BannerStyle(
    val background: Color,
    val border: Color,
    val accent: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun UrlInputCard(
    urlInput: String,
    platform: Platform,
    isDownloading: Boolean,
    onUrlChange: (String) -> Unit,
    onPasteClick: () -> Unit,
    onClearClick: () -> Unit,
    onDone: () -> Unit
) {
    Surface(
        color = DualSaverColors.CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, DualSaverColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Video Link",
                    style = MaterialTheme.typography.titleMedium
                )
                PlatformBadgePill(
                    platform = platform,
                    hasText = urlInput.isNotBlank()
                )
            }

            OutlinedTextField(
                value = urlInput,
                onValueChange = onUrlChange,
                enabled = !isDownloading,
                placeholder = {
                    Text(
                        text = "Paste YouTube, Shorts, Facebook, or fb.watch URL",
                        color = DualSaverColors.TextMuted,
                        fontSize = 13.sp
                    )
                },
                maxLines = 3,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DualSaverColors.ElevatedSurface,
                    unfocusedContainerColor = DualSaverColors.ElevatedSurface,
                    disabledContainerColor = DualSaverColors.ElevatedSurface.copy(alpha = 0.6f),
                    focusedBorderColor = DualSaverColors.CrimsonAccent,
                    unfocusedBorderColor = DualSaverColors.CardBorder,
                    disabledBorderColor = DualSaverColors.CardBorder,
                    focusedTextColor = DualSaverColors.TextPrimary,
                    unfocusedTextColor = DualSaverColors.TextPrimary,
                    cursorColor = DualSaverColors.CrimsonAccent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPasteClick,
                    enabled = !isDownloading,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DualSaverColors.CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DualSaverColors.ElevatedSurface,
                        contentColor = DualSaverColors.TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Paste", fontWeight = FontWeight.Medium)
                }

                OutlinedButton(
                    onClick = onClearClick,
                    enabled = !isDownloading && urlInput.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DualSaverColors.CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DualSaverColors.ElevatedSurface,
                        contentColor = DualSaverColors.TextSecondary,
                        disabledContentColor = DualSaverColors.TextMuted
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Clear", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun PlatformBadgePill(
    platform: Platform,
    hasText: Boolean
) {
    val (label, bgColor, textColor, icon) = when (platform) {
        Platform.YOUTUBE -> Quad(
            "YouTube",
            DualSaverColors.CrimsonMuted,
            DualSaverColors.CrimsonAccent,
            Icons.Rounded.PlayCircle
        )

        Platform.FACEBOOK -> Quad(
            "Facebook",
            DualSaverColors.FacebookMuted,
            DualSaverColors.FacebookBlue,
            Icons.Rounded.VideoLibrary
        )

        Platform.UNKNOWN -> if (hasText) {
            Quad(
                "Unknown Link",
                DualSaverColors.ElevatedSurface,
                DualSaverColors.TextMuted,
                Icons.Rounded.Info
            )
        } else {
            Quad(
                "YT • FB",
                DualSaverColors.ElevatedSurface,
                DualSaverColors.TextSecondary,
                Icons.Rounded.Movie
            )
        }
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QualityAndDownloadCard(
    selectedQuality: DownloadQuality,
    isDownloading: Boolean,
    isCancelling: Boolean,
    progressPercent: Float,
    etaSeconds: Long,
    progressStageText: String,
    canStartDownload: Boolean,
    onSelectQuality: (DownloadQuality) -> Unit,
    onDownloadClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Surface(
        color = DualSaverColors.CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, DualSaverColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Quality & Format",
                style = MaterialTheme.typography.titleMedium
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DownloadQuality.entries.forEach { quality ->
                    val selected = quality == selectedQuality
                    Surface(
                        color = if (selected) {
                            DualSaverColors.CrimsonAccent
                        } else {
                            DualSaverColors.ElevatedSurface
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (selected) DualSaverColors.CrimsonAccent else DualSaverColors.CardBorder
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isDownloading) { onSelectQuality(quality) }
                    ) {
                        Text(
                            text = quality.label,
                            color = if (selected) Color.White else DualSaverColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            if (!isDownloading) {
                Button(
                    onClick = onDownloadClick,
                    enabled = canStartDownload,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DualSaverColors.CrimsonAccent,
                        contentColor = Color.White,
                        disabledContainerColor = DualSaverColors.CrimsonAccent.copy(alpha = 0.35f),
                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedQuality.isAudio) {
                            "Download MP3"
                        } else {
                            "Download ${selectedQuality.label}"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(
                visible = isDownloading,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (progressPercent >= 0f) {
                                String.format(Locale.US, "%.1f%%", progressPercent)
                            } else {
                                "Preparing..."
                            },
                            color = DualSaverColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = formatEta(etaSeconds),
                            color = DualSaverColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (progressPercent >= 0f) {
                        LinearProgressIndicator(
                            progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
                            color = DualSaverColors.CrimsonAccent,
                            trackColor = DualSaverColors.ElevatedSurface,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                    } else {
                        LinearProgressIndicator(
                            color = DualSaverColors.CrimsonAccent,
                            trackColor = DualSaverColors.ElevatedSurface,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                    }

                    if (progressStageText.isNotBlank()) {
                        Text(
                            text = progressStageText,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onCancelClick,
                        enabled = !isCancelling,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DualSaverColors.CrimsonAccent),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DualSaverColors.CrimsonMuted,
                            contentColor = DualSaverColors.CrimsonAccent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCancelling) "Cancelling..." else "Cancel Download",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolsAndCookiesCard(
    isUpdatingYtDlp: Boolean,
    isDownloading: Boolean,
    ytDlpVersion: String?,
    hasCookiesFile: Boolean,
    useCookies: Boolean,
    onUpdateYtDlpClick: () -> Unit,
    onImportCookiesClick: () -> Unit,
    onToggleCookies: (Boolean) -> Unit,
    onRemoveCookiesClick: () -> Unit
) {
    Surface(
        color = DualSaverColors.CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, DualSaverColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Engine & Auth",
                    style = MaterialTheme.typography.titleMedium
                )
                if (!ytDlpVersion.isNullOrBlank()) {
                    Text(
                        text = "yt-dlp $ytDlpVersion",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onUpdateYtDlpClick,
                    enabled = !isUpdatingYtDlp && !isDownloading,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DualSaverColors.CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DualSaverColors.ElevatedSurface,
                        contentColor = DualSaverColors.TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isUpdatingYtDlp) {
                        CircularProgressIndicator(
                            color = DualSaverColors.CrimsonAccent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = DualSaverColors.CrimsonAccent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isUpdatingYtDlp) "Updating..." else "Update yt-dlp",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onImportCookiesClick,
                    enabled = !isDownloading,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DualSaverColors.CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DualSaverColors.ElevatedSurface,
                        contentColor = DualSaverColors.TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cookie,
                        contentDescription = null,
                        tint = DualSaverColors.Mp3Accent,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Import cookies.txt",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (hasCookiesFile) {
                Surface(
                    color = DualSaverColors.ElevatedSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DualSaverColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Use cookies.txt",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = DualSaverColors.TextPrimary
                            )
                            Text(
                                text = if (useCookies) {
                                    "Enabled for private or restricted videos"
                                } else {
                                    "Imported (currently disabled)"
                                },
                                fontSize = 11.sp,
                                color = DualSaverColors.TextSecondary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = useCookies,
                                onCheckedChange = onToggleCookies,
                                enabled = !isDownloading,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = DualSaverColors.CrimsonAccent,
                                    uncheckedThumbColor = DualSaverColors.TextSecondary,
                                    uncheckedTrackColor = DualSaverColors.CardSurface
                                )
                            )
                            IconButton(
                                onClick = onRemoveCookiesClick,
                                enabled = !isDownloading
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove cookies.txt",
                                    tint = DualSaverColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentDownloadsHeader(
    count: Int,
    onRefreshClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Recent Downloads",
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    color = DualSaverColors.CardSurface,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, DualSaverColors.CardBorder)
                ) {
                    Text(
                        text = count.toString(),
                        color = DualSaverColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = "Downloads/DualSaver",
                style = MaterialTheme.typography.bodySmall
            )
        }

        TextButton(onClick = onRefreshClick) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Refresh downloads",
                tint = DualSaverColors.CrimsonAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Refresh",
                color = DualSaverColors.CrimsonAccent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun EmptyDownloadsCard() {
    Surface(
        color = DualSaverColors.CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, DualSaverColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.FolderOpen,
                contentDescription = null,
                tint = DualSaverColors.TextMuted,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = "No downloads yet",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = DualSaverColors.TextPrimary
            )
            Text(
                text = "Downloaded MP4 videos and MP3 tracks saved in Downloads/DualSaver will appear here.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun DownloadedFileCard(
    item: DownloadedMediaItem,
    onClick: () -> Unit
) {
    val isAudio = item.extension.equals("MP3", ignoreCase = true) ||
        item.extension.equals("M4A", ignoreCase = true)
    val badgeBg = if (isAudio) DualSaverColors.Mp3Muted else DualSaverColors.CrimsonMuted
    val badgeColor = if (isAudio) DualSaverColors.Mp3Accent else DualSaverColors.CrimsonAccent

    Surface(
        color = DualSaverColors.CardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DualSaverColors.CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isAudio) Icons.Rounded.AudioFile else Icons.Rounded.Movie,
                    contentDescription = item.extension,
                    tint = badgeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.name,
                    color = DualSaverColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.extension,
                            color = badgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${StorageHelper.formatFileSize(item.sizeBytes)} • ${formatTimestamp(item.lastModifiedMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "Open file",
                tint = DualSaverColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun formatEta(etaSeconds: Long): String {
    if (etaSeconds < 0L) return "Calculating ETA..."
    if (etaSeconds == 0L) return "Finishing..."
    val mins = etaSeconds / 60L
    val secs = etaSeconds % 60L
    return if (mins > 0L) {
        "ETA ${mins}m ${secs}s"
    } else {
        "ETA ${secs}s"
    }
}

private fun formatTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    return formatter.format(Date(millis))
}
