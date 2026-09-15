package com.zn.check.target.widget

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayout
import com.google.android.flexbox.JustifyContent

/**
 * 标签布局，支持:
 * 单选/多选
 * 自定义 Item View
 * 任意数据类型 T
 * Flexbox 自动换行
 * 获取选中项
 * 设置选中/取消选中
 * 选中状态回调
 */
class TagLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FlexboxLayout(context, attrs) {

    enum class SelectMode {
        SINGLE,
        MULTIPLE
    }

    private val items = mutableListOf<Any>()

    private val selectedIndexes = linkedSetOf<Int>()

    private var selectMode = SelectMode.SINGLE

    private var tagFactory: ((Any, Boolean) -> View)? = null

    private var onSelectionChanged:
            ((List<Int>, List<Any>) -> Unit)? = null

    init {
        flexWrap = FlexWrap.WRAP //自动换行
        justifyContent = JustifyContent.FLEX_START //左对齐
    }

    /**
     * 单选
     */
    fun setSingleSelect() {
        selectMode = SelectMode.SINGLE

        if (selectedIndexes.size > 1) {
            val first = selectedIndexes.first()
            selectedIndexes.clear()
            selectedIndexes.add(first)
            rebuild()
        }
    }

    /**
     * 多选
     */
    fun setMultiSelect() {
        selectMode = SelectMode.MULTIPLE
    }

    /**
     * 设置 Item 创建器
     */
    @Suppress("UNCHECKED_CAST")
    fun <T> setTagFactory(
        factory: (item: T, selected: Boolean) -> View
    ) {
        tagFactory = { item, selected ->
            factory(
                item as T,
                selected
            )
        }
    }

    /**
     * 设置数据
     */
    fun <T> submitList(
        data: List<T>,
        defaultSelected: List<Int> = emptyList()
    ) {
        items.clear()
        items.addAll(data.map { it as Any })

        selectedIndexes.clear()
        selectedIndexes.addAll(
            defaultSelected.filter {
                it in data.indices
            }
        )
        rebuild()
    }

    private fun rebuild() {
        removeAllViews()
        items.forEachIndexed { index, item ->
            val selected =
                index in selectedIndexes
            val view =
                tagFactory?.invoke(item, selected)
                    ?: return@forEachIndexed
            if (view.layoutParams == null) {
                view.layoutParams =
                    LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
            }

            view.setOnClickListener {
                when (selectMode) {
                    SelectMode.SINGLE -> {
                        selectedIndexes.clear()
                        selectedIndexes.add(index)
                    }
                    SelectMode.MULTIPLE -> {
                        if (index in selectedIndexes) {
                            selectedIndexes.remove(index)
                        } else {
                            selectedIndexes.add(index)
                        }
                    }
                }
                rebuild()
                notifySelectionChanged()
            }

            addView(view)
        }
    }

    /**
     * 手动选中
     */
    fun setSelected(index: Int) {
        if (index !in items.indices) return
        if (selectMode == SelectMode.SINGLE) {
            selectedIndexes.clear()
        }
        selectedIndexes.add(index)
        rebuild()
        notifySelectionChanged()
    }

    /**
     * 取消选中
     */
    fun unSelect(index: Int) {
        selectedIndexes.remove(index)
        rebuild()
        notifySelectionChanged()
    }

    /**
     * 清空
     */
    fun clearSelection() {
        selectedIndexes.clear()
        rebuild()
        notifySelectionChanged()
    }

    /**
     * 是否选中
     */
    fun isSelected(index: Int): Boolean {
        return index in selectedIndexes
    }

    fun getSelectedIndexes(): List<Int> {
        return selectedIndexes.toList()
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getSelectedItems(): List<T> {
        return selectedIndexes.mapNotNull {
            items.getOrNull(it) as? T
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getSelectedItem(): T? {
        return getSelectedItems<T>()
            .firstOrNull()
    }

    private fun notifySelectionChanged() {
        onSelectionChanged?.invoke(
            getSelectedIndexes(),
            getSelectedItems()
        )
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> setOnSelectionChangedListener(
        listener: (List<Int>, List<T>) -> Unit
    ) {
        onSelectionChanged =
            { indexes, items ->
                listener(
                    indexes,
                    items as List<T>
                )
            }
    }
}