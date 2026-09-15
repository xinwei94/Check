package com.zn.check.target.list.base

import androidx.recyclerview.widget.DiffUtil
import com.zn.check.target.list.bean.DayPlanItem
import com.zn.check.target.list.bean.PlanItem

class PlanItemDiffCallback: DiffUtil.ItemCallback<PlanItem>() {

    override fun areItemsTheSame(oldItem: PlanItem, newItem: PlanItem): Boolean {
        return oldItem::class.java == newItem::class.java
                //&& oldItem.type == newItem.type
    }

    override fun areContentsTheSame(oldItem: PlanItem, newItem: PlanItem): Boolean {
        if (oldItem is DayPlanItem && newItem is DayPlanItem) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }
//        if (oldItem is ImagePostInfo && newItem is ImagePostInfo) {
//            return oldItem.diffHash == newItem.diffHash
//        }
//        if (oldItem is VideoPostInfo && newItem is VideoPostInfo) {
//            return oldItem.diffHash == newItem.diffHash
//        }
//        if (oldItem is FooterInfo && newItem is FooterInfo) {
//            return oldItem.diffHash == newItem.diffHash
//        }
        return false
    }

    override fun getChangePayload(oldItem: PlanItem, newItem: PlanItem): Any? {
        return super.getChangePayload(oldItem, newItem)
    }
}