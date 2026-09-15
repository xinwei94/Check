package com.zn.check.target.bean

import com.zn.libdatabase.entity.PlanInfoEntity

fun PlanInfoEntity.toPlanInfo(toTargetList: (List<Long>, List<Long>) -> List<TargetInfo>): PlanInfo {
    return PlanInfo(
        id = id,
        type = PlanType.from(type),
        startTime = startTime,
        endTime = endTime,
        targetList = toTargetList(targetIds, finishIds)
    )
}

fun PlanInfo.toPlanInfoEntity(): PlanInfoEntity {
    return PlanInfoEntity(
        id = id,
        type = type.value,
        startTime = startTime,
        endTime = endTime,
        targetIds = targetList.map { it.id },
        finishIds = targetList.filter { it.isFinish }.map { it.id }
    )
}