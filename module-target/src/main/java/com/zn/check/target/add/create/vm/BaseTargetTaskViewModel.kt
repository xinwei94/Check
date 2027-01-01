package com.zn.check.target.add.create.vm

import androidx.lifecycle.MutableLiveData
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.utils.longToTime
import com.zn.check.target.utils.timeToLong
import com.zn.libcommont.log.Logging

abstract class BaseTargetTaskViewModel : BaseViewModel() {

    val startTime = MutableLiveData<Long>()

    fun updateStartTimeHour(hour: Int) {
        Logging.i { "hour: $hour" }
        val startTime = startTime.value ?: return
        val(oldHour, minute) = longToTime(startTime)
        if (hour == oldHour) return
        updateStartTime(timeToLong(hour, minute))
    }

    fun updateStartTimeMinute(minute: Int) {
        Logging.i { "minute: $minute" }
        val startTime = startTime.value ?: return
        val(hour, oldMinute) = longToTime(startTime)
        if (minute == oldMinute) return
        updateStartTime(timeToLong(hour, minute))
    }

    protected fun updateStartTime(time: Long) {
        Logging.i { "time: $time" }
        startTime.postValue(time)
    }
}