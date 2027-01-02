package com.zn.libpet.controller

import com.zn.libpet.model.PetAction
import com.zn.libpet.view.PetView

/**
 * 动画控制
 */
class PetController(
    private val petView: PetView
) {

    fun play() {
        petView.play()
    }

    fun pause() {
        petView.pause()
    }

    fun stop() {
        petView.stop()
    }

    fun replay() {
        petView.replay()
    }

    fun playAction(action: PetAction) {
        // 后续映射到 Rive 动画或状态机
    }
}