package com.zn.check.target.edit.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.bean.TargetTypeIds
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.bean.toTargetTypeInfo
import com.zn.check.target.edit.TargetTypeHelper
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import com.zn.libdatabase.entity.TargetTypeEntity
import kotlinx.coroutines.launch

class TargetTypeViewModel : BaseViewModel() {

    val infoList = MutableLiveData<List<TargetTypeInfo>>()

    private val repository =
        RepositoryProvider.targetTypeRepository

    fun queryTypes() {
        viewModelScope.launch {
            initSystemType()
            val result = repository.queryAllTypes().map {
                it.toTargetTypeInfo()
            }
            infoList.postValue(result)
        }
    }

    fun insertUserType(name: String) {
        viewModelScope.launch {
            val result = repository.insertUserType(name)
            Logging.i { "result: $result" }
        }
    }

    fun getTypeIndex(typeId: Long): Int {
        val index = infoList.value?.indexOfFirst {
            it.id == typeId
        } ?: -1
        return if (index < 0) 0 else index
    }

    private suspend fun initSystemType() {
        repository.insertAll(TargetTypeHelper.getSystemList())
    }
}