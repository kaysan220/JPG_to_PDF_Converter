package com.kn.jpgtopdf.ui.viewer

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.dispose
import coil3.load
import coil3.request.transformations
import coil3.size.Scale
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.ui.manage.RotateTransformation

/**
 * One full-width page per session image, for the swipe preview. Display only.
 *
 * Pages are shown with `ImageItem.totalRotation` (Coil's own EXIF rotation is off app-wide) and
 * decoded at screen size, never full size. An invalid image shows a message instead of a picture.
 */
class ViewerPageAdapter : ListAdapter<ViewerPageAdapter.Page, ViewerPageAdapter.ViewHolder>(PageDiff) {

    /** [number] is the 1-based position, [total] the size of the list. */
    data class Page(val image: ImageItem, val number: Int, val total: Int)

    fun submitImages(images: List<ImageItem>, commitCallback: Runnable? = null) {
        submitList(images.mapIndexed { index, image -> Page(image, index + 1, images.size) }, commitCallback)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_viewer_page, parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(root: android.view.View) : RecyclerView.ViewHolder(root) {

        private val imagePage: ImageView = root.findViewById(R.id.image_page)
        private val textInvalid: TextView = root.findViewById(R.id.text_page_invalid)

        fun bind(page: Page) {
            val image = page.image
            imagePage.contentDescription = imagePage.context.getString(
                R.string.viewer_page_description, page.number, page.total
            )
            textInvalid.isVisible = !image.isValid
            if (!image.isValid) {
                // Unreadable or unsupported file: never handed to the decoder.
                imagePage.dispose()
                imagePage.setImageDrawable(null)
                return
            }
            val metrics = imagePage.resources.displayMetrics
            val rotation = image.totalRotation
            // Coil sizes the decode before the rotation is applied, so for 90/270 the box is
            // swapped; the rotated bitmap then fits the screen in its displayed orientation.
            val (decodeWidth, decodeHeight) = if (rotation % 180 == 0) {
                metrics.widthPixels to metrics.heightPixels
            } else {
                metrics.heightPixels to metrics.widthPixels
            }
            imagePage.load(image.uri.toUri()) {
                size(decodeWidth, decodeHeight)
                scale(Scale.FIT)
                if (rotation != 0) transformations(RotateTransformation(rotation))
            }
        }
    }

    private object PageDiff : DiffUtil.ItemCallback<Page>() {
        override fun areItemsTheSame(oldItem: Page, newItem: Page): Boolean =
            oldItem.image.id == newItem.image.id

        override fun areContentsTheSame(oldItem: Page, newItem: Page): Boolean = oldItem == newItem
    }
}
