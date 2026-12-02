package com.zn.check.timer.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.bean.CountdownItem
import com.zn.check.timer.databinding.TimerItemCountdownNormalBinding
import com.zn.libcommont.ext.click

class CountdownNormalBinder(
    val onItemClick: (CountdownInfo) -> Unit
) : ItemViewBinder<CountdownItem.Normal, BindingViewHolder<TimerItemCountdownNormalBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TimerItemCountdownNormalBinding>,
        item: CountdownItem.Normal
    ) = with(holder.binding) {
        setData(item.info)
        root.click {
            onItemClick(item.info)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TimerItemCountdownNormalBinding> {
        val binding = TimerItemCountdownNormalBinding.inflate(inflater, parent, false)
        binding.setBackground()
        return BindingViewHolder(binding)
    }
}