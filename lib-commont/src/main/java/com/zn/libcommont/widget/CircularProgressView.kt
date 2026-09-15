package com.zn.libcommont.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.zn.libcommont.ext.dpf
import java.lang.Integer.min

/**
 * 自定义环形进度条 CircularProgressView，支持：
 *
 * 环形轨道
 * 当前进度
 * 渐变颜色
 * 圆角进度头
 * 中间文字
 * 动画
 * 自定义大小
 */
class CircularProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {


    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }


    /** 最大值 */
    var max = 100f


    /** 当前进度 */
    var progress = 0f
        set(value) {
            field = value.coerceIn(0f, max)
            animateProgress()
        }


    /** 环宽 */
    var strokeWidth = 12.dpf
        set(value) {
            field = value
            trackPaint.strokeWidth = value
            progressPaint.strokeWidth = value
            invalidate()
        }


    /** 背景圆颜色 */
    var trackColor = Color.LTGRAY


    /** 进度颜色 */
    var progressColor = Color.BLUE


    /** 是否显示文字 */
    var showText = true

    /** 文字颜色 */
    var textColor = Color.BLACK
        set(value) {
            field = value
            textPaint.color = value
            invalidate()
        }

    /** 文字大小 */
    var textSize = 32.dpf
        set(value) {
            field = value
            textPaint.textSize = value
            invalidate()
        }

    private var animatedProgress = 0f

    private val rectF = RectF()

    init {
        trackPaint.strokeWidth = strokeWidth
        progressPaint.strokeWidth = strokeWidth

        textPaint.apply {
            color = textColor
            textSize = this@CircularProgressView.textSize
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f

        val radius =
            min(width, height) / 2f - strokeWidth / 2

        rectF.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        // 背景圆
        trackPaint.color = trackColor

        canvas.drawArc(
            rectF,
            -90f,
            360f,
            false,
            trackPaint
        )

        // 进度圆
        progressPaint.color = progressColor

        val sweepAngle =
            animatedProgress / max * 360

        canvas.drawArc(
            rectF,
            -90f,
            sweepAngle,
            false,
            progressPaint
        )

        // 中间文字
        if (showText) {
            val text =
                "${animatedProgress.toInt()}%"
            val baseline =
                centerY -
                        (textPaint.ascent() + textPaint.descent()) / 2
            canvas.drawText(
                text,
                centerX,
                baseline,
                textPaint
            )
        }
    }


    private fun animateProgress() {
        ValueAnimator.ofFloat(
            animatedProgress,
            progress
        ).apply {
            duration = 500
            interpolator =
                DecelerateInterpolator()

            addUpdateListener {
                animatedProgress =
                    it.animatedValue as Float
                invalidate()
            }

            start()
        }
    }
}