package com.zn.libdatabase.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plan_info")
data class PlanInfoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val type: Int,

    val startTime: Long,

    val endTime: Long,

    val targetIds: List<Long>,

    val finishIds: List<Long>,
)