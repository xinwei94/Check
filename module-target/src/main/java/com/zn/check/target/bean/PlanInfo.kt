package com.zn.check.target.bean

import android.os.Parcelable
import kotlinx.android.parcel.IgnoredOnParcel
import kotlinx.android.parcel.Parcelize
import java.util.Objects

@Parcelize
data class PlanInfo(
    val id: Long = 0,
    val type: PlanType,
    val startTime: Long,
    val endTime: Long,
    val targetList: List<TargetInfo>,
): Parcelable {
    @IgnoredOnParcel
    val diffHash: Int by lazy {
        Objects.hash(
            id,
            type,
            startTime,
            endTime,
            targetList.map { it.diffHash }
        )
    }
}