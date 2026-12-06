package com.kn.jpgtopdf.ui.editor

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.kn.jpgtopdf.R
import com.kn.jpgtopdf.domain.model.CropMath
import com.kn.jpgtopdf.domain.model.CropRect
import kotlin.math.abs
import kotlin.math.min

/**
 * Free-form crop frame drawn over the photo editor (T8.8c). It does not draw the photo: the
 * pager page underneath shows the whole photo with `fitCenter` inside the same padding, and
 * this view works out the same rectangle from the photo's shape ([setImageSize]).
 *
 * The frame is a [CropRect] on the photo **as displayed** (rotation applied), normalized 0–1.
 * The editor converts it from/to raw image coordinates with `CropMath.toRotated`/`fromRotated`.
 * It cannot leave the photo and keeps at least [CropMath.DEFAULT_MIN_SIZE] of each side.
 * Drag a corner (two sides), an edge (one side) or the inside (move the whole frame).
 */
class CropView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private enum class Handle { NONE, MOVE, LEFT, TOP, RIGHT, BOTTOM, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    private val density = resources.displayMetrics.density
    private val touchSlop = TOUCH_RADIUS_DP * density

    private val dimPaint = Paint().apply { color = DIM_COLOR }
    private val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = LINE_COLOR
        style = Paint.Style.STROKE
        strokeWidth = FRAME_WIDTH_DP * density
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = GRID_COLOR
        style = Paint.Style.STROKE
        strokeWidth = density
    }
    private val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = LINE_COLOR
        style = Paint.Style.FILL
    }

    private var imageWidth = 0
    private var imageHeight = 0

    /** Where the photo is on screen (same as `fitCenter` inside the padding). */
    private val imageBounds = RectF()

    private var left = 0f
    private var top = 0f
    private var right = 1f
    private var bottom = 1f

    private var handle = Handle.NONE
    private var lastX = 0f
    private var lastY = 0f

    /** The frame in normalized coordinates of the displayed photo. */
    var crop: CropRect
        get() = CropRect(left, top, right, bottom)
        set(value) {
            val c = CropMath.clamp(value)
            left = c.left
            top = c.top
            right = c.right
            bottom = c.bottom
            invalidate()
        }

    init {
        contentDescription = context.getString(R.string.editor_crop_description)
    }

    /** Shape of the displayed (rotated) photo in pixels; only the ratio matters. */
    fun setImageSize(width: Int, height: Int) {
        imageWidth = width
        imageHeight = height
        updateBounds()
        invalidate()
    }

    /** The frame covers the whole photo again. */
    fun reset() {
        crop = CropRect.FULL
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateBounds()
    }

    private fun updateBounds() {
        val availW = (width - paddingLeft - paddingRight).toFloat()
        val availH = (height - paddingTop - paddingBottom).toFloat()
        if (imageWidth <= 0 || imageHeight <= 0 || availW <= 0f || availH <= 0f) {
            imageBounds.setEmpty()
            return
        }
        val scale = min(availW / imageWidth, availH / imageHeight)
        val w = imageWidth * scale
        val h = imageHeight * scale
        val x = paddingLeft + (availW - w) / 2f
        val y = paddingTop + (availH - h) / 2f
        imageBounds.set(x, y, x + w, y + h)
    }

    private fun frameRect(out: RectF) {
        out.set(
            imageBounds.left + left * imageBounds.width(),
            imageBounds.top + top * imageBounds.height(),
            imageBounds.left + right * imageBounds.width(),
            imageBounds.top + bottom * imageBounds.height()
        )
    }

    private val frame = RectF()

    override fun onDraw(canvas: Canvas) {
        if (imageBounds.isEmpty) return
        frameRect(frame)

        // Dim everything outside the frame, but only on the photo.
        canvas.drawRect(imageBounds.left, imageBounds.top, imageBounds.right, frame.top, dimPaint)
        canvas.drawRect(imageBounds.left, frame.bottom, imageBounds.right, imageBounds.bottom, dimPaint)
        canvas.drawRect(imageBounds.left, frame.top, frame.left, frame.bottom, dimPaint)
        canvas.drawRect(frame.right, frame.top, imageBounds.right, frame.bottom, dimPaint)

        // Rule-of-thirds guides.
        for (i in 1..2) {
            val x = frame.left + frame.width() * i / 3f
            val y = frame.top + frame.height() * i / 3f
            canvas.drawLine(x, frame.top, x, frame.bottom, gridPaint)
            canvas.drawLine(frame.left, y, frame.right, y, gridPaint)
        }
        canvas.drawRect(frame, framePaint)

        // Corner and edge handles.
        val r = HANDLE_RADIUS_DP * density
        val cx = frame.centerX()
        val cy = frame.centerY()
        for ((x, y) in listOf(
            frame.left to frame.top, frame.right to frame.top,
            frame.left to frame.bottom, frame.right to frame.bottom,
            cx to frame.top, cx to frame.bottom, frame.left to cy, frame.right to cy
        )) {
            canvas.drawCircle(x, y, r, handlePaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (imageBounds.isEmpty) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                handle = hitTest(event.x, event.y)
                if (handle == Handle.NONE) return false
                lastX = event.x
                lastY = event.y
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (handle == Handle.NONE) return false
                // Deltas are in normalized photo units, so the frame follows the finger 1:1.
                val dx = (event.x - lastX) / imageBounds.width()
                val dy = (event.y - lastY) / imageBounds.height()
                lastX = event.x
                lastY = event.y
                drag(dx, dy)
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                handle = Handle.NONE
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                handle = Handle.NONE
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean = super.performClick()

    private fun hitTest(x: Float, y: Float): Handle {
        frameRect(frame)
        val nearLeft = abs(x - frame.left) <= touchSlop
        val nearRight = abs(x - frame.right) <= touchSlop
        val nearTop = abs(y - frame.top) <= touchSlop
        val nearBottom = abs(y - frame.bottom) <= touchSlop
        val withinX = x >= frame.left - touchSlop && x <= frame.right + touchSlop
        val withinY = y >= frame.top - touchSlop && y <= frame.bottom + touchSlop

        // On a tiny frame two opposite handles overlap; pick the nearer side so both stay usable.
        val horizontal = when {
            nearLeft && nearRight -> if (abs(x - frame.left) <= abs(x - frame.right)) Handle.LEFT else Handle.RIGHT
            nearLeft -> Handle.LEFT
            nearRight -> Handle.RIGHT
            else -> Handle.NONE
        }
        val vertical = when {
            nearTop && nearBottom -> if (abs(y - frame.top) <= abs(y - frame.bottom)) Handle.TOP else Handle.BOTTOM
            nearTop -> Handle.TOP
            nearBottom -> Handle.BOTTOM
            else -> Handle.NONE
        }
        return when {
            horizontal == Handle.LEFT && vertical == Handle.TOP -> Handle.TOP_LEFT
            horizontal == Handle.RIGHT && vertical == Handle.TOP -> Handle.TOP_RIGHT
            horizontal == Handle.LEFT && vertical == Handle.BOTTOM -> Handle.BOTTOM_LEFT
            horizontal == Handle.RIGHT && vertical == Handle.BOTTOM -> Handle.BOTTOM_RIGHT
            horizontal != Handle.NONE && withinY -> horizontal
            vertical != Handle.NONE && withinX -> vertical
            frame.contains(x, y) -> Handle.MOVE
            else -> Handle.NONE
        }
    }

    private fun drag(dx: Float, dy: Float) {
        val min = CropMath.DEFAULT_MIN_SIZE
        when (handle) {
            Handle.MOVE -> {
                val w = right - left
                val h = bottom - top
                left = (left + dx).coerceIn(0f, 1f - w)
                top = (top + dy).coerceIn(0f, 1f - h)
                right = left + w
                bottom = top + h
            }
            Handle.LEFT -> left = (left + dx).coerceIn(0f, right - min)
            Handle.RIGHT -> right = (right + dx).coerceIn(left + min, 1f)
            Handle.TOP -> top = (top + dy).coerceIn(0f, bottom - min)
            Handle.BOTTOM -> bottom = (bottom + dy).coerceIn(top + min, 1f)
            Handle.TOP_LEFT -> {
                left = (left + dx).coerceIn(0f, right - min)
                top = (top + dy).coerceIn(0f, bottom - min)
            }
            Handle.TOP_RIGHT -> {
                right = (right + dx).coerceIn(left + min, 1f)
                top = (top + dy).coerceIn(0f, bottom - min)
            }
            Handle.BOTTOM_LEFT -> {
                left = (left + dx).coerceIn(0f, right - min)
                bottom = (bottom + dy).coerceIn(top + min, 1f)
            }
            Handle.BOTTOM_RIGHT -> {
                right = (right + dx).coerceIn(left + min, 1f)
                bottom = (bottom + dy).coerceIn(top + min, 1f)
            }
            Handle.NONE -> Unit
        }
    }

    private companion object {
        const val TOUCH_RADIUS_DP = 28f
        const val HANDLE_RADIUS_DP = 6f
        const val FRAME_WIDTH_DP = 2f
        const val DIM_COLOR = 0x99000000.toInt()
        const val LINE_COLOR = 0xFFFFFFFF.toInt()
        const val GRID_COLOR = 0x80FFFFFF.toInt()
    }
}
