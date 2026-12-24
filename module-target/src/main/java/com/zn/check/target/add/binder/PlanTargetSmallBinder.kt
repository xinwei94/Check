package com.zn.check.target.add.binder

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.databinding.TargetItemPlanTargetSmallBinding
import androidx.core.view.isVisible
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dpf

class PlanTargetSmallBinder(
    private val onItemClick: (PlanAddItem.TargetSmallItem) -> Unit = {}
) : ItemViewBinder<PlanAddItem.TargetSmallItem, BindingViewHolder<TargetItemPlanTargetSmallBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanTargetSmallBinding>,
        item: PlanAddItem.TargetSmallItem
    ) = with(holder.binding) {
        holder.itemView.animateDragState(item.isDragging)

        tvName.text = item.data.name
        tvName.isVisible = !item.isInPlanArea

        val iconResId = TargetResourceFactory.getIconResId(item.data.iconId)
        val itemColor = TargetResourceFactory.getColorResId(item.data.colorId).color()
        ivIcon.setImageResource(iconResId)
        ivIcon.isVisible = !item.isInPlanArea

        layoutNormalItem.root.isVisible = item.isInPlanArea
        if (item.isInPlanArea) {
            layoutNormalItem.bindData(
                item.planTime,
                iconResId,
                item.data.name,
                itemColor
            )
        }

        viewBg.background = DrawableBuilder()
            .solidColor(itemColor)
            .cornerRadius(8.dpf)
            .build()

        root.setBackgroundColor(Color.WHITE)
        root.click { onItemClick(item) }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanTargetSmallBinding> = BindingViewHolder(
        TargetItemPlanTargetSmallBinding.inflate(inflater, parent, false)
    )
}
