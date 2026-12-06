package com.kn.jpgtopdf.ui.manage

import android.graphics.Bitmap
import android.graphics.Matrix
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import coil3.dispose
import coil3.load
import coil3.request.placeholder
import coil3.request.transformations
import coil3.size.Scale
import coil3.size.Size
import coil3.transform.Transformation
import com.kn.jpgtopdf.R
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.kn.jpgtopdf.ui.ViewMode
import com.kn.jpgtopdf.domain.model.CropMath
import com.kn.jpgtopdf.domain.model.CropRect
import com.kn.jpgtopdf.domain.model.ImageItem

/**
 * Grid of session images. Display only: the list is never modified here,
 * every change comes from `SessionViewModel` through [submitImages].
 * Clicks only report the image id; [onRemoveClick] goes to `SessionViewModel.removeImage`,
 * [onRotateClick] to `SessionViewModel.rotateImage`, [onImageClick] opens the viewer.
 *
 * Invalid images (`isValid = false`) are never decoded: the cell is dimmed and shows a warning,
 * the rotate button is disabled and tapping the cell does nothing. They can still be removed.
 *
 * Thumbnails are shown with `ImageItem.totalRotation`. Coil's own EXIF handling is turned off
 * in `JpgToPdfApp`, so the rotation always comes from the session metadata (the same values
 * the PDF uses).
 *
 * Drag (see [ImageDragCallback]) reorders the displayed cells locally for the animation only;
 * numbers stay unchanged until the drop is committed through the ViewModel and the new list
 * arrives through [submitImages]. Session updates arriving during a drag are not shown until
 * the drag ends, so they cannot interrupt it.
 */
