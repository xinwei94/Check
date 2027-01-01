package com.zn.check.target.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AccelerateInterpolator
import android.view.animation.OvershootInterpolator
import com.zn.check.target.R

/**
 * 呼吸动画：循环放大缩小
 *
 * 轻微呼吸: minScale = 1f，maxScale = 1.08f，duration = 900ms
 * 明显引导: minScale = 1f，maxScale = 1.15f，duration = 700ms
 * 缓慢呼吸: minScale = 1f，maxScale = 1.06f，duration = 1200ms
 */
fun View.startBreathingAnim(
    minScale: Float = 1f,
    maxScale: Float = 1.08f,
    duration: Long = 900L
) {
    if (getTag(R.id.target_tag_breathing_anim) != null) return

    val scaleX = ObjectAnimator.ofFloat(
        this, View.SCALE_X, minScale, maxScale
    )

    val scaleY = ObjectAnimator.ofFloat(
        this, View.SCALE_Y, minScale, maxScale
    )

    listOf(scaleX, scaleY).forEach {
        it.duration = duration
        it.interpolator = AccelerateDecelerateInterpolator()
        it.repeatCount = ValueAnimator.INFINITE
        it.repeatMode = ValueAnimator.REVERSE
    }

    AnimatorSet().apply {
        playTogether(scaleX, scaleY)

        addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationCancel(animation: Animator) {
                setTag(R.id.target_tag_breathing_anim, null)
            }

            override fun onAnimationEnd(animation: Animator) {
                setTag(R.id.target_tag_breathing_anim, null)
            }
        })

        setTag(R.id.target_tag_breathing_anim, this)
        start()
    }
}

/**
 * 停止呼吸动画
 */
fun View.stopBreathingAnim() {
    val animator = getTag(R.id.target_tag_breathing_anim) as? Animator
    animator?.cancel()
    setTag(R.id.target_tag_breathing_anim, null)
    scaleX = 1f
    scaleY = 1f
}


/**
 * 向上蹦出，然后逐渐消失的效果（+1动画）
 */
fun View.startFloatOutAnim(
    distance: Float = 40f,
    duration: Long = 900L,
    onEnd: (() -> Unit)? = null
) {
    animate().cancel()

    translationY = 0f
    scaleX = 0.7f
    scaleY = 0.7f
    alpha = 1f
    visibility = View.VISIBLE

    animate()
        .translationY(-distance * 0.3f)
        .scaleX(1.2f)
        .scaleY(1.2f)
        .setDuration(200L)
        .setInterpolator(OvershootInterpolator(1.5f))
        .withEndAction {
            animate()
                .translationY(-distance)
                .scaleX(1f)
                .scaleY(1f)
                .alpha(0f)
                .setDuration(duration - 200L)
                .setInterpolator(AccelerateInterpolator())
                .withEndAction {
                    visibility = View.GONE
                    translationY = 0f
                    scaleX = 1f
                    scaleY = 1f
                    alpha = 1f
                    onEnd?.invoke()
                }
                .start()
        }
        .start()
}