package com.zn.libdatabase.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Relation
import java.time.LocalDate

@Entity(
    tableName = "plan_day_task",
    // 联合主键
    primaryKeys = ["planDate", "taskId", "startTime"],
    // 外键: 保证plan_day_task中的planDate必须对应一条plan_day.date，taskId必须对应一条target_task.id
    foreignKeys = [
        ForeignKey(
            entity = PlanDayDataEntity::class,
            parentColumns = ["date"],
            childColumns = ["planDate"],
            onDelete = ForeignKey.CASCADE, //设置ON DELETE CASCADE，删除某一天或某个任务时，对应的每日任务安排也会自动删除
        ),
        ForeignKey(
            entity = TargetTaskDataEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    //索引: 为taskId建索引，让按任务查找plan_day_task更快
    indices = [androidx.room.Index("taskId")],
)
data class PlanDayTaskEntity(
    val planDate: LocalDate,
    val taskId: Long,

    // 该任务在这一天的实际开始时间和计划时长
    val startTime: Long,
    val duration: Long,

    val desc: String,

    val isCompleted: Boolean = false,
    val sortOrder: Int = 0,

    // 子任务(Json)
    val subtasks: String
)

data class PlanDayWithTasks(
    @Embedded
    val planDay: PlanDayDataEntity,
    @Relation(
        parentColumn = "date",
        entityColumn = "planDate",
    )
    val tasks: List<PlanDayTaskEntity>,
)