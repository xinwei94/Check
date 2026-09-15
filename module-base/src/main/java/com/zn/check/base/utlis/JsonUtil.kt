package com.zn.check.base.utlis

import kotlinx.serialization.json.Json

object JsonUtil {

    val json = Json {
        /**
         * ignoreUnknownKeys 忽略 JSON 中多余字段
         * encodeDefaults	是否序列化默认值
         * prettyPrint	是否格式化输出
         * isLenient	宽松解析
         */
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
}