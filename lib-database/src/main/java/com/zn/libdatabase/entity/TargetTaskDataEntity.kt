package com.zn.libdatabase.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "target_task",
    indices = [Index(value = ["name"], unique = true)], //name不可重复，为name添加唯一索引即可
)
data class TargetTaskDataEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    val desc: String,

    val iconId: Int,

    val colorId: Int,

    // 类型（单次、每天/周/月/季度/年）
    val type: Int,

    // 次数（如:每天5次）
    val times: Int,

    // 默认开始时间（仅用于新建每日安排时预填，每天实际使用的开始时间放在 PlanDayTaskEntity.startTime）
    val startTime: Long,

    // 默认耗时（实际耗时放在 PlanDayTaskEntity.duration）
    val duration: Long,

    // 创建时间
    val createTime: Long,

    // 更新时间
    val updateTime: Long,
)

