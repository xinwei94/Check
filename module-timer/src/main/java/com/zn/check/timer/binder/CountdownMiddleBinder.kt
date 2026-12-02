package com.zn.check.timer.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.bean.CountdownItem
import com.zn.check.timer.databinding.TimerItemCountdownMiddleBinding
import com.zn.libcommont.ext.click

class CountdownMiddleBinder(
    val onItemClick: (CountdownInfo) -> Unit
) : ItemViewBinder<CountdownItem.Middle, BindingViewHolder<TimerItemCountdownMiddleBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TimerItemCountdownMiddleBinding>,
        item: CountdownItem.Middle
    ) = with(holder.binding) {
        setData(item.info)
        root.click {
            onItemClick(item.info)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TimerItemCountdownMiddleBinding> {
        val binding = TimerItemCountdownMiddleBinding.inflate(inflater, parent, false)
        binding.setBackground()
        return BindingViewHolder(binding)
    }
}