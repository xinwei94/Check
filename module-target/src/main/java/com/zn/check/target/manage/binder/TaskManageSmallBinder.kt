package com.zn.check.target.manage.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.R
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.check.target.databinding.TargetItemTaskManageSmallBinding
import com.zn.check.target.manage.bean.TaskManageItem
import com.zn.libcommont.AppContext
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.string
import com.zn.libcommont.utils.ScreenUtils

class TaskManageSmallBinder(
    val onItemClick: (TargetTaskData) -> Unit
) : ItemViewBinder<TaskManageItem.TaskSmallItem, BindingViewHolder<TargetItemTaskManageSmallBinding>>() {

    private val maxTextWidth: Int by lazy {
        ScreenUtils.widthPx(AppContext.get()) / 3 - (16 * 2 + 24 + 8).dp
    }

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemTaskManageSmallBinding>,
        item: TaskManageItem.TaskSmallItem
    ) = with(holder.binding) {
        val data = item.data
        val iconResId = TargetResourceFactory.getIconResId(data.iconId)
        val itemColor = TargetResourceFactory.getColorResId(data.colorId).color()
        val typeStr = TargetTaskType.getTypeStr(data.type)

        tvName.text = data.name
        tvName.maxWidth = maxTextWidth
        tvDesc.text = R.string.target_task_manage_desc_type.string(data.times, typeStr)
        tvDesc.isVisible = (data.type != TargetTaskType.ONCE)
        ivIcon.setImageResource(iconResId)

        viewBg.background = DrawableBuilder()
            .solidColor(itemColor)
            .cornerRadius(8.dpf)
            .build()

        root.click {
            onItemClick(data)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ) = BindingViewHolder(TargetItemTaskManageSmallBinding.inflate(inflater, parent, false))
}