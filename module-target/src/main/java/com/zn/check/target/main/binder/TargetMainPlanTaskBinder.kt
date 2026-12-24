package com.zn.check.target.main.binder

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.add.bean.PlanDayTaskData
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.check.target.databinding.TargetItemMainPlanTaskBinding
import com.zn.check.target.main.bean.TargetMainPlanItem
import com.zn.check.target.utils.longToTimeStr
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.isAfterToday
import com.zn.libcommont.ext.isBeforeToday
import com.zn.libcommont.ext.showIfText
import com.zn.libcommont.ext.string
import com.zn.libcommont.log.Logging
import java.text.DecimalFormat

class TargetMainPlanTaskBinder(
    val onItemClick: (TargetMainPlanItem.NormalPlanTaskItem) -> Unit
) : ItemViewBinder<TargetMainPlanItem.NormalPlanTaskItem, BindingViewHolder<TargetItemMainPlanTaskBinding>>() {
    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemMainPlanTaskBinding>,
        item: TargetMainPlanItem.NormalPlanTaskItem
    ) = with(holder.binding) {
        val data = item.data
        tvTime.text = longToTimeStr(data.startTime)
        tvName.text = data.task.name
        tvDesc.showIfText(getDescText(data))

        ivIcon.setImageResource(TargetResourceFactory.getIconResId(data.task.iconId))
//        ivIcon.imageTintList = ContextCompat.getColorStateList(
//            holder.itemView.context,
//            com.zn.check.base.R.color.base_color_white
//        )

        btnDone.apply {
            setImageResource(
                if (data.isCompleted) com.zn.check.base.R.drawable.base_svg_check_circle
                else com.zn.check.base.R.drawable.base_svg_circle
            )
            isVisible = item.date.isAfterToday().not()
        }

//        viewColor.background = DrawableBuilder()
//            .solidColor(com.zn.check.base.R.color.base_progress_gray_10.color())
//            .stroke(1.dp, itemColorResId.color())
//            .cornerRadius(27.dpf)
//            .build()

        setItemColorForDate(item)


        root.click {
            onItemClick(item)
        }
    }

    private fun TargetItemMainPlanTaskBinding.setItemColorForDate(item: TargetMainPlanItem.NormalPlanTaskItem) {
        val date = item.date
        val data = item.data
        val itemColorResId = TargetResourceFactory.getColorResId(data.task.colorId)
        btnDone.imageTintList = ContextCompat.getColorStateList(
            btnDone.context,
            itemColorResId
        )

        when {
            date.isBeforeToday() || data.isCompleted -> {
                ivIcon.imageTintList = ContextCompat.getColorStateList(
                    ivIcon.context,
                    com.zn.check.base.R.color.base_color_white,
                )
                viewColor.background = DrawableBuilder()
                    .solidColor(itemColorResId.color())
                    .cornerRadius(27.dpf)
                    .build()
                viewProgress.isVisible = false
            }

            date.isAfterToday() -> {
                ivIcon.imageTintList = ContextCompat.getColorStateList(
                    ivIcon.context,
                    itemColorResId,
                )
                viewColor.background = DrawableBuilder()
                    .solidColor(com.zn.check.base.R.color.base_progress_gray_10.color())
                    .cornerRadius(27.dpf)
                    .build()
                viewProgress.isVisible = false
            }

            else -> {
                val itemColor = itemColorResId.color()
//                val millis = LocalDate.now().millisUntilNow() //从今天零点到当前时间的毫秒数
//                val startTime = data.startTime
//                val duration = data.duration.coerceAtLeast(5 * 60 * 1000L)
//                val progress = when {
//                    (startTime > millis) -> 0f //未开始
//                    ((startTime + duration) < millis) -> 1f //已超时
//                    else -> {
//                        // 任务中
//                        (millis - startTime) / duration.toFloat()
//                    }
//                }
//                Logging.i { "progress: $progress, startTime: ${startTime.toFloat() / (60 * 60 * 1000L)}, duration: ${duration.toFloat() / (60 * 60 * 1000L)}, millis: ${millis.toFloat() / (60 * 60 * 1000L)}" }
                Logging.i { "progress: ${item.progress}, name: ${data.task.name}" }

                val colorList = getProgressColorList(item.progress, itemColor)
                viewProgress.background = DrawableBuilder()
                    .gradient(*colorList.toIntArray())
                    .orientation(GradientDrawable.Orientation.TOP_BOTTOM)
                    .cornerRadius(27.dpf)
                    .build()
                viewProgress.isVisible = (item.progress < 1f)

                viewColor.background = DrawableBuilder()
                    .solidColor(
                        if (item.progress < 1f) com.zn.check.base.R.color.base_progress_gray_10.color()
                        else itemColorResId.color())
                    .cornerRadius(27.dpf)
                    .build()

                ivIcon.imageTintList = ContextCompat.getColorStateList(
                    ivIcon.context,
                    if (item.progress <= 0.75f) itemColorResId else com.zn.check.base.R.color.base_color_white,
                )
            }
        }
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ) = BindingViewHolder(
        TargetItemMainPlanTaskBinding.inflate(inflater, parent, false)
    )

    private fun getDescText(data: PlanDayTaskData): String? {
        val desc = data.desc.takeIf { it.isNotBlank() } ?: data.task.desc
        val durationStr = durationStr(data.duration)
        return listOf(durationStr, desc)
            .filter { it.isNullOrBlank().not() }
            .takeIf { it.isNotEmpty() }
            ?.joinToString("·")
    }

    private fun durationStr(duration: Long): String? {
        if (duration <= 0) return null
        val totalMinutes = (duration / (60 * 1000L))
        if (totalMinutes < 60) {
            return "${totalMinutes}${com.zn.libcommont.R.string.str_minute.string()}"
        }
        //保留一位小数，自动去掉末尾无意义的 0
        val hour = DecimalFormat("0.#").format(totalMinutes / 60.0)
        return "$hour${com.zn.libcommont.R.string.str_hour.string()}"
    }

    private fun getProgressColorList(progress: Float, itemColor: Int): List<Int> {
        return when {
            progress <= 0f -> {
                listOf(
                    Color.TRANSPARENT,
                    Color.TRANSPARENT
                )
            }

            progress <= 0.25f -> {
                listOf(
                    ColorUtils.setAlphaComponent(itemColor, (255 * 1f).toInt()),
                    ColorUtils.setAlphaComponent(itemColor, (255 * 0f).toInt()),
                    Color.TRANSPARENT,
                    Color.TRANSPARENT,
                    Color.TRANSPARENT
                )
            }

            progress <= 0.5f -> {
                listOf(
                    ColorUtils.setAlphaComponent(itemColor, (255 * 1f).toInt()),
                    ColorUtils.setAlphaComponent(itemColor, (255 * 0f).toInt()),
                    Color.TRANSPARENT
                )
            }

            progress <= 0.75f -> {
                listOf(
                    ColorUtils.setAlphaComponent(itemColor, (255 * 1f).toInt()),
                    ColorUtils.setAlphaComponent(itemColor, (255 * 0.66f).toInt()),
                    ColorUtils.setAlphaComponent(itemColor, (255 * 0.33f).toInt()),
                    ColorUtils.setAlphaComponent(itemColor, (255 * 0f).toInt()),
                    Color.TRANSPARENT
                )
            }

            progress <= 0.99f -> {
                listOf(
                    ColorUtils.setAlphaComponent(itemColor, (255 * 1f).toInt()),
                    ColorUtils.setAlphaComponent(itemColor, (255 * 1f).toInt()),
                    ColorUtils.setAlphaComponent(itemColor, (255 * 0.5f).toInt()),
                    ColorUtils.setAlphaComponent(itemColor, (255 * 0f).toInt())
                )
            }

            else -> {
                listOf(
                    Color.TRANSPARENT,
                    Color.TRANSPARENT
                )
            }
        }
    }
}