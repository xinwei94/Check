package com.zn.libcommont.widget

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.Scroller
import kotlin.math.abs

/**
 * 抽屉布局
 */
class SwipeMenuLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ViewGroup(context, attrs) {

    private lateinit var contentView: View
    private lateinit var menuView: View

    private var menuWidth = 0

    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f

    private val touchSlop =
        ViewConfiguration.get(context).scaledTouchSlop

    private val scroller = Scroller(context)

    private var velocityTracker: VelocityTracker? = null

    private var isDragging = false

    var isOpen = false
        private set

    companion object {
        @SuppressLint("StaticFieldLeak")
        private var openedLayout: SwipeMenuLayout? = null
    }

    override fun onFinishInflate() {
        super.onFinishInflate()

        require(childCount == 2) {
            "SwipeMenuLayout must contain 2 children"
        }

        contentView = getChildAt(0)
        menuView = getChildAt(1)
    }

    override fun onMeasure(
        widthMeasureSpec: Int,
        heightMeasureSpec: Int
    ) {

//        measureChild(
//            contentView,
//            widthMeasureSpec,
//            heightMeasureSpec
//        )
//
//        measureChild(
//            menuView,
//            widthMeasureSpec,
//            heightMeasureSpec
//        )
//
//        menuWidth = menuView.measuredWidth
//
//        setMeasuredDimension(
//            MeasureSpec.getSize(widthMeasureSpec),
//            contentView.measuredHeight
//        )

        measureChild(
            contentView,
            widthMeasureSpec,
            heightMeasureSpec
        )

        val contentHeight = contentView.measuredHeight

        val menuHeightSpec = MeasureSpec.makeMeasureSpec(
            contentHeight,
            MeasureSpec.EXACTLY
        )

        measureChild(
            menuView,
            widthMeasureSpec,
            menuHeightSpec
        )

        menuWidth = menuView.measuredWidth

        setMeasuredDimension(
            MeasureSpec.getSize(widthMeasureSpec),
            contentHeight
        )
    }

    override fun onLayout(
        changed: Boolean,
        l: Int,
        t: Int,
        r: Int,
        b: Int
    ) {

        val width = measuredWidth
        val height = measuredHeight

        contentView.layout(
            0,
            0,
            width,
            height
        )

        menuView.layout(
            width,
            0,
            width + menuWidth,
            height
        )
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                lastX = downX

                if (openedLayout != null &&
                    openedLayout != this
                ) {
                    openedLayout?.close()
                    return true
                }
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = abs(ev.x - downX)
                val dy = abs(ev.y - downY)

                if (dx > touchSlop && dx > dy) {

                    isDragging = true
                    return true
                }
            }
        }

        return super.onInterceptTouchEvent(ev)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        obtainVelocity(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                lastX = downX
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = lastX - event.x
                var target = scrollX + dx
                if (target < 0) {
                    target = 0f
                }

                if (target > menuWidth) {
                    target = menuWidth.toFloat()
                }

                scrollTo(target.toInt(), 0)
                lastX = event.x
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                velocityTracker?.computeCurrentVelocity(1000)
                val velocityX =
                    velocityTracker?.xVelocity ?: 0f

                when {
                    velocityX < -1000 -> {
                        open()
                    }
                    velocityX > 1000 -> {
                        close()
                    }
                    scrollX > menuWidth / 2 -> {
                        open()
                    }
                    else -> {
                        close()
                    }
                }

                recycleVelocity()
            }
        }

        return true
    }

    private fun obtainVelocity(event: MotionEvent) {
        if (velocityTracker == null) {
            velocityTracker =
                VelocityTracker.obtain()
        }

        velocityTracker?.addMovement(event)
    }

    private fun recycleVelocity() {
        velocityTracker?.clear()
        velocityTracker?.recycle()
        velocityTracker = null
    }

    fun open() {
        smoothScrollTo(menuWidth)
        openedLayout?.close()
        openedLayout = this
        isOpen = true
    }

    fun close() {
        smoothScrollTo(0)
        if (openedLayout == this) {
            openedLayout = null
        }
        isOpen = false
    }

    fun toggle() {
        if (isOpen) {
            close()
        } else {
            open()
        }
    }

    private fun smoothScrollTo(destX: Int) {
        val dx = destX - scrollX
        scroller.startScroll(
            scrollX,
            0,
            dx,
            0,
            250
        )
        invalidate()
    }

    override fun computeScroll() {
        if (scroller.computeScrollOffset()) {

            scrollTo(
                scroller.currX,
                scroller.currY
            )

            postInvalidateOnAnimation()
        }
    }
}