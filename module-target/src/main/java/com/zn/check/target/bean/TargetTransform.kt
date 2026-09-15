package com.zn.check.target.bean

import com.zn.libdatabase.entity.TargetInfoEntity
import com.zn.libdatabase.entity.TargetTypeEntity

fun TargetTypeEntity.toTargetTypeInfo(): TargetTypeInfo {
    return TargetTypeInfo(
        id = id,
        name = name,
        isSystem = isSystem
    )
}

fun TargetTypeInfo.toTargetTypeEntity(): TargetTypeEntity {
    return TargetTypeEntity(
        id = id,
        name = name,
        isSystem = isSystem
    )
}


fun TargetInfoEntity.toTargetInfo(
    typeInfo: TargetTypeInfo,
    isFinish: Boolean = false
): TargetInfo {
    return TargetInfo(
        id = id,
        name = name,
        desc = desc,
        updateTime = updateTime,
        typeInfo = typeInfo,
        isFinish = isFinish,
    )
}

fun TargetInfo.toTargetInfo(): TargetInfoEntity {
    return TargetInfoEntity(
        id = id,
        name = name,
        desc = desc,
        updateTime = updateTime,
        typeId = typeInfo.id
    )
}