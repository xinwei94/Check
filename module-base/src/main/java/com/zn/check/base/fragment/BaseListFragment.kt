package com.zn.check.base.fragment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.zn.check.base.R
import com.zn.check.base.databinding.BaseFragmentListBinding

abstract class BaseListFragment: BindingFragment<BaseFragmentListBinding>() {

    private var canLoadMore = true

    private var isLoadMoreing = false

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): BaseFragmentListBinding {
        return BaseFragmentListBinding.inflate(inflater, container, false)
    }

    override fun initView() {

        super.initView()
        binding.refreshLayout.setOnRefreshListener {
            onRefresh()
        }

        // 配置刷新指示器颜色（每转一圈换一种颜色）
        binding.refreshLayout.setColorSchemeResources(
            R.color.base_color_main,
            R.color.base_color_sub,
            R.color.base_color_gray
        )

        setScrollListener()
    }

    protected fun startRefreshing() {
        binding.refreshLayout.isRefreshing = true
        onRefresh()
    }

    protected fun stopRefreshing() {
        binding.refreshLayout.isRefreshing = false
    }

    protected fun setCanLoadMore(loadMore: Boolean) {
        canLoadMore = loadMore
    }

    protected fun stopLoadMore() {
        isLoadMoreing = false
    }

    abstract fun onRefresh()

    abstract fun onLoadMore()

    private fun setScrollListener() {
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (canLoadMore.not()
                    || isLoadMoreing
                    || binding.refreshLayout.isRefreshing) {
                    return
                }
                if (checkScrollBottom(recyclerView)) {
                    isLoadMoreing = true
                    onLoadMore()
                }
            }
        })
    }

    /**
     * 检查是否滚动到底部
     */
    open fun checkScrollBottom(recyclerView: RecyclerView): Boolean {
        val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return false
        val totalItemCount = layoutManager.itemCount
        val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()
        return (lastVisibleItemPosition == totalItemCount - 1)
    }
}