package com.zn.check.target.list.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.bean.PlanInfo
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.bean.toTargetInfo
import com.zn.check.target.bean.toTargetTypeInfo
import com.zn.check.target.edit.TargetTypeHelper
import com.zn.check.target.list.bean.PlanItem
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class PlanAddViewModel : BaseViewModel() {

    val planInfoUpdate = MutableLiveData<PlanInfo>()

    val planTargetList = MutableLiveData<List<TargetInfo>>()

    val chooseTargetList = MutableLiveData<List<TargetInfo>>()

    private val typeRepository =
        RepositoryProvider.targetTypeRepository

    private val targetRepository =
        RepositoryProvider.targetInfoRepository

    private val typeMap = ConcurrentHashMap<Long, TargetTypeInfo>()

    private var currentPlanInfo: PlanInfo? = null

    fun setPlanInfo(info: PlanInfo?) {
        val copyInfo = info?.copy() ?: return
        currentPlanInfo = copyInfo
        planTargetList.postValue(copyInfo.targetList)
    }

    fun loadTarget() = viewModelScope.launch {
        loadAllTargetTypes()
        val result = queryTargetAll()
        chooseTargetList.postValue(result.filterChoose())
    }

    fun addPlanTarget(info: TargetInfo) {
        Logging.i { "$info" }
        val planList = planTargetList.value?.toMutableList() ?: mutableListOf()
        planList.add(info)
        planTargetList.postValue(planList)

        val chooseList = chooseTargetList.value?.toMutableList() ?: mutableListOf()
        chooseList.removeIf {
            it.id == info.id
        }
        chooseTargetList.postValue(chooseList)
    }

    fun removePlanTarget(info: TargetInfo) {
        Logging.i { "$info" }
        val planList = planTargetList.value?.toMutableList() ?: mutableListOf()
        planList.removeIf {
            it.id == info.id
        }
        planTargetList.postValue(planList)

        val chooseList = chooseTargetList.value?.toMutableList() ?: mutableListOf()
        chooseList.add(info)
        chooseTargetList.postValue(chooseList)
    }

    fun addPlanTargetList(infoList: List<TargetInfo>?) {
        if (infoList.isNullOrEmpty()) {
            return
        }
        val planList = planTargetList.value?.toMutableList() ?: mutableListOf()
        planList.addAll(infoList)
        planTargetList.postValue(planList)
    }

    fun updatePlanInfo() {
        val info = currentPlanInfo ?: return
        planInfoUpdate.postValue(info.copy(targetList = planTargetList.value ?: listOf()))
    }

    private fun List<TargetInfo>.filterChoose(): List<TargetInfo> {
        val list = planTargetList.value ?: listOf()
        return filter { info ->
            list.find {
                it.id == info.id
            } == null
        }
    }

    private suspend fun queryTargetAll(): List<TargetInfo> {
        val list = targetRepository.queryAll()
        Logging.i { "list:${list.size}" }
        return list.map { it.toTargetInfo(getTargetType(it.typeId)) }
    }

    private suspend fun queryTargetList(typeId: Long): List<TargetInfo> {
        val list = targetRepository.queryByType(typeId)
        Logging.i { "list:${list.size}" }
        return list.map { it.toTargetInfo(getTargetType(it.typeId)) }
    }

    private suspend fun queryTargetList(ids: List<Long>): List<TargetInfo> {
        val list = targetRepository.queryByIds(ids)
        Logging.i { "list:${list.size}" }
        return list.map { it.toTargetInfo(getTargetType(it.typeId)) }
    }

    private suspend fun loadAllTargetTypes() {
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
}