package com.zn.check.target.add.create

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.zn.check.target.R
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.string
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** A draggable semicircular dial, similar to a camera focal-length control. */
class SemiCirclePickerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private val activeColor = ContextCompat.getColor(context, com.zn.check.base.R.color.base_color_main)
    private val inactiveColor = ContextCompat.getColor(context, com.zn.check.base.R.color.base_color_text_gray2)
    private var smallTickColor = inactiveColor
    private var majorTickColor = inactiveColor
    private var selectedTickColor = activeColor
    private var selectedTextColor = activeColor
    private var majorTextSize = 12.dp.toFloat()
    private var selectedTextSize = 16.dp.toFloat()
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 12.dp.toFloat()
    }
    var minValue: Int = 1
        private set
    var maxValue: Int = 10
        private set
    var value: Int = 1
        private set
    var onValueChanged: ((Int) -> Unit)? = null

    private val tickCount get() = maxValue - minValue + 1
    private val startAngle = 180f
    private val sweepAngle = 180f
    private val visibleTickCount = 13
    private var lastTouchAngle: Float? = null
    private var dragAngleRemainder = 0f
    private var dragStartValue = value
    var dialRotation: Float = 0f
        set(value) {
            field = value % 360f
            invalidate()
        }

    init {
        context.obtainStyledAttributes(attrs, R.styleable.SemiCirclePickerView).apply {
            dialRotation = getFloat(R.styleable.SemiCirclePickerView_scpv_dialRotation, 0f)
            smallTickColor = getColor(R.styleable.SemiCirclePickerView_scpv_smallTickColor, inactiveColor)
            majorTickColor = getColor(R.styleable.SemiCirclePickerView_scpv_majorTickColor, inactiveColor)
            selectedTickColor = getColor(R.styleable.SemiCirclePickerView_scpv_selectedTickColor, activeColor)
            selectedTextColor = getColor(R.styleable.SemiCirclePickerView_scpv_selectedTextColor, activeColor)
            majorTextSize = getDimension(R.styleable.SemiCirclePickerView_scpv_majorTextSize, majorTextSize)
            selectedTextSize = getDimension(R.styleable.SemiCirclePickerView_scpv_selectedTextSize, selectedTextSize)
            recycle()
        }
    }

    fun setRange(min: Int, max: Int) {
        require(max >= min) { "maxValue must be greater than or equal to minValue" }
        minValue = min
        maxValue = max
        value = value.coerceIn(minValue, maxValue)
        invalidate()
    }

    fun setValue(newValue: Int, notify: Boolean = false) {
        val next = newValue.coerceIn(minValue, maxValue)
        if (next == value) return
        value = next
        invalidate()
        if (notify) onValueChanged?.invoke(value)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (tickCount <= 0) return

        val centerX = width / 2f
        val radius = (minOf(width, height) / 2f - 10.dp).coerceAtLeast(0f)
        val centerY = height / 2f
        val centerSlot = visibleTickCount / 2

        for (slot in 0 until visibleTickCount) {
            val offset = slot - centerSlot
            val itemValue = value + offset
            if (itemValue !in minValue..maxValue) continue
            val angle = Math.toRadians((startAngle + dialRotation + sweepAngle * slot / (visibleTickCount - 1)).toDouble())
            val major = itemValue % 5 == 0 || itemValue == minValue || itemValue == maxValue
            val innerRadius = radius - if (major) 16.dp else 9.dp
            val x1 = centerX + cos(angle).toFloat() * innerRadius
            val y1 = centerY + sin(angle).toFloat() * innerRadius
            val x2 = centerX + cos(angle).toFloat() * radius
            val y2 = centerY + sin(angle).toFloat() * radius
            val selected = offset == 0
            tickPaint.color = when {
                selected -> selectedTickColor
                major -> majorTickColor
                else -> smallTickColor
            }
            tickPaint.strokeWidth = (if (major) 2f else 1f).dp.toFloat()
            canvas.drawLine(x1, y1, x2, y2, tickPaint)

            if (major && !selected) {
                val distanceFromCurrent = kotlin.math.abs(offset)
                textPaint.color = if (distanceFromCurrent <= 2) {
                    majorTickColor and 0x55FFFFFF
                } else {
                    majorTickColor
                }
                textPaint.textSize = majorTextSize
                val labelRadius = radius - 28.dp
                canvas.drawText(
                    itemValue.toString(),
                    centerX + cos(angle).toFloat() * labelRadius,
                    centerY + sin(angle).toFloat() * labelRadius + textPaint.textSize / 3f,
                    textPaint
                )
            }

            if (selected) {
                textPaint.color = selectedTextColor
                textPaint.textSize = selectedTextSize
                val text = itemValue.toString()
                val widthPx = textPaint.measureText(text)
                val valueRadius = innerRadius - widthPx - (if (major) 0 else 7.dp)
                canvas.drawText(
                    text,
                    centerX + cos(angle).toFloat() * valueRadius,
                    centerY + sin(angle).toFloat() * valueRadius + textPaint.textSize / 3f,
                    textPaint
                )
                textPaint.textSize = majorTextSize
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val dx = event.x - width / 2f
                val dy = event.y - height / 2f
                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                if (angle < 0f) angle += 360f
                val previous = lastTouchAngle
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    dragStartValue = value
                    lastTouchAngle = angle
                    dragAngleRemainder = 0f
                } else if (previous != null) {
                    var delta = angle - previous
                    if (delta > 180f) delta -= 360f
                    if (delta < -180f) delta += 360f
                    dragAngleRemainder += delta
                    val stepAngle = sweepAngle / (visibleTickCount - 1)
                    val steps = (dragAngleRemainder / stepAngle).toInt()
                    if (steps != 0) {
                        // 拖动刻度盘时，固定指示线下的刻度随手势移动。
                        setValue(value - steps)
                        dragAngleRemainder -= steps * stepAngle
                    }
                    lastTouchAngle = angle
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                lastTouchAngle = null
                parent?.requestDisallowInterceptTouchEvent(false)
                if (event.actionMasked == MotionEvent.ACTION_UP && value != dragStartValue) {
                    onValueChanged?.invoke(value)
                }
                performClick()
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
