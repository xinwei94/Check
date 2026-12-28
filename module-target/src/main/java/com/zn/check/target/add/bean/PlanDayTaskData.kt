package com.zn.check.target.add.bean

data class PlanDayTaskData(

    /**
     * 该任务在这一天的实际开始时间、计划时长和描述
     */
    val startTime: Long,

    val duration: Long,

    val desc: String,

    /**
     * 任务
     */
    val task: TargetTaskData,

    /**
     * 是否完成
     */
    val isCompleted: Boolean = false,

    /**
     * 显示顺序
     */
    val sortOrder: Int = 0,

    /**
     * 子任务
     */
    val subtasks: List<SubtaskData>? = null,
)