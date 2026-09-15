package com.zn.check.target.list.base

import androidx.recyclerview.widget.DiffUtil
import com.zn.check.target.bean.TargetInfo

class TargetInfoDiffCallback: DiffUtil.ItemCallback<TargetInfo>() {

    override fun areItemsTheSame(oldItem: TargetInfo, newItem: TargetInfo): Boolean {
        return oldItem::class.java == newItem::class.java
                //&& oldItem.type == newItem.type
    }

    override fun areContentsTheSame(oldItem: TargetInfo, newItem: TargetInfo): Boolean {
        if (oldItem is TargetInfo && newItem is TargetInfo) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }
        return false
    }

    override fun getChangePayload(oldItem: TargetInfo, newItem: TargetInfo): Any? {
        return super.getChangePayload(oldItem, newItem)
    }
}