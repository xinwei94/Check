package com.zn.libcommont.widget

import android.content.Context
import android.util.AttributeSet
import androidx.recyclerview.widget.RecyclerView
import com.zn.libcommont.R

class MaxHeightRecyclerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RecyclerView(context, attrs, defStyleAttr) {

    /**
     * 最大高度(px)
     */
    var maxHeight: Int = Int.MAX_VALUE
        set(value) {
            field = value
            requestLayout()
        }

    init {
        attrs?.let {
            val ta = context.obtainStyledAttributes(
                it,
                R.styleable.MaxHeightRecyclerView
            )
            maxHeight = ta.getDimensionPixelSize(
                R.styleable.MaxHeightRecyclerView_maxHeight,
                Int.MAX_VALUE
            )
            ta.recycle()
        }
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val newHeightSpec = if (maxHeight != Int.MAX_VALUE) {
            MeasureSpec.makeMeasureSpec(
                maxHeight,
                MeasureSpec.AT_MOST
            )
        } else {
            heightSpec
        }

        super.onMeasure(widthSpec, newHeightSpec)
    }
}