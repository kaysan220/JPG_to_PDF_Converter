package com.kn.jpgtopdf.data.image

import android.content.ContentResolver
import android.database.Cursor
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.exifinterface.media.ExifInterface
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.ImageLimits
import com.kn.jpgtopdf.domain.model.SupportedImageFormats
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Reads image metadata from a content URI without decoding pixels and without copying the file.
 *
 * Blocking: call from an IO dispatcher. Never throws; every step is guarded and a failure only
 * leaves that field empty. The image is valid only if its MIME type is supported, the
 * bounds decode returns a width and height > 0 (spec 03 §1), **and** it is within
 * [ImageLimits] (file size, pixels; D43).
 */
class ImageMetadataReader(private val contentResolver: ContentResolver) {

    /**
     * Returns an [ImageItem] with an empty [ImageItem.id]; the id is assigned by the caller
     * (LoadImagesUseCase).
     */
    fun read(uri: Uri, isTemp: Boolean): ImageItem {
        val columns = queryColumns(uri)
        val bounds = decodeBounds(uri)
        val mimeType = readMimeType(uri) ?: bounds?.mimeType
        val exif = readExif(uri)

        val width = bounds?.width ?: 0
        val height = bounds?.height ?: 0
        // Over the size or pixel limits (ImageLimits, D43) counts as invalid, like an unreadable image.
        val isValid = SupportedImageFormats.isSupported(mimeType) && width > 0 && height > 0 &&
            ImageLimits.violation(columns.sizeBytes, width, height) == null

        return ImageItem(
            id = "",
            uri = uri.toString(),
            displayName = columns.displayName,
            dateTaken = exif?.dateTimeOriginal
                ?: columns.dateTaken
                ?: columns.dateModified
                ?: columns.lastModified,
            widthPx = width,
            heightPx = height,
            sizeBytes = columns.sizeBytes,
            mimeType = mimeType,
            exifRotation = exif?.rotation ?: 0,
            userRotation = 0,
            isValid = isValid,
            isTempFile = isTemp
        )
    }

    /**
     * True if [uri] can still be opened for reading. A lost read grant (SecurityException) or a
     * deleted file (FileNotFoundException) gives false. Blocking; never throws.
     */
    fun canRead(uri: Uri): Boolean = try {
        contentResolver.openInputStream(uri)?.use { true } ?: false
    } catch (e: Exception) {
        false
    }

    private fun readMimeType(uri: Uri): String? = try {
        contentResolver.getType(uri)
    } catch (e: Exception) {
        null
    }

    /**
     * Queries all columns the provider offers (null projection), because document providers may
     * reject unknown columns such as DATE_TAKEN. Missing columns simply stay null.
     */
    private fun queryColumns(uri: Uri): Columns = try {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (!cursor.moveToFirst()) {
                Columns()
            } else {
                Columns(
                    displayName = cursor.stringOrNull(OpenableColumns.DISPLAY_NAME),
                    sizeBytes = cursor.longOrNull(OpenableColumns.SIZE)?.takeIf { it >= 0 },
                    dateTaken = cursor.longOrNull(MediaStore.Images.ImageColumns.DATE_TAKEN)
                        ?.takeIf { it > 0 },
                    // MediaStore stores DATE_MODIFIED in seconds.
                    dateModified = cursor.longOrNull(MediaStore.MediaColumns.DATE_MODIFIED)
                        ?.takeIf { it > 0 }
                        ?.let { it * 1000 },
                    // Document providers (file manager) use COLUMN_LAST_MODIFIED, in millis.
                    lastModified = cursor
                        .longOrNull(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                        ?.takeIf { it > 0 }
                )
            }
        } ?: Columns()
    } catch (e: Exception) {
        Columns()
    }

    private fun decodeBounds(uri: Uri): Bounds? = try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        Bounds(options.outWidth, options.outHeight, options.outMimeType)
    } catch (e: Exception) {
        null
    }

    private fun readExif(uri: Uri): Exif? = try {
        contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            Exif(
                rotation = exif.rotationDegrees.let { if (it in VALID_ROTATIONS) it else 0 },
                dateTimeOriginal = parseExifDate(
                    exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL),
                    exif.getAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL)
                )
            )
        }
    } catch (e: Exception) {
        null
    }

    /**
     * EXIF dates look like "2024:05:17 14:03:22". With an offset tag ("+07:00") the instant is
     * exact; without one (or with a malformed one) the device time zone is assumed.
     */
    private fun parseExifDate(dateTime: String?, offset: String?): Long? {
        if (dateTime.isNullOrBlank()) return null
        return try {
            val local = LocalDateTime.parse(dateTime.trim(), EXIF_DATE_FORMAT)
            val zoneOffset = offset?.trim()?.let { runCatching { ZoneOffset.of(it) }.getOrNull() }
            val instant = if (zoneOffset != null) {
                local.atOffset(zoneOffset).toInstant()
            } else {
                local.atZone(ZoneId.systemDefault()).toInstant()
            }
            instant.toEpochMilli().takeIf { it > 0 }
        } catch (e: Exception) {
            null
        }
    }

    private fun Cursor.stringOrNull(column: String): String? {
        val index = getColumnIndex(column)
        return if (index >= 0 && !isNull(index)) getString(index) else null
    }

    private fun Cursor.longOrNull(column: String): Long? {
        val index = getColumnIndex(column)
        return if (index >= 0 && !isNull(index)) getLong(index) else null
    }

    private data class Columns(
        val displayName: String? = null,
        val sizeBytes: Long? = null,
        val dateTaken: Long? = null,
        val dateModified: Long? = null,
        val lastModified: Long? = null
    )

    private data class Bounds(val width: Int, val height: Int, val mimeType: String?)

    private data class Exif(val rotation: Int, val dateTimeOriginal: Long?)

    companion object {
        private val VALID_ROTATIONS = setOf(0, 90, 180, 270)
        private val EXIF_DATE_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")
    }
}
