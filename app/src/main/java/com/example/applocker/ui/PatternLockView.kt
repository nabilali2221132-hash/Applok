package com.example.applocker.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

class PatternLockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var onPatternCompleted: ((String) -> Unit)? = null
    private val selectedNodes = mutableListOf<Int>()
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF94A3B8.toInt()
        style = Paint.Style.FILL
    }
    private val activeDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF38BDF8.toInt()
        style = Paint.Style.FILL
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF38BDF8.toInt()
        strokeWidth = 8f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private var currentX = 0f
    private var currentY = 0f
    private var isDrawing = false

    private fun getNodeCenter(index: Int): Pair<Float, Float> {
        val col = index % 3
        val row = index / 3
        val cellWidth = width / 3f
        val cellHeight = height / 3f
        return Pair(cellWidth * (col + 0.5f), cellHeight * (row + 0.5f))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (selectedNodes.isNotEmpty()) {
            for (i in 0 until selectedNodes.size - 1) {
                val (x1, y1) = getNodeCenter(selectedNodes[i])
                val (x2, y2) = getNodeCenter(selectedNodes[i + 1])
                canvas.drawLine(x1, y1, x2, y2, linePaint)
            }
            if (isDrawing) {
                val (lastX, lastY) = getNodeCenter(selectedNodes.last())
                canvas.drawLine(lastX, lastY, currentX, currentY, linePaint)
            }
        }

        for (i in 0 until 9) {
            val (cx, cy) = getNodeCenter(i)
            val isSelected = selectedNodes.contains(i)
            canvas.drawCircle(cx, cy, if (isSelected) 26f else 16f, if (isSelected) activeDotPaint else dotPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                selectedNodes.clear()
                isDrawing = true
                checkHit(event.x, event.y)
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                currentX = event.x
                currentY = event.y
                checkHit(event.x, event.y)
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                isDrawing = false
                if (selectedNodes.isNotEmpty()) {
                    val patternString = selectedNodes.joinToString("-")
                    onPatternCompleted?.invoke(patternString)
                }
                selectedNodes.clear()
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun checkHit(x: Float, y: Float) {
        val hitRadius = (width / 3f) * 0.35f
        for (i in 0 until 9) {
            if (!selectedNodes.contains(i)) {
                val (cx, cy) = getNodeCenter(i)
                if (hypot((x - cx).toDouble(), (y - cy).toDouble()) <= hitRadius) {
                    selectedNodes.add(i)
                }
            }
        }
    }
}
