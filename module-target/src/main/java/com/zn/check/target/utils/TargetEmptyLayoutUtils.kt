package com.zn.check.target.utils

import androidx.core.content.ContextCompat
import com.zn.check.target.databinding.TargetLayoutEmptyBinding
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.showIfText

fun TargetLayoutEmptyBinding.bindEmptyData(
    iconResId: Int = com.zn.check.base.R.drawable.base_svg_ui_view_timeline,
    iconColorResId: Int = com.zn.check.base.R.color.base_color_text_gray,
    desc: String? = null,
    descColorResId: Int = com.zn.check.base.R.color.base_color_text_gray2,
) {
    ivIcon.setImageResource(iconResId)
    ivIcon.imageTintList = ContextCompat.getColorStateList(
        root.context,
        iconColorResId
    )

    tvDesc.showIfText(desc)
    tvDesc.setTextColor(descColorResId.color())
}