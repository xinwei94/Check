package com.zn.check.target.list.bean

import com.zn.check.target.bean.PlanInfo
import com.zn.check.target.bean.TargetInfo
import java.util.Objects

sealed class PlanItem {
    //abstract val type: Int
}

data class DayPlanItem(
    val info: PlanInfo,
    val isFuture: Boolean = false
): PlanItem() {
    val diffHash: Int by lazy {
        info.diffHash
    }
}

