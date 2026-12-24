package com.zn.check.target.main.bean

import java.time.LocalDate
import java.util.Objects

sealed class CalendarItem {

    data class DayItem(
        val date: LocalDate?,
        val totalCount: Int = 0,
        val completedCount: Int = 0,
        val diffCount: Int? = null,
        val isSelected: Boolean = false
    ): CalendarItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                date,
                totalCount,
                completedCount,
                isSelected,
            )
        }
    }
}