package com.kn.jpgtopdf.ui.manage

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil3.load
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.databinding.ItemImageBinding
import com.kn.jpgtopdf.domain.model.ImageItem

/**
 * Grid of session images. Display only: the list is never modified here,
 * every change comes from `SessionViewModel` through [submitImages].
 * Clicks only report the image id; [onRemoveClick] goes to `SessionViewModel.removeImage`.
 *
 * Drag (see [ImageDragCallback]) reorders the displayed cells locally for the animation only;
 * numbers stay unchanged until the drop is committed through the ViewModel and the new list
 * arrives through [submitImages]. Session updates arriving during a drag are not shown until
 * the drag ends, so they cannot interrupt it.
 */
class ImageAdapter(
    private val onRemoveClick: (id: String) -> Unit
) : ListAdapter<ImageAdapter.Cell, ImageAdapter.ViewHolder>(CellDiff) {

    /** [number] is the 1-based position shown in the corner badge. */
    data class Cell(val image: ImageItem, val number: Int)

    /** Result of a finished drag: image [id] moved from index [from] to index [to]. */
    data class Drop(val id: String, val from: Int, val to: Int)

    private class DragState(val id: String, val from: Int, var cells: List<Cell>)

    private var drag: DragState? = null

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
        val holder = ViewHolder(ItemImageBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        holder.setOnRemoveClick { position ->
            // The holder may be animating out after a removal: ignore positions that are gone.
            if (drag == null && position != RecyclerView.NO_POSITION && position < itemCount) {
                onRemoveClick(getItem(position).image.id)
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, payloads: List<Any>) {
        if (payloads.isNotEmpty() && payloads.all { it == PAYLOAD_NUMBER }) {
            // Only the position changed: update the badge without reloading the thumbnail.
            holder.bindNumber(getItem(position).number)
        } else {
            onBindViewHolder(holder, position)
        }
    }

    class ViewHolder(private val binding: ItemImageBinding) : RecyclerView.ViewHolder(binding.root) {

        fun setOnRemoveClick(onClick: (position: Int) -> Unit) {
            binding.buttonRemove.setOnClickListener { onClick(bindingAdapterPosition) }
        }

        fun bind(cell: Cell) {
            bindNumber(cell.number)
            // Coil sizes the request to the ImageView, so only a cell-sized bitmap is decoded.
            binding.imageThumbnail.load(cell.image.uri.toUri())
        }

        fun bindNumber(number: Int) {
            val context = binding.root.context
            binding.textNumber.text = context.getString(R.string.manage_item_number, number)
            binding.imageThumbnail.contentDescription =
                context.getString(R.string.manage_item_description, number)
            binding.buttonRemove.contentDescription =
                context.getString(R.string.manage_remove_description, number)
        }
    }

    private object CellDiff : DiffUtil.ItemCallback<Cell>() {
        override fun areItemsTheSame(oldItem: Cell, newItem: Cell): Boolean =
            oldItem.image.id == newItem.image.id

        override fun areContentsTheSame(oldItem: Cell, newItem: Cell): Boolean = oldItem == newItem

        override fun getChangePayload(oldItem: Cell, newItem: Cell): Any? =
            if (oldItem.image == newItem.image) PAYLOAD_NUMBER else null
    }

    private companion object {
        const val PAYLOAD_NUMBER = "number"
    }
}
