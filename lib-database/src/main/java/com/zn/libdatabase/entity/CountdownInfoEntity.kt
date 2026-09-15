package com.zn.libdatabase.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "countdown_info")
data class CountdownInfoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /**
     * 内容
     */
    val text: String,

    /**
     * 创建时间
     */
    val createTime: Long,

    /**
     * 截止时间
     */
    val deadline: Long,

    /**
     * 展示样式
     */
    val style: Int,
)