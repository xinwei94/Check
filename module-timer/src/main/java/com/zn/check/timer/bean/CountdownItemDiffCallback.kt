package com.zn.check.timer.bean

import androidx.recyclerview.widget.DiffUtil

class CountdownItemDiffCallback: DiffUtil.ItemCallback<CountdownItem>() {

    override fun areItemsTheSame(oldItem: CountdownItem, newItem: CountdownItem): Boolean {
        return oldItem::class.java == newItem::class.java
                //&& oldItem.type == newItem.type
    }

    override fun areContentsTheSame(oldItem: CountdownItem, newItem: CountdownItem): Boolean {
        if (oldItem is CountdownItem.Normal && newItem is CountdownItem.Normal) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is CountdownItem.Large && newItem is CountdownItem.Large) {
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is CountdownItem.Middle && newItem is CountdownItem.Middle) {
            return oldItem.diffHash == newItem.diffHash
        }
        return false
    }

    override fun getChangePayload(oldItem: CountdownItem, newItem: CountdownItem): Any? {
        return super.getChangePayload(oldItem, newItem)
    }
}