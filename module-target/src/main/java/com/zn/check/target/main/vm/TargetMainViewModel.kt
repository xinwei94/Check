package com.zn.check.target.main.vm

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.zn.check.base.viewmodel.BaseViewModel
import com.zn.check.target.add.bean.PlanDayTaskData
import com.zn.check.target.add.bean.SubtaskData
import com.zn.check.target.add.bean.TargetTaskData
import com.zn.check.target.add.bean.toPlanDayData
import com.zn.check.target.add.bean.toPlanDayTaskData
import com.zn.check.target.add.bean.toPlanDayTaskEntity
import com.zn.check.target.add.bean.toTargetTaskData
import com.zn.check.target.main.bean.CalendarItem
import com.zn.check.target.main.bean.TargetMainPlanItem
import com.zn.check.target.utils.getDefaultTargetTask
import com.zn.libcommont.ext.isAfterToday
import com.zn.libcommont.ext.isBeforeToday
import com.zn.libcommont.ext.isToday
import com.zn.libcommont.ext.isTodayOrBefore
import com.zn.libcommont.ext.millisUntilNow
import com.zn.libcommont.log.Logging
import com.zn.libdatabase.RepositoryProvider
import com.zn.libdatabase.entity.PlanDayTaskEntity
import com.zn.libdatabase.entity.PlanDayTaskStatistics
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.ConcurrentHashMap

class TargetMainViewModel : BaseViewModel() {

    private val taskRepository =
        RepositoryProvider.targetTaskRepository

    private val planDayRepository =
        RepositoryProvider.planDayRepository

    private var isFromUserClick = false

    private val targetTaskCacheMap = ConcurrentHashMap<Long, TargetTaskData>()

    private var statisticsMap: Map<LocalDate, PlanDayTaskStatistics>? = null

    // 统计数据日期范围
    private val dateRange = MutableStateFlow<Pair<LocalDate, LocalDate>?>(null)

    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    val selectedDate = _selectedDate.asStateFlow() //外部只能读取和监听，不能修改

    val planTasks = MutableLiveData<List<TargetMainPlanItem>>()

    val monthCalendarItemList = MutableLiveData<List<CalendarItem>>()

    // 更新进度刷新定时器到期时间
    val updateTimer = MutableLiveData<Long?>()

    init {
        //监听当前日期计划任务数据库数据变化
        viewModelScope.launch {
            selectedDate
                .filterNotNull() //非空开始监听
                .distinctUntilChanged() //相同 date 不重复切换监听
                .flatMapLatest { date -> //切换 date 时，自动取消之前两张表的监听
                    Logging.i { "开始监听：$date" }
                    planDayRepository.observePlansByDate(date)
                }.collect { plans ->
                    Logging.d { "plans.size: ${plans.size}" }
                    plans.forEach {
                        Logging.d { "plan: ${it}" }
                    }
                    updatePlanItems(plans)
                }
            // collect() 是一个挂起函数，不要在这之后写代码
        }

        //监听指定日期范围内，任务完成情况统计数据
        viewModelScope.launch {
            dateRange
                .filterNotNull()
                .distinctUntilChanged()
                .flatMapLatest { (startDate, endDate) ->
                    Logging.i { "开始监听：$startDate ~ $endDate" }
                    planDayRepository.observeTaskStatistics(startDate, endDate)
                }
                .collect { statistics ->
                    Logging.d { "statistics.size: ${statistics.size}" }
                    statistics.forEach {
                        Logging.d { "statistics: ${it}" }
                    }
                    val map = statistics.associateBy { it.planDate }.apply { statisticsMap = this }
                    updateMonthCalendar(map)
                }
        }
    }

    /**
     * 切换日期
     */
    fun setSelectedDate(date: LocalDate) {
        Logging.d { "date: $date" }
        _selectedDate.value = date //开始监听
        changeDateRange(date)
    }

    /**
     * 点击任务
     */
    fun handlePlanTaskClick(planItem: TargetMainPlanItem.NormalPlanTaskItem) = viewModelScope.launch {
        val date = planItem.date
        Logging.i { "date: $date, item: $planItem" }
        if (planItem.data.subtasks.isNullOrEmpty().not()) {
            // 有子任务
            planTasks.value?.map { item ->
                if (item is TargetMainPlanItem.NormalPlanTaskItem
                    && item.data.startTime == planItem.data.startTime
                    && item.data.task.id == planItem.data.task.id
                ) {
                    item.copy(isExpandSubtask = item.isExpandSubtask.not())
                } else {
                    item
                }
            }?.apply {
                publishTasks(this)
            }
            return@launch
        }

        // 无子任务
        if (date.isAfterToday()) {
            // 未到期不可选择完成
            return@launch
        }
        var updateTaskData: PlanDayTaskData? = null
        val result = planTasks.value?.map { item ->
            if (item is TargetMainPlanItem.NormalPlanTaskItem
                && item.data.startTime == planItem.data.startTime
                && item.data.task.id == planItem.data.task.id
            ) {
                val newData = item.data.copy(isCompleted = item.data.isCompleted.not())
                updateTaskData = newData
                item.copy(data = newData)
            } else {
                item
            }
        }

        updateTaskData?.let {
            setFromUserClick()
            planDayRepository.updateTask(it.toPlanDayTaskEntity(date))
        }
        publishTasks(result ?: emptyList())
    }

