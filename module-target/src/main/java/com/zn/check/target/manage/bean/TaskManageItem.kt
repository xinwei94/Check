package com.zn.check.target.manage.bean

import com.zn.check.target.add.bean.TargetTaskData
import java.util.Objects

sealed class TaskManageItem {

    data class TaskSmallItem(
        val data: TargetTaskData
    ): TaskManageItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                data.diffHash,
            )
        }
    }

    data class TaskLargeItem(
        val data: TargetTaskData
    ): TaskManageItem() {

        val diffHash: Int by lazy {
            Objects.hash(
                data.diffHash,
            )
        }
    }
}