package com.zn.check.target.add.bean

import com.zn.check.base.utlis.JsonUtil
import com.zn.libdatabase.entity.PlanDayDataEntity
import com.zn.libdatabase.entity.PlanDayTaskEntity
import com.zn.libdatabase.entity.PlanDayWithTasks
import java.time.LocalDate

fun PlanDayData.toPlanDayDataEntity(): PlanDayDataEntity {
    return PlanDayDataEntity(
        date = date,
    )
}

fun PlanDayWithTasks.toPlanDayData(toTask: ((Long) -> TargetTaskData)): PlanDayData {
    return PlanDayData(
        date = planDay.date,
        tasks = tasks.map { it.toPlanDayTaskData(toTask) },
    )
}

fun PlanDayTaskEntity.toPlanDayTaskData(toTask: ((Long) -> TargetTaskData)): PlanDayTaskData {
    return PlanDayTaskData(
        startTime = startTime,
        duration = duration,
        desc = desc,
        isCompleted = isCompleted,
        sortOrder = sortOrder,
        task = toTask(taskId),
        subtasks = subtasks.toSubtaskDataList()
    )
}

fun PlanDayTaskData.toPlanDayTaskEntity(planDate: LocalDate): PlanDayTaskEntity {
    return PlanDayTaskEntity(
        planDate = planDate,
        taskId = task.id,
        startTime = startTime,
        duration = duration,
        desc = desc,
        isCompleted = isCompleted,
        sortOrder = sortOrder,
        subtasks = subtasks?.toJson() ?: ""
    )
}

fun List<SubtaskData>.toJson(): String {
    return JsonUtil.toJson(this)
}

fun String.toSubtaskDataList(): List<SubtaskData> {
    return JsonUtil.fromJsonList(this)
}