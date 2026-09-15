package com.zn.libdatabase.converter

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

/**
 * 数据类型转换
 */
class AppConverters {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @TypeConverter
    fun fromLongList(list: List<Long>): String {
        return json.encodeToString(list)
    }

    @TypeConverter
    fun toLongList(json: String): List<Long> {
        return this.json.decodeFromString(json)
    }
}