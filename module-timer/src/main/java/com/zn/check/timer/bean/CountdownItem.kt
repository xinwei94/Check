package com.zn.check.timer.bean

sealed class CountdownItem {

    open val spanSize: Int = 1

    data class Normal(
        val info: CountdownInfo
    ): CountdownItem() {
        val diffHash: Int by lazy {
            info.diffHash
        }

        override val spanSize = 1
    }

    data class Middle(
        val info: CountdownInfo
    ): CountdownItem() {
        val diffHash: Int by lazy {
            info.diffHash
        }

        override val spanSize = 2
    }

    data class Large(
        val info: CountdownInfo
    ): CountdownItem() {
        val diffHash: Int by lazy {
            info.diffHash
        }

        override val spanSize = 3
    }
}

