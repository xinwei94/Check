package com.zn.check.target.manage.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.bean.toTargetTaskData
import com.zn.check.target.manage.bean.TaskManageItem
import com.zn.libdatabase.RepositoryProvider
import kotlinx.coroutines.launch

class TaskManageViewModel : BaseViewModel() {

    val taskItems = MutableLiveData<List<TaskManageItem>>()

    private val taskRepository =
        RepositoryProvider.targetTaskRepository

    private var taskItemStyleResult: ((String) -> Boolean)? = null

    fun loadTasks()  = viewModelScope.launch {
        taskRepository.observeTasks().collect { tasks ->
            // 数据库数据发生变化时执行 (在首次 collect 时就会立即执行查询并发射当前数据，后续数据库发生变化时再发射新数据)
            handleTasksChanged(tasks.map { it.toTargetTaskData() })
        }
    }

    fun checkTaskItemStyle(result: (String) -> Boolean) {
        taskItemStyleResult = result
    }

    private fun handleTasksChanged(tasks: List<TargetTaskData>) {
        val result = tasks.toTaskManageItems()
        taskItems.postValue(result)
    }

    private fun List<TargetTaskData>.toTaskManageItems(): List<TaskManageItem> {
        return this.map {
            if (taskItemStyleResult?.invoke(it.name) == true) {
                TaskManageItem.TaskLargeItem(data = it)
            } else {
                TaskManageItem.TaskSmallItem(data = it)
            }
        }
    }
}