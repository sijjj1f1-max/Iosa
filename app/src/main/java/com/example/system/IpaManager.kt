package com.example.system

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.OpenableColumns
import android.provider.Settings
import com.example.model.IpaDownloadRecord
import com.example.model.IpaDownloadStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.UUID
import java.util.regex.Pattern
import java.util.zip.ZipInputStream

sealed class IpaEnqueueResult {
    data class Success(val record: IpaDownloadRecord) : IpaEnqueueResult()
    data class Error(val messageAr: String) : IpaEnqueueResult()
}

data class IpaMetadata(
    val fileName: String,
    val sizeBytes: Long,
    val bundleId: String? = null,
    val version: String? = null,
    val displayName: String? = null,
)

object IpaManager {

    private const val SUBDIR = "iDroid_IPA"
    private const val MAX_PLIST_BYTES = 512 * 1024

    fun sanitizeIpaFileName(rawUrl: String, customName: String): String {
        val base = if (customName.isNotBlank()) {
            customName.trim()
        } else {
            val segment = try {
                Uri.parse(rawUrl).lastPathSegment.orEmpty()
            } catch (_: Exception) {
                ""
            }
            segment.ifBlank { "app_${System.currentTimeMillis()}" }
        }
        val cleaned = base
            .replace(Regex("[^a-zA-Z0-9._\\-\\u0600-\\u06FF ]"), "_")
            .trim()
            .trim('.')
            .ifBlank { "app_${System.currentTimeMillis()}" }
        return if (cleaned.lowercase(Locale.US).endsWith(".ipa")) {
            cleaned
        } else {
            "$cleaned.ipa"
        }
    }

    fun isValidHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return false
        return try {
            val uri = Uri.parse(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun enqueueDownload(
        context: Context,
        rawUrl: String,
        customName: String,
    ): IpaEnqueueResult {
        val trimmedUrl = rawUrl.trim()
        if (!isValidHttpsUrl(trimmedUrl)) {
            return IpaEnqueueResult.Error("يرجى إدخال رابط مباشر وآمن يبدأ بـ https://")
        }
        val fileName = sanitizeIpaFileName(trimmedUrl, customName)
        return try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                ?: return IpaEnqueueResult.Error("خدمة التنزيل غير متاحة على هذا الجهاز")

            val request = DownloadManager.Request(Uri.parse(trimmedUrl)).apply {
                setTitle(fileName)
                setDescription("تحميل ملف IPA عبر iDroid")
                setMimeType("application/octet-stream")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "$SUBDIR/$fileName",
                )
            }
            val dmId = dm.enqueue(request)
            IpaEnqueueResult.Success(
                IpaDownloadRecord(
                    id = UUID.randomUUID().toString(),
                    fileName = fileName,
                    sourceUrl = trimmedUrl,
                    downloadManagerId = dmId,
                    status = IpaDownloadStatus.PENDING,
                    createdAtMillis = System.currentTimeMillis(),
                )
            )
        } catch (e: SecurityException) {
            IpaEnqueueResult.Error("تعذّر الوصول إلى مجلد التنزيلات على هذا الجهاز")
        } catch (e: Exception) {
            IpaEnqueueResult.Error("تعذّر بدء التحميل، تحقق من صحة الرابط")
        }
    }

    fun refreshDownloadStatuses(
        context: Context,
        records: List<IpaDownloadRecord>,
    ): List<IpaDownloadRecord> {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return records
        return records.map { rec ->
            if (rec.downloadManagerId <= 0L || rec.status == IpaDownloadStatus.IMPORTED) {
                return@map rec
            }
            try {
                val query = DownloadManager.Query().setFilterById(rec.downloadManagerId)
                dm.query(query)?.use { cursor ->
                    if (!cursor.moveToFirst()) return@map rec
                    val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                    val downloadedIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                    val totalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                    val dmStatus = if (statusIdx >= 0) cursor.getInt(statusIdx) else -1
                    val downloaded = if (downloadedIdx >= 0) cursor.getLong(downloadedIdx) else rec.bytesDownloaded
                    val total = if (totalIdx >= 0) cursor.getLong(totalIdx) else rec.totalBytes

                    val mappedStatus = when (dmStatus) {
                        DownloadManager.STATUS_PENDING -> IpaDownloadStatus.PENDING
                        DownloadManager.STATUS_RUNNING -> IpaDownloadStatus.RUNNING
                        DownloadManager.STATUS_PAUSED -> IpaDownloadStatus.RUNNING
                        DownloadManager.STATUS_SUCCESSFUL -> IpaDownloadStatus.SUCCESSFUL
                        DownloadManager.STATUS_FAILED -> IpaDownloadStatus.FAILED
                        else -> rec.status
                    }
                    rec.copy(
                        status = mappedStatus,
                        bytesDownloaded = downloaded.coerceAtLeast(0L),
                        totalBytes = total,
                    )
                } ?: rec
            } catch (_: Exception) {
                rec
            }
        }
    }

    suspend fun inspectLocalIpa(context: Context, uri: Uri): IpaMetadata = withContext(Dispatchers.IO) {
        var displayFileName = "app.ipa"
        var sizeBytes = 0L

        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayFileName = it }
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                    }
                }
            }
        } catch (_: Exception) {
            // Keep default filename and size
        }

        var bundleId: String? = null
        var version: String? = null
        var appDisplayName: String? = null

        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ZipInputStream(stream).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        if (!entry.isDirectory &&
                            name.startsWith("Payload/") &&
                            name.endsWith(".app/Info.plist") &&
                            name.count { it == '/' } == 2
                        ) {
                            val out = ByteArrayOutputStream()
                            val buf = ByteArray(4096)
                            var total = 0
                            while (total < MAX_PLIST_BYTES) {
                                val read = zis.read(buf)
                                if (read <= 0) break
                                out.write(buf, 0, read)
                                total += read
                            }
                            val content = out.toString("UTF-8")
                            if (content.contains("<dict>")) {
                                bundleId = extractXmlPlistValue(content, "CFBundleIdentifier")
                                version = extractXmlPlistValue(content, "CFBundleShortVersionString")
                                appDisplayName = extractXmlPlistValue(content, "CFBundleDisplayName")
                                    ?: extractXmlPlistValue(content, "CFBundleName")
                            }
                            break
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            }
        } catch (_: Exception) {
            // Binary plist or unreadable zip; keep basic file metadata
        }

        IpaMetadata(
            fileName = displayFileName,
            sizeBytes = sizeBytes,
            bundleId = bundleId,
            version = version,
            displayName = appDisplayName,
        )
    }

    private fun extractXmlPlistValue(xml: String, key: String): String? {
        val pattern = Pattern.compile(
            "<key>\\s*${Pattern.quote(key)}\\s*</key>\\s*<string>\\s*([^<]+?)\\s*</string>",
            Pattern.DOTALL,
        )
        val matcher = pattern.matcher(xml)
        return if (matcher.find()) matcher.group(1)?.trim() else null
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "غير محدد"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun openDownloadsFolder(context: Context): Boolean {
        val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun openPlayStoreSearch(context: Context, query: String): Boolean {
        val encoded = Uri.encode(query.trim())
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(marketIntent)
            true
        } catch (_: ActivityNotFoundException) {
            try {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/search?q=$encoded&c=apps"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openAppDetailsSettings(context: Context, packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
