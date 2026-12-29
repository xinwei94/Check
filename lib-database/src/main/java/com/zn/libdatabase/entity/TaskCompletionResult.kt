package com.zn.libdatabase.entity

data class TaskCompletionResult(
    val taskId: Long,
    val name: String,
    val type: Int,
    val times: Int,

    // 今天之前已经完成的次数
    val completedCount: Int,

    // 本周目标完成次数
    val requiredCount: Int,

    // 今天及以后已经规划的次数
    val futurePlannedCount: Int
)