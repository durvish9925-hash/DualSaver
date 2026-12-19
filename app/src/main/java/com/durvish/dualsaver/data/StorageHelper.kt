package com.durvish.dualsaver.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.durvish.dualsaver.model.DownloadedMediaItem
import java.io.File
import java.util.Locale

object StorageHelper {

    private const val APP_FOLDER_NAME = "DualSaver"
    private const val COOKIES_FILE_NAME = "cookies.txt"
    private const val MAX_COOKIES_BYTES = 5L * 1024L * 1024L

    fun getOutputDirectory(): File {
        val downloadsDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val dualSaverDir = File(downloadsDir, APP_FOLDER_NAME)
        if (!dualSaverDir.exists()) {
            dualSaverDir.mkdirs()
        }
        return dualSaverDir
    }

    fun buildOutputTemplate(): String {
        return "${getOutputDirectory().absolutePath}/%(title).80s [%(id)s].%(ext)s"
    }

    fun getCookiesFile(context: Context): File {
        return File(context.filesDir, COOKIES_FILE_NAME)
    }

    fun hasCookiesFile(context: Context): Boolean {
        val file = getCookiesFile(context)
        return file.exists() && file.length() > 0L
    }

    fun importCookiesFromUri(context: Context, uri: Uri): Result<File> {
        return runCatching {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Could not open selected cookies file")

            val bytes = inputStream.use { stream ->
                val data = stream.readBytes()
                if (data.isEmpty()) {
                    throw IllegalArgumentException("Selected cookies.txt file is empty")
                }
                if (data.size.toLong() > MAX_COOKIES_BYTES) {
                    throw IllegalArgumentException("Cookies file is too large (max 5 MB)")
                }
                data
            }

            val targetFile = getCookiesFile(context)
            targetFile.writeBytes(bytes)
            targetFile
        }
    }

    fun deleteCookiesFile(context: Context): Boolean {
        val file = getCookiesFile(context)
        return if (file.exists()) file.delete() else true
    }

    fun listRecentDownloads(): List<DownloadedMediaItem> {
        val dir = getOutputDirectory()
        val files = dir.listFiles() ?: return emptyList()
        return files
            .asSequence()
            .filter { file ->
                file.isFile &&
                    !file.name.startsWith(".") &&
                    !file.name.endsWith(".part", ignoreCase = true) &&
                    !file.name.endsWith(".ytdl", ignoreCase = true) &&
                    !file.name.endsWith(".temp", ignoreCase = true) &&
                    file.length() > 0L
            }
            .sortedByDescending { it.lastModified() }
            .map { file ->
                DownloadedMediaItem(
                    name = file.name,
                    path = file.absolutePath,
                    sizeBytes = file.length(),
                    lastModifiedMillis = file.lastModified(),
                    extension = file.extension.uppercase(Locale.ROOT).ifEmpty { "FILE" }
                )
            }
            .toList()
    }

    fun snapshotFilePaths(): Map<String, Long> {
        val files = getOutputDirectory().listFiles() ?: return emptyMap()
        return files.filter { it.isFile }.associate { it.absolutePath to it.lastModified() }
    }

    fun scanNewOrUpdatedMedia(context: Context, beforeSnapshot: Map<String, Long>): List<File> {
        val dir = getOutputDirectory()
        val currentFiles = dir.listFiles()
            ?.filter { file ->
                file.isFile &&
                    !file.name.startsWith(".") &&
                    !file.name.endsWith(".part", ignoreCase = true) &&
                    !file.name.endsWith(".ytdl", ignoreCase = true) &&
                    file.length() > 0L
            }
            ?: emptyList()

        val changed = currentFiles.filter { file ->
            val previousMod = beforeSnapshot[file.absolutePath]
            previousMod == null || file.lastModified() > previousMod
        }.sortedByDescending { it.lastModified() }

        val toScan = (changed.ifEmpty { currentFiles.take(1) })
            .map { it.absolutePath }
            .toTypedArray()

        if (toScan.isNotEmpty()) {
            MediaScannerConnection.scanFile(context, toScan, null, null)
        }
        return changed
    }

    fun openMediaFile(context: Context, item: DownloadedMediaItem): Result<Unit> {
        return runCatching {
            val file = File(item.path)
            if (!file.exists()) {
                throw IllegalStateException("File no longer exists on device")
            }

            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, file)
            val mimeType = resolveMimeType(file)

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            try {
                context.startActivity(viewIntent)
            } catch (_: ActivityNotFoundException) {
                throw IllegalStateException("No app installed to open ${item.extension} files")
            }
        }
    }

    fun resolveMimeType(file: File): String {
        return when (file.extension.lowercase(Locale.ROOT)) {
            "mp4", "m4v" -> "video/mp4"
            "webm" -> "video/webm"
            "mkv" -> "video/x-matroska"
            "mp3" -> "audio/mpeg"
            "m4a" -> "audio/mp4"
            else -> {
                MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(file.extension.lowercase(Locale.ROOT))
                    ?: "*/*"
            }
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }
}
