package com.zn.check.target.main.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.R
import com.zn.check.target.databinding.TargetItemCalendarDayBinding
import com.zn.check.target.main.bean.CalendarItem
import com.zn.check.target.utils.bindData
import com.zn.libcommont.ext.click

class CalendarDayBinder(
    private val onItemClick: (CalendarItem.DayItem) -> Unit
) : ItemViewBinder<CalendarItem.DayItem, BindingViewHolder<TargetItemCalendarDayBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemCalendarDayBinding>,
        item: CalendarItem.DayItem
    ) = with(holder.binding) {
        bindData(item)
        root.click {
            onItemClick.invoke(item)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ) = BindingViewHolder(
        TargetItemCalendarDayBinding.inflate(inflater, parent, false)
    )
}