    /**
     * 点击子任务
     */
    fun handleSubtaskClick(planItem: TargetMainPlanItem.NormalPlanTaskItem, subtask: SubtaskData) = viewModelScope.launch {
        val date = planItem.date
        Logging.i { "date: $date, subtask: $subtask" }
        if (date.isAfterToday()) {
            return@launch
        }
        val subtasks = planItem.data.subtasks?.map { task ->
            if (task.content == subtask.content) {
                task.copy(isCompleted = task.isCompleted.not())
            } else {
                task
            }
        }

        if (subtasks.isNullOrEmpty()) {
            return@launch
        }
        val isCompleted = (subtasks.count { it.isCompleted } == subtasks.size)
        var updateTaskData: PlanDayTaskData? = null
        val result = planTasks.value?.map { item ->
            if (item is TargetMainPlanItem.NormalPlanTaskItem
                && item.data.startTime == planItem.data.startTime
                && item.data.task.id == planItem.data.task.id
            ) {
                val newData = item.data.copy(isCompleted = isCompleted, subtasks = subtasks)
                updateTaskData = newData
                item.copy(data = newData)
            } else {
                item
            }
        }

        updateTaskData?.let {
            setFromUserClick()
            planDayRepository.updateTask(it.toPlanDayTaskEntity(date))
        }
        publishTasks(result ?: emptyList())
    }


    private fun updatePlanItems(dataList: List<PlanDayTaskEntity>) = viewModelScope.launch {
        if (checkFromUserClick()) {
            // 用户点击触发的数据库更新，列表已经主动刷新了，不需要再次刷新
            Logging.i { "isFromUserClick do nothing" }
            return@launch
        }

        loadTargetTaskCache()
        val date = dataList.firstOrNull() ?.planDate
        val isBeforeToday = date?.isBeforeToday() == true
        val isAfterToday = date?.isAfterToday() == true
        val millis = LocalDate.now().millisUntilNow() //从今天零点到当前时间的毫秒数

        val items = dataList
            .sortedBy { it.startTime }
            .map {
                val data = it.toPlanDayTaskData { taskId ->
                    targetTaskCacheMap[taskId] ?: getDefaultTargetTask()
                }
                TargetMainPlanItem.NormalPlanTaskItem(
                    date = it.planDate,
                    data = data,
                    progress = getPlanTaskProgress(isBeforeToday, isAfterToday, millis, data))
            }
        publishTasks(items)
    }

    private fun setFromUserClick() {
        isFromUserClick = true
    }

    private fun checkFromUserClick(): Boolean {
        val result = isFromUserClick
        isFromUserClick = false
        return result
    }

    private fun publishTasks(items: List<TargetMainPlanItem>) {
        planTasks.postValue(items)
        checkUpdateTimer(items)
    }

    private suspend fun loadTargetTaskCache(force: Boolean = false) {
        if (force.not() && targetTaskCacheMap.isNotEmpty()) {
            return
        }
        val targetTasks = queryTasks()
        val targetTaskMap: Map<Long, TargetTaskData> = targetTasks.associateBy { it.id }
        targetTaskCacheMap.putAll(targetTaskMap)
    }

    private suspend fun queryTasks(): List<TargetTaskData> {
        val list = taskRepository.queryTasks()
        Logging.i { "list: ${list.size}" }
        return list.map { it.toTargetTaskData() }
    }

    /**
     * 修改日期范围
     */
    private fun changeDateRange(date: LocalDate) {
        val month = YearMonth.from(date)
        // 本月第一天所在星期的第一天（周一）
        val startDate = month.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        // 本月最后一天所在星期最后一天（周日）
        val endDate = month.atDay(month.lengthOfMonth()).with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        Logging.i { "date: $date, startDate: $startDate, endDate: $endDate" }
        if (dateRange.value?.first == startDate && dateRange.value?.second == endDate) {
            Logging.i { "date range not change" }
            // 日期范围没有变化，不会触发数据库变化监听，直接更新月历数据
            updateMonthCalendar(statisticsMap ?: mapOf())
        }

        dateRange.value = startDate to endDate
    }

