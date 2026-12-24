package com.zn.check.target.add.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.R
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.databinding.TargetItemPlanAddBinding
import com.zn.check.target.databinding.TargetItemPlanAddNewBinding
import com.zn.check.target.list.bean.AddPlanItem
import com.zn.check.target.utils.longToTimeStr
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.log.Logging

class PlanAddNewBinder(
    val onItemClick: () -> Unit
) : ItemViewBinder<PlanAddItem.AddNewItem, BindingViewHolder<TargetItemPlanAddNewBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanAddNewBinding>,
        item: PlanAddItem.AddNewItem
    ) = with(holder.binding) {
        holder.itemView.animateDragState(item.isDragging)
//        ivStatus.setImageResource(com.zn.check.base.R.drawable.base_svg_plus)
//        ivStatus.imageTintList = ContextCompat.getColorStateList(holder.itemView.context, R.color.target_note_content)

        tvTime.text = longToTimeStr(item.startTime)

        ivAdd.background = DrawableBuilder()
            .solidColor(com.zn.check.base.R.color.base_color_main.color())
            .cornerRadius(12.dpf)
            .build()

        root.click {
            onItemClick()
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanAddNewBinding> {
        val binding = TargetItemPlanAddNewBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }
}
