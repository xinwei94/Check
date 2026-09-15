package com.zn.libdatabase.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "target_info")
data class TargetInfoEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    val desc: String,

    val updateTime: Long,

    val typeId: Long,
)