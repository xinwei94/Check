package com.zn.check.target.add.create.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.add.create.bean.TargetResourceItem
import com.zn.check.target.databinding.TargetItemResColorBinding
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dpf

class TargetResColorBinder(
    private val itemWidth: Int,
    private val onClick: (TargetResourceItem.ColorResItem) -> Unit
) : ItemViewBinder<TargetResourceItem.ColorResItem, BindingViewHolder<TargetItemResColorBinding>>() {
    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemResColorBinding>,
        item: TargetResourceItem.ColorResItem
    ) {
        val color = item.resId.color()
        holder.binding.viewColor.background = DrawableBuilder()
            .solidColor(color)
            .cornerRadius((itemWidth - 6.dpf * 2) / 2)
            .build()

        holder.binding.viewSelect.background = DrawableBuilder()
            .solidColor(color)
            .cornerRadius((itemWidth - 1.dpf * 2) / 2)
            .build()
        holder.binding.viewSelect.isVisible = item.isSelect

        holder.binding.root.click { onClick(item) }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemResColorBinding> = BindingViewHolder(
        TargetItemResColorBinding.inflate(inflater, parent, false)
    )
}
