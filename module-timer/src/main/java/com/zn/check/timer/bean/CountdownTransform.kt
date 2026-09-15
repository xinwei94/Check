package com.zn.check.timer.bean

import com.zn.libdatabase.entity.CountdownInfoEntity

fun CountdownInfoEntity.toCountdownInfo(): CountdownInfo {
    return CountdownInfo(
        id = id,
        text = text,
        createTime = createTime,
        deadline = deadline,
        style = style
    )
}

fun CountdownInfo.toCountdownInfoEntity(): CountdownInfoEntity {
    return CountdownInfoEntity(
        id = id,
        text = text,
        createTime = createTime,
        deadline = deadline,
        style = style
    )
}

fun CountdownInfo.toCountdownItem(): CountdownItem {
    return when(style) {
        CountdownStyle.NORMAL -> CountdownItem.Normal(this)
        CountdownStyle.MIDDLE -> CountdownItem.Middle(this)
        CountdownStyle.LARGE -> CountdownItem.Large(this)
        else -> CountdownItem.Normal(this)
    }
}