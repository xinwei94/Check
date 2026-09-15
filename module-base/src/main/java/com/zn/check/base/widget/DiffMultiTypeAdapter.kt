package com.zn.check.base.widget

import androidx.recyclerview.widget.AsyncDifferConfig
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListUpdateCallback
import com.drakeet.multitype.MultiTypeAdapter
import java.util.concurrent.Executors

class DiffMultiTypeAdapter<T : Any>(
    diffCallback: DiffUtil.ItemCallback<T> = DefaultDiffCallback(),
) : MultiTypeAdapter() {

    // 异步差异计算器
    private val asyncDiffer = AsyncListDiffer(
        object : ListUpdateCallback {
            override fun onInserted(position: Int, count: Int) {
                notifyItemRangeInserted(position, count)
            }

            override fun onRemoved(position: Int, count: Int) {
                notifyItemRangeRemoved(position, count)
            }

            override fun onMoved(fromPosition: Int, toPosition: Int) {
                notifyItemMoved(fromPosition, toPosition)
            }

            override fun onChanged(position: Int, count: Int, payload: Any?) {
                notifyItemRangeChanged(position, count, payload)
            }
        },
        AsyncDifferConfig.Builder(diffCallback)
            .setBackgroundThreadExecutor(Executors.newFixedThreadPool(2))
            .build()
    )

    override var items: List<Any>
        get() = asyncDiffer.currentList
        set(value) {}

    // 当前数据
    val currentList: List<T>
        get() = asyncDiffer.currentList

    // 提交新数据
    fun submitList(newList: List<T>, commitCallback: (() -> Unit)? = null) {
        asyncDiffer.submitList(newList, commitCallback)
    }

    // 添加单个项目
    fun addItem(item: T, position: Int = currentList.size) {
        val newList = currentList.toMutableList().apply {
            add(position, item)
        }
        submitList(newList)
    }

    // 移除项目
    fun removeItem(position: Int) {
        if (position < 0 || position >= currentList.size) return
        val newList = currentList.toMutableList().apply {
            removeAt(position)
        }
        submitList(newList)
    }

    // 更新项目
    fun updateItem(position: Int, newItem: T) {
        if (position < 0 || position >= currentList.size) return
        val newList = currentList.toMutableList().apply {
            this[position] = newItem
        }
        submitList(newList)
    }

    override fun getItemCount(): Int = currentList.size
}