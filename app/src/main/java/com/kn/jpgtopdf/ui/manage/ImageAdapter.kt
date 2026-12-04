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
 */
class ImageAdapter(
    private val onRemoveClick: (id: String) -> Unit
) : ListAdapter<ImageAdapter.Cell, ImageAdapter.ViewHolder>(CellDiff) {

    /** [number] is the 1-based position shown in the corner badge. */
    data class Cell(val image: ImageItem, val number: Int)

    fun submitImages(images: List<ImageItem>) {
        submitList(images.mapIndexed { index, image -> Cell(image, index + 1) })
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val holder = ViewHolder(ItemImageBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        holder.setOnRemoveClick { position ->
            // The holder may be animating out after a removal: ignore positions that are gone.
            if (position != RecyclerView.NO_POSITION && position < itemCount) {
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
