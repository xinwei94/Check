package com.zn.check.timer.bean

import android.os.Parcelable
import kotlinx.android.parcel.IgnoredOnParcel
import kotlinx.android.parcel.Parcelize
import java.util.Objects

@Parcelize
data class CountdownInfo(
    val id: Long = 0L,
    val text: String,
    val createTime: Long,
    val deadline: Long,
    val style: Int = CountdownStyle.NORMAL,
): Parcelable {

    @IgnoredOnParcel
    val diffHash: Int by lazy {
        Objects.hash(id, text, createTime, deadline, style)
    }
}
