package com.zn.libpet.view

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import app.rive.runtime.kotlin.RiveAnimationView
import app.rive.runtime.kotlin.core.Fit

/**
 * 提供统一的动画控制接口，内部不暴露 RiveAnimationView
 */
class PetView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val riveView: RiveAnimationView

    init {
        riveView = RiveAnimationView(context).apply {
            setRiveResource(
                resId = com.zn.libpet.R.raw.vehicles,
                fit = Fit.CONTAIN,
                autoplay = true
            )
        }

        addView(
            riveView,
            LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        )
    }

    /**
     * 播放
     */
    fun play() {
        riveView.play()
    }

    /**
     * 暂停
     */
    fun pause() {
        riveView.pause()
    }

    /**
     * 停止
     */
    fun stop() {
        riveView.stop()
    }

    /**
     * 重新播放
     */
    fun replay() {
        riveView.stop()
        riveView.setRiveResource(
            resId = com.zn.libpet.R.raw.vehicles,
            fit = Fit.CONTAIN,
            autoplay = true
        )
    }
}