package com.zn.libcommont.sp

import android.content.Context
import android.content.SharedPreferences
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

abstract class BaseSharedPreferences(context: Context) {
    // 获取子类指定的文件名
    abstract val spFileName: String

    // 使用 Application Context 避免内存泄漏
    private val sharedPreferences: SharedPreferences by lazy {
        context.applicationContext.getSharedPreferences(spFileName, Context.MODE_PRIVATE)
    }

    // 清除当前模块所有数据
    fun clear() = sharedPreferences.edit().clear().apply()

    // 删除指定键
    fun remove(key: String) = sharedPreferences.edit().remove(key).apply()

    // 字符串类型委托
    protected fun stringPref(key: String? = null, default: String = "") =
        SpDelegate({ prefs, k, def -> prefs.getString(k, def) ?: def },
            { editor, k, v -> editor.putString(k, v) },
            default, key)

    // 整型类型委托
    protected fun intPref(key: String? = null, default: Int = 0) =
        SpDelegate(SharedPreferences::getInt, SharedPreferences.Editor::putInt, default, key)

    // 布尔类型委托
    protected fun booleanPref(key: String? = null, default: Boolean = false) =
        SpDelegate(SharedPreferences::getBoolean, SharedPreferences.Editor::putBoolean, default, key)

    // 长整型类型委托
    protected fun longPref(key: String? = null, default: Long = 0L) =
        SpDelegate(SharedPreferences::getLong, SharedPreferences.Editor::putLong, default, key)

    // 浮点型类型委托
    protected fun floatPref(key: String? = null, default: Float = 0f) =
        SpDelegate(SharedPreferences::getFloat, SharedPreferences.Editor::putFloat, default, key)

    // 字符串集合类型委托
    protected fun stringSetPref(key: String? = null, default: Set<String> = emptySet()) =
        SpDelegate(
            { prefs, k, def -> prefs.getStringSet(k, def) ?: def },
            { editor, k, v -> editor.putStringSet(k, v) },
            default, key
        )

    // 属性委托实现类
    inner class SpDelegate<T>(
        private val getter: (SharedPreferences, String, T) -> T,
        private val setter: (SharedPreferences.Editor, String, T) -> SharedPreferences.Editor,
        private val defaultValue: T,
        private val customKey: String? = null
    ) : ReadWriteProperty<Any, T> {

        override fun getValue(thisRef: Any, property: KProperty<*>): T {
            val key = customKey ?: property.name
            return getter(sharedPreferences, key, defaultValue)
        }

        override fun setValue(thisRef: Any, property: KProperty<*>, value: T) {
            val key = customKey ?: property.name
            sharedPreferences.edit().apply { setter(this, key, value) }.apply()
        }
    }
}