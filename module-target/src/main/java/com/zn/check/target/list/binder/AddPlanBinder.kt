package com.zn.check.target.list.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.R
import com.zn.check.target.databinding.TargetItemPlanAddBinding
import com.zn.check.target.list.bean.AddPlanItem
import com.zn.libcommont.ext.click

class AddPlanBinder(
    val onItemClick: () -> Unit
) : ItemViewBinder<AddPlanItem, BindingViewHolder<TargetItemPlanAddBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanAddBinding>,
        item: AddPlanItem
    ) = with(holder.binding) {
        ivStatus.setImageResource(com.zn.check.base.R.drawable.base_svg_plus)
        ivStatus.imageTintList = ContextCompat.getColorStateList(holder.itemView.context, R.color.target_note_content)

        root.click {
            onItemClick()
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanAddBinding> {
        val binding = TargetItemPlanAddBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }
}