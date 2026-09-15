package com.zn.check.timer.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.timer.R
import com.zn.check.timer.bean.CountdownItem
import com.zn.check.timer.databinding.TimerItemCountdownLargeBinding
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf

class CountdownLargeBinder: ItemViewBinder<CountdownItem.Large, BindingViewHolder<TimerItemCountdownLargeBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TimerItemCountdownLargeBinding>,
        item: CountdownItem.Large
    ) = with(holder.binding) {
        setData(item.info)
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