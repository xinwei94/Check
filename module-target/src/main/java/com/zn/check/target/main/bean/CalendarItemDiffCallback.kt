package com.zn.check.target.main.bean

import androidx.recyclerview.widget.DiffUtil

class CalendarItemDiffCallback: DiffUtil.ItemCallback<CalendarItem>() {

    override fun areItemsTheSame(oldItem: CalendarItem, newItem: CalendarItem): Boolean {
        return oldItem::class.java == newItem::class.java
    }

    override fun areContentsTheSame(oldItem: CalendarItem, newItem: CalendarItem): Boolean {
        if (oldItem is CalendarItem.DayItem && newItem is CalendarItem.DayItem) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }
        return false
    }

    override fun getChangePayload(oldItem: CalendarItem, newItem: CalendarItem): Any? {
        return super.getChangePayload(oldItem, newItem)
    }
}