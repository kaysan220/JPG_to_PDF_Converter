package com.kn.jpgtopdf.ui

import android.content.Context
import androidx.annotation.StringRes
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.domain.model.ImageLimitViolation
import com.kn.jpgtopdf.domain.model.ImageLimits

/**
 * Says why an invalid image is invalid (D43): over a size/pixel limit, or unreadable. The limit
 * numbers come from [ImageLimits], so the texts follow a change of the constants.
 */
internal object InvalidImageText {

    private const val BYTES_PER_MB = 1024L * 1024L
    private const val PIXELS_PER_MEGAPIXEL = 1_000_000L

    /** Short label for a grid or list cell. */
    @StringRes
    fun shortLabel(image: ImageItem): Int =
        if (ImageLimits.violationOf(image) != null) R.string.manage_item_too_large else R.string.manage_item_invalid

    /** Content description of an invalid cell; [number] is its position in the list. */
    @StringRes
    fun cellDescription(image: ImageItem): Int =
        if (ImageLimits.violationOf(image) != null) R.string.manage_item_too_large_description
        else R.string.manage_item_invalid_description

    /** Full sentence for the photo viewer. */
    fun sentence(context: Context, image: ImageItem): String = when (ImageLimits.violationOf(image)) {
        ImageLimitViolation.FILE_SIZE -> context.getString(
            R.string.image_limit_size,
            (ImageLimits.MAX_FILE_BYTES / BYTES_PER_MB).toInt()
        )
        ImageLimitViolation.RESOLUTION -> context.getString(
            R.string.image_limit_resolution,
            (ImageLimits.MAX_PIXELS / PIXELS_PER_MEGAPIXEL).toInt()
        )
        null -> context.getString(R.string.manage_item_invalid)
    }
}
