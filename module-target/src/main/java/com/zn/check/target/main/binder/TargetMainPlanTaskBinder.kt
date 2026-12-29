package com.zn.check.target.main.binder

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.add.bean.PlanDayTaskData
import com.zn.check.target.add.bean.SubtaskData
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.check.target.databinding.TargetItemMainPlanTaskBinding
import com.zn.check.target.databinding.TargetItemMainSubtaskBinding
import com.zn.check.target.main.bean.TargetMainPlanItem
import com.zn.check.target.utils.longToTimeStr
import com.zn.libcommont.AppContext
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.isAfterToday
import com.zn.libcommont.ext.isBeforeToday
import com.zn.libcommont.ext.showIfText
import com.zn.libcommont.ext.string
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.ScreenUtils
import java.text.DecimalFormat

class TargetMainPlanTaskBinder(
    val onItemClick: (TargetMainPlanItem.NormalPlanTaskItem) -> Unit,
    val onSubtaskClick: (TargetMainPlanItem.NormalPlanTaskItem, SubtaskData) -> Unit,
) : ItemViewBinder<TargetMainPlanItem.NormalPlanTaskItem, BindingViewHolder<TargetItemMainPlanTaskBinding>>() {

    private val subtaskMaxTextWidth: Int by lazy {
        ScreenUtils.widthPx(AppContext.get()) - (97 + 4 + 16 + 14 + 16 + 16).dp
    }

    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemMainPlanTaskBinding>,
        item: TargetMainPlanItem.NormalPlanTaskItem
    ) = with(holder.binding) {
        val data = item.data
        tvTime.text = longToTimeStr(data.startTime)
        tvName.text = data.task.name
        tvDesc.showIfText(getDescText(data))

        ivIcon.setImageResource(TargetResourceFactory.getIconResId(data.task.iconId))

        val isAfterToday = item.date.isAfterToday()
        btnDone.apply {
            setImageResource(
                when {
                    item.isExpandSubtask -> com.zn.check.base.R.drawable.base_svg_ui_keyboard_control_key
                    data.isCompleted -> com.zn.check.base.R.drawable.base_svg_check_circle
                    else -> com.zn.check.base.R.drawable.base_svg_circle
                }
            )
            isVisible = isAfterToday.not()
        }

        val subtaskCount = (data.subtasks?.size ?: 0)
        val subtaskCompletedCount = data.subtasks?.count { it.isCompleted } ?: 0
        tvSubtaskCount.apply {
            text = "${subtaskCount - subtaskCompletedCount}"
            isVisible = data.isCompleted.not()
                    && isAfterToday.not()
                    && subtaskCount > 0
                    && item.isExpandSubtask.not()
        }
        tvSubtaskTotal.apply {
            text = "$subtaskCount"
            isVisible = subtaskCount > 0 && data.isCompleted && item.isExpandSubtask.not()
        }
        viewSubtasksLine.isVisible = item.isExpandSubtask

        setItemColorForDate(item)

        layoutSubtasks.addSubtasks(data.subtasks, item.isExpandSubtask, data.task.colorId) { subtaskData ->
            onSubtaskClick(item, subtaskData)
        }

        root.click {
            onItemClick(item)
        }
    }

    private fun TargetItemMainPlanTaskBinding.setItemColorForDate(item: TargetMainPlanItem.NormalPlanTaskItem) {
        val date = item.date
        val data = item.data
        val itemColorResId = TargetResourceFactory.getColorResId(data.task.colorId)
        val itemColor = itemColorResId.color()
        btnDone.imageTintList = ContextCompat.getColorStateList(
            btnDone.context,
            itemColorResId
        )
        tvSubtaskCount.setTextColor(itemColor)
        tvSubtaskTotal.setTextColor(itemColor)

        when {
            date.isBeforeToday() || data.isCompleted -> {
                ivIcon.imageTintList = ContextCompat.getColorStateList(
                    ivIcon.context,
                    com.zn.check.base.R.color.base_color_white,
                )
                viewColor.background = DrawableBuilder()
                    .solidColor(itemColor)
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
                        else itemColor)
                    .cornerRadius(27.dpf)
                    .build()

                ivIcon.imageTintList = ContextCompat.getColorStateList(
                    ivIcon.context,
                    if (item.progress <= 0.75f) itemColorResId else com.zn.check.base.R.color.base_color_white,
                )
            }
        }
    }

    private fun LinearLayout.addSubtasks(
        subtasks: List<SubtaskData>?,
        isExpandSubtask: Boolean,
        colorId: Int,
        clickItem: (SubtaskData) -> Unit
    ) {
        removeAllViews()
        val size = subtasks?.size ?: 0
        if (size <= 0 || isExpandSubtask.not()) return

        val itemColorResId = TargetResourceFactory.getColorResId(colorId)
        subtasks?.forEachIndexed { index, data ->
            addView(
                createSubtaskItemView(context, this, data, itemColorResId, index == (size - 1)) {
                    clickItem(it)
                }
            )
        }
    }

    private fun createSubtaskItemView(
        context: Context,
        parent: ViewGroup,
        subtask: SubtaskData,
        colorResId: Int,
        isLastItem: Boolean,
        clickItem: (SubtaskData) -> Unit
    ): View {
        val binding = TargetItemMainSubtaskBinding.inflate(
            LayoutInflater.from(context),
            parent,
            false
        )

        with(binding.tvName) {
            text = subtask.content
            maxWidth = subtaskMaxTextWidth
        }
        with(binding.btnSubtaskDone) {
            isVisible = subtask.isCompleted
            imageTintList = ContextCompat.getColorStateList(
                binding.btnSubtaskDone.context,
                colorResId,
            )
        }

        binding.viewPoint.background = DrawableBuilder()
            .solidColor(com.zn.check.base.R.color.base_progress_gray_20.color())
            .cornerRadius(2.dpf)
            .build()
        binding.viewLineBottom.isVisible = isLastItem.not()

        return binding.root.apply {
            click {
                clickItem(subtask)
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