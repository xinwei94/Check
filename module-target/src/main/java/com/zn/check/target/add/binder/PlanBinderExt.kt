package com.zn.check.target.add.binder

import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import com.zn.check.target.databinding.TargetItemPlanNormalBinding
import com.zn.check.target.utils.longToTimeStr
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.dpf

/** 统一处理计划条目的拖动缩放和悬浮阴影。 */
internal fun View.animateDragState(isDragging: Boolean) {
    val previousState = tag as? Boolean
    tag = isDragging
    if (previousState == null || previousState == isDragging) return

    animate()
        .scaleX(if (isDragging) 1.03f else 1f)
        .scaleY(if (isDragging) 1.03f else 1f)
        .setDuration(120L)
        .start()
    ViewCompat.setElevation(
        this,
        if (isDragging) 12f * resources.displayMetrics.density else 0f
    )
}

fun TargetItemPlanNormalBinding.bindData(startTime: Long, iconResId: Int, name: String, color: Int) {
    tvTime.text = longToTimeStr(startTime)
    ivIcon.setImageResource(iconResId)
    ivIcon.imageTintList = ContextCompat.getColorStateList(root.context, com.zn.check.base.R.color.base_color_white)
    tvName.text = name
    viewDuration.background = DrawableBuilder()
        .gradient(
            color,
            color,
            ColorUtils.setAlphaComponent(
                color,
                (255 * 0.75f).toInt()
            )
        )
        .orientation(GradientDrawable.Orientation.LEFT_RIGHT)
        .cornerRadius(16.dpf)
        .build()
}
