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
import coil3.request.placeholder
import coil3.request.transformations
import coil3.size.Scale
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.domain.model.ImageItem
import com.kn.jpgtopdf.ui.InvalidImageText
import com.kn.jpgtopdf.ui.manage.cropZoom
import com.kn.jpgtopdf.ui.manage.displayTransformations

/**
 * One full-width page per session image, for the swipe preview. Display only.
 *
 * Pages are shown with `ImageItem.totalRotation` (Coil's own EXIF rotation is off app-wide) and
 * decoded at screen size, never full size. An invalid image shows a message instead of a picture.
 */
class ViewerPageAdapter : ListAdapter<ViewerPageAdapter.Page, RecyclerView.ViewHolder>(PageDiff) {

    /** Where photos can come from on the "Tambah foto" page (T8.8d). */
    enum class AddSource { CAMERA, FILE, GALLERY }

    /**
     * Called when a source button of the "Tambah foto" page is tapped. When set, that page is shown
     * as the last page, after the photos; `null` (the default) means no such page.
     */
    var onAddSource: ((AddSource) -> Unit)? = null
        set(value) {
            val hadAddPage = field != null
            field = value
            val hasAddPage = value != null
            if (hadAddPage != hasAddPage) {
                if (hasAddPage) notifyItemInserted(currentList.size) else notifyItemRemoved(currentList.size)
            }
        }

    /** Whether the last page is "Tambah foto" (its position is the number of photos). */
    val hasAddPage: Boolean get() = onAddSource != null

    /** [number] is the 1-based position, [total] the size of the list. */
    data class Page(val image: ImageItem, val number: Int, val total: Int, val ignoreCrop: Boolean = false)

    private var images: List<ImageItem> = emptyList()

    /**
     * Id of the photo shown whole, crop ignored (the editor's crop frame is drawn over it), or
     * null. Changing it updates only that page.
     */
    var uncroppedId: String? = null
        set(value) {
            if (field == value) return
            field = value
            submit(null)
        }

    fun submitImages(images: List<ImageItem>, commitCallback: Runnable? = null) {
        this.images = images
        submit(commitCallback)
    }

    private fun submit(commitCallback: Runnable?) {
        val uncropped = uncroppedId
        submitList(
            images.mapIndexed { index, image ->
                Page(image, index + 1, images.size, ignoreCrop = image.id == uncropped)
            },
            commitCallback
        )
    }

    override fun getItemCount(): Int = currentList.size + if (hasAddPage) 1 else 0

    override fun getItemViewType(position: Int): Int =
        if (position >= currentList.size) TYPE_ADD else TYPE_PHOTO

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        if (viewType == TYPE_ADD) {
            val root = inflater.inflate(R.layout.item_viewer_add, parent, false)
            fun click(id: Int, source: AddSource) =
                root.findViewById<android.view.View>(id).setOnClickListener { onAddSource?.invoke(source) }
            click(R.id.button_add_camera, AddSource.CAMERA)
            click(R.id.button_add_file, AddSource.FILE)
            click(R.id.button_add_gallery, AddSource.GALLERY)
            return object : RecyclerView.ViewHolder(root) {}
        }
        return ViewHolder(inflater.inflate(R.layout.item_viewer_page, parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) holder.bind(getItem(position))
    }

    class ViewHolder(root: android.view.View) : RecyclerView.ViewHolder(root) {

        // Photo this holder last showed: while the same photo reloads (crop applied/cancelled),
        // the picture on screen stays until the new one is ready instead of flashing empty.
        private var shownId: String? = null

        private val imagePage: ImageView = root.findViewById(R.id.image_page)
        private val textInvalid: TextView = root.findViewById(R.id.text_page_invalid)

        fun bind(page: Page) {
            val image = page.image
            imagePage.contentDescription = imagePage.context.getString(
                R.string.viewer_page_description, page.number, page.total
            )
            textInvalid.isVisible = !image.isValid
            if (!image.isValid) textInvalid.text = InvalidImageText.sentence(textInvalid.context, image)
            val keepOld = shownId == image.id
            shownId = image.id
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
            // A crop keeps only part of the decoded bitmap: decode larger so it stays sharp.
            val crop = image.crop?.takeUnless { page.ignoreCrop }
            val zoom = crop?.let { cropZoom(it, MAX_CROP_ZOOM) } ?: 1f
            imagePage.load(image.uri.toUri()) {
                size((decodeWidth * zoom).toInt(), (decodeHeight * zoom).toInt())
                scale(Scale.FIT)
                if (keepOld) placeholder(imagePage.drawable)
                transformations(image.displayTransformations(ignoreCrop = page.ignoreCrop))
            }
        }
    }

    private companion object {
        const val MAX_CROP_ZOOM = 2f
        const val TYPE_PHOTO = 0
        const val TYPE_ADD = 1
    }

    private object PageDiff : DiffUtil.ItemCallback<Page>() {
        override fun areItemsTheSame(oldItem: Page, newItem: Page): Boolean =
            oldItem.image.id == newItem.image.id

        override fun areContentsTheSame(oldItem: Page, newItem: Page): Boolean = oldItem == newItem
    }
}
