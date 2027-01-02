package com.zn.check.person.setting.bean

import androidx.recyclerview.widget.DiffUtil

class SettingItemDiffCallback: DiffUtil.ItemCallback<SettingItem>() {

    override fun areItemsTheSame(oldItem: SettingItem, newItem: SettingItem): Boolean {
        return oldItem::class.java == newItem::class.java
    }

    override fun areContentsTheSame(oldItem: SettingItem, newItem: SettingItem): Boolean {
        if (oldItem is SettingItem.NormalSettingItem && newItem is SettingItem.NormalSettingItem) {
            // 使用内容哈希快速比较
            return oldItem.diffHash == newItem.diffHash
        }

        if (oldItem is SettingItem.DividerItem && newItem is SettingItem.DividerItem) {
            return oldItem.diffHash == newItem.diffHash
        }
        return false
    }
}