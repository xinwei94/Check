package com.zn.libdatabase.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "target_type")
data class TargetTypeEntity(

    @PrimaryKey
    val id: Long = 0,

    val name: String,

    val isSystem: Boolean
)