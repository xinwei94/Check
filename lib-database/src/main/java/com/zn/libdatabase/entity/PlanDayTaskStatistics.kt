package com.zn.libdatabase.entity

import java.time.LocalDate

/**
 * 统计每天任务完成情况
 */
data class PlanDayTaskStatistics(
    val planDate: LocalDate,
    val totalCount: Int,
    val completedCount: Int
)