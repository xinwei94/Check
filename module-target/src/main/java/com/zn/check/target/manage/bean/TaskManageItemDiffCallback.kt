package com.zn.check.target.manage.bean

import androidx.recyclerview.widget.DiffUtil

class TaskManageItemDiffCallback: DiffUtil.ItemCallback<TaskManageItem>() {

    override fun areItemsTheSame(oldItem: TaskManageItem, newItem: TaskManageItem): Boolean {
        return oldItem::class.java == newItem::class.java
    }

    override fun areContentsTheSame(oldItem: TaskManageItem, newItem: TaskManageItem): Boolean {
        if (oldItem is TaskManageItem.TaskLargeItem && newItem is TaskManageItem.TaskLargeItem) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }

        if (oldItem is TaskManageItem.TaskSmallItem && newItem is TaskManageItem.TaskSmallItem) {
            return oldItem.diffHash == newItem.diffHash
        }
        return false
    }
}