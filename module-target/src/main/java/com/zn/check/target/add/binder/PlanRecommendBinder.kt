package com.zn.check.target.add.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.R
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.check.target.databinding.TargetItemPlanRecommendBinding
import com.zn.check.target.utils.longToTimeStr
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.string

class PlanRecommendBinder(
    private val onAddClick: (PlanAddItem.RecommendPlanItem) -> Unit,
    private val onRemoveClick: (PlanAddItem.RecommendPlanItem) -> Unit,
): ItemViewBinder<PlanAddItem.RecommendPlanItem, BindingViewHolder<TargetItemPlanRecommendBinding>>() {
    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanRecommendBinding>,
        item: PlanAddItem.RecommendPlanItem
    ) = with(holder.binding) {
        tvTime.text = longToTimeStr(item.startTime)
        tvTime.isVisible = item.isShowTime

        val itemColorResId = TargetResourceFactory.getColorResId(item.data.colorId)
        ivIcon.setImageResource(TargetResourceFactory.getIconResId(item.data.iconId))
        ivIcon.imageTintList = ContextCompat.getColorStateList(ivIcon.context, itemColorResId)

        viewIconBg.background = DrawableBuilder()
            .solidColor(com.zn.check.base.R.color.base_progress_gray_10.color())
            .cornerRadius(16.dpf)
            .build()

        tvName.text = item.data.name

        // 任务剩余次数
        val remainingCount = item.completedCount + item.futurePlannedCount
        tvDesc.text = R.string.target_dialog_plan_remaining_count.string(remainingCount, item.requiredCount)
        btnAdd.click {
            onAddClick(item)
        }
        btnCancel.click {
            onRemoveClick(item)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanRecommendBinding> {
        val binding = TargetItemPlanRecommendBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }
}