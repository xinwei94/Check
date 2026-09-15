package com.zn.check.target.list.base

import androidx.lifecycle.MutableLiveData
import com.zn.check.target.list.bean.DayPlanItem
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.bean.PlanInfo
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.list.bean.PlanItem

abstract class BaseTargetListViewModel : BaseViewModel() {

    val infoList = MutableLiveData<List<PlanItem>>()

    abstract fun loadData()

    abstract fun loadMore()

}