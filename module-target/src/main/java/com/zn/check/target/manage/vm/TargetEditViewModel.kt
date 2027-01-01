package com.zn.check.target.manage.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.check.target.add.bean.toTargetTaskDataEntity
import com.zn.check.target.add.create.vm.BaseTargetTaskViewModel
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import kotlinx.coroutines.launch

class TargetEditViewModel : BaseTargetTaskViewModel() {

    val taskData = MutableLiveData<TargetTaskData?>()

    val editResult = MutableLiveData<Boolean>()

    private val repository =
        RepositoryProvider.targetTaskRepository

    fun initData(data: TargetTaskData?) {
        updateStartTime(data?.startTime ?: 0L)
        taskData.postValue(data)
    }

    fun updateTaskData(
        iconId: Int,
        colorId: Int,
        type: TargetTaskType,
        times: Int,
        startTime: Long,
    ) {
        val oldTask = taskData.value
        if (null == oldTask) {
            editResult.postValue(false)
            return
        }

        val newIconId = iconId.takeIf { it != oldTask.iconId }
        val newColorId = colorId.takeIf { it != oldTask.colorId }
        val newType = type.takeIf { it != oldTask.type }
        val newTimes = times.takeIf { it != oldTask.times }
        val newStartTime = startTime.takeIf { it != oldTask.startTime }

        Logging.i { "newIconId: $newIconId, newColorId: $newColorId, newType: $newType, newTimes: $newTimes, newStartTime: $newStartTime" }
        if (null == newIconId
            && null == newColorId
            && null == newType
            && null == newTimes
            && null == newStartTime) {
            Logging.i { "not change, do nothing" }
            editResult.postValue(true)
            return
        }

        viewModelScope.launch {
            val newTask = oldTask.copy(
                iconId = newIconId ?: oldTask.iconId,
                colorId = newColorId ?: oldTask.colorId,
                type = newType ?: oldTask.type,
                times = newTimes ?: oldTask.times,
                startTime = newStartTime ?: oldTask.startTime,
                updateTime = System.currentTimeMillis()
            )
            repository.update(newTask.toTargetTaskDataEntity())
            editResult.postValue(true)
        }
    }
}