class ImageAdapter(
    private val onRemoveClick: (id: String) -> Unit,
    private val onRotateClick: (id: String) -> Unit,
    private val onImageClick: (id: String) -> Unit
) : ListAdapter<ImageAdapter.Cell, ImageAdapter.ViewHolder>(CellDiff) {

    /** [number] is the 1-based position shown in the corner badge. */
    data class Cell(val image: ImageItem, val number: Int)

    /** Result of a finished drag: image [id] moved from index [from] to index [to]. */
    data class Drop(val id: String, val from: Int, val to: Int)

    private class DragState(val id: String, val from: Int, var cells: List<Cell>)

    private var drag: DragState? = null

    /** Grid or list rows; set before the adapter is attached (the RecyclerView is rebuilt on a switch). */
    var viewMode: ViewMode = ViewMode.GRID

    override fun getItemViewType(position: Int): Int = viewMode.ordinal

    fun submitImages(images: List<ImageItem>) {
        if (drag != null) return // Resubmitted by the caller when the drag ends.
        submitList(images.mapIndexed { index, image -> Cell(image, index + 1) })
    }

    /** Called when the item at [position] is picked up. */
    fun startDrag(position: Int) {
        if (position == RecyclerView.NO_POSITION || position >= itemCount) return
        drag = DragState(getItem(position).image.id, position, currentList)
    }

    /** Moves the dragged cell on screen only. Positions are those currently displayed. */
    fun moveDragged(from: Int, to: Int): Boolean {
        val state = drag ?: return false
        val cells = currentList
        if (from !in cells.indices || to !in cells.indices || from == to) return false
        val moved = cells.toMutableList().apply { add(to, removeAt(from)) }
        state.cells = moved
        submitList(moved)
        return true
    }

    /**
     * Ends the drag and returns where the item was dropped, or null if no drag was running.
     * The caller must commit the move and then [submitImages] the session list.
     */
    fun endDrag(): Drop? {
        val state = drag ?: return null
        drag = null
        val to = state.cells.indexOfFirst { it.image.id == state.id }
        return if (to < 0) null else Drop(state.id, state.from, to)
    }

    /** Abandons a running drag without committing it (e.g. the view is destroyed mid-drag). */
    fun cancelDrag() {
        drag = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layout = if (viewType == ViewMode.LIST.ordinal) R.layout.item_image_list else R.layout.item_image
        val holder = ViewHolder(LayoutInflater.from(parent.context).inflate(layout, parent, false))
        holder.setOnRemoveClick { position -> idAt(position)?.let(onRemoveClick) }
        holder.setOnRotateClick { position -> validIdAt(position)?.let(onRotateClick) }
        holder.setOnImageClick { position -> validIdAt(position)?.let(onImageClick) }
        return holder
    }

    /**
     * Image id for a click at [position], or null if the click must be ignored: during a drag,
     * or when the holder is animating out after a removal and its position is gone.
     */
    private fun idAt(position: Int): String? = imageAt(position)?.id

    /** Like [idAt], but also null for an invalid image (no rotation, no viewer). */
    private fun validIdAt(position: Int): String? = imageAt(position)?.takeIf { it.isValid }?.id

    private fun imageAt(position: Int): ImageItem? =
        if (drag == null && position != RecyclerView.NO_POSITION && position < itemCount) {
            getItem(position).image
        } else {
            null
        }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, payloads: List<Any>) {
        if (payloads.isNotEmpty() && payloads.all { it == PAYLOAD_NUMBER || it == PAYLOAD_ROTATION }) {
            // Only the position and/or rotation changed: same item, same holder.
            val cell = getItem(position)
            holder.bindNumber(cell)
            if (PAYLOAD_ROTATION in payloads) holder.bindThumbnail(cell.image, keepCurrent = true)
        } else {
            onBindViewHolder(holder, position)
        }
    }

    /** Serves both row layouts: they share the same view ids; only the list row has a name. */
    class ViewHolder(private val root: View) : RecyclerView.ViewHolder(root) {

        private val imageThumbnail: ImageView = root.findViewById(R.id.image_thumbnail)
        private val textInvalid: TextView = root.findViewById(R.id.text_invalid)
        private val textNumber: TextView = root.findViewById(R.id.text_number)
        private val textName: TextView? = root.findViewById(R.id.text_name)
        private val buttonRemove: MaterialButton = root.findViewById(R.id.button_remove)
        private val buttonRotate: MaterialButton = root.findViewById(R.id.button_rotate)

        fun setOnRemoveClick(onClick: (position: Int) -> Unit) {
            buttonRemove.setOnClickListener { onClick(bindingAdapterPosition) }
        }

        fun setOnRotateClick(onClick: (position: Int) -> Unit) {
            buttonRotate.setOnClickListener { onClick(bindingAdapterPosition) }
        }

        fun setOnImageClick(onClick: (position: Int) -> Unit) {
            root.setOnClickListener { onClick(bindingAdapterPosition) }
        }

        fun bind(cell: Cell) {
            bindValidity(cell.image.isValid)
            bindNumber(cell)
            bindThumbnail(cell.image, keepCurrent = false)
        }

        private fun bindValidity(isValid: Boolean) {
            imageThumbnail.alpha = if (isValid) 1f else INVALID_ALPHA
            textInvalid.isVisible = !isValid
            buttonRotate.isEnabled = isValid
            // Also removes the ripple, so an invalid cell does not look tappable.
            root.isClickable = isValid
        }

        /**
         * Loads the thumbnail rotated by `totalRotation`. Coil sizes the request to the ImageView,
         * so only a cell-sized bitmap is decoded and rotated, never the full-size file.
         * [keepCurrent] keeps the previous picture on screen while the new rotation loads
         * (same item only), so rotating does not flash an empty cell.
         */
        fun bindThumbnail(image: ImageItem, keepCurrent: Boolean) {
            val view = imageThumbnail
            if (!image.isValid) {
                // Unreadable or unsupported file: never handed to the decoder.
                view.dispose()
                view.setImageDrawable(null)
                return
            }
            val current = if (keepCurrent) view.drawable else null
            view.load(image.uri.toUri()) {
                transformations(image.displayTransformations())
                image.crop?.let { crop ->
                    // The crop keeps only part of the decoded bitmap, so decode larger to keep it sharp.
                    val box = (THUMBNAIL_BOX_DP * view.resources.displayMetrics.density * cropZoom(crop, MAX_THUMBNAIL_ZOOM)).toInt()
                    size(box, box)
                    scale(Scale.FIT)
                }
                placeholder(current)
            }
        }

        fun bindNumber(cell: Cell) {
            val context = root.context
            val number = cell.number
            textNumber.text = context.getString(R.string.manage_item_number, number)
            textName?.text = cell.image.displayName.orEmpty()
            imageThumbnail.contentDescription = context.getString(
                if (cell.image.isValid) R.string.manage_item_description else R.string.manage_item_invalid_description,
                number
            )
            buttonRemove.contentDescription =
                context.getString(R.string.manage_remove_description, number)
            buttonRotate.contentDescription =
                context.getString(R.string.manage_rotate_description, number)
        }
    }

    private object CellDiff : DiffUtil.ItemCallback<Cell>() {
        override fun areItemsTheSame(oldItem: Cell, newItem: Cell): Boolean =
            oldItem.image.id == newItem.image.id

        override fun areContentsTheSame(oldItem: Cell, newItem: Cell): Boolean = oldItem == newItem

        override fun getChangePayload(oldItem: Cell, newItem: Cell): Any? = when {
            oldItem.image == newItem.image -> PAYLOAD_NUMBER
            oldItem.image.copy(userRotation = newItem.image.userRotation, crop = newItem.image.crop) == newItem.image ->
                PAYLOAD_ROTATION
            else -> null
        }
    }

    private companion object {
        const val PAYLOAD_NUMBER = "number"
        const val PAYLOAD_ROTATION = "rotation"
        const val INVALID_ALPHA = 0.38f
        const val THUMBNAIL_BOX_DP = 200f
        const val MAX_THUMBNAIL_ZOOM = 3f
    }
}

