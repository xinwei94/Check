package com.zn.check.timer.widget

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GridSpacingItemDecoration(
    private val spacing: Int,
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {

        val position =
            parent.getChildAdapterPosition(view)

        val lm =
            parent.layoutManager as? GridLayoutManager
                ?: return

        val spanCount = lm.spanCount
        val lookup = lm.spanSizeLookup

        val spanSize =
            lookup.getSpanSize(position)

        val spanIndex =
            lookup.getSpanIndex(
                position,
                spanCount
            )


        outRect.left =
            spacing -
                    spanIndex * spacing / spanCount

        outRect.right =
            (spanIndex + spanSize) *
                    spacing / spanCount

        outRect.top = spacing / 2
        outRect.bottom = spacing / 2
    }
}