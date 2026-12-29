package com.zn.check.target.utils

import com.zn.check.target.R
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.libcommont.ext.string

fun getDefaultTargetTask() = TargetTaskData(
    id = -999,
    name = R.string.target_task_deleted_name.string(),
    desc = R.string.target_task_deleted_desc.string(),
    iconId = 0,
    colorId = 0,
    type = TargetTaskType.ONCE,
    times = 0,
    startTime = 0,
    duration = 0,
    createTime = 0L,
    updateTime = 0L
)