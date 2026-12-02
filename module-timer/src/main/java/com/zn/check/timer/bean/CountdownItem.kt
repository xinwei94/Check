package com.zn.check.timer.bean

sealed class CountdownItem {

    abstract val info: CountdownInfo

    open val spanSize: Int = 1

    val diffHash: Int
        get() = info.diffHash

    data class Normal(
        override val info: CountdownInfo
    ) : CountdownItem() {
        override val spanSize = 1
    }

    data class Middle(
        override val info: CountdownInfo
    ) : CountdownItem() {
        override val spanSize = 2
    }

    data class Large(
        override val info: CountdownInfo
    ) : CountdownItem() {
        override val spanSize = 3
    }
}

