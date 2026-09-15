package com.zn.check.target.list.bean

import com.zn.check.target.bean.TargetInfo
import java.util.Objects

sealed class SinglePlanItem {

}

data class NormalSinglePlanItem(
    val info: TargetInfo
): SinglePlanItem() {
    val diffHash: Int by lazy {
        info.diffHash
    }
}

data object AddPlanItem : SinglePlanItem()