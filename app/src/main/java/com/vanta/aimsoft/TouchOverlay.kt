package com.vanta.aimsoft

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View

// Vùng cảm ứng trong suốt phủ lên nút bắn của Free Fire.
// Dj kéo trong vùng này → app nhận touch trước, đẩy phụ rồi chuyển xuống game.
class TouchOverlay(context: Context) : View(context) {

    var onDrag: ((startX: Float, startY: Float, endX: Float, endY: Float) -> Unit)? = null
    var onTap: ((x: Float, y: Float) -> Unit)? = null

    private var downX = 0f
    private var downY = 0f
    private var dragging = false
    private val touchSlop = 12f

    private val fillPaint = Paint().apply {
        color = Color.parseColor("#1000FF88")
        isAntiAlias = true
    }
    private val borderPaint = Paint().apply {
        color = Color.parseColor("#6000FF88")
        style = Paint.Style.STROKE
        strokeWidth = 2f
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(2f, 2f, width - 2f, height - 2f, fillPaint)
        canvas.drawRect(2f, 2f, width - 2f, height - 2f, borderPaint)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                dragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!dragging &&
                    (kotlin.math.abs(event.rawX - downX) > touchSlop ||
                     kotlin.math.abs(event.rawY - downY) > touchSlop)) {
                    dragging = true
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                val upX = event.rawX
                val upY = event.rawY
                if (dragging) {
                    onDrag?.invoke(downX, downY, upX, upY)
                } else {
                    onTap?.invoke(upX, upY)
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                dragging = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
