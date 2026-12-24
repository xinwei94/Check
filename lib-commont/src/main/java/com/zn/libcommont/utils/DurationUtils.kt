package com.zn.libcommont.utils

import com.zn.libcommont.R
import com.zn.libcommont.ext.string
import java.util.Locale
import kotlin.math.max

/** 时长格式化工具。 */
object DurationUtils {

    /** 将毫秒时长转换为秒、分钟、小时或天。 */
    fun formatMillis(durationMillis: Long): String {
        val seconds = max(0L, durationMillis) / 1_000L
        return when {
            seconds < 60L -> "${seconds}${R.string.str_seconds.string()}"
            seconds < 60L * 60L -> "${seconds / 60L}${R.string.str_minute.string()}"
            seconds < 24L * 60L * 60L -> "${seconds / 3_600L}${R.string.str_hour.string()}"
            else -> "${seconds / 86_400L}${R.string.str_day.string()}"
        }
    }

    /**
     * 将毫秒时长转换为秒、分钟、小时或天。
     * 小时和天保留一位小数。
     */
    fun formatMillisV2(durationMillis: Long): String {
        val seconds = max(0L, durationMillis) / 1_000L

        return when {
            seconds < 60L ->
                "${seconds}${R.string.str_seconds.string()}"

            seconds < 3_600L ->
                "${seconds / 60L}${R.string.str_minute.string()}"

            seconds < 86_400L ->
                "${formatDecimal(seconds / 3_600f)}${R.string.str_hour.string()}"

            else ->
                "${formatDecimal(seconds / 86_400f)}${R.string.str_day.string()}"
        }
    }

    private fun formatDecimal(value: Float): String {
        return if (value % 1f == 0f) {
            value.toInt().toString()
        } else {
            String.format(Locale.getDefault(), "%.1f", value)
        }
    }
}
