package com.zn.libcommont.ext

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * 平滑滚动到指定位置
 */
fun RecyclerView.smoothScrollTo(position: Int) {
    if (position in 0 until (adapter?.itemCount ?: 0)) {
        smoothScrollToPosition(position)
    }
}

/**
 * 立即滚动到指定位置
 */
fun RecyclerView.scrollTo(position: Int) {
    if (position in 0 until (adapter?.itemCount ?: 0)) {
        scrollToPosition(position)
    }
}

/**
 * 滚动到指定位置并设置偏移量
 */
fun RecyclerView.scrollToWithOffset(
    position: Int,
    offset: Int = 0
) {
    if (position !in 0 until (adapter?.itemCount ?: 0)) return

    (layoutManager as? LinearLayoutManager)?.scrollToPositionWithOffset(position, offset)
}