/**
 * Coil transformations that turn the decoded raw bitmap into what the user sees: the crop first
 * (it lives on the raw image, D28), then `totalRotation`. [ignoreCrop] shows the whole photo,
 * used while the crop frame is being edited. Shared by the grid, list and viewer/editor pages.
 */
internal fun ImageItem.displayTransformations(ignoreCrop: Boolean = false): List<Transformation> = buildList {
    crop?.takeUnless { ignoreCrop }?.let { add(CropTransformation(it)) }
    if (totalRotation != 0) add(RotateTransformation(totalRotation))
}

/** How much larger than normal the whole photo must be decoded so that [crop] still fills the view, at most [max]. */
internal fun cropZoom(crop: CropRect, max: Float): Float =
    (1f / maxOf(crop.width, crop.height).coerceAtLeast(0.01f)).coerceIn(1f, max)

/**
 * Keeps the [CropRect] part of the decoded bitmap. The rectangle is normalized, so it fits a
 * bitmap decoded at any size; it is applied before [RotateTransformation] (raw coordinates).
 */
internal class CropTransformation(private val crop: CropRect) : Transformation() {

    override val cacheKey: String = "crop-${crop.left}-${crop.top}-${crop.right}-${crop.bottom}"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val r = CropMath.toPixelRect(crop, input.width, input.height)
        return Bitmap.createBitmap(input, r.left, r.top, r.width, r.height)
    }
}

/**
 * Rotates the decoded bitmap clockwise by [degrees] (90, 180 or 270). Applied after Coil has
 * decoded at the requested size (cell or screen), so the full-size file is never rotated.
 * Shared by the grid and the full-screen image viewer.
 */
internal class RotateTransformation(private val degrees: Int) : Transformation() {

    override val cacheKey: String = "rotate-$degrees"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val matrix = Matrix().apply { setRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(input, 0, 0, input.width, input.height, matrix, true)
    }
}
