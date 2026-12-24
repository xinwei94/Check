package com.zn.check.target.add.bean

import androidx.recyclerview.widget.DiffUtil

class PlanAddItemDiffCallback: DiffUtil.ItemCallback<PlanAddItem>() {

    override fun areItemsTheSame(oldItem: PlanAddItem, newItem: PlanAddItem): Boolean {
        return oldItem::class.java == newItem::class.java
    }

    override fun areContentsTheSame(oldItem: PlanAddItem, newItem: PlanAddItem): Boolean {
        if (oldItem is PlanAddItem.PlaceholderItem && newItem is PlanAddItem.PlaceholderItem) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is PlanAddItem.NormalPlanItem && newItem is PlanAddItem.NormalPlanItem) {
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is PlanAddItem.AddNewItem && newItem is PlanAddItem.AddNewItem) {
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is PlanAddItem.TargetLargeItem && newItem is PlanAddItem.TargetLargeItem) {
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is PlanAddItem.TargetSmallItem && newItem is PlanAddItem.TargetSmallItem) {
            return oldItem.diffHash == newItem.diffHash
        }
        if (oldItem is PlanAddItem.TargetCreateItem && newItem is PlanAddItem.TargetCreateItem) {
            return true
        }
        return false
    }

    override fun getChangePayload(oldItem: PlanAddItem, newItem: PlanAddItem): Any? {
        return super.getChangePayload(oldItem, newItem)
    }
}
