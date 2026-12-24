package com.zn.check.target.add.bean

import java.time.LocalDate

data class PlanDayData(

    val date: LocalDate,

    val tasks: List<PlanDayTaskData>
)
