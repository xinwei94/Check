package com.zn.check.target.add.create.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.check.target.add.bean.toTargetTaskDataEntity
import com.zn.check.target.add.create.bean.TargetResourceItem
import com.zn.check.target.utils.timeToLong
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import kotlinx.coroutines.launch

class TargetCreateViewModel : BaseTargetTaskViewModel() {

    val addResult = MutableLiveData<Boolean>()

    private val repository =
        RepositoryProvider.targetTaskRepository

    fun initData() {
        updateStartTime(timeToLong(8, 0))
    }

    fun addTargetTask(
        name: String?,
        desc: String? = null,
        iconItem: TargetResourceItem.IconResItem?,
        colorItem: TargetResourceItem.ColorResItem?,
        type: TargetTaskType?,
        times: Int?
    ) {
        Logging.i { "name: $name, desc: $desc, iconItem: $iconItem, colorItem: $colorItem, type: $type, times: $times" }
        if (name.isNullOrBlank()
            || null == iconItem
            || null == colorItem
            || null == type) {
            addResult.postValue(false)
            return
        }

        viewModelScope.launch {
            if (repository.exists(name)) {
                addResult.postValue(false)
                return@launch
            }

            val time = System.currentTimeMillis()
            val task = TargetTaskData(
                id = 0,
                name = name,
                desc = desc ?: "",
                iconId = iconItem.id,
                colorId = colorItem.id,
                type = type,
                times = times ?: 1,
                startTime = startTime.value ?: 0L,
                duration = 0L,
                createTime = time,
                updateTime = time,
            )
            val result = repository.insert(task.toTargetTaskDataEntity())
            Logging.i { "result: $result" }
            addResult.postValue(true)
        }
    }
}