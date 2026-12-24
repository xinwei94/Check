package com.zn.check.target.widget

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.zn.libcommont.log.Logging
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.roundToInt

/**
 * 尺子选择器
 */
class RulerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ==================== 基础配置 ====================

    /** 最小值 */
    var minValue = 0.0

    /** 最大值 */
    var maxValue = 100.0

    /** 当前选中值 */
    var value = 50.0
        private set

    /**
     * 每个小刻度代表的数值
     * (整数:1.0; 一位小数:0.1; 两位小数:0.01)
     * */
    var stepValue = 1.0

    /** 相邻刻度之间的像素间距 */
    var tickSpacing = dp(10f)

    /** 每隔多少个刻度绘制一个大刻度 */
    var majorTickInterval = 10

    /** 小刻度高度 */
    var minorTickHeight = dp(10f)

    /** 大刻度高度 */
    var majorTickHeight = dp(20f)

    /** 刻度线宽度 */
    var tickWidth = dp(1f)

    /** 刻度颜色 */
    var tickColor = Color.LTGRAY

    /** 大刻度颜色 */
    var majorTickColor = Color.GRAY

    /** 刻度文字颜色 */
    var textColor = Color.GRAY

    /** 刻度文字大小 */
    var textSize = sp(12f)

    /** 刻度文字距离底部的间距 */
    var textMargin = dp(6f)



    /** 中间指示线颜色 */
    var indicatorColor = Color.parseColor("#6C8EFF")

    /** 当前值文字颜色 */
    var valueTextColor = indicatorColor

    /** 当前值文字大小 */
    var valueTextSize = sp(16f)

    /** 当前值文字与标线间距 */
    var valueTextMargin = dp(6f)

    /** 标线高度 */
    var indicatorHeight = dp(30f)

    /** 当前值显示的小数位数，-1 表示自动 */
    var decimalPlaces = -1


    /** 是否启用刻度渐变 */
    var enableGradient = true
    /** 渐变范围，占 View 宽度的比例 */
    var gradientRange = 0.5f
    /** 两侧最小透明度 */
    var minAlpha = 30
    /** 中间最大透明度 */
    var maxAlpha = 255
    /** 是否让文字也参与渐变 */
    var textGradient = true



    /** 是否启用刻度高度渐变 */
    var enableHeightGradient = false
    /** 中间刻度高度 */
    var centerTickHeight = dp(28f)
    /** 两侧刻度高度 */
    var sideTickHeight = dp(6f)
    /** 高度渐变范围，占 View 宽度的比例 */
    var heightGradientRange = 0.45f



    /** 是否启用震动反馈 */
    var enableHapticFeedback = true

    /** 是否只在经过大刻度时震动 */
    var hapticMajorOnly = false //(false:每个刻度都可以触发震动)

    /** 记录上一次触发震动的刻度索引 **/
    private var lastHapticIndex = -1


    // ==================== 回调 ====================
    // 抬手后回调
    var onValueChanged: ((Double) -> Unit)? = null

    // 实时回调
    var onValueChangedRealTime: ((Double) -> Unit)? = null

    // ==================== Paint ====================

    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = tickWidth
        strokeCap = Paint.Cap.ROUND
    }

    private val indicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = indicatorColor
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = this@RulerView.textSize
        color = textColor
        textAlign = Paint.Align.CENTER
    }

    // ==================== 滑动状态 ====================

    /**
     * 当前滚动距离
     *
     * 单位：px
     */
    private var scrollOffset = 0f

    private var lastTouchX = 0f

    private var isDragging = false

    private var snapAnimator: ValueAnimator? = null

    private val maxIndex: Int
        get() = ((maxValue - minValue) / stepValue)
            .roundToInt()

    private val maxOffset: Float
        get() = maxIndex * tickSpacing

    // ==================== 初始化 ====================

    init {
        value = value.coerceIn(minValue, maxValue)
        scrollOffset = valueToOffset(value)
        isClickable = true
    }

    // ==================== 绘制 ====================

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return
        drawRuler(canvas)
        drawIndicator(canvas)
    }

    /**
     * 绘制刻度尺
     */
    private fun drawRuler(canvas: Canvas) {
        val centerX = width / 2f
        val bottom = height.toFloat() - dp(25f)
        val startIndex = maxOf(
            0,
            ((scrollOffset - centerX) / tickSpacing).toInt() - 1
        )

        val endIndex = minOf(
            maxIndex,
            ((width - centerX + scrollOffset) / tickSpacing).toInt() + 1
        )

        for (index in startIndex..endIndex) {
            val x = centerX + index * tickSpacing - scrollOffset
            val isMajor = index % majorTickInterval == 0
            val tickHeight = calculateTickHeight(x, isMajor)// + if (isMajor) dp(5f) else 0f

            tickPaint.color = if (isMajor) {
                majorTickColor
            } else {
                tickColor
            }

            // 刻度透明度
            tickPaint.alpha = calculateAlpha(x)
            canvas.drawLine(
                x,
                bottom - tickHeight,
                x,
                bottom,
                tickPaint
            )

            // 绘制数值
            if (isMajor) {
                val number = minValue + index * stepValue
                textPaint.color = textColor
                textPaint.textSize = textSize

                // 文字透明度
                textPaint.alpha = if (textGradient) {
                    calculateAlpha(x)
                } else {
                    255
                }

                canvas.drawText(
                    formatValue(number),
                    x,
                    bottom + textMargin + textSize,
                    textPaint
                )
            }
        }
    }

    private fun formatValue(value: Double): String {
        return if (decimalPlaces >= 0) {
            "%.${decimalPlaces}f".format(
                java.util.Locale.US,
                value
            )
        } else {
            BigDecimal.valueOf(value)
                .stripTrailingZeros()
                .toPlainString()
        }
    }

    /**
     * 绘制中间指示线
     */
    private fun drawIndicator(canvas: Canvas) {
        val centerX = width / 2f

        // 指示线底部和刻度底部对齐 (与drawRuler()中的bottom 保持一致)
        val bottom = height.toFloat() - dp(25f)

        // 绘制中间标线
        val lineTop = bottom - indicatorHeight

        indicatorPaint.apply {
            color = indicatorColor
            strokeWidth = dp(2f)
            strokeCap = Paint.Cap.ROUND
            alpha = 255
        }
        canvas.drawLine(
            centerX,
            lineTop,
            centerX,
            bottom,
            indicatorPaint
        )

        // 绘制当前值
        textPaint.apply {
            color = valueTextColor
            textSize = valueTextSize
            textAlign = Paint.Align.CENTER
            alpha = 255
            typeface = Typeface.DEFAULT_BOLD
        }

        val textY = lineTop - valueTextMargin
        canvas.drawText(
            formatValue(value),
            centerX,
            textY,
            textPaint
        )


    }

    /**
     * 根据刻度距离中心线的距离计算透明度
     */
    private fun calculateAlpha(x: Float): Int {
        if (!enableGradient) return maxAlpha
        val centerX = width / 2f
        val maxDistance = width * gradientRange
        if (maxDistance <= 0f) return maxAlpha
        val distance = kotlin.math.abs(x - centerX)
        val fraction = (distance / maxDistance).coerceIn(0f, 1f)
        return (maxAlpha - (maxAlpha - minAlpha) * fraction)
            .roundToInt()
    }

    /**
     * 根据距离中心线的距离计算刻度高度
     */
    private fun calculateTickHeight(x: Float, isMajor: Boolean): Float {
        if (!enableHeightGradient) {
            return if (isMajor) majorTickHeight else minorTickHeight
        }
        val centerX = width / 2f
        val maxDistance = width * heightGradientRange
        if (maxDistance <= 0f) return centerTickHeight
        val distance = kotlin.math.abs(x - centerX)
        val fraction = (distance / maxDistance).coerceIn(0f, 1f)

        // 使用平滑插值
        val smoothFraction = fraction * fraction * (3f - 2f * fraction)
        return centerTickHeight -
                (centerTickHeight - sideTickHeight) * smoothFraction
    }

    // ==================== 触摸事件 ====================

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                snapAnimator?.cancel()
                isDragging = true
                lastTouchX = event.x
                lastHapticIndex = (scrollOffset / tickSpacing).roundToInt()
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (!isDragging) return true
                val dx = event.x - lastTouchX
                lastTouchX = event.x

                // 手指向左滑，选中值增加
                scrollOffset = (scrollOffset - dx)
                    .coerceIn(0f, maxOffset)
                updateSelectedValue()
                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                isDragging = false
                snapToNearest()
                parent?.requestDisallowInterceptTouchEvent(false)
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

    // ==================== 自动吸附 ====================

    /**
     * 吸附到最近的刻度
     */
    private fun snapToNearest() {
        val targetIndex = (scrollOffset / tickSpacing)
            .roundToInt()
            .coerceIn(0, maxIndex)

        val targetOffset = targetIndex * tickSpacing

        snapAnimator?.cancel()

        snapAnimator = ValueAnimator.ofFloat(
            scrollOffset,
            targetOffset
        ).apply {
            duration = 180L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                scrollOffset = it.animatedValue as Float
                updateSelectedValue()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    // 确保最终值准确
                    scrollOffset = targetOffset
                    updateSelectedValue()
                    // 抬手并吸附完成后回调
                    onValueChanged?.invoke(value)
                }
            })

            start()
        }
    }

    // ==================== 数值更新 ====================

    private fun updateSelectedValue() {
        val index = (scrollOffset / tickSpacing)
            .roundToInt()
            .coerceIn(0, maxIndex)
        val newValue = BigDecimal.valueOf(minValue)
            .add(BigDecimal.valueOf(stepValue).multiply(BigDecimal.valueOf(index.toLong())))
            .toDouble()
        if (value != newValue) {
            value = newValue
            onValueChangedRealTime?.invoke(value)

            // 刻度发生变化时触发震动
            if (isDragging && lastHapticIndex != index) {
                performTickHaptic(index)
            }
            lastHapticIndex = index
        }
        invalidate()
    }

    // ==================== 外部调用 ====================

    /**
     * 设置选中值
     */
    fun setValue(value: Double, animate: Boolean = false) {
        val newValue = value.coerceIn(minValue, maxValue)
        Logging.i { "value: $value, newValue: $newValue" }
        val targetOffset = valueToOffset(newValue)
        snapAnimator?.cancel()

        if (animate) {
            snapAnimator = ValueAnimator.ofFloat(
                scrollOffset,
                targetOffset
            ).apply {
                duration = 200L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    scrollOffset = it.animatedValue as Float
                    updateSelectedValue()
                }
                start()
            }
        } else {
            scrollOffset = targetOffset
            updateSelectedValue()
        }
    }

    /**
     * 动态修改数值范围
     *
     * @param min 最小值
     * @param max 最大值
     */
    fun setRange(
        min: Double,
        max: Double
    ) {
        require(min < max) {
            "maxValue must be greater than minValue"
        }
        minValue = min
        maxValue = max

        // 将当前值转换为新范围内最近的刻度（当前值超出新范围时自动修正）
        val targetOffset = valueToOffset(value)
        scrollOffset = targetOffset

        // 根据刻度索引重新计算准确值
        val index = (scrollOffset / tickSpacing)
            .roundToInt()
            .coerceIn(0, maxIndex)
        value = calculateValue(index)

        snapAnimator?.cancel()
        invalidate()

        onValueChanged?.invoke(value)
        onValueChangedRealTime?.invoke(value)
    }

    fun setRulerConfig(
        min: Double,
        max: Double,
        step: Double = stepValue,
        initialValue: Double = value
    ) {
        require(min < max) {
            "maxValue must be greater than minValue"
        }
        require(step > 0) {
            "stepValue must be greater than 0"
        }
        snapAnimator?.cancel()
        minValue = min
        maxValue = max
        stepValue = step

        value = initialValue.coerceIn(minValue, maxValue)
        scrollOffset = valueToOffset(value)

        invalidate()
    }

    /**
     * 数值转换为滚动距离
     */
    private fun valueToOffset(value: Double): Float {
        val index = BigDecimal.valueOf(value)
            .subtract(BigDecimal.valueOf(minValue))
            .divide(
                BigDecimal.valueOf(stepValue),
                0,
                RoundingMode.HALF_UP
            )
            .toInt()
            .coerceIn(0, maxIndex)
        return index * tickSpacing
    }

    // 统一的数值计算方法
    private fun calculateValue(index: Int): Double {
        return BigDecimal.valueOf(minValue)
            .add(
                BigDecimal.valueOf(stepValue)
                    .multiply(BigDecimal.valueOf(index.toLong()))
            )
            .toDouble()
    }

    // ==================== 震动方法 ====================

    private fun performTickHaptic(index: Int) {
        if (!enableHapticFeedback) return

        // 只在大刻度时震动
        if (hapticMajorOnly && index % majorTickInterval != 0) {
            return
        }

        //使用系统触觉反馈，不需要申请震动权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            performHapticFeedback(
                HapticFeedbackConstants.CLOCK_TICK
            )
        } else {
            performHapticFeedback(
                HapticFeedbackConstants.VIRTUAL_KEY
            )
        }
    }

    // ==================== 尺寸工具 ====================

    private fun dp(value: Float): Float {
        return value * resources.displayMetrics.density
    }

    private fun sp(value: Float): Float {
        return value * resources.displayMetrics.scaledDensity
    }

    // ==================== 生命周期 ====================

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        snapAnimator?.cancel()
    }
}