package com.zn.check.target.main.bean

import com.zn.check.target.add.bean.PlanDayTaskData
import java.time.LocalDate
import java.util.Objects

sealed class TargetMainPlanItem {

    /**
     * 任务条目
     */
    data class NormalPlanTaskItem(
        val date: LocalDate,
        val data: PlanDayTaskData,
        val progress: Float, //时间进度(0:未到开始时间; 1:已超时; 0~1:任务中进度，随当前时间变化)
        val isExpandSubtask: Boolean = false, //是否展开显示子任务
    ): TargetMainPlanItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                data.startTime,
                data.duration,
                data.desc,
                data.isCompleted,
                data.task.id,
                data.task.name,
                data.task.desc,
                data.task.iconId,
                data.task.colorId,
                data.subtasks,
                progress,
                isExpandSubtask,
            )
        }
    }

    /**
     * 占位条目
     */
    data class PlaceholderItem(
        val text: String
    ): TargetMainPlanItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                text,
            )
        }
    }

}