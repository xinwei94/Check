package com.zn.check.target.add.create.vm

import androidx.lifecycle.MutableLiveData
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.add.bean.TargetTaskType

class TargetTypeViewModel : BaseViewModel() {

    companion object {

        const val TIMES_RANGE_MIN = 1
        const val TIMES_RANGE_MAX = 99

        const val TIMES_DEFAULT = TIMES_RANGE_MIN
    }

    val infoList = MutableLiveData<List<TargetTaskType>>()

    var selectedType = MutableLiveData<TargetTaskType>()

    val times = MutableLiveData<Int?>()

    fun queryTypes() {
        infoList.postValue(TargetTaskType.allTypes())
    }

    fun setSelectedType(type: TargetTaskType) {
        selectedType.postValue(type)
    }

    fun getSelectedType(): TargetTaskType {
        return selectedType.value ?: TargetTaskType.ONCE
    }

    fun getSelectedTypeId(): Int {
        return getSelectedType().typeId
    }

    fun getSelectedTypeName(): String {
        return TargetTaskType.getTypeStr(selectedType.value ?: TargetTaskType.ONCE)
    }

    fun setTimes(times: Int?) {
        this.times.postValue(times)
    }

    fun getSelectedTimes(): Int {
        return times.value ?: TIMES_DEFAULT
    }
}