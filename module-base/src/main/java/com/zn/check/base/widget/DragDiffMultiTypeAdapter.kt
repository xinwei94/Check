package com.zn.check.base.widget

import androidx.recyclerview.widget.AsyncDifferConfig
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListUpdateCallback
import androidx.recyclerview.widget.RecyclerView
import com.drakeet.multitype.MultiTypeAdapter
import java.util.concurrent.Executors

/**
 * 支持拖拽
 */
class DragDiffMultiTypeAdapter<T : Any>(
    diffCallback: DiffUtil.ItemCallback<T> = DefaultDiffCallback(),
) : MultiTypeAdapter() {

    /** 拖动期间使用的同步列表，避免 AsyncListDiffer 在 ItemTouchHelper 拖动时反复重绑。 */
    private var dragItems: MutableList<T>? = null
    private var skipNextDiffUpdates = false
    private var suppressDiffNotifications = false

    // 异步差异计算器
    private val asyncDiffer = AsyncListDiffer(
        object : ListUpdateCallback {
            override fun onInserted(position: Int, count: Int) {
                if (!suppressDiffNotifications) notifyItemRangeInserted(position, count)
            }

            override fun onRemoved(position: Int, count: Int) {
                if (!suppressDiffNotifications) notifyItemRangeRemoved(position, count)
            }

            override fun onMoved(fromPosition: Int, toPosition: Int) {
                if (!suppressDiffNotifications) notifyItemMoved(fromPosition, toPosition)
            }

            override fun onChanged(position: Int, count: Int, payload: Any?) {
                if (!suppressDiffNotifications) notifyItemRangeChanged(position, count, payload)
            }
        },
        AsyncDifferConfig.Builder(diffCallback)
            .setBackgroundThreadExecutor(Executors.newFixedThreadPool(2))
            .build()
    )

    override var items: List<Any>
        get() = currentList
        set(value) {}

    // 当前数据
    val currentList: List<T>
        get() = dragItems ?: asyncDiffer.currentList

    fun beginDrag() {
        if (dragItems == null) dragItems = currentList.toMutableList()
    }

    fun moveItemDuringDrag(from: Int, to: Int) {
        val list = dragItems ?: return
        if (from !in list.indices || to !in list.indices) return
        val moved = list.removeAt(from)
        list.add(to, moved)
        notifyItemMoved(from, to)
    }

    fun updateItemDuringDrag(position: Int, item: T) {
        val list = dragItems ?: return
        if (position !in list.indices) return
        list[position] = item
        notifyItemChanged(position)
    }

    fun replaceDragItems(items: List<T>) {
        dragItems = items.toMutableList()
    }

    /** 拖动期间同步删除条目，保持 RecyclerView 的布局状态和 Adapter 数据量一致。 */
    fun notifyItemRemovedDuringDrag(position: Int) {
        if (dragItems == null || position !in 0..currentList.size) return
        notifyItemRemoved(position)
    }

    fun notifyItemMovedDuringDrag(fromPosition: Int, toPosition: Int) {
        if (dragItems == null || fromPosition !in currentList.indices || toPosition !in currentList.indices) return
        notifyItemMoved(fromPosition, toPosition)
    }

    fun finishDrag(): List<T> {
        val result = dragItems?.toList() ?: currentList
        // RecyclerView 已经同步收到过 notifyItemMoved；最终只同步 AsyncListDiffer 的数据源，
        // 不要再对同一批移动派发一次更新通知。保留 dragItems 作为当前数据源，
        // 直到 AsyncListDiffer 提交完成，避免异步计算期间 Adapter 项数短暂回到旧值。
        skipNextDiffUpdates = true
        return result
    }

    // 提交新数据
    fun submitList(newList: List<T>, commitCallback: (() -> Unit)? = null) {
        if (skipNextDiffUpdates) {
            skipNextDiffUpdates = false
            suppressDiffNotifications = true
            asyncDiffer.submitList(newList) {
                dragItems = null
                suppressDiffNotifications = false
                // 拖动期间已手动派发移动通知；最终全量刷新以应用规范化产生的内容或数量变化。
                notifyDataSetChanged()
                commitCallback?.invoke()
            }
        } else {
            asyncDiffer.submitList(newList, commitCallback)
        }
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
