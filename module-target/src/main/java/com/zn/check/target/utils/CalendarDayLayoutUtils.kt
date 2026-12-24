package com.zn.check.target.utils

import android.graphics.drawable.Drawable
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import com.zn.check.target.R
import com.zn.check.target.databinding.TargetItemCalendarDayBinding
import com.zn.check.target.main.bean.CalendarItem
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf
import com.zn.libcommont.ext.isBeforeToday
import java.time.LocalDate

fun TargetItemCalendarDayBinding.bindData(item: CalendarItem.DayItem) {
    val date = item.date
    val isEmptyItem = (date == null)
    tvDay.text = date?.dayOfMonth?.toString().orEmpty()

    val isToday = (date == LocalDate.now())
    tvDay.background = getDayItemBackground(item.isSelected, isToday)
    tvDay.setTextColor(getDayItemTextColor(item.isSelected))

    val isShowStatus = (date != null && item.isSelected.not() && isToday.not())
    viewStatus.isInvisible = isShowStatus.not()
    if (isShowStatus) {
        val solidColor = if (date?.isBeforeToday() == true) {
            getCompletedStatusColor(item.totalCount, item.completedCount)
        } else {
            getTotalStatusColor(item.totalCount)
        }
        viewStatus.background = DrawableBuilder()
            .solidColor(solidColor)
            .cornerRadius((2f).dpf)
            .build()
    }
}

fun TargetItemCalendarDayBinding.bindDataFromAdd(item: CalendarItem.DayItem) {
    val date = item.date
    val isBeforeToday = (date?.isBeforeToday() == true)
    tvDay.text = date?.dayOfMonth?.toString().orEmpty()
    tvDay.setTextColor(
        if (isBeforeToday) com.zn.check.base.R.color.base_color_text.color()
        else com.zn.check.base.R.color.base_color_text_gray2.color())

    val isToday = (date == LocalDate.now())
    tvDay.background = getDayItemBackground(item.isSelected, isToday)
    tvDay.setTextColor(getDayItemTextColor(item.isSelected, isBeforeToday = isBeforeToday))

    val isShowStatus = (date != null && item.isSelected.not() && isToday.not() && isBeforeToday.not())
    viewStatus.isInvisible = isShowStatus.not()
    if (isShowStatus) {
        viewStatus.background = DrawableBuilder()
            .solidColor(getTotalStatusColor(item.totalCount))
            .cornerRadius((2f).dpf)
            .build()
    }

    val isShowDiff = (date != null && item.isSelected.not() && isBeforeToday.not() && item.diffCount != null)
    tvDiff.isVisible = isShowDiff
    if (isShowDiff) {
        val diffCount = (item.diffCount ?: 0).coerceIn(-99, 99)
        tvDiff.text = if (diffCount >= 0) "+$diffCount" else "$diffCount"
        tvDiff.setTextColor(
            if (diffCount >= 0) com.zn.check.base.R.color.base_progress_green_70.color()
            else com.zn.check.base.R.color.base_color_waring.color())
    }

}

private fun getDayItemBackground(isSelected: Boolean, isToday: Boolean): Drawable? {
    return when {
        isSelected -> {
            DrawableBuilder()
                .solidColor(R.color.target_day_select_bg.color())
                .cornerRadius(15.dpf)
                .build()
        }

        isToday -> {
            DrawableBuilder()
                .stroke(1.dp, R.color.target_day_select_bg.color())
                .cornerRadius(15.dpf)
                .build()
        }

        else -> null
    }
}

private fun getDayItemTextColor(isSelected: Boolean): Int {
    return if (isSelected) com.zn.check.base.R.color.base_color_white.color() else com.zn.check.base.R.color.base_color_text.color()
}

private fun getDayItemTextColor(isSelected: Boolean, isBeforeToday: Boolean): Int {
    if (isBeforeToday) {
        return com.zn.check.base.R.color.base_color_text_gray.color()
    }
    return getDayItemTextColor(isSelected)
}

private fun getCompletedStatusColor(totalCount: Int, completedCount: Int): Int {
    if (totalCount == 0) {
        return com.zn.check.base.R.color.base_color_transparent.color()
    }
    val progress = completedCount / totalCount.toFloat()
    return when {
        progress <= 0 -> com.zn.check.base.R.color.base_progress_green_20
        progress < 0.25f -> com.zn.check.base.R.color.base_progress_green_30
        progress < 0.5f -> com.zn.check.base.R.color.base_progress_green_40
        progress < 0.75f -> com.zn.check.base.R.color.base_progress_green_50
        progress < 1.0f -> com.zn.check.base.R.color.base_progress_green_60
        else -> com.zn.check.base.R.color.base_progress_green_80
    }.color()
}

private fun getTotalStatusColor(totalCount: Int): Int {
    return when {
        totalCount < 1 -> com.zn.check.base.R.color.base_color_transparent
        totalCount < 3 -> com.zn.check.base.R.color.base_progress_gray_20
        totalCount < 6 -> com.zn.check.base.R.color.base_progress_gray_30
        totalCount < 9 -> com.zn.check.base.R.color.base_progress_gray_40
        totalCount < 12 -> com.zn.check.base.R.color.base_progress_gray_50
        else -> com.zn.check.base.R.color.base_progress_gray_60
    }.color()
}