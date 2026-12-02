package com.zn.check.timer.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.bean.CountdownItem
import com.zn.check.timer.databinding.TimerItemCountdownLargeBinding
import com.zn.libcommont.ext.click

class CountdownLargeBinder(
    val onItemClick: (CountdownInfo) -> Unit
) : ItemViewBinder<CountdownItem.Large, BindingViewHolder<TimerItemCountdownLargeBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TimerItemCountdownLargeBinding>,
        item: CountdownItem.Large
    ) = with(holder.binding) {
        setData(item.info)
        root.click {
            onItemClick(item.info)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TimerItemCountdownLargeBinding> {
        val binding = TimerItemCountdownLargeBinding.inflate(inflater, parent, false)
        binding.setBackground()
        return BindingViewHolder(binding)
    }
}