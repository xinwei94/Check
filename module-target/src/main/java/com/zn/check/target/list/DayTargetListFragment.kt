package com.zn.check.target.list

import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.zn.check.base.dialog.show
import com.zn.check.target.list.base.BaseTargetListFragment
import com.zn.check.target.list.binder.PlanDayBinder
import com.zn.check.target.list.dialog.PlanAddDialog
import com.zn.check.target.list.vm.DayTargetListViewModel
import com.zn.check.target.list.vm.PlanAddViewModel
import com.zn.libcommont.log.Logging

class DayTargetListFragment: BaseTargetListFragment() {

    private val viewModel by viewModels<DayTargetListViewModel>()

    private val addViewModel by activityViewModels<PlanAddViewModel>()

    override fun initView() {
        super.initView()
        listAdapter.apply {
            register(PlanDayBinder(
                onItemAddClick = { planInfo ->
                    PlanAddDialog.newInstance(planInfo).show(childFragmentManager)
                },
                onItemTargetClick = { planItem, targetInfo ->
                    viewModel.handleTargetClick(planItem, targetInfo)
                }
            ))
        }
    }

    override fun initData() {
        super.initData()
        addViewModel.planInfoUpdate.observe(this) { planInfo ->
            Logging.i { "planInfoUpdate: $planInfo" }
            viewModel.updatePlanInfo(planInfo)
        }
    }

    override fun getListViewModel() = viewModel
}