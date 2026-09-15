package com.zn.check.target.edit.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.bean.toTargetInfo
import com.zn.check.target.bean.toTargetTypeInfo
import com.zn.check.target.edit.TargetTypeHelper
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import com.zn.libdatabase.entity.TargetInfoEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class TargetEditViewModel: BaseViewModel() {

    val itemList = MutableLiveData<List<TargetInfo>>()

    private val typeMap = ConcurrentHashMap<Long, TargetTypeInfo>()

    private val repository =
        RepositoryProvider.targetInfoRepository

    private val typeRepository =
        RepositoryProvider.targetTypeRepository

    fun refreshTargetList() {
        viewModelScope.launch {
            queryAllTypes()
            queryAllItems()
        }
    }

    fun searchByName(keyword: String) {
        viewModelScope.launch {
            Logging.i { "keyword: $keyword" }
            val result = repository.searchByName(keyword)
            Logging.i { "result:${result.size}" }
            val items = result.map { it.toTargetInfo(getTargetType(it.typeId)) }
            itemList.postValue(items)
        }
    }

    fun deleteTarget(id: Long) {
        viewModelScope.launch {
            val result = repository.delete(TargetInfoEntity(id = id, "", "", 0L, 0L))
            Logging.i { "deleteTarget: $id, result:$result" }
            val items = itemList.value?.filterNot {
                it.id == id
            } ?: return@launch
            itemList.postValue(items)
        }
    }

    fun updateTarget(updateInfo: TargetInfo) {
        Logging.i { "updateTarget :$updateInfo" }
        val result = itemList.value?.map {
            if (it.id == updateInfo.id) {
                updateInfo
            } else {
                it
            }
        } ?: return
        itemList.postValue(result)
    }

    private suspend fun queryAllItems() {
        val list = repository.queryAll()
        Logging.i { "list:${list.size}" }
        val items = list.map { it.toTargetInfo(getTargetType(it.typeId)) }
        itemList.postValue(items)
    }

    private suspend fun queryAllTypes() {
        if (typeMap.isNotEmpty()) {
            return
        }
        val list = typeRepository.queryAllTypes()
        Logging.i { "list:${list.size}" }
        val typeList = list.map { it.toTargetTypeInfo() }
        typeList.forEach {
            typeMap[it.id] = it
        }
    }

    private fun getTargetType(typeId: Long): TargetTypeInfo {
        return typeMap.getOrDefault(typeId, TargetTypeHelper.getDefaultSystemType())
    }

    private fun logList() {
        Logging.i { "------------------------------------" }
        itemList.value?.forEach {
            Logging.i { "$it" }
        }
    }
}