package com.zn.check.target.list.binder

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.google.android.material.card.MaterialCardView
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.target.R
import com.zn.check.target.bean.PlanInfo
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.databinding.TargetItemPlanDayBinding
import com.zn.check.target.list.base.SinglePlanItemDiffCallback
import com.zn.check.target.list.bean.AddPlanItem
import com.zn.check.target.list.bean.DayPlanItem
import com.zn.check.target.list.bean.NormalSinglePlanItem
import com.zn.check.target.list.bean.SinglePlanItem
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dayOffset
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.string
import com.zn.libcommont.ext.toDateString

class PlanDayBinder(
    val onItemAddClick: (PlanInfo) -> Unit,
    val onItemTargetClick: (DayPlanItem, TargetInfo) -> Unit,
) : ItemViewBinder<DayPlanItem, BindingViewHolder<TargetItemPlanDayBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanDayBinding>,
        item: DayPlanItem
    ) = with(holder.binding) {
        val isExpired = (item.info.startTime.dayOffset() < 0)
        val listAdapter = DiffMultiTypeAdapter(SinglePlanItemDiffCallback()).apply {
            register(AddPlanBinder(
                onItemClick = {
                    onItemAddClick(item.info)
                }
            ))
            register(SinglePlanBinder(
                isExpired = { isExpired },
                onItemClick = { targetInfo ->
                    onItemTargetClick(item, targetInfo)
                }
            ))
        }
        recyclerView.adapter = listAdapter

        val list = buildList<SinglePlanItem> {
            item.info.targetList.forEach {
                add(NormalSinglePlanItem(it))
            }
            if (isExpired.not()) {
                add(AddPlanItem)
            }
        }
        listAdapter.submitList(list)

        tvDate.text = item.info.startTime.toDateOffsetString()
        cardView.setExpired(isExpired)
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanDayBinding> {
        val binding = TargetItemPlanDayBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }

    private fun Long.toDateOffsetString(): String {
        return when (dayOffset()) {
            -2L -> R.string.target_day_before_yesterday.string()
            -1L -> R.string.target_day_yesterday.string()
            0L -> R.string.target_day_today.string()
            1L -> R.string.target_day_tomorrow.string()
            2L -> R.string.target_day_after_tomorrow.string()
            else -> toDateString()
        }
    }

    private fun MaterialCardView.setExpired(expired: Boolean) {
        if (expired) {
            setCardBackgroundColor(R.color.target_note_bg_expired.color())
            strokeColor = R.color.target_note_border_expired.color()
        } else {
            setCardBackgroundColor(R.color.target_note_bg.color())
            strokeColor = R.color.target_note_border.color()
        }
    }
}