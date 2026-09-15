package com.zn.check.target.list.base

import androidx.recyclerview.widget.LinearLayoutManager
import com.zn.check.base.fragment.BaseListFragment
import com.zn.check.base.widget.DiffMultiTypeAdapter
import com.zn.check.target.list.binder.PlanDayBinder
import com.zn.libcommont.log.Logging

abstract class BaseTargetListFragment: BaseListFragment() {

    private var isFirstLoad = true

    protected val listAdapter = DiffMultiTypeAdapter(PlanItemDiffCallback())

    override fun initView() {
        super.initView()
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = listAdapter
        }
    }

    override fun initData() {
        super.initData()
        getListViewModel().infoList.observe(this) { items ->
            Logging.i { "infoList ${items.size}" }
            listAdapter.submitList(items) {
                // 更新完成回调
                //if (items.isEmpty()) showEmptyView() else hideEmptyView()
            }
            stopRefreshing()
            stopLoadMore()
        }
    }

    override fun onResume() {
        super.onResume()
        Logging.i { "" }
        if (isVisible && isFirstLoad) {
            startRefreshing()
            isFirstLoad = false
        }
    }

    override fun onRefresh() {
        Logging.i { "" }
        getListViewModel().loadData()
    }

    override fun onLoadMore() {
        Logging.i { "" }
        getListViewModel().loadMore()
    }

    abstract fun getListViewModel(): BaseTargetListViewModel
}