package com.zn.check.target.add.create

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearSnapHelper
import com.zn.check.target.R
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp

/** A vertical, centered wheel picker for target categories. */
class TargetCategoryPicker @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : RecyclerView(context, attrs) {
    private var selectedTextSize = 18f
    private var unselectedTextSize = 14f
    private var selectedTextColor = com.zn.check.base.R.color.base_color_text.color()
    private var unselectedTextColor = com.zn.check.base.R.color.base_color_text_gray2.color()
    private var optionHeight = 32.dp
    private val wheelLayout = LinearLayoutManager(context, VERTICAL, false)
    private val wheelAdapter = CategoryWheelAdapter()
    private val snapHelper = LinearSnapHelper()
    private var onCategorySelected: ((TargetTaskType) -> Unit)? = null
    private var dispatchSelection = true
    private var lastDispatchedCategoryId: Int? = null

    init {
        context.obtainStyledAttributes(attrs, R.styleable.TargetCategoryPicker).apply {
            selectedTextSize = getDimension(R.styleable.TargetCategoryPicker_tcp_selectedTextSize, selectedTextSize) /
                resources.displayMetrics.scaledDensity
            unselectedTextSize = getDimension(R.styleable.TargetCategoryPicker_tcp_unselectedTextSize, unselectedTextSize) /
                resources.displayMetrics.scaledDensity
            selectedTextColor = getColor(R.styleable.TargetCategoryPicker_tcp_selectedTextColor, selectedTextColor)
            unselectedTextColor = getColor(R.styleable.TargetCategoryPicker_tcp_unselectedTextColor, unselectedTextColor)
            optionHeight = getDimensionPixelSize(R.styleable.TargetCategoryPicker_tcp_optionHeight, optionHeight)
            recycle()
        }
        layoutManager = wheelLayout
        adapter = wheelAdapter
        clipToPadding = false
        overScrollMode = OVER_SCROLL_NEVER
        isNestedScrollingEnabled = false
        setPadding(0, optionHeight, 0, optionHeight)
        snapHelper.attachToRecyclerView(this)
        addOnScrollListener(object : OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == SCROLL_STATE_IDLE) {
                    val snappedView = snapHelper.findSnapView(wheelLayout)
                    val position = snappedView?.let(wheelLayout::getPosition) ?: NO_POSITION
                    wheelAdapter.setSelectedPosition(position)
                    if (dispatchSelection) wheelAdapter.items.getOrNull(position)?.let(::dispatchSelection)
                }
            }
        })
    }

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_MOVE) {
            parent?.requestDisallowInterceptTouchEvent(true)
        }
        return super.onInterceptTouchEvent(event)
    }

    fun setOnCategorySelectedListener(listener: (TargetTaskType) -> Unit) {
        onCategorySelected = listener
    }

    @SuppressLint("NotifyDataSetChanged")
    fun submitCategories(items: List<TargetTaskType>, selectedId: Int? = null) {
        wheelAdapter.items = items
        wheelAdapter.notifyDataSetChanged()
        if (items.isEmpty()) return
        val position = items.indexOfFirst { it.typeId == selectedId }.takeIf { it >= 0 } ?: 0
        dispatchSelection = false
        wheelLayout.scrollToPosition(position)
        post {
            wheelAdapter.setSelectedPosition(position)
            dispatchSelection = true
            dispatchSelection(items[position])
        }
    }

    fun setSelectedId(selectedId: Int) {
        val items = wheelAdapter.items
        if (items.isEmpty()) return
        val position = items.indexOfFirst { it.typeId == selectedId }.takeIf { it >= 0 } ?: 0
        wheelLayout.scrollToPosition(position)
        post {
            wheelAdapter.setSelectedPosition(position)
            dispatchSelection(items[position], force = true)
        }
    }

    private fun dispatchSelection(item: TargetTaskType, force: Boolean = false) {
        if (lastDispatchedCategoryId == item.typeId && force.not()) return
        lastDispatchedCategoryId = item.typeId
        onCategorySelected?.invoke(item)
    }

    private inner class CategoryWheelAdapter : Adapter<CategoryViewHolder>() {
        var items: List<TargetTaskType> = emptyList()
        private var selectedPosition = RecyclerView.NO_POSITION

        fun setSelectedPosition(position: Int) {
            if (position == RecyclerView.NO_POSITION || position == selectedPosition) return
            val old = selectedPosition
            selectedPosition = position
            if (old != RecyclerView.NO_POSITION) notifyItemChanged(old)
            notifyItemChanged(position)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
            val label = TextView(parent.context).apply {
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, optionHeight)
                gravity = Gravity.CENTER
                textSize = unselectedTextSize
                setTextColor(unselectedTextColor)
            }
            return CategoryViewHolder(label)
        }

        override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
            holder.label.text = TargetTaskType.getTypeStr(items[position])
            val selected = position == selectedPosition
            //holder.label.alpha = if (selected) 1f else 0.18f
            holder.label.textSize = if (selected) selectedTextSize else unselectedTextSize
            holder.label.setTextColor(if (selected) selectedTextColor else unselectedTextColor)
            //holder.label.setTypeface(null, if (selected) Typeface.BOLD else Typeface.NORMAL)
            //holder.label.setBackgroundColor(if (selected) 0x14FFFFFF else Color.TRANSPARENT)
        }

        override fun getItemCount() = items.size
    }

    private class CategoryViewHolder(val label: TextView) : ViewHolder(label)
}
