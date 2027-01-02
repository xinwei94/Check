package com.zn.check.person.setting.bean

import com.zn.libcommont.ext.dp
import java.util.Objects

sealed class SettingItem {

    data class NormalSettingItem(
        val id: Int,
        val name: String,
        val iconResId: Int,
        val isLast: Boolean = false,
    ): SettingItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                id,
                name,
                iconResId,
                isLast
            )
        }
    }

    data class DividerItem(
        val height: Int = 16.dp
    ) : SettingItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                height
            )
        }
    }
}