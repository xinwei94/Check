package com.zn.check.target.edit.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.databinding.TargetItemEditHistoryBinding
import com.zn.check.target.edit.TargetTypeHelper
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.dpf

class TargetEditBinder(
    val onClickEdit: (TargetInfo) -> Unit,
    val onClickDelete: (TargetInfo) -> Unit
) : ItemViewBinder<TargetInfo, BindingViewHolder<TargetItemEditHistoryBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemEditHistoryBinding>,
        item: TargetInfo
    ) = with(holder.binding) {
        tvContent.text = item.name
        tvDesc.text = item.desc
        tvType.text = item.typeInfo.name

        tvType.background = DrawableBuilder()
            .solidColor(TargetTypeHelper.getTypeColor(item.typeInfo))
            .cornerRadius(9.dpf)
            .build()

        btnEdit.click {
            onClickEdit(item)
        }
        btnDelete.click {
            onClickDelete(item)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemEditHistoryBinding> {
        val binding = TargetItemEditHistoryBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }
}