package com.zn.check.target.bean

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class TargetTypeInfo(
    val id: Long,
    val name: String,
    val isSystem: Boolean,
): Parcelable