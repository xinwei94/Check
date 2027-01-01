package com.zn.check.target.add.bean

import com.zn.check.target.R
import com.zn.libcommont.ext.string

/**
 * 目标任务类型
 */
enum class TargetTaskType(val typeId: Int) {

    /**
     * 仅一次
     */
    ONCE(1),

    /**
     * 每天
     */
    DAY(2),

    /**
     * 每周
     */
    WEEK(3),

    /**
     * 工作日
     */
    WEEKDAY(4),

    /**
     * 周末
     */
    WEEKEND(5),

    /**
     * 每月
     */
    MONTH(6),

    /**
     * 每季度
     */
    QUARTER(7),

    /**
     * 每年
     */
    YEAR(8);

    companion object {

        fun from(value: Int): TargetTaskType? {
            return entries.firstOrNull { it.typeId == value }
        }

        fun allTypes(): List<TargetTaskType> {
            return entries
        }

        fun getTypeStr(type: TargetTaskType): String {
            return when (type) {
                ONCE -> R.string.target_type_once
                DAY -> R.string.target_type_day
                WEEK -> R.string.target_type_week
                WEEKDAY -> R.string.target_type_weekday
                WEEKEND -> R.string.target_type_weekend
                MONTH -> R.string.target_type_month
                QUARTER -> R.string.target_type_quarter
                YEAR -> R.string.target_type_year
            }.string()
        }
    }
}