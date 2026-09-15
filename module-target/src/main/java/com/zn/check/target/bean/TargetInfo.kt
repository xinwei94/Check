package com.zn.check.target.bean

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import kotlinx.parcelize.IgnoredOnParcel
import java.util.Objects

@Parcelize
data class TargetInfo(
    val id: Long,
    val name: String,
    val desc: String,
    val updateTime: Long,
    val typeInfo: TargetTypeInfo,
    val isFinish: Boolean = false,
): Parcelable {
    @IgnoredOnParcel
    val diffHash: Int by lazy {
        Objects.hash(id, name, desc, updateTime, typeInfo.id, isFinish)
    }
}