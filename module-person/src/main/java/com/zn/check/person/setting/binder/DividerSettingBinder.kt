package com.zn.check.person.setting.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.person.databinding.PersonItemDividerSettingBinding
import com.zn.check.person.setting.bean.SettingItem
import com.zn.libcommont.ext.setHeight

class DividerSettingBinder : ItemViewBinder<SettingItem.DividerItem, BindingViewHolder<PersonItemDividerSettingBinding>>()  {

    override fun onBindViewHolder(
        holder: BindingViewHolder<PersonItemDividerSettingBinding>,
        item: SettingItem.DividerItem
    ) = with(holder.binding) {
        viewDivider.setHeight(item.height)
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ) = BindingViewHolder(PersonItemDividerSettingBinding.inflate(inflater, parent, false))
}