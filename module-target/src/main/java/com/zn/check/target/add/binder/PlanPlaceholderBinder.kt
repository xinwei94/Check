package com.zn.check.target.add.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.databinding.TargetItemPlanPlacehoderBinding
import com.zn.check.target.utils.longToTimeStr
import com.zn.check.target.utils.timeToLong

class PlanPlaceholderBinder: ItemViewBinder<PlanAddItem.PlaceholderItem, BindingViewHolder<TargetItemPlanPlacehoderBinding>>() {
    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanPlacehoderBinding>,
        item: PlanAddItem.PlaceholderItem
    ) = with(holder.binding) {
        tvTime.text = longToTimeStr(item.startTime)
        tvTime.isVisible = item.isShowTime
        viewLine.isVisible = item.isShowTime

        // 最后一条显示目标任务列表标题
        val isLast = (item.startTime == timeToLong(23, 59))
        layoutTargetTaskTitle.isVisible = isLast
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanPlacehoderBinding> {
        val binding = TargetItemPlanPlacehoderBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }
}