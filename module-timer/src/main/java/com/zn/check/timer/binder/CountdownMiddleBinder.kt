package com.zn.check.timer.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.timer.R
import com.zn.check.timer.bean.CountdownItem
import com.zn.check.timer.databinding.TimerItemCountdownMiddleBinding
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf

class CountdownMiddleBinder: ItemViewBinder<CountdownItem.Middle, BindingViewHolder<TimerItemCountdownMiddleBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TimerItemCountdownMiddleBinding>,
        item: CountdownItem.Middle
    ) = with(holder.binding) {
        setData(item.info)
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