package com.zn.check.target.bean

enum class PlanType(val value: Int) {

    DAY(1),
    WEEK(2),
    MONTH(3),
    YEAR(4);

    companion object {
        fun from(value: Int): PlanType {
            return entries.firstOrNull { it.value == value } ?: DAY
        }
    }
}