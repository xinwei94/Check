package com.zn.check.target.edit

import com.zn.check.target.bean.TargetTypeIds
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.bean.toTargetTypeInfo
import com.zn.libcommont.ext.color
import com.zn.libdatabase.entity.TargetTypeEntity

object TargetTypeHelper {

    private val systemList = listOf(
        TargetTypeEntity(TargetTypeIds.TODO, "Todo", true),
        TargetTypeEntity(TargetTypeIds.DAY, "Day", true),
        TargetTypeEntity(TargetTypeIds.WEEK, "Week", true),
        TargetTypeEntity(TargetTypeIds.MONTH, "Month", true),
        TargetTypeEntity(TargetTypeIds.YEAR, "Year", true),
    )

    private val systemColorRes = listOf(
        com.zn.check.base.R.color.base_color_sub,
        com.zn.check.base.R.color.rosybrown,
        com.zn.check.base.R.color.salmon,
        com.zn.check.base.R.color.powderblue,
        com.zn.check.base.R.color.green
    )

    private val userColorRes = listOf(
        com.zn.check.base.R.color.gold,
        com.zn.check.base.R.color.greenyellow,
        com.zn.check.base.R.color.mediumslateblue,
        com.zn.check.base.R.color.springgreen,
        com.zn.check.base.R.color.darkmagenta
    )

    fun getTypeColor(typeInfo: TargetTypeInfo): Int {
        val resId = if (typeInfo.isSystem) {
            systemColorRes.getOrNull((typeInfo.id % systemColorRes.size).toInt())
        } else {
            userColorRes.getOrNull((typeInfo.id % userColorRes.size).toInt())
        } ?: com.zn.check.base.R.color.gold
        return resId.color()
    }

    fun getSystemList() = systemList.toList()

    fun getDefaultSystemType(): TargetTypeInfo {
        return (systemList.getOrNull(0) ?: TargetTypeEntity(TargetTypeIds.TODO, "Todo", true)).toTargetTypeInfo()
    }
}