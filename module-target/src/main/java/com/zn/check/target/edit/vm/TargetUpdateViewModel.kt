package com.zn.check.target.edit.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.bean.TargetTypeIds
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.bean.toTargetInfo
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import com.zn.libdatabase.entity.TestEntity
import kotlinx.coroutines.launch

class TargetUpdateViewModel : BaseViewModel() {

    private val repository =
        RepositoryProvider.targetInfoRepository

    val targetInfo = MutableLiveData<TargetInfo>()

    val hasEdit = MutableLiveData<Boolean>()

    val updateResult = MutableLiveData<Pair<Boolean, TargetInfo?>>()

    fun setTargetInfo(info: TargetInfo) {
        targetInfo.postValue(info)
    }

    fun updateTargetType(info: TargetTypeInfo?) {
        Logging.i { "info: $info" }
        info ?: return
        val newData = targetInfo.value?.copy(typeInfo = info) ?: return
        targetInfo.postValue(newData)
        hasEdit.postValue(true)
    }

    fun updateTargetInfo(name: String) {
        val info = targetInfo.value
        Logging.i { "info: $info" }
        if (info == null) {
            Logging.i { "info is null" }
            updateResult.postValue(false to null)
            return
        }

        val newInfo = info.copy(name = name)
        viewModelScope.launch {
            repository.update(newInfo.toTargetInfo())
            updateResult.postValue(true to newInfo)
        }
    }
}