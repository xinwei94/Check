package com.zn.check.target.list.vm

import androidx.lifecycle.viewModelScope
import com.zn.check.target.bean.PlanInfo
import com.zn.check.target.bean.PlanType
import com.zn.check.target.bean.TargetInfo
import com.zn.check.target.bean.TargetTypeIds
import com.zn.check.target.bean.TargetTypeInfo
import com.zn.check.target.bean.toPlanInfo
import com.zn.check.target.bean.toPlanInfoEntity
import com.zn.check.target.bean.toTargetInfo
import com.zn.check.target.bean.toTargetTypeInfo
import com.zn.check.target.edit.TargetTypeHelper
import com.zn.check.target.list.base.BaseTargetListViewModel
import com.zn.check.target.list.bean.DayPlanItem
import com.zn.check.target.list.bean.PlanItem
import com.zn.libcommont.ext.daysLater
import com.zn.libcommont.ext.endMillis
import com.zn.libcommont.ext.isToday
import com.zn.libcommont.ext.startMillis
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import com.zn.libdatabase.entity.PlanInfoEntity
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class DayTargetListViewModel: BaseTargetListViewModel() {

    companion object {
        const val LOAD_PAGE_COUNT = 10

        const val WEEK_DAY_COUNT = 7
    }

    private val planRepository =
        RepositoryProvider.planInfoRepository

    private val typeRepository =
        RepositoryProvider.targetTypeRepository

    private val targetRepository =
        RepositoryProvider.targetInfoRepository

    private val typeMap = ConcurrentHashMap<Long, TargetTypeInfo>()

    private var futureLoadPageIndex = 0

    override fun loadData() {
        viewModelScope.launch {
//            delay(3000L)
//            infoList.postValue(getTestData())
//
//            planRepository.queryAll().forEach {
//                Logging.i { "testEntity:$it" }
//            }
            futureLoadPageIndex = 0

            queryAllTypes()
            val list = planRepository.queryPage(PlanType.DAY.value, offset = 0, limit = LOAD_PAGE_COUNT)
            list.logging()
            val historyPlanList = list.map {
                val targetList = queryTargetList(it.targetIds)
                val plan = it.toPlanInfo { targetIds, finishIds ->
                    targetList.map { target ->
                        if (finishIds.contains(target.id)) {
                            target.copy(isFinish = true)
                        } else {
                            target
                        }
                    }
                }
                DayPlanItem(plan)
            }

           val hasToday = historyPlanList.lastOrNull()?.info?.startTime?.isToday() ?: false

            val futurePlanList = createFuturePlanList(futureLoadPageIndex++, hasToday.not())

            val result = buildList {
                addAll(historyPlanList)
                addAll(futurePlanList)
            }

            infoList.postValue(result)
        }
    }

    override fun loadMore() {
        viewModelScope.launch {
            val result = infoList.value?.filter { true }?.toMutableList() ?: mutableListOf()
            val futurePlanList = createFuturePlanList(futureLoadPageIndex++)
            result.addAll(futurePlanList)
            infoList.postValue(result)
        }
    }

    fun updatePlanInfo(info: PlanInfo) {
        val result = infoList.value?.map { item ->
            if (item is DayPlanItem
                && item.info.id == info.id) {
                item.copy(info = info)
            } else {
                item
            }
        }
        infoList.postValue(result)
    }

    fun handleTargetClick(planItem: DayPlanItem, targetInfo: TargetInfo) = viewModelScope.launch {
        Logging.i { "planItem: $planItem, targetInfo: $targetInfo" }
        if (planItem.isFuture && planItem.info.startTime.isToday().not()) {
            return@launch
        }
        var updatePlanInfo: PlanInfo? = null
        val result = infoList.value?.map { item ->
            if (item is DayPlanItem
                && item.info.startTime == planItem.info.startTime) {
                val targetList = item.info.targetList.map { targetItem ->
                    if (targetItem.id == targetInfo.id) {
                        Logging.i { "copy targetItem: ${targetItem.id}" }
                        targetItem.copy(isFinish = targetItem.isFinish.not())
                    } else {
                        targetItem
                    }
                }
                Logging.i { "copy planItem: ${item.info.startTime}" }
                val newPlanInfo = item.info.copy(targetList = targetList)
                updatePlanInfo = newPlanInfo
                item.copy(info = newPlanInfo, isFuture = false)
            } else {
                item
            }
        }

        updatePlanInfo?.let {
            val planInfoEntity = it.toPlanInfoEntity()
            val isExists = planRepository.exists(planInfoEntity)
            if (isExists > 0) {
                Logging.i { "update: $planInfoEntity" }
                planRepository.update(planInfoEntity)
            } else {
                Logging.i { "insert: $planInfoEntity" }
                planRepository.insert(planInfoEntity)
            }
        }

        infoList.postValue(result)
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

    private suspend fun createFuturePlanList(index: Int, isIncludeToday: Boolean = true): List<PlanItem> {
        Logging.i { "index:$index" }
        val targetList = queryTargetList(TargetTypeIds.DAY)
        val resultList = mutableListOf<PlanItem>()
        for (i in 0 until WEEK_DAY_COUNT) {
            if (isIncludeToday.not() && index == 0 && i == 0) {
                continue //排除当天
            }
            val date = (index * WEEK_DAY_COUNT + i).daysLater()
            val item = DayPlanItem(
                info = PlanInfo(
                    type = PlanType.DAY,
                    startTime = date.startMillis(),
                    endTime = date.endMillis(),
                    targetList = targetList
                ),
                isFuture = true)
            resultList.add(item)
        }
        return resultList
    }

    private fun List<PlanInfoEntity>.logging() {
        forEach {
            Logging.i { "$it" }
        }
    }
}