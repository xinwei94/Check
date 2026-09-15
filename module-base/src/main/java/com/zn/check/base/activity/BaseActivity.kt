package com.zn.check.base.activity

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsetsController
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

open class BaseActivity: AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setImmersiveStatusBar(isStatusBarDark())
    }

    protected fun isActivityDestroyed(): Boolean {
        return isFinishing || isDestroyed
    }

    /**
     * 状态栏文字颜色（深色/浅色）
     */
    open fun isStatusBarDark(): Boolean = true

    @ColorRes
    open fun getStatusBarColorRes(): Int {
        return android.R.color.transparent
    }

    // 设置沉浸式状态栏
    private fun setImmersiveStatusBar(darkIcons: Boolean) {
        val window = window

        // 设置状态栏透明
        window.statusBarColor = ContextCompat.getColor(this, getStatusBarColorRes())

        // 内容延伸到状态栏
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

        // 对于Android 6.0+设备，设置状态栏文字颜色
        var flags = window.decorView.systemUiVisibility
        flags = if (darkIcons) {
            flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        } else {
            flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        }
        window.decorView.systemUiVisibility = flags

        // 对于Android 11+设备，使用新的API
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val controller = window.insetsController
            controller?.setSystemBarsAppearance(
                if (darkIcons) WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS else 0,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
        }
    }

    protected fun startActivity(className: String, bundle: Bundle? = null) {
        try {
            val clazz = Class.forName(className)
            val intent = Intent(this, clazz)
            bundle?.let {
                intent.putExtras(it)
            }
            startActivity(intent)
        } catch (e: ClassNotFoundException) {
            e.printStackTrace()
            Toast.makeText(this, "not found${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    protected fun startActivityForResult(
        className: String,
        requestCode: Int,
        bundle: Bundle? = null) {
        try {
            val clazz = Class.forName(className)
            val intent = Intent(this, clazz)
            bundle?.let {
                intent.putExtras(it)
            }
            startActivityForResult(intent, requestCode)
        } catch (e: ClassNotFoundException) {
            e.printStackTrace()
            Toast.makeText(this, "not found${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}