    /**
     * 更新月历数据
     */
    private fun updateMonthCalendar(map: Map<LocalDate, PlanDayTaskStatistics>) {
        val date = selectedDate.value ?: return
        Logging.d { "date: $date" }
        val month = YearMonth.from(date)
        val firstDay = month.atDay(1) //获取这个月的第一天
        val offset = firstDay.dayOfWeek.value //获取第一天是星期几 (星期一:1、星期日:7)
        //转换成周一为本周第一天，开头需要补空格数
        val items =
            List(offset - 1) {
                CalendarItem.DayItem(date = null)
            } + (1..month.lengthOfMonth()).map {
                val itemDate = month.atDay(it)
                val statistics = map[itemDate]
                CalendarItem.DayItem(
                    date = itemDate,
                    totalCount = statistics?.totalCount ?: 0,
                    completedCount = statistics?.completedCount ?: 0,
                    isSelected = (date == itemDate))
            }
        monthCalendarItemList.postValue(items)
    }

    /**
     * 周历数据
     */
    fun createWeekCalendarDayItem(date: LocalDate): CalendarItem.DayItem {
        return CalendarItem.DayItem(
            date = date,
            totalCount = (statisticsMap?.get(date)?.totalCount ?: 0),
            completedCount = (statisticsMap?.get(date)?.completedCount ?: 0),
            isSelected = (date == selectedDate.value))
    }

    /**
     * 获取任务时间进度
     */
    private fun getPlanTaskProgress(
        isBeforeToday: Boolean = false,
        isAfterToday: Boolean = false,
        millis: Long,
        data: PlanDayTaskData): Float {
        if (isBeforeToday) {
            return 1f
        }
        if (isAfterToday) {
            return 0f
        }
        val startTime = data.startTime
        val duration = data.duration.coerceAtLeast(5 * 60 * 1000L)
        val progress = when {
            (startTime > millis) -> 0f //未开始
            ((startTime + duration) < millis) -> 1f //已超时
            else -> {
                // 任务中
                (millis - startTime) / duration.toFloat()
            }
        }
        Logging.i { "progress: $progress, startTime: ${startTime.toFloat() / (60 * 60 * 1000L)}, duration: ${duration.toFloat() / (60 * 60 * 1000L)}, millis: ${millis.toFloat() / (60 * 60 * 1000L)}" }
        return progress
    }

    /**
     * 定时器到期，主动刷新列表，更新任务时间进度
     */
    fun handleUpdateProgressFromTimer() {
        val date = selectedDate.value ?: return
        Logging.i { "notify date: $date" }
        if (date.isToday().not()) {
            return
        }
        val millis = LocalDate.now().millisUntilNow() //从今天零点到当前时间的毫秒数
        val result = planTasks.value?.map { item ->
            if (item is TargetMainPlanItem.NormalPlanTaskItem
                && item.data.isCompleted.not()) {
                val progress = getPlanTaskProgress(millis = millis, data = item.data)
                if (progress != item.progress) {
                    Logging.i { "update progress: $progress, name: ${item.data.task.name}" }
                    item.copy(progress = progress)
                } else {
                    item
                }
            } else {
                item
            }
        }

        if (result.isNullOrEmpty()) {
            return
        }
        publishTasks(result)
    }

    /**
     * 检查新进度刷新定时器到期时间
     */
    private fun checkUpdateTimer(tasks: List<TargetMainPlanItem>?) {
        updateTimer.value = getNextUpdateProgressSeconds(tasks)
    }

    /**
     * 获取下一个刷新任务进度时间
     */
    private fun getNextUpdateProgressSeconds(tasks: List<TargetMainPlanItem>?): Long? {
        if (tasks.isNullOrEmpty()) return null
        val items = tasks.filterIsInstance<TargetMainPlanItem.NormalPlanTaskItem>()
        val date = items.firstOrNull()?.date ?: return null
        if (date.isToday().not()) return null

        val millis = LocalDate.now().millisUntilNow() //从今天零点到当前时间的毫秒数
        val minDuration = 5 * 60 * 1000L
        val todoItem = items.filter {
            it.data.isCompleted.not()
                    && (it.data.startTime + it.data.duration.coerceAtLeast(minDuration)) > millis
        }.minByOrNull { it.data.startTime + it.data.duration } ?: return null

        Logging.i { "todoItem: $todoItem" }
        val startTime = todoItem.data.startTime
        val duration = todoItem.data.duration.coerceAtLeast(minDuration)

        var interval = (startTime + duration - millis)
        Logging.i { "startTime: $startTime, duration: $duration, millis: $millis" }
        for (i in 0..4) {
            val temp = startTime + duration * i / 4
            if (temp >= millis) {
                interval = temp - millis
                break
            }
        }
        val nextSeconds = ((interval + 999L) / 1000L).coerceIn(60, 24 * 60 * 60) //向上取整
        Logging.i { "nextSeconds: $nextSeconds" }
        return nextSeconds
    }
}