package com.zn.check.base.utlis

import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

object JsonUtil {

    val json = Json {
        /**
         * 配置
         * ignoreUnknownKeys    忽略 JSON 中不存在于数据类的字段
         * encodeDefaults       序列化时保留默认值
         * prettyPrint          是否格式化 JSON，方便阅读
         * isLenient            允许解析部分非标准 JSON 格式
         * coerceInputValues	对部分无效输入使用默认值
         */
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    // 对象转 JSON String
    inline fun <reified T> toJson(data: T): String {
        return json.encodeToString(data)
    }

    // JSON String 转对象
    inline fun <reified T> fromJson(jsonString: String): T {
        return json.decodeFromString(jsonString)
    }

    inline fun <reified T> fromJsonList(jsonString: String?): List<T> {
        if (jsonString.isNullOrBlank()) return emptyList()
        return json.decodeFromString(jsonString)
    }
}