package com.zn.check.target.add.binder

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.R
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.add.create.TargetCreateDialog
import com.zn.check.target.databinding.TargetItemPlanTargetCreateBinding
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.string

class PlanTargetCreateBinder(private val onClick: () -> Unit) :
    ItemViewBinder<PlanAddItem.TargetCreateItem, BindingViewHolder<TargetItemPlanTargetCreateBinding>>() {
    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanTargetCreateBinding>,
        item: PlanAddItem.TargetCreateItem
    ) = with( holder.binding) {
        tvTitle.text = R.string.target_create_new_task.string()
        tvTitle.background = DrawableBuilder()
            .solidColor(Color.TRANSPARENT)
            .stroke(1.dp, com.zn.check.base.R.color.base_color_main.color())
            .cornerRadius(16.dpf)
            .build()

        root.click {
            onClick()
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanTargetCreateBinding> = BindingViewHolder(
        TargetItemPlanTargetCreateBinding.inflate(inflater, parent, false)
    )
}
