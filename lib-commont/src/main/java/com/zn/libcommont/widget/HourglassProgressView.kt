package com.zn.libcommont.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View

class HourglassProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {


    private val glassPath = Path()

    private val upperSandPath = Path()

    private val lowerSandPath = Path()


    private val framePaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2f)
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
            color = Color.parseColor("#666666")
        }

    private val sandPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.parseColor("#FFC857")
        }

    /**
     * 80%~100%：充足状态（绿色 / 金色）
     * 30%~80%：进行中（橙色）
     * 0%~30%：即将结束（红色）
     */
    private var highColor = Color.parseColor("#4CAF50")
    private var middleColor = Color.parseColor("#FFC107")
    private var lowColor = Color.parseColor("#F44336")


    /**
     * 100 = 顶部满沙
     * 0 = 底部满沙
     */
    var progress = 100f
        set(value) {

            field =
                value.coerceIn(
                    0f,
                    100f
                )

            invalidate()
        }

    override fun onDraw(
        canvas: Canvas
    ) {
        super.onDraw(canvas)

        val cx = width / 2f
        val top = dp(2f)
        val bottom = height - dp(2f)
        val w = width * 1.0f

        createGlassPath(
            cx,
            top,
            bottom,
            w
        )

        canvas.save()
        canvas.clipPath(glassPath)

        drawSand(
            canvas,
            cx,
            top,
            bottom,
            w
        )

        canvas.restore()

        canvas.drawPath(glassPath, framePaint)
    }

    /**
     * 外框
     */
    private fun createGlassPath(
        cx: Float,
        top: Float,
        bottom: Float,
        w: Float
    ) {
        val center = height / 2f

        glassPath.reset()
        glassPath.moveTo(cx-w/2, top)

        glassPath.cubicTo(
            cx-w/2,
            top+dp(35f),
            cx-w/6,
            center-dp(20f),
            cx-w/8,
            center
        )

        glassPath.cubicTo(
            cx-w/6,
            center+dp(20f),
            cx-w/2,
            bottom-dp(35f),
            cx-w/2,
            bottom
        )

        glassPath.lineTo(cx+w/2, bottom)

        glassPath.cubicTo(
            cx+w/2,
            bottom-dp(35f),
            cx+w/6,
            center+dp(20f),
            cx+w/8,
            center
        )

        glassPath.cubicTo(
            cx+w/6,
            center-dp(20f),
            cx+w/2,
            top+dp(35f),
            cx+w/2,
            top
        )

        glassPath.close()
    }

    private fun drawSand(
        canvas: Canvas,
        cx: Float,
        top: Float,
        bottom: Float,
        w: Float
    ) {
        updateSandColor()

        val center = height / 2f
        val percent = progress / 100f
        val upperHeight = (center-top)* percent
        createUpperSandPath(
            cx,
            top,
            center,
            w,
            upperHeight
        )

        canvas.drawPath(upperSandPath, sandPaint)

        val lowerHeight = (bottom-center)* (1-percent)
        createLowerSandPath(
            cx,
            center,
            bottom,
            w,
            lowerHeight
        )

        canvas.drawPath(lowerSandPath, sandPaint)
    }

    /**
     * 上半沙
     */
    private fun createUpperSandPath(
        cx:Float,
        top:Float,
        center:Float,
        w:Float,
        height:Float
    ) {
        upperSandPath.reset()

        if(height<=0) return
        val y = center-height
        upperSandPath.moveTo(cx-w/2, y)

        upperSandPath.lineTo(cx+w/2, y)

        // 右侧沿漏斗曲线
        upperSandPath.cubicTo(
            cx+w/3,
            y+height*0.35f,
            cx+w/8,
            center-dp(10f),
            cx+w/8,
            center
        )

        upperSandPath.lineTo(cx-w/8, center)

        upperSandPath.cubicTo(
            cx-w/8,
            center-dp(10f),
            cx-w/3,
            y+height*0.35f,
            cx-w/2,
            y
        )
        upperSandPath.close()
    }

    /**
     * 下半沙
     */
    private fun createLowerSandPath(
        cx:Float,
        center:Float,
        bottom:Float,
        w:Float,
        height:Float
    ){
        lowerSandPath.reset()

        if(height<=0) return
        val y = bottom-height
        lowerSandPath.moveTo(cx-w/2, bottom)
        lowerSandPath.lineTo(cx+w/2, bottom)
        lowerSandPath.lineTo(cx+w/8, y)
        lowerSandPath.lineTo(cx-w/8, y)

        lowerSandPath.close()
    }

    private fun updateSandColor() {
        sandPaint.color =
            when {
                progress > 50 -> {
                    val t = (100-progress)/50f
                    blendColor(highColor, middleColor, t)
                }
                else -> {
                    val t = progress/50f
                    blendColor(lowColor, middleColor, t)
                }
            }
    }

    /**
     * 颜色插值
     */
    private fun blendColor(
        startColor: Int,
        endColor: Int,
        ratio: Float
    ): Int {
        val r = ratio.coerceIn(0f, 1f)

        val startA = Color.alpha(startColor)
        val startR = Color.red(startColor)
        val startG = Color.green(startColor)
        val startB = Color.blue(startColor)

        val endA = Color.alpha(endColor)
        val endR = Color.red(endColor)
        val endG = Color.green(endColor)
        val endB = Color.blue(endColor)

        return Color.argb(
            (startA + (endA - startA) * r).toInt(),
            (startR + (endR - startR) * r).toInt(),
            (startG + (endG - startG) * r).toInt(),
            (startB + (endB - startB) * r).toInt())
    }


    private fun dp(
        v:Float
    ):Float{
        return v * resources.displayMetrics.density
    }
}