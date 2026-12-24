package com.zn.check.target.main.bean

import androidx.recyclerview.widget.DiffUtil

class TargetMainPlanItemDiffCallback: DiffUtil.ItemCallback<TargetMainPlanItem>() {

    override fun areItemsTheSame(oldItem: TargetMainPlanItem, newItem: TargetMainPlanItem): Boolean {
        return oldItem::class.java == newItem::class.java
    }

    override fun areContentsTheSame(oldItem: TargetMainPlanItem, newItem: TargetMainPlanItem): Boolean {
        if (oldItem is TargetMainPlanItem.NormalPlanTaskItem && newItem is TargetMainPlanItem.NormalPlanTaskItem) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is TargetMainPlanItem.PlaceholderItem && newItem is TargetMainPlanItem.PlaceholderItem) {
            return oldItem.diffHash == newItem.diffHash
        }
        return false
    }

    override fun getChangePayload(oldItem: TargetMainPlanItem, newItem: TargetMainPlanItem): Any? {
        return super.getChangePayload(oldItem, newItem)
    }
}
