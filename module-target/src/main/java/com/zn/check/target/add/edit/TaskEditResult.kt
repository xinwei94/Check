package com.zn.check.target.add.edit

data class TaskEditResult(

    val startTime: Long?,

    val duration: Long?,

    val description: String?,

    val  subtasks: List<String>?
)