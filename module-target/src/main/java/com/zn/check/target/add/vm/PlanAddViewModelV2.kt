package com.zn.check.target.add.vm

import android.graphics.Paint
import android.text.TextPaint
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.R
import com.zn.check.target.add.bean.PlanAddItem
import com.zn.check.target.add.bean.PlanDayTaskData
import com.zn.check.target.add.bean.SubtaskData
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.bean.TargetTaskType
import com.zn.check.target.add.bean.toJson
import com.zn.check.target.add.bean.toPlanDayTaskData
import com.zn.check.target.add.bean.toTargetTaskData
import com.zn.check.target.add.bean.toTargetTaskDataEntity
import com.zn.check.target.main.bean.CalendarItem
import com.zn.check.target.utils.getDefaultTargetTask
import com.zn.check.target.utils.longToTimeStr
import com.zn.check.target.utils.timeToLong
import com.zn.libcommont.ext.isBeforeToday
import com.zn.libcommont.ext.isWeekday
import com.zn.libcommont.ext.isWeekend
import com.zn.libcommont.log.Logging
import com.zn.libcommont.utils.ScreenUtils
import com.zn.libdatabase.RepositoryProvider
import com.zn.libdatabase.entity.PlanDayDataEntity
import com.zn.libdatabase.entity.PlanDayTaskEntity
import com.zn.libdatabase.entity.PlanDayTaskStatistics
import com.zn.libdatabase.entity.TaskCompletionResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class PlanAddViewModelV2 : BaseViewModel() {

    val itemList = MutableLiveData<List<PlanAddItem>>()

    val canSave = MutableLiveData(false)

    val saveResult = MutableLiveData<Boolean>()

    val updateStatistics = MutableLiveData<Boolean>()

    val selectedDate = MutableLiveData<LocalDate>()

    private val taskRepository =
        RepositoryProvider.targetTaskRepository

    private val planDayRepository =
        RepositoryProvider.planDayRepository

    private var targetItemStyleResult: ((String) -> Boolean)? = null

    /**
     * 每天任务完成情况统计数据缓存
     */
    private var statisticsCacheMap: Map<LocalDate, PlanDayTaskStatistics>? = null

    /**
     * 每天 初始/修改后 任务Hash值，用于比较是否有变化
     */
    private val oldPlanItemsHashMap = hashMapOf<LocalDate, List<Int>>()
    private val newPlanItemsHashMap = hashMapOf<LocalDate, List<Int>>()

    /**
     * 缓存已经加载过的每日任务列表
     */
    private val planTaskCacheHashMap = hashMapOf<LocalDate, List<PlanAddItem.NormalPlanItem>>()

    /**
     * 每天任务增删变化数量
     */
    private var planTaskCountDiffMap = hashMapOf<LocalDate, Int>()

    fun checkTargetItemStyle(result: (String) -> Boolean) {
        targetItemStyleResult = result
    }

    /**
     * 切换日期
     */
    fun setSelectedDate(date: LocalDate, isFirst: Boolean = false) {
        // 不能选择今天之前的日期
        if (date.isBeforeToday()) {
            Logging.i { "date: $date, isBeforeToday" }
            return
        }

        // 缓存数据
        savePlanTaskCache(date)
        // 加载数据
        loadData(date, isFirst)
        updateWeekCalendar(date)
    }

    private fun savePlanTaskCache(newDate: LocalDate) {
        val date = selectedDate.value ?: return
        //if (date == newDate) return
        Logging.i { "date: $date, newDate: $newDate" }
        val normalPlanItems = itemList.value
            .orEmpty()
            .filterIsInstance<PlanAddItem.NormalPlanItem>()
        planTaskCacheHashMap[date] = normalPlanItems
    }

    private fun loadData(date: LocalDate, isFirstLoad: Boolean = false) = viewModelScope.launch {
        val list = mutableListOf<PlanAddItem>()
        val targetTasks = queryTargetTasks()
        val targetTaskMap: Map<Long, TargetTaskData> = targetTasks.associateBy { it.id }

        // 已有任务
        val (planItems, isCache) = queryPlanItemsWithCache(date, targetTaskMap)

        // 推荐的未完成任务
        val recommendItems = queryRecommendItems(date, planItems, targetTaskMap)

        // 时间线
        val placeholderItems = createPlaceholderItems()
        list.addAll(mergeAndSortItems(planItems, recommendItems, placeholderItems))

        // 待选任务列表
        list.addAll(targetTasks.toTargetItems())

        // 新建任务入口
        list.add(PlanAddItem.TargetCreateItem)

        // 数据规范化
        val finalList = normalizeItems(list)
        publishItems(finalList)

        // 缓存已有任务Hash值
        savePlanItemsHash(date, finalList, isCache)

        // 首次加载完数据后再监听
        if (isFirstLoad) {
            observeTasks()
        }
    }

    private fun savePlanItemsHash(date: LocalDate?, items: List<PlanAddItem>, isCache: Boolean) {
        date ?: return
        val hash = items
            .filterIsInstance<PlanAddItem.NormalPlanItem>()
            .map { it.diffContentHash }
        if (isCache.not()) {
            Logging.i { "date: $date, oldHash: $hash" }
            oldPlanItemsHashMap[date] = hash
            return
        }

        Logging.i { "date: $date, newHash: $hash" }
        newPlanItemsHashMap[date] = hash

        val isEqual = newPlanItemsHashMap.all { (key, value) ->
            oldPlanItemsHashMap[key] == value
        }
        Logging.i { "canSave: ${isEqual.not()}" }
        canSave.postValue(isEqual.not())

        val sizeDiffMap = oldPlanItemsHashMap.mapNotNull { (date, oldList) ->
            val newList = newPlanItemsHashMap[date] ?: return@mapNotNull null
            if (oldList == newList) {
                return@mapNotNull null
            }
            date to (newList.size - oldList.size)
        }.toMap()
        Logging.i { "sizeDiffMap: $sizeDiffMap" }
        planTaskCountDiffMap.clear()
        planTaskCountDiffMap.putAll(sizeDiffMap)
    }

    fun replaceItems(items: List<PlanAddItem>) {
        // 数据规范化
        val finalList = normalizeItems(items)
        publishItems(finalList)

        // 缓存修改后任务Hash值
        savePlanItemsHash(selectedDate.value, finalList, true)
    }

    /**
     * 更新滑动修改时长
     */
    fun handleDurationChangeFinished(item: PlanAddItem.NormalPlanItem, duration: Long) {
        Logging.i { "duration: $duration" }
        val items = itemList.value ?: return
        val list = items.map {
            if (it is PlanAddItem.NormalPlanItem
                && it.startTime == item.startTime
                && it.data.id == item.data.id
            ) {
                it.copy(duration = duration)
            } else {
                it
            }
        }
        publishItems(list)
        // 缓存修改后任务Hash值
        savePlanItemsHash(selectedDate.value, list, true)
    }

    /**
     * 更新编辑
     */
    fun handleEditPlanTaskItem(
        startTime: Long,
        taskId: Long,
        newStartTime: Long?,
        newDuration: Long?,
        newDesc: String?,
        newSubtasks: List<String>?
    ) {
        Logging.i { "startTime: $startTime, taskId: $taskId, newStartTime: $newStartTime, newDuration: $newDuration, newDesc: $newDesc, newSubtasks: $newSubtasks" }
        val list = getEditPlanTaskItemList(startTime, taskId, newStartTime, newDuration, newDesc, newSubtasks) ?: return
        // 数据规范化
        val finalList = normalizeItems(list)
        publishItems(finalList)
        // 缓存修改后任务Hash值
        savePlanItemsHash(selectedDate.value, finalList, true)
    }

    /**
     * 删除数据
     */
    fun handleDeletePlanTaskItem(startTime: Long, taskId: Long) {
        Logging.i { "startTime: $startTime, taskId: $taskId" }
        val items = itemList.value ?: return
        val list = items.filter {
            (it is PlanAddItem.NormalPlanItem
                    && it.startTime == startTime
                    && it.data.id == taskId).not()
        }
        publishItems(list)
        // 缓存修改后任务Hash值
        savePlanItemsHash(selectedDate.value, list, true)
    }

    /**
     * 添加推荐
     */
    fun handleAddRecommendItem(item: PlanAddItem.RecommendPlanItem) {
        Logging.i { "item: $item" }
        val items = itemList.value ?: return
        val list = items.map {
            if (it is PlanAddItem.RecommendPlanItem
                && it.startTime == item.startTime
                && it.data.id == item.data.id
            ) {
                it.toNormalPlanItem()
            } else {
                it
            }
        }
        publishItems(list)
        // 缓存修改后任务Hash值
        savePlanItemsHash(selectedDate.value, list, true)
    }

    /**
     * 移除推荐
     */
    fun handleRemoveRecommendItem(item: PlanAddItem.RecommendPlanItem) {
        Logging.i { "item: $item" }
        val items = itemList.value ?: return
        val list = items.filter {
            (it is PlanAddItem.RecommendPlanItem
                    && it.startTime == item.startTime
                    && it.data.id == item.data.id).not()
        }
        publishItems(list)
    }

    /**
     * 保存计划
     */
    fun savePlan() = viewModelScope.launch {
        val date = selectedDate.value
        if (date == null) {
            saveResult.postValue(false)
            return@launch
        }

        // 缓存当前日期数据
        savePlanTaskCache(date)

        // 有变化修改的日期
        val changedDates = oldPlanItemsHashMap.filter { (date, oldList) ->
            newPlanItemsHashMap.containsKey(date)
                    && newPlanItemsHashMap[date] != oldList
        }.keys

        changedDates.forEach { changedDate ->
            val tasks = planTaskCacheHashMap[changedDate].orEmpty().map {
                it.toPlanDayTaskEntity(changedDate)
            }
            Logging.i { "changedDate: $changedDate, task: ${tasks.size}" }
            planDayRepository.replaceDayTasks(
                PlanDayDataEntity(date = changedDate),
                tasks
            )
        }

        saveResult.postValue(true)
    }

    private fun observeTasks() {
        viewModelScope.launch {
            taskRepository.observeTasks().collect { tasks ->
                // 数据库数据发生变化时执行 (在首次 collect 时就会立即执行查询并发射当前数据，后续数据库发生变化时再发射新数据)
                handleTasksChanged(tasks.map { it.toTargetTaskData() })
            }
        }
    }

    /**
     * 把新增的目标任务插入到列表中第一个任务前
     */
    private fun handleTasksChanged(tasks: List<TargetTaskData>) {
        Logging.i { "tasks.size = ${tasks.size}" }
        val items = itemList.value?.toMutableList() ?: return

        val existsLargeIds = items
            .filterIsInstance<PlanAddItem.TargetLargeItem>()
            .map { it.data.id }
            .toHashSet()
        val existsSmallIds = items
            .filterIsInstance<PlanAddItem.TargetSmallItem>()
            .map { it.data.id }
            .toHashSet()

        val newItems = tasks.filter { it.id !in existsLargeIds && it.id !in existsSmallIds }
        Logging.i { "newItems.size = ${newItems.size}" }
        if (newItems.isEmpty()) {
            return
        }


        val defaultIndex = items.indexOfFirst { it is PlanAddItem.TargetCreateItem }.takeIf { it >= 0 } ?: items.size
        val insertIndex = items.indexOfFirst { it is PlanAddItem.TargetLargeItem || it is PlanAddItem.TargetSmallItem }
                .takeIf { it >= 0 } ?: defaultIndex

        items.addAll(insertIndex, newItems.toTargetItems())
        itemList.postValue(items)
    }

    private fun PlanAddItem.NormalPlanItem.toPlanDayTaskEntity(date: LocalDate): PlanDayTaskEntity {
        return PlanDayTaskEntity(
            planDate = date,
            taskId = data.id,
            startTime = startTime,
            duration = duration,
            desc = desc ?: "",
            isCompleted = subtasks.isNullOrEmpty().not() && subtasks?.count { it.isCompleted } == (subtasks?.size ?: 0),
            subtasks = subtasks?.toJson() ?: ""
        )
    }

    private fun publishItems(items: List<PlanAddItem>) {
        itemList.value = items
    }

    /**
     * 列表数据规范化
     */
    private fun normalizeItems(items: List<PlanAddItem>): List<PlanAddItem> {
        val result = mutableListOf<PlanAddItem>()
        val seenNormalPlans = mutableSetOf<Pair<Long, Long>>()

        var isShowTime: Boolean? = null
        var lastShowTime: Long? = null

        for (item in items.toList()) {
            isShowTime = item.isShowTime
            if (item is PlanAddItem.NormalPlanItem) {
                // 去重
                val key = item.startTime to item.data.id
                if (seenNormalPlans.add(key)) {
                    Logging.d { "startTime: ${longToTimeStr(item.startTime)}, isShowTime: ${item.isShowTime}, name: ${item.data.name}" }
                    // 相同时间不重复显示
                    if (lastShowTime == item.startTime && item.isShowTime) {
                        Logging.d { "name: ${item.data.name}, isShowTime = false" }
                        isShowTime = false
                        result.add(item.copy(isShowTime = false))
                    } else if (lastShowTime != item.startTime && item.isShowTime.not()) {
                        Logging.d { "name: ${item.data.name}, isShowTime = true" }
                        isShowTime = true
                        result.add(item.copy(isShowTime = true))
                    } else {
                        result.add(item)
                    }
                }
            } else if (item is PlanAddItem.RecommendPlanItem) {
                // 相同时间不重复显示
                if (lastShowTime == item.startTime && item.isShowTime) {
                    Logging.d { "recommend name: ${item.data.name}, isShowTime = false" }
                    isShowTime = false
                    result.add(item.copy(isShowTime = false))
                } else if (lastShowTime != item.startTime && item.isShowTime.not()) {
                    Logging.d { "recommend name: ${item.data.name}, isShowTime = true" }
                    isShowTime = true
                    result.add(item.copy(isShowTime = true))
                } else {
                    result.add(item)
                }
            } else {
                result.add(item)
            }

            // 显示时间
            if (isShowTime == true) {
                lastShowTime = item.startTime
                Logging.i { "lastShowTime: ${longToTimeStr(lastShowTime)}" }
            }
        }
        //logPlanList(result)
        return result
    }

    private fun List<PlanDayTaskData>.toNormalPlanItems(): List<PlanAddItem.NormalPlanItem> {
        return this.map {
            PlanAddItem.NormalPlanItem(
                data = it.task,
                startTime = it.startTime,
                duration = it.duration,
                desc = it.desc,
                subtasks = it.subtasks
            )
        }
    }

    private fun List<TargetTaskData>.toTargetItems(): List<PlanAddItem> {
        return this.map {
            if (targetItemStyleResult?.invoke(it.name) == true) {
                PlanAddItem.TargetLargeItem(data = it)
            } else {
                PlanAddItem.TargetSmallItem(data = it)
            }
        }
    }

    private fun TaskCompletionResult.toRecommendPlanItem(task: TargetTaskData): PlanAddItem.RecommendPlanItem {
        return PlanAddItem.RecommendPlanItem(
            data = task,
            startTime = task.startTime,
            completedCount = completedCount,
            requiredCount = requiredCount,
            futurePlannedCount = futurePlannedCount
        )
    }

    private fun PlanAddItem.RecommendPlanItem.toNormalPlanItem(): PlanAddItem.NormalPlanItem {
        return PlanAddItem.NormalPlanItem(
            data = data,
            startTime = startTime,
            isShowTime = isShowTime,
            duration = data.duration,
            desc = data.desc,
            subtasks = null
        )
    }

    private suspend fun queryTargetTasks(): List<TargetTaskData> {
        val list = taskRepository.queryTasks()
        Logging.i { "list: ${list.size}" }
        return list.map { it.toTargetTaskData() }
    }

    private suspend fun queryPlanTasksByDate(
        date: LocalDate,
        taskMap: Map<Long, TargetTaskData>
    ): List<PlanDayTaskData> {
        val list = planDayRepository.queryTasksByDate(date)
        Logging.i { "list: ${list.size}" }
        return list.map {
            it.toPlanDayTaskData { taskId ->
                taskMap[taskId] ?: getDefaultTargetTask()
            }
        }
    }

    private suspend fun queryPlanItemsWithCache(
        date: LocalDate,
        taskMap: Map<Long, TargetTaskData>
    ): Pair<List<PlanAddItem.NormalPlanItem>, Boolean> {
        if (planTaskCacheHashMap.containsKey(date)) {
            val cache = (planTaskCacheHashMap[date] ?: listOf())
            Logging.i { "cache: ${cache.size}" }
            return (cache to true)
        }
        val tasks = queryPlanTasksByDate(date, taskMap).toNormalPlanItems()
        return tasks to false
    }

    /**
     * 推荐的未完成任务
     */
    private suspend fun queryRecommendItems(
        date: LocalDate,
        planItems: List<PlanAddItem>,
        taskMap: Map<Long, TargetTaskData>
    ): List<PlanAddItem.RecommendPlanItem> {
        val startDate =
            date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) //获取当前日期所在星期的周一日期（如果今天就是周一，则返回今天）
        val endDate = date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        val todayDate = LocalDate.now()
        Logging.i { "date: $date, todayDate: $todayDate, [$startDate - $endDate]" }

        // 筛选出本周完成或规划次数还不够的任务
        val result = planDayRepository.getIncompleteTasksByWeek(startDate, endDate, todayDate)
        Logging.i { "result: $result" }

        // 过滤掉已有任务
        val idSet =
            planItems.filterIsInstance<PlanAddItem.NormalPlanItem>().mapTo(HashSet()) { it.data.id }
        // 工作日
        val isWeekday = date.isWeekday()
        // 周末
        val isWeekend = date.isWeekend()

        return result.mapNotNull {
            val task = taskMap[it.taskId]
            if (task != null && idSet.contains(task.id).not()) {
                if ((task.type == TargetTaskType.WEEKDAY && isWeekday.not())
                    || (task.type == TargetTaskType.WEEKEND && isWeekend.not())
                ) {
                    null
                } else {
                    it.toRecommendPlanItem(task)
                }
            } else null
        }
    }

    /**
     * 创建时间线
     */
    private fun createPlaceholderItems(): List<PlanAddItem> {
        val list = mutableListOf<PlanAddItem>()
        for (i in 0..24) {
            // 整点: 00:00,01:00 ...
            val item = if (i < 24) {
                PlanAddItem.PlaceholderItem(startTime = timeToLong(i, 0), isShowTime = (i % 6 == 0))
            } else {
                PlanAddItem.PlaceholderItem(startTime = timeToLong(23, 59), isShowTime = true)
            }
            list.add(item)

            // 新计划标线
            if (i == 8) {
                list.add(PlanAddItem.AddNewItem(startTime = timeToLong(i, 0)))
            }

            // 半点: 00:30,01:30 ...
            if (i < 24) {
                val item2 =
                    PlanAddItem.PlaceholderItem(startTime = timeToLong(i, 30), isShowTime = false)
                list.add(item2)
            }
        }
        return list
    }

    /**
     * 按照按照startTime从小到大排序，
     * 如果NormalPlanItem的startTime与 AddNewItem或PlaceholderItem相同，则把NormalPlanItem放在后面
     */
    private fun mergeAndSortItems(
        planItems: List<PlanAddItem>,
        recommendItems: List<PlanAddItem>,
        placeholderItems: List<PlanAddItem>
    ): List<PlanAddItem> {
        return (planItems + recommendItems + placeholderItems).sortedWith(
            compareBy<PlanAddItem> { it.startTime }
                .thenBy { item ->
                    when (item) {
                        is PlanAddItem.NormalPlanItem -> 2
                        is PlanAddItem.RecommendPlanItem -> 1
                        else -> 0
                    }
                }
        )
    }

    private fun logPlanList(items: List<PlanAddItem>) {
        items.forEachIndexed { index, it ->
            if (it is PlanAddItem.NormalPlanItem) {
                Logging.i { "$index, Normal startTime: ${longToTimeStr(it.startTime)}, isShowTime: ${it.isShowTime}, isDragging: ${it.isDragging}, name: ${it.data.name}" }
            }
            if (it is PlanAddItem.PlaceholderItem) {
                Logging.i { "$index, Place startTime: ${longToTimeStr(it.startTime)}, isShowTime: ${it.isShowTime}" }
                if (it.startTime == timeToLong(23, 59)) return
            }
        }
    }

    /**
     * 更新周历数据
     */
    private fun updateWeekCalendar(date: LocalDate) = viewModelScope.launch {
        selectedDate.postValue(date) //先更新周历选中状态

        // 本周第一天（周一）和最后一天（周日）
        val weekStart = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        Logging.i { "date: $date, weekStart: $weekStart, weekEnd: $weekEnd" }
        queryTaskStatistics(weekStart, weekEnd)
            .associateBy { it.planDate }
            .apply { statisticsCacheMap = this }
        updateStatistics.postValue(true) //再更新周历中的统计数据
    }

    /**
     * 周历数据
     */
    fun createWeekCalendarDayItem(date: LocalDate): CalendarItem.DayItem {
        // 任务数量: 如果有缓存则用缓存数量
        val totalCount = planTaskCacheHashMap[date]?.size ?: (statisticsCacheMap?.get(date)?.totalCount ?: 0)
        return CalendarItem.DayItem(
            date = date,
            totalCount = totalCount,
            completedCount = (statisticsCacheMap?.get(date)?.completedCount ?: 0),
            diffCount = planTaskCountDiffMap[date],
            isSelected = (date == selectedDate.value)
        ).apply {
            Logging.d { "DayItem: $this" }
        }
    }

    private suspend fun queryTaskStatistics(
        startDate: LocalDate,
        endDate: LocalDate
    ): List<PlanDayTaskStatistics> {
        val list = planDayRepository.queryTaskStatistics(startDate, endDate)
        Logging.i { "list: ${list.size}" }
        return list
    }

    /**
     * 获取更新编辑后的数据
     */
    private fun getEditPlanTaskItemList(
        startTime: Long,
        taskId: Long,
        newStartTime: Long?,
        newDuration: Long?,
        newDesc: String?,
        newSubtasks: List<String>?
    ): List<PlanAddItem>? {
        //Logging.i { "startTime: $startTime, taskId: $taskId, newStartTime: $newStartTime, newDuration: $newDuration, newDesc: $newDesc" }
        if (newStartTime == null && newDuration == null && newDesc == null && newSubtasks == null) {
            // 无变化
            Logging.i { "not change" }
            return null
        }

        val items = itemList.value ?: return null
        if (newStartTime == null) {
            // 顺序无变化，仅更新内容
            return items.map {
                if (it is PlanAddItem.NormalPlanItem
                    && it.startTime == startTime
                    && it.data.id == taskId
                ) {
                    it.copy(
                        duration = newDuration ?: it.duration,
                        desc = newDesc ?: it.desc,
                        subtasks = newSubtasks?.map { task -> SubtaskData(content = task) } ?: it.subtasks)
                } else {
                    it
                }
            }
        }

        // 顺序有变化，更新顺序&内容
        val copyItems = items.toMutableList()
        // 1.删除原来任务
        val oldIndex = copyItems.indexOfFirst {
            it is PlanAddItem.NormalPlanItem
                    && it.startTime == startTime
                    && it.data.id == taskId
        }
        Logging.i { "oldIndex: $oldIndex" }
        if (oldIndex < 0) {
            return null
        }
        val oldTaskItem = (copyItems.getOrNull(oldIndex) as? PlanAddItem.NormalPlanItem) ?: return null
        copyItems.removeAt(oldIndex)

        // 2.找到插入位置 (相同startTime时，需要根据类型决定插入位置)
        val insertIndex = copyItems.indexOfFirst { current ->
            when (current) {
                // 遇到NormalPlanItem, 相同startTime时, 插入到它前面
                is PlanAddItem.NormalPlanItem -> current.startTime >= newStartTime
                // 遇到AddNewItem/PlaceholderItem, 相同startTime时, 插入到它后面
                is PlanAddItem.AddNewItem, is PlanAddItem.PlaceholderItem -> current.startTime > newStartTime
                else -> false
            }
        }

        // 3. 插入
        val newTaskItem = (oldTaskItem as? PlanAddItem.NormalPlanItem)?.copy(
            startTime = newStartTime,
            duration = newDuration ?: oldTaskItem.duration,
            desc = newDesc ?: oldTaskItem.desc,
            subtasks = newSubtasks?.map { task -> SubtaskData(content = task) } ?: oldTaskItem.subtasks
        ) ?: return null
        if (insertIndex == -1) {
            // 没找到，插入到AddNewItem之前
            val addIndex = copyItems.indexOfFirst { it is PlanAddItem.AddNewItem }
            copyItems.add(if (addIndex == -1) copyItems.size else addIndex, newTaskItem)
        } else {
            copyItems.add(insertIndex, newTaskItem)
        }

        return copyItems
    }

}
