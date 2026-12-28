package com.zn.check.target.add.bean

import kotlinx.serialization.Serializable
import java.util.Objects

/**
 * 子任务
 */
@Serializable
data class SubtaskData(

    /**
     * 内容
     */
    val content: String,

    /**
     * 是否完成
     */
    val isCompleted: Boolean = false
) {

    val diffHash: Int by lazy {
        Objects.hash(
            content, isCompleted
        )
    }
}