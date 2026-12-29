package com.zn.check.target.add.bean

import com.zn.libdatabase.entity.TargetTaskDataEntity

fun TargetTaskData.toTargetTaskDataEntity(): TargetTaskDataEntity {
    return TargetTaskDataEntity(
        id = id,
        name = name,
        desc = desc,
        iconId = iconId,
        colorId = colorId,
        type = type.typeId,
        times = times,
        startTime = startTime,
        duration = duration,
        createTime = createTime,
        updateTime = updateTime,
    )
}

fun TargetTaskDataEntity.toTargetTaskData(): TargetTaskData {
    return TargetTaskData(
        id = id,
        name = name,
        desc = desc,
        iconId = iconId,
        colorId = colorId,
        type = TargetTaskType.from(type) ?: TargetTaskType.ONCE,
        times = times,
        startTime = startTime,
        duration = duration,
        createTime = createTime,
        updateTime = updateTime,
    )
}