package com.zn.libcommont.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class DigitalClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {


    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    /**
     * 显示内容
     */
    private var displayText = "00:00"

    /**
     * 点亮颜色
     */
    var digitColor: Int = Color.RED
        set(value) {
            field = value
            invalidate()
        }

    /**
     * 未点亮颜色
     */
    var offColor: Int = Color.parseColor("#33000000")
        set(value) {
            field = value
            invalidate()
        }

    /**
     * 数字宽高比例
     */
    private val digitRatio = 0.6f

    /**
     * 数字之间间距
     */
    private val digitSpace = 8f

    /**
     * 段比例
     */
    private val segmentRatio = 0.12f

    /**
     * 设置显示内容
     *
     * example:
     * setText("12:35")
     */
    fun setText(value: String) {
        displayText = value
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val count = displayText.length
        if (count == 0) {
            return
        }

        val digitHeight = height.toFloat()
        val digitWidth = digitHeight * digitRatio
        val totalWidth = displayText.sumOf {
            if (it == ':')
                (digitWidth * 1.8f).toDouble()
            else
                digitWidth.toDouble()

        }.toFloat()
        +
        digitSpace * (count - 1)


        var x = (width - totalWidth) / 2f
        displayText.forEach { char ->
            when {
                char.isDigit() -> {
                    drawDigit(
                        canvas,
                        char - '0',
                        x,
                        0f,
                        digitWidth,
                        digitHeight
                    )
                    x += digitWidth + digitSpace
                }

                char == ':' -> {
                    drawColon(
                        canvas,
                        x,
                        digitHeight
                    )
                    x += digitWidth * 0.35f + digitSpace
                }
            }
        }
    }


    /**
     * 绘制数字
     */
    private fun drawDigit(
        canvas: Canvas,
        number: Int,
        left: Float,
        top: Float,
        width: Float,
        height: Float
    ) {
        val active = digitMap[number] ?: return
        val t = height * segmentRatio

        val segments = arrayOf(
            // top
            RectF(
                left + t,
                top,
                left + width - t,
                top + t
            ),

            // right top
            RectF(
                left + width - t,
                top + t,
                left + width,
                top + height / 2
            ),

            // right bottom
            RectF(
                left + width - t,
                top + height / 2,
                left + width,
                top + height - t
            ),

            // bottom
            RectF(
                left + t,
                top + height - t,
                left + width - t,
                top + height
            ),

            // left bottom
            RectF(
                left,
                top + height / 2,
                left + t,
                top + height - t
            ),

            // left top
            RectF(
                left,
                top + t,
                left + t,
                top + height / 2
            ),

            // middle
            RectF(
                left + t,
                top + height / 2 - t / 2,
                left + width - t,
                top + height / 2 + t / 2
            )
        )


        for (i in segments.indices) {
            paint.color = if (active[i] == 1) digitColor else offColor

            canvas.drawRoundRect(
                segments[i],
                t / 2,
                t / 2,
                paint
            )
        }
    }

    /**
     * 绘制冒号
     */
    private fun drawColon(
        canvas: Canvas,
        left: Float,
        height: Float
    ) {
        paint.color = digitColor
        val radius = height * 0.07f
        val centerX = left + radius * 2
        canvas.drawCircle(
            centerX,
            height * 0.35f,
            radius,
            paint
        )

        canvas.drawCircle(
            centerX,
            height * 0.65f,
            radius,
            paint
        )
    }


    companion object {

        /**
         * 7段数码管
         */
        private val digitMap = mapOf(
            0 to intArrayOf(1, 1, 1, 1, 1, 1, 0),
            1 to intArrayOf(0, 1, 1, 0, 0, 0, 0),
            2 to intArrayOf(1, 1, 0, 1, 1, 0, 1),
            3 to intArrayOf(1, 1, 1, 1, 0, 0, 1),
            4 to intArrayOf(0, 1, 1, 0, 0, 1, 1),
            5 to intArrayOf(1, 0, 1, 1, 0, 1, 1),
            6 to intArrayOf(1, 0, 1, 1, 1, 1, 1),
            7 to intArrayOf(1, 1, 1, 0, 0, 0, 0),
            8 to intArrayOf(1, 1, 1, 1, 1, 1, 1),
            9 to intArrayOf(1, 1, 1, 1, 0, 1, 1)
        )

    }
}