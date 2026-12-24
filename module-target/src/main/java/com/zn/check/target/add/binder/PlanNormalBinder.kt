package com.zn.check.target.add.binder

import android.annotation.SuppressLint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.MotionEvent
import androidx.core.graphics.ColorUtils
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.drakeet.multitype.ItemViewBinder
import com.zn.check.base.widget.BindingViewHolder
import com.zn.check.target.R
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.add.create.vm.TargetResourceFactory
import com.zn.check.target.databinding.TargetItemPlanNormalBinding
import com.zn.check.target.utils.longToTime
import com.zn.check.target.utils.longToTimeStr
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.string
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.DurationUtils
import com.zn.libcommont.utils.ScreenUtils

class PlanNormalBinder(
    private val onEditClick: (PlanAddItem.NormalPlanItem) -> Unit,
    private val onDurationChangeFinished: (PlanAddItem.NormalPlanItem, Long) -> Unit
): ItemViewBinder<PlanAddItem.NormalPlanItem, BindingViewHolder<TargetItemPlanNormalBinding>>() {

    // 耗时挡位(小时)
    private val durationGear = listOf(
        0f, 0.25f, 0.5f, 1f, 2f,
        3f, 4f, 5f, 6f, 7f,
        8f, 9f, 10f, 11f, 12f,
        13f, 14f, 15f, 16f, 17f,
        18f, 19f, 20f, 21f, 22f,
        23f, 24f)

    private fun getDurationGearIndex(duration: Long): Int {
        val minute = duration / (60 * 1000L)
        Logging.i { "getDurationGearIndex minute: $minute" }
        for (index in durationGear.size - 1 downTo 0) {
            if (minute >= durationGear[index] * 60) {
                return index
            }
        }
        return 0
    }

    private fun getDurationToGear(index: Int): Long {
        val hour = durationGear.getOrNull(index) ?: durationGear[0]
        return (hour * (60 * 60 * 1000L)).toLong()
    }

    private fun durationGearToStr(value: Float): String {
        if (value <= 0) {
            return R.string.target_dialog_plan_duration_none.string()
        }
        val totalMinutes = (value * 60).toInt()
        if (totalMinutes < 60) {
            return "${totalMinutes}${com.zn.libcommont.R.string.str_minute.string()}"
        }
        return "${totalMinutes / 60}${com.zn.libcommont.R.string.str_hour.string()}"
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onBindViewHolder(
        holder: BindingViewHolder<TargetItemPlanNormalBinding>,
        item: PlanAddItem.NormalPlanItem
    ) = with(holder.binding) {
        // 可拖动范围
        val minWidth = 120.dp
        val maxWidth = (ScreenUtils.widthPx(root.context) - 52.dp - 24.dp - 16.dp).coerceAtLeast(minWidth)

        // 可设置的最大耗时
        val (hour, minute) = longToTime(item.startTime)
        val maxDuration = (24 * 60 - hour * 60 - minute) * 60 * 1000L

        // 单个挡位宽度
        val gearWidth = (maxWidth - minWidth) / durationGear.size
        // 可设置的最大挡位
        val maxDurationGearIndex = getDurationGearIndex(maxDuration)
        // 当前挡位
        var currentDurationGearIndex = getDurationGearIndex(item.duration).coerceAtMost(maxDurationGearIndex)
        // 实际可设置的最大拖动范围
        val maxWidthReal = (minWidth + maxDurationGearIndex * gearWidth).coerceIn(minWidth, maxWidth)
        Logging.i { "onBindViewHolder minWidth: $minWidth, maxWidth: $maxWidth, maxDuration: $maxDuration, gearWidth: $gearWidth, maxWidthReal: $maxWidthReal, maxDurationGearIndex: $maxDurationGearIndex" }

        viewDuration.setOnTouchListener { view, event ->
            val edgeSize = 24.dpf
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    val width = view.width
                    val isRightEdge = event.x >= width - edgeSize
                    if (isRightEdge) {
                        tvDuration.isVisible = false
                        btnEdit.isVisible = false
                    }
                    view.setTag(R.id.target_time_resize_active, isRightEdge)
                    view.setTag(R.id.target_time_resize_start_x, event.rawX)
                    view.setTag(R.id.target_time_resize_start_width, width)
                    isRightEdge
                }
                MotionEvent.ACTION_MOVE -> {
                    if (view.getTag(R.id.target_time_resize_active) == true) {
                        val startX = view.getTag(R.id.target_time_resize_start_x) as Float
                        val startWidth = view.getTag(R.id.target_time_resize_start_width) as Int
                        val params = view.layoutParams
                        params.width = (startWidth + (event.rawX - startX).toInt()).coerceIn(minWidth, maxWidthReal)
                        view.layoutParams = params
                        currentDurationGearIndex = ((params.width - minWidth) / gearWidth).coerceAtMost(durationGear.size - 1)
                        //Logging.i { "ACTION_MOVE currentDurationGearIndex: $currentDurationGearIndex" }
                        tvName.text = durationGearToStr(durationGear.getOrNull(currentDurationGearIndex) ?: durationGear[0])
                        true
                    } else false
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val resizing = view.getTag(R.id.target_time_resize_active) == true
                    view.setTag(R.id.target_time_resize_active, false)
                    if (resizing) {
                        Logging.i { "onDurationChangeFinished width: ${view.width}, duration: ${view.width * 100L / maxWidth}, maxWidth: ${maxWidth}" }
                        onDurationChangeFinished(
                            item,
                            getDurationToGear(currentDurationGearIndex)
                        )
                    }
                    resizing
                }
                else -> view.getTag(R.id.target_time_resize_active) == true
            }
        }
        Logging.i { "PlanNormalBinder position: ${holder.position}, startTime: ${item.startTime}" }
        holder.itemView.animateDragState(item.isDragging)

        tvTime.text = longToTimeStr(item.startTime)
        tvTime.isVisible = (item.isShowTime || item.isDragging)
        ivIcon.setImageResource(TargetResourceFactory.getIconResId(item.data.iconId))
        ivIcon.imageTintList = ContextCompat.getColorStateList(holder.itemView.context, com.zn.check.base.R.color.base_color_white)
        tvName.text = item.data.name

        tvDuration.isVisible = (item.duration > getDurationToGear(0))
        tvDuration.text = DurationUtils.formatMillisV2(item.duration)

        viewDuration.layoutParams = viewDuration.layoutParams.apply {
            width = minWidth + ((maxWidth - minWidth) * currentDurationGearIndex / (durationGear.size - 1))
            Logging.i { "layoutParams duration: ${item.duration}, $currentDurationGearIndex/${durationGear.size - 1}, width: $width, maxWidth: $maxWidth" }
        }

        val itemColor = TargetResourceFactory.getColorResId(item.data.colorId).color()
        viewDuration.background = DrawableBuilder()
            .gradient(
                itemColor,
                itemColor,
                ColorUtils.setAlphaComponent(itemColor, (255 * 0.75f).toInt())
            )
            .orientation(GradientDrawable.Orientation.LEFT_RIGHT)
            .cornerRadius(16.dpf)
            .build()

        btnEdit.isVisible = true
        btnEdit.click {
            onEditClick(item)
        }

        layoutRemove.isVisible = item.isDragging && item.isRemove
    }

    override fun onCreateViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): BindingViewHolder<TargetItemPlanNormalBinding> {
        val binding = TargetItemPlanNormalBinding.inflate(inflater, parent, false)
        return BindingViewHolder(binding)
    }
}
