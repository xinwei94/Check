package com.zn.check.target.add.create.bean

import java.util.Objects

sealed class TargetResourceItem {

    open val isSelect: Boolean = false

    data class IconResItem(
        val id: Int,
        val resId: Int,
        override val isSelect: Boolean = false
    ) : TargetResourceItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                id,
                resId,
                isSelect
            )
        }
    }

    data class ColorResItem(
        val id: Int,
        val resId: Int,
        override val isSelect: Boolean = false
    ) : TargetResourceItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                id,
                resId,
                isSelect
            )
        }
    }
}