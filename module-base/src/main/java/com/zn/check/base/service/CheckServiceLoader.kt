package com.zn.check.base.service

import java.util.ServiceLoader
import java.util.concurrent.ConcurrentHashMap

object CheckServiceLoader {

    private val serviceCache = ConcurrentHashMap<Class<*>, Any>()

    fun <S> load(service: Class<S>): S? {
        val cache = serviceCache[service] as? S
        if (null != cache) {
            return cache
        }
        val obj = loadSingle(service)
        if (null != obj) {
            serviceCache[service] = obj
        }
        return obj
    }

    /**
     * 取第一个实现
     */
    fun <S> loadSingle(service: Class<S>?): S? {
        val loader = ServiceLoader.load(service)
        val iterator = loader.iterator()
        if (iterator.hasNext()) {
            return iterator.next()
        }
        return null
    }
}