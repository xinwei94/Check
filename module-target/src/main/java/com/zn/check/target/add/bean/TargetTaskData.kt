package com.zn.check.target.add.bean

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import kotlinx.parcelize.IgnoredOnParcel
import java.util.Objects

@Parcelize
data class TargetTaskData(

    /**
     * id
     */
    val id: Long = 0,

    /**
     * 名称
     */
    val name: String,
    /**
     * 备注
     */
    val desc: String,

    /**
     * 图标id
     */
    val iconId: Int,
    /**
     * 颜色id
     */
    val colorId: Int,

    /**
     * 目标任务类型（单次、每天/周/月/季度/年）
     */
    val type: TargetTaskType,
    /**
     * 次数（如:每天5次）
     */
    val times: Int,

    /**
     * 默认开始时间
     */
    val startTime: Long,
    /**
     * 默认耗时
     */
    val duration: Long,

    /**
     * 创建时间
     */
    val createTime: Long,

    /**
     * 更新时间
     */
    val updateTime: Long,

): Parcelable {

    @IgnoredOnParcel
    val diffHash: Int by lazy {
        Objects.hash(
            id,
            name,
            desc,
            iconId,
            colorId,
            type,
            times,
            startTime,
            duration,
            createTime,
            updateTime,
        )
    }
}
