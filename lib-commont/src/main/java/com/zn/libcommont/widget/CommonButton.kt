package com.zn.libcommont.widget

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.widget.TextView
import com.zn.libcommont.R


class CommonButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : TextView(
    context,
    attrs,
    defStyleAttr
) {

    private var radius = 0f

    private var strokeWidth = 0
    private var strokeColor = Color.TRANSPARENT

    private var normalStartColor =
        Color.parseColor("#1677FF")

    private var normalEndColor =
        Color.parseColor("#4096FF")

    private var pressedStartColor =
        Color.parseColor("#0958D9")

    private var pressedEndColor =
        Color.parseColor("#1677FF")

    private var disableStartColor =
        Color.parseColor("#D9D9D9")

    private var disableEndColor =
        Color.parseColor("#BFBFBF")

    init {
        isAllCaps = false
        isClickable = true
        isFocusable = true
        gravity = Gravity.CENTER

        val ta = context.obtainStyledAttributes(
            attrs,
            R.styleable.CommonButton
        )
        radius = ta.getDimension(
            R.styleable.CommonButton_cb_radius,
            24f
        )
        normalStartColor = ta.getColor(
            R.styleable.CommonButton_cb_startColor,
            normalStartColor
        )
        normalEndColor = ta.getColor(
            R.styleable.CommonButton_cb_endColor,
            normalEndColor
        )
        pressedStartColor = ta.getColor(
            R.styleable.CommonButton_cb_pressedStartColor,
            pressedStartColor
        )
        pressedEndColor = ta.getColor(
            R.styleable.CommonButton_cb_pressedEndColor,
            pressedEndColor
        )
        disableStartColor = ta.getColor(
            R.styleable.CommonButton_cb_disableStartColor,
            disableStartColor
        )
        disableEndColor = ta.getColor(
            R.styleable.CommonButton_cb_disableEndColor,
            disableEndColor
        )
        strokeWidth = ta.getDimensionPixelSize(
            R.styleable.CommonButton_cb_strokeWidth,
            0
        )
        strokeColor = ta.getColor(
            R.styleable.CommonButton_cb_strokeColor,
            Color.TRANSPARENT
        )
        ta.recycle()

        refreshDrawable()
    }

    private fun refreshDrawable() {
        val normalDrawable = createDrawable(
            normalStartColor,
            normalEndColor
        )

        val pressedDrawable = createDrawable(
            pressedStartColor,
            pressedEndColor
        )

        val disableDrawable = createDrawable(
            disableStartColor,
            disableEndColor
        )

        background = StateListDrawable().apply {
            addState(
                intArrayOf(-android.R.attr.state_enabled),
                disableDrawable
            )
            addState(
                intArrayOf(android.R.attr.state_pressed),
                pressedDrawable
            )
            addState(
                intArrayOf(),
                normalDrawable
            )
        }

//        setTextColor(
//            ColorStateList(
//                arrayOf(
//                    intArrayOf(-android.R.attr.state_enabled),
//                    intArrayOf()
//                ),
//                intArrayOf(
//                    Color.parseColor("#999999"),
//                    Color.WHITE
//                )
//            )
//        )
    }

    private fun createDrawable(
        startColor: Int,
        endColor: Int
    ): GradientDrawable {

        return GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                startColor,
                endColor
            )
        ).apply {
            cornerRadius = radius
            if (strokeWidth > 0) {
                setStroke(
                    strokeWidth,
                    strokeColor
                )
            }
        }
    }

    fun setRadius(radius: Float) {
        this.radius = radius
        refreshDrawable()
    }

    fun setGradientColor(
        startColor: Int,
        endColor: Int
    ) {
        normalStartColor = startColor
        normalEndColor = endColor
        refreshDrawable()
    }

    fun setPressedGradientColor(
        startColor: Int,
        endColor: Int
    ) {
        pressedStartColor = startColor
        pressedEndColor = endColor
        refreshDrawable()
    }

    fun setDisableGradientColor(
        startColor: Int,
        endColor: Int
    ) {
        disableStartColor = startColor
        disableEndColor = endColor
        refreshDrawable()
    }

    fun setStroke(
        width: Int,
        color: Int
    ) {
        strokeWidth = width
        strokeColor = color
        refreshDrawable()
    }
}