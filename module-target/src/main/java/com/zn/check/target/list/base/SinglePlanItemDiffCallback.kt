package com.zn.check.target.list.base

import androidx.recyclerview.widget.DiffUtil
import com.zn.check.target.list.bean.NormalSinglePlanItem
import com.zn.check.target.list.bean.SinglePlanItem

class SinglePlanItemDiffCallback: DiffUtil.ItemCallback<SinglePlanItem>() {

    override fun areItemsTheSame(oldItem: SinglePlanItem, newItem: SinglePlanItem): Boolean {
        return oldItem::class.java == newItem::class.java
                //&& oldItem.type == newItem.type
    }

    override fun areContentsTheSame(oldItem: SinglePlanItem, newItem: SinglePlanItem): Boolean {
        if (oldItem is NormalSinglePlanItem && newItem is NormalSinglePlanItem) {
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

    override fun getChangePayload(oldItem: SinglePlanItem, newItem: SinglePlanItem): Any? {
        return super.getChangePayload(oldItem, newItem)
    }
}