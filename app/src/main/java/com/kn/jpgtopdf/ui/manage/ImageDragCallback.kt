package com.kn.jpgtopdf.ui.manage

import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

/**
 * Long-press drag in all four directions (grid), no swipe.
 *
 * While dragging, [adapter] only reorders its displayed cells for the animation.
 * When the item is dropped, [onDrop] is called once with the dragged image id and its
 * start and end index, so the list itself is changed only by `SessionViewModel.moveImage`.
 */
class ImageDragCallback(
    private val adapter: ImageAdapter,
    private val onDrop: (id: String, from: Int, to: Int) -> Unit
) : ItemTouchHelper.Callback() {

    override fun getMovementFlags(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Int =
        makeMovementFlags(DRAG_DIRECTIONS, 0)

    override fun isLongPressDragEnabled(): Boolean = true

    override fun isItemViewSwipeEnabled(): Boolean = false

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean = adapter.moveDragged(viewHolder.bindingAdapterPosition, target.bindingAdapterPosition)

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) = Unit

    override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
        super.onSelectedChanged(viewHolder, actionState)
        if (actionState == ItemTouchHelper.ACTION_STATE_DRAG && viewHolder != null) {
            adapter.startDrag(viewHolder.bindingAdapterPosition)
        }
    }

    override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
        super.clearView(recyclerView, viewHolder)
        adapter.endDrag()?.let { drop -> onDrop(drop.id, drop.from, drop.to) }
    }

    private companion object {
        const val DRAG_DIRECTIONS =
            ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
    }
}
