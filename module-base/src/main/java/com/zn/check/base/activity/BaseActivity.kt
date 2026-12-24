package com.zn.check.base.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.view.View

open class BaseActivity: AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setImmersiveStatusBar(
            color = ContextCompat.getColor(this, getStatusBarColorRes()),
            darkIcons = isStatusBarDark()
        )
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

    /**
     * 动态设置状态栏颜色和图标明暗。color 使用 ColorInt，例如 Color.WHITE。
     * darkIcons=true 表示深色状态栏图标，适用于浅色背景。
     */
    protected fun updateStatusBarColor(color: Int, darkIcons: Boolean = isStatusBarDark()) {
        setImmersiveStatusBar(color, darkIcons)
    }

    /** 使用颜色资源动态更新状态栏。 */
    protected fun updateStatusBarColorRes(
        @ColorRes colorRes: Int,
        darkIcons: Boolean = isStatusBarDark()
    ) {
        updateStatusBarColor(ContextCompat.getColor(this, colorRes), darkIcons)
    }

    // 设置沉浸式状态栏
    private fun setImmersiveStatusBar(color: Int, darkIcons: Boolean) {
        val window = window
        window.statusBarColor = color
        // Preserve the existing immersive layout behavior without changing
        // how the app content is fitted around the bottom system bar.
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = darkIcons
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
