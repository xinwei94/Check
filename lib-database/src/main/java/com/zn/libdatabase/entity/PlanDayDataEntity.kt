package com.zn.libdatabase.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "plan_day")
data class PlanDayDataEntity(
    @PrimaryKey
    val date: LocalDate,
)


