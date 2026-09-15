package com.zn.check.timer.binder

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.timer.bean.CountdownItem
import com.zn.check.timer.databinding.TimerItemCountdownNormalBinding
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dpf

class CountdownNormalBinder: ItemViewBinder<CountdownItem.Normal, BindingViewHolder<TimerItemCountdownNormalBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TimerItemCountdownNormalBinding>,
        item: CountdownItem.Normal
    ) = with(holder.binding) {
        setData(item.info)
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