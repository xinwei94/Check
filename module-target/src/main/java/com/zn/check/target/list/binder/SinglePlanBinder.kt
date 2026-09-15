package com.zn.check.target.list.binder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.R
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.databinding.TargetItemPlanSingleBinding
import com.zn.check.target.list.bean.NormalSinglePlanItem
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color

class SinglePlanBinder(
    val isExpired: () -> Boolean,
    val onItemClick: (TargetInfo) -> Unit
) : ItemViewBinder<NormalSinglePlanItem, BindingViewHolder<TargetItemPlanSingleBinding>>() {

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanSingleBinding>,
        item: NormalSinglePlanItem
    ) = with(holder.binding) {
        tvContent.text = item.info.name
        tvContent.setTextColor(
            if (isExpired()) R.color.target_note_content_expired.color()
            else R.color.target_note_content.color())

        tvDesc.text = item.info.desc + "aaaa"
        tvDesc.isVisible = true
        tvDesc.setTextColor(
            if (isExpired()) R.color.target_note_remark_expired.color()
            else R.color.target_note_remark.color())

        ivStatus.setImageResource(
            if (item.info.isFinish) com.zn.check.base.R.drawable.base_svg_check_circle
            else com.zn.check.base.R.drawable.base_svg_circle)
        ivStatus.imageTintList = ContextCompat.getColorStateList(
            holder.itemView.context,
            if (isExpired()) R.color.target_note_content_expired else R.color.target_note_content)

        root.click {
            onItemClick(item.info)
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanSingleBinding> {
        val binding = TargetItemPlanSingleBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }
}