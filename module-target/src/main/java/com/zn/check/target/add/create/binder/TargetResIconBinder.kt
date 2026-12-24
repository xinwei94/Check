package com.zn.check.target.add.create.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.add.create.bean.TargetResourceItem
import com.zn.check.target.databinding.TargetItemResIconBinding
import com.zn.libcommont.ext.click

class TargetResIconBinder(
    private val getColor: () -> Int,
    private val onClick: (TargetResourceItem.IconResItem) -> Unit,
) : ItemViewBinder<TargetResourceItem.IconResItem, BindingViewHolder<TargetItemResIconBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemResIconBinding>,
        item: TargetResourceItem.IconResItem
    ) = with(holder.binding) {
        viewIcon.setImageResource(item.resId)
        viewIcon.imageTintList = ContextCompat.getColorStateList(
            holder.itemView.context,
            if (item.isSelect) getColor()
            else com.zn.check.base.R.color.base_color_text)

        root.click { onClick(item) }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemResIconBinding> = BindingViewHolder(
        TargetItemResIconBinding.inflate(inflater, parent, false)
    )
}

