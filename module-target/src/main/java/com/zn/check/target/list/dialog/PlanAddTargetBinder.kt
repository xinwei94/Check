package com.zn.check.target.list.dialog

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.databinding.TargetItemDialogAddTargetBinding
import com.zn.check.target.edit.TargetTypeHelper
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.dpf

class PlanAddTargetBinder(
    val onAddClick: ((TargetInfo) -> Unit)? = null,
    val onDeleteClick: ((TargetInfo) -> Unit)? = null
) : ItemViewBinder<TargetInfo, BindingViewHolder<TargetItemDialogAddTargetBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemDialogAddTargetBinding>,
        item: TargetInfo
    ) = with(holder.binding) {
        tvContent.text = item.name
        tvDesc.text = item.desc
        tvType.text = item.typeInfo.name

        tvType.background = DrawableBuilder()
            .solidColor(TargetTypeHelper.getTypeColor(item.typeInfo))
            .cornerRadius(9.dpf)
            .build()

        btnAdd.isVisible = (onAddClick != null)
        btnAdd.click {
            onAddClick?.invoke(item)
        }

        btnDelete.isVisible = (onDeleteClick != null)
        btnDelete.click {
            onDeleteClick?.invoke(item)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemDialogAddTargetBinding> {
        val binding = TargetItemDialogAddTargetBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }
}