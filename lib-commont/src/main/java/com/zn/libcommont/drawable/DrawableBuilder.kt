package com.zn.libcommont.drawable

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import androidx.annotation.ColorInt

class DrawableBuilder {

    @ColorInt
    private var solidColor: Int = Color.TRANSPARENT

    @ColorInt
    private var strokeColor: Int = Color.TRANSPARENT

    private var strokeWidth: Int = 0

    private var cornerRadius: Float = 0f

    private var cornerRadii: FloatArray? = null

    private var shape: Int = GradientDrawable.RECTANGLE

    private var dashWidth: Float = 0f

    private var dashGap: Float = 0f

    private var gradientColors: IntArray? = null

    private var gradientOrientation = GradientDrawable.Orientation.TOP_BOTTOM

    fun solidColor(@ColorInt color: Int) = apply {
        this.solidColor = color
    }

    fun stroke(
        width: Int,
        @ColorInt color: Int
    ) = apply {
        this.strokeWidth = width
        this.strokeColor = color
    }

    fun cornerRadius(radius: Float) = apply {
        this.cornerRadius = radius
        this.cornerRadii = null
    }

    fun cornerRadii(
        leftTop: Float,
        rightTop: Float,
        rightBottom: Float,
        leftBottom: Float
    ) = apply {
        cornerRadii = floatArrayOf(
            leftTop, leftTop,
            rightTop, rightTop,
            rightBottom, rightBottom,
            leftBottom, leftBottom
        )
    }

    fun dash(
        width: Float,
        gap: Float
    ) = apply {
        dashWidth = width
        dashGap = gap
    }

    fun shape(shape: Int) = apply {
        this.shape = shape
    }

    fun gradient(vararg colors: Int) = apply {
        gradientColors = colors
    }

    fun orientation(orientation: GradientDrawable.Orientation) = apply {
        gradientOrientation = orientation
    }

    fun build(): GradientDrawable {
        return GradientDrawable().apply {

            this.shape = this@DrawableBuilder.shape

            if (gradientColors != null) {
                colors = gradientColors
                orientation = gradientOrientation
            } else {
                setColor(solidColor)
            }

            if (this@DrawableBuilder.cornerRadii != null) {
                this.cornerRadii = this@DrawableBuilder.cornerRadii
            } else {
                this.cornerRadius = this@DrawableBuilder.cornerRadius
            }

            if (strokeWidth > 0) {
                setStroke(
                    strokeWidth,
                    strokeColor,
                    dashWidth,
                    dashGap
                )
            }
        }
    }

    /**
     * 使用示例
     *
     * 1.普通圆角背景
     * view.background = DrawableBuilder()
     *     .solidColor(Color.RED)
     *     .cornerRadius(16f.dp)
     *     .build()
     *
     * 2.圆角 + 边框
     * view.background = DrawableBuilder()
     *     .solidColor(Color.WHITE)
     *     .stroke(
     *         width = 1.dp,
     *         color = Color.parseColor("#DDDDDD")
     *     )
     *     .cornerRadius(12f.dp)
     *     .build()
     *
     * 3.单独设置四个角
     * view.background = DrawableBuilder()
     *     .solidColor(Color.BLUE)
     *     .cornerRadii(
     *         leftTop = 20f.dp,
     *         rightTop = 20f.dp,
     *         rightBottom = 0f,
     *         leftBottom = 0f
     *     )
     *     .build()
     *
     * 4.渐变背景
     * view.background = DrawableBuilder()
     *     .gradient(
     *         Color.parseColor("#FF6B6B"),
     *         Color.parseColor("#FF8E53")
     *     )
     *     .cornerRadius(30f.dp)
     *     .build()
     *
     * 5.虚线边框
     * view.background = DrawableBuilder()
     *     .solidColor(Color.TRANSPARENT)
     *     .stroke(
     *         width = 2.dp,
     *         color = Color.RED
     *     )
     *     .dash(
     *         width = 8f,
     *         gap = 4f
     *     )
     *     .cornerRadius(10f.dp)
     *     .build()
     */
}