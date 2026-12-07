package com.example.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

data class ImportedNotePayload(
    val title: String,
    val fileType: NoteFileType,
    val mimeType: String,
    val sizeBytes: Long,
    val localFileName: String,
    val pageCount: Int,
    val textExcerpt: String,
)

/**
 * Zero-permission local storage and preview engine for uploaded Premium study notes.
 * Copies picked files into app-private filesDir/notes/ so users can preview PDFs, Images,
 * and Text documents in-app or launch them externally via scoped FileProvider URIs.
 */
object StudyNoteStorage {

    private const val MAX_FILE_SIZE_BYTES = 50L * 1024L * 1024L // 50 MB guard

    private fun notesDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, "notes")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun resolveLocalFile(context: Context, localFileName: String): File {
        val sanitized = File(localFileName).name
        return File(notesDir(context), sanitized)
    }

    suspend fun importNoteFromUri(
        context: Context,
        uri: Uri,
        preferredType: NoteFileType? = null,
    ): Result<ImportedNotePayload> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.applicationContext.contentResolver
            var originalName = ""
            var queriedSize = -1L

            resolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) originalName = cursor.getString(nameIdx).orEmpty()
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) queriedSize = cursor.getLong(sizeIdx)
                }
            }

            if (queriedSize > MAX_FILE_SIZE_BYTES) {
                return@withContext Result.failure(IllegalArgumentException("File exceeds the 50 MB note limit."))
            }

            val rawMime = resolver.getType(uri)?.trim().orEmpty()
            val extFromName = originalName.substringAfterLast('.', "").lowercase(Locale.US)
            val resolvedType = resolveNoteType(rawMime, extFromName, preferredType)
            val resolvedMime = when {
                rawMime.isNotBlank() -> rawMime.take(100)
                resolvedType == NoteFileType.PDF -> "application/pdf"
                resolvedType == NoteFileType.IMAGE -> "image/jpeg"
                else -> "text/plain"
            }
            val safeExt = when {
                extFromName.matches(Regex("^[a-z0-9]{1,8}$")) -> extFromName
                resolvedType == NoteFileType.PDF -> "pdf"
                resolvedType == NoteFileType.IMAGE -> "jpg"
                else -> "txt"
            }

            val displayTitle = originalName.trim()
                .ifBlank {
                    when (resolvedType) {
                        NoteFileType.PDF -> "Study_Note.pdf"
                        NoteFileType.IMAGE -> "Lecture_Photo.jpg"
                        NoteFileType.DOC -> "Study_Document.txt"
                    }
                }
                .take(140)

            val localFileName = "note_${UUID.randomUUID().toString().replace("-", "").take(16)}.$safeExt"
            val targetFile = resolveLocalFile(context, localFileName)

            var totalBytes = 0L
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_FILE_SIZE_BYTES) {
                            targetFile.delete()
                            return@withContext Result.failure(
                                IllegalArgumentException("File exceeds the 50 MB note limit."),
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            } ?: return@withContext Result.failure(IllegalStateException("Could not read the selected file."))

            val pageCount = if (resolvedType == NoteFileType.PDF) {
                countPdfPages(targetFile)
            } else {
                0
            }

            val textExcerpt = if (resolvedType == NoteFileType.DOC) {
                readTextExcerpt(targetFile, maxChars = 750)
            } else {
                ""
            }

            Result.success(
                ImportedNotePayload(
                    title = displayTitle,
                    fileType = resolvedType,
                    mimeType = resolvedMime,
                    sizeBytes = totalBytes,
                    localFileName = localFileName,
                    pageCount = pageCount,
                    textExcerpt = textExcerpt,
                ),
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun resolveNoteType(
        mime: String,
        ext: String,
        preferred: NoteFileType?,
    ): NoteFileType {
        val lowerMime = mime.lowercase(Locale.US)
        return when {
            lowerMime == "application/pdf" || ext == "pdf" -> NoteFileType.PDF
            lowerMime.startsWith("image/") || ext in setOf("jpg", "jpeg", "png", "webp", "gif", "heic") ->
                NoteFileType.IMAGE
            lowerMime.startsWith("text/") || ext in setOf("txt", "md", "csv", "json", "doc", "docx", "rtf") ->
                NoteFileType.DOC
            preferred != null -> preferred
            else -> NoteFileType.DOC
        }
    }

    private fun countPdfPages(file: File): Int = runCatching {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                renderer.pageCount.coerceIn(0, 2000)
            }
        }
    }.getOrDefault(0)

    suspend fun renderPdfPage(
        file: File,
        pageIndex: Int,
        maxWidthPx: Int = 1200,
    ): Pair<Bitmap?, Int> = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null to 0
        runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = renderer.pageCount
                    if (count <= 0) return@use null to 0
                    val safeIdx = pageIndex.coerceIn(0, count - 1)
                    renderer.openPage(safeIdx).use { page ->
                        val scale = (maxWidthPx.toFloat() / page.width.coerceAtLeast(1).toFloat())
                            .coerceIn(0.6f, 2.5f)
                        val bmpW = (page.width * scale).toInt().coerceAtLeast(1)
                        val bmpH = (page.height * scale).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                        val canvas = Canvas(bitmap)
                        canvas.drawColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap to count
                    }
                }
            }
        }.getOrDefault(null to 0)
    }

    suspend fun decodeImagePreview(
        file: File,
        maxDimensionPx: Int = 1400,
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDimensionPx || bounds.outHeight / sampleSize > maxDimensionPx) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
        }.getOrNull()
    }

    suspend fun readFullText(file: File, maxChars: Int = 60_000): String = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext ""
        runCatching {
            file.bufferedReader().use { reader ->
                val buf = CharArray(maxChars)
                val read = reader.read(buf, 0, maxChars)
                if (read <= 0) "" else String(buf, 0, read)
            }
        }.getOrDefault("")
    }

    private fun readTextExcerpt(file: File, maxChars: Int): String = runCatching {
        file.bufferedReader().use { reader ->
            val buf = CharArray(maxChars)
            val read = reader.read(buf, 0, maxChars)
            if (read <= 0) "" else String(buf, 0, read).trim()
        }
    }.getOrDefault("")

    fun openNoteExternally(
        context: Context,
        localFileName: String,
        mimeType: String,
    ): Result<Unit> {
        val file = resolveLocalFile(context, localFileName)
        if (!file.exists()) {
            return Result.failure(IllegalStateException("This file isn't cached on this device yet."))
        }
        return try {
            val authority = "${context.packageName}.fileprovider"
            val contentUri = FileProvider.getUriForFile(context, authority, file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Open note with"))
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            Result.failure(IllegalStateException("No app installed on this device can open this file type."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun deleteLocalFile(context: Context, localFileName: String) {
        runCatching {
            val file = resolveLocalFile(context, localFileName)
            if (file.exists()) file.delete()
        }
    }

    fun formatFileSize(bytes: Long): String {
        val safe = bytes.coerceAtLeast(0L)
        return when {
            safe < 1024L -> "$safe B"
            safe < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", safe / 1024.0)
            else -> String.format(Locale.US, "%.1f MB", safe / (1024.0 * 1024.0))
        }
    }
}
