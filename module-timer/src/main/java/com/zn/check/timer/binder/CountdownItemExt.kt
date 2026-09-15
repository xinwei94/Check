package com.zn.check.timer.binder

import android.graphics.Color
import androidx.core.graphics.toColorInt
import androidx.viewbinding.ViewBinding
import com.zn.check.timer.bean.CountdownInfo
import com.zn.check.timer.databinding.TimerItemCountdownLargeBinding
import com.zn.check.timer.databinding.TimerItemCountdownMiddleBinding
import com.zn.check.timer.databinding.TimerItemCountdownNormalBinding
import com.zn.libcommont.drawable.DrawableBuilder
import com.zn.libcommont.ext.color
import com.zn.libcommont.ext.dp
import com.zn.libcommont.ext.dpf

fun TimerItemCountdownLargeBinding.setData(info: CountdownInfo) {
    progressView.apply {
        strokeWidth = 16.dpf
        trackColor = "#EEEEEE".toColorInt()
        progressColor = "#4CAF50".toColorInt()
        textSize = 22.dpf

        max = 100f
        progress = 75f
    }

    tvContent.text = info.text
}

fun TimerItemCountdownMiddleBinding.setData(info: CountdownInfo) {
    countDownView.progress = 75f //TODO
    tvContent.text = info.text
}

fun TimerItemCountdownNormalBinding.setData(info: CountdownInfo) {
    tvContent.text = info.text

    digitalClockView.setText("12:35:08")
    digitalClockView.digitColor =
        Color.parseColor("#00FF66")
    digitalClockView.offColor =
        Color.parseColor("#2200FF66")
}

fun TimerItemCountdownLargeBinding.setBackground() {
    setCountdownItemBackground()
}

fun TimerItemCountdownMiddleBinding.setBackground() {
    setCountdownItemBackground()
}

fun TimerItemCountdownNormalBinding.setBackground() {
    setCountdownItemBackground()
}

private fun ViewBinding.setCountdownItemBackground() {
    root.background = DrawableBuilder()
        .solidColor(com.zn.check.base.R.color.base_color_white.color())
        .cornerRadius(16.dpf)
        .build()
}

fun TimerItemCountdownLargeBinding.setSelected(isSelected: Boolean) {
    setCountdownItemSelected(isSelected)
}

fun TimerItemCountdownMiddleBinding.setSelected(isSelected: Boolean) {
    setCountdownItemSelected(isSelected)
}

fun TimerItemCountdownNormalBinding.setSelected(isSelected: Boolean) {
    setCountdownItemSelected(isSelected)
}

private fun ViewBinding.setCountdownItemSelected(isSelected: Boolean) {
    val strokeColor =
        if (isSelected) com.zn.check.base.R.color.base_color_main.color()
        else com.zn.check.base.R.color.base_color_gray.color()
    root.background = DrawableBuilder()
        .solidColor(com.zn.check.base.R.color.base_color_white.color())
        .stroke(
            width = 1.dp,
            color = strokeColor)
        .cornerRadius(16.dpf)
        .build()
}

