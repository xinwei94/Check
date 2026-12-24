package com.zn.check.target.add.create.bean

import androidx.recyclerview.widget.DiffUtil

class TargetResourceItemDiffCallback: DiffUtil.ItemCallback<TargetResourceItem>() {

    override fun areItemsTheSame(oldItem: TargetResourceItem, newItem: TargetResourceItem): Boolean {
        return oldItem::class.java == newItem::class.java
    }

    override fun areContentsTheSame(oldItem: TargetResourceItem, newItem: TargetResourceItem): Boolean {
        if (oldItem is TargetResourceItem.ColorResItem && newItem is TargetResourceItem.ColorResItem) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is TargetResourceItem.IconResItem && newItem is TargetResourceItem.IconResItem) {
            return oldItem.diffHash == newItem.diffHash
        }
        return false
    }

    override fun getChangePayload(oldItem: TargetResourceItem, newItem: TargetResourceItem): Any? {
        return super.getChangePayload(oldItem, newItem)
    }
}
