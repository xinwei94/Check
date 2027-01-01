package com.zn.libdatabase.repository

import com.zn.libdatabase.db.DatabaseManager
import com.zn.libdatabase.entity.PlanDayDataEntity
import com.zn.libdatabase.entity.PlanDayTaskEntity
import com.zn.libdatabase.entity.PlanDayTaskStatistics
import com.zn.libdatabase.entity.PlanDayWithTasks
import com.zn.libdatabase.entity.TargetTaskDataEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class PlanDayRepository {

    private val planDayDao = DatabaseManager
        .database()
        .planDayDao()

    suspend fun insert(
        type: PlanDayDataEntity
    ) = planDayDao.insertDay(type)

    suspend fun insertTask(
        type: PlanDayTaskEntity
    ) = planDayDao.insertTask(type)

    suspend fun insertTasks(
        list: List<PlanDayTaskEntity>
    ) = planDayDao.insertTasks(list)

    suspend fun addDayTasks(
        day: PlanDayDataEntity,
        tasks: List<PlanDayTaskEntity>
    ) = planDayDao.addDayTasks(day, tasks)

    suspend fun replaceDayTasks(
        day: PlanDayDataEntity,
        tasks: List<PlanDayTaskEntity>
    ) {
        planDayDao.replaceDayTasks(day, tasks)
    }

    suspend fun updateTask(
        task: PlanDayTaskEntity
    ) = planDayDao.updateTask(task)

    suspend fun deleteTask(
        task: PlanDayTaskEntity
    ) = planDayDao.deleteTask(task)

    suspend fun deleteTasksForDay(
        date: LocalDate
    ) = planDayDao.deleteTasksForDay(date)

    suspend fun deleteDay(
        day: PlanDayDataEntity
    ) = planDayDao.deleteDay(day)

    suspend fun queryTasksByDate(
        date: LocalDate
    ) = planDayDao.queryTasksByDate(date)

    suspend fun queryDayWithTasks(
        date: LocalDate
    ) = planDayDao.queryDayWithTasks(date)

    suspend fun queryTasksBetween(
        startDate: LocalDate,
        endDate: LocalDate
    ) = planDayDao.queryTasksBetween(startDate, endDate)

    suspend fun queryDaysWithTasks(
        startDate: LocalDate,
        endDate: LocalDate
    ) = planDayDao.queryDaysWithTasks(startDate, endDate)

    suspend fun queryTaskStatistics(
        startDate: LocalDate,
        endDate: LocalDate
    ) = planDayDao.queryTaskStatistics(startDate, endDate)

    /**
     * 实时监听
     */
    fun observeDaysWithTasks(): Flow<List<PlanDayWithTasks>> {
        return planDayDao.observeDaysWithTasks()
    }

    fun observePlansByDate(date: LocalDate): Flow<List<PlanDayTaskEntity>> {
        return planDayDao.observePlansByDate(date)
    }

    fun observeTaskStatistics(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<PlanDayTaskStatistics>> {
        return planDayDao.observeTaskStatistics(startDate, endDate)
    }

    /**
     * 筛选出本周完成或规划次数还不够的任务
     * 包含TaskType=2,3,4,5 (每天/每周/工作日/周末)
     */
    suspend fun getIncompleteTasksByWeek(
        startDate: LocalDate,
        endDate: LocalDate,
        todayDate: LocalDate
    ) = planDayDao.getIncompleteTasksByWeek(startDate, endDate, todayDate)
}