package com.zn.check.target.add.edit

import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.utils.longToTime
import com.zn.check.target.utils.timeToLong
import com.zn.libcommont.log.Logging

class PlanTaskEditViewModel : BaseViewModel() {

    // 初始时间
    val startTime = MutableLiveData<Long>()

    // 编辑后的时间
    val updateStartTime = MutableLiveData<Long>()

    // 初始时长(毫秒)
    val duration = MutableLiveData<Long>()

    // 编辑后的时长(小时)
    val updateDuration = MutableLiveData<Double>()

    // 时长范围(小时)
    val durationRange = MediatorLiveData<Double>()

    // 初始子任务
    val subtasks = MutableLiveData<List<String>>()

    // 编辑后的任务
    val updateSubtasks = MutableLiveData<List<String>>()

    // 初始描述
    val description = MutableLiveData<String>()

    // 编辑后的描述
    val updateDescription = MutableLiveData<String>()

    val saveEnabled = MediatorLiveData<Boolean>()

    val taskData = MutableLiveData<TargetTaskData>()

    init {
        durationRange.addSource(startTime) {
            val startTime = (startTime.value ?: 0L)
            val(hour, minute) = longToTime(startTime)
            val value = (24 - hour - 1 + (1 - minute / 60f))
            durationRange.value = value.toDouble()
        }

        saveEnabled.addSource(updateStartTime) {
            saveEnabled.value = checkSaveEnabled(newStartTime = it)
        }
        saveEnabled.addSource(updateDuration) {
            saveEnabled.value = checkSaveEnabled(newDuration = it)
        }
        saveEnabled.addSource(updateSubtasks) {
            saveEnabled.value = checkSaveEnabled(newSubtasks = it)
        }
        saveEnabled.addSource(updateDescription) {
            saveEnabled.value = checkSaveEnabled(newDesc = it)
        }
    }

    fun initData(
        startTime: Long,
        duration: Long,
        subtasks: List<String>?,
        description: String?,
        data: TargetTaskData,
    ) {
        Logging.i { "startTime: $startTime, duration: $duration, description: $description, data: $data, subtasks: $subtasks" }
        this.duration.postValue(duration)
        this.startTime.postValue(startTime)
        this.description.postValue(description)
        this.taskData.postValue(data)
        this.subtasks.postValue(subtasks ?: emptyList())
    }

    fun updateStartTimeHour(hour: Int) {
        Logging.i { "hour: $hour" }
        val startTime = updateStartTime.value ?: startTime.value ?: return
        val(oldHour, minute) = longToTime(startTime)
        if (hour == oldHour) return
        updateStartTime(timeToLong(hour, minute))
    }

    fun updateStartTimeMinute(minute: Int) {
        Logging.i { "minute: $minute" }
        val startTime = updateStartTime.value ?: startTime.value ?: return
        val(hour, oldMinute) = longToTime(startTime)
        if (minute == oldMinute) return
        updateStartTime(timeToLong(hour, minute))
    }

    private fun updateStartTime(time: Long) {
        Logging.i { "time: $time" }
        updateStartTime.postValue(time)
    }


    fun updateDuration(hour: Double) {
        Logging.i { "hour: $hour" }
        if (hour == updateDuration.value) return
        updateDuration.postValue(hour)
    }

    fun updateSubtasks(tasks: List<String>?) {
        Logging.i { "subtasks: $tasks" }
        updateSubtasks.postValue(tasks ?: emptyList())
    }


    fun updateDescription(desc: String) {
        Logging.i { "desc: $desc" }
        if (desc == updateDescription.value) return
        updateDescription.postValue(desc)
    }

    fun getChangeData(): TaskEditResult? {
        // 返回Null表示对应项无修改
        val newStartTime = updateStartTime.value
        val isTimeChange = (newStartTime != startTime.value)

        val newDuration = updateDuration.value?.let {
            (it * (60 * 60 * 1000L)).toLong()
        }
        val isDurationChange = (newDuration != duration.value)

        val newDesc = updateDescription.value
        val isDescChange = (newDesc != description.value)

        val newSubtasks = updateSubtasks.value
        val isSubtasksChange = (newSubtasks != subtasks.value)

        Logging.i { "isTimeChange: $isTimeChange, isDurationChange: $isDurationChange, isSubtasksChange: $isSubtasksChange, isDescChange: $isDescChange" }
        if (isTimeChange.not() && isDurationChange.not() && isSubtasksChange.not() && isDurationChange.not()) {
            return null
        }
        return TaskEditResult(newStartTime, newDuration, newDesc, newSubtasks)
    }

    private fun checkSaveEnabled(
        newStartTime: Long? = null,
        newDuration: Double? = null,
        newDesc: String? = null,
        newSubtasks: List<String>? = null
    ): Boolean {
        Logging.i { "newStartTime: $newStartTime, newDuration: $newDuration, newDesc: $newDesc, newSubtasks: $newSubtasks" }
        val isTimeChange = if (newStartTime == null) {
            (null != updateStartTime.value && updateStartTime.value != startTime.value)
        } else {
            (newStartTime != startTime.value)
        }

        val isDurationChange = if (newDuration == null) {
            (updateDuration.value != ((duration.value?.toDouble() ?: 0.0) / (60 * 60 * 1000L)))
        } else {
            (newDuration != ((duration.value?.toDouble() ?: 0.0) / (60 * 60 * 1000L)))
        }

        val isSubtasksChange = if (newSubtasks == null) {
            (null != updateSubtasks.value && updateSubtasks.value != subtasks.value)
        } else {
            (newSubtasks != subtasks.value)
        }
        //Logging.i { "subtasks: ${subtasks.value}, newDuration: $newDuration" }

        val isDescChange = if (newDesc == null) {
            (null != updateDescription.value && updateDescription.value != description.value)
        } else {
            (newDesc != description.value)
        }
        Logging.i { "isTimeChange: $isTimeChange, isDurationChange: $isDurationChange, isSubtasksChange: $isSubtasksChange, isDescChange: $isDescChange" }
        return (isTimeChange || isDurationChange || isSubtasksChange || isDescChange)
    }
}