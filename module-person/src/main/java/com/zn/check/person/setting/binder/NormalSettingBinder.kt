package com.zn.check.person.setting.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.person.databinding.PersonItemNormalSettingBinding
import com.zn.check.person.setting.bean.SettingItem
import com.zn.libcommont.ext.click

class NormalSettingBinder(
    val onItemClick: (SettingItem.NormalSettingItem) -> Unit
) : ItemViewBinder<SettingItem.NormalSettingItem, BindingViewHolder<PersonItemNormalSettingBinding>>()  {

    override fun onBindViewHolder(
        holder: BindingViewHolder<PersonItemNormalSettingBinding>,
        item: SettingItem.NormalSettingItem
    ) = with(holder.binding) {
        ivIcon.setImageResource(item.iconResId)
        tvName.text = item.name

        viewLine.isVisible = item.isLast.not()

        root.click {
            onItemClick(item)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ) = BindingViewHolder(PersonItemNormalSettingBinding.inflate(inflater, parent, false))
}