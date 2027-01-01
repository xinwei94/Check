package com.zn.libdatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.zn.libdatabase.entity.PlanDayDataEntity
import com.zn.libdatabase.entity.PlanDayTaskEntity
import com.zn.libdatabase.entity.PlanDayTaskStatistics
import com.zn.libdatabase.entity.PlanDayWithTasks
import com.zn.libdatabase.entity.TaskCompletionResult
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface PlanDayDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE) //IGNORE:成功返回rowId;冲突时返回-1
    suspend fun insertDay(day: PlanDayDataEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: PlanDayTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<PlanDayTaskEntity>)

    /**
     * 插入某天的任务
     * 将两步放进同一个事务，确保它们一起成功或一起回滚(Room对@Transaction DAO方法会开启事务)
     */
    @Transaction
    suspend fun addDayTasks(
        day: PlanDayDataEntity,
        tasks: List<PlanDayTaskEntity>
    ) {
        insertDay(day)
        insertTasks(tasks)
    }

    /**
     * 插入某天的任务(全替换)
     */
    @Transaction
    suspend fun replaceDayTasks(
        day: PlanDayDataEntity,
        tasks: List<PlanDayTaskEntity>
    ) {
        insertDay(day)
        deleteTasksForDay(day.date)
        insertTasks(tasks)
    }

    @Update
    suspend fun updateTask(task: PlanDayTaskEntity)

    @Delete
    suspend fun deleteTask(task: PlanDayTaskEntity)

    @Query("DELETE FROM plan_day_task WHERE planDate = :date")
    suspend fun deleteTasksForDay(date: LocalDate)

    @Delete
    suspend fun deleteDay(day: PlanDayDataEntity)

    /**
     * 查询某一天的全部任务
     * queryTasksByDate(LocalDate.of(2026, 12, 15))
     */
    @Query("SELECT * FROM plan_day_task WHERE planDate = :date ORDER BY startTime")
    suspend fun queryTasksByDate(date: LocalDate): List<PlanDayTaskEntity>

    @Transaction
    @Query("SELECT * FROM plan_day WHERE date = :date")
    suspend fun queryDayWithTasks(date: LocalDate): PlanDayWithTasks?

    /**
     * 查询多天的任务记录
     */
    @Query("SELECT * FROM plan_day_task WHERE planDate BETWEEN :startDate AND :endDate ORDER BY planDate, startTime")
    suspend fun queryTasksBetween(
        startDate: LocalDate,
        endDate: LocalDate
    ): List<PlanDayTaskEntity>

    @Transaction
    @Query(" SELECT * FROM plan_day WHERE date BETWEEN :startDate AND :endDate ORDER BY date")
    suspend fun queryDaysWithTasks(
        startDate: LocalDate,
        endDate: LocalDate
    ): List<PlanDayWithTasks>

    @Query(
        """
        SELECT
            planDate,
            COUNT(*) AS totalCount,
            SUM(CASE WHEN isCompleted = 1 THEN 1 ELSE 0 END) AS completedCount
        FROM plan_day_task
        WHERE planDate BETWEEN :startDate AND :endDate
        GROUP BY planDate
        ORDER BY planDate ASC
    """
    )
    suspend fun queryTaskStatistics(
        startDate: LocalDate,
        endDate: LocalDate
    ): List<PlanDayTaskStatistics>


    @Transaction
    @Query("SELECT * FROM plan_day ORDER BY date")
    fun observeDaysWithTasks(): Flow<List<PlanDayWithTasks>>

    @Query("SELECT * FROM plan_day_task WHERE planDate = :date ORDER BY startTime")
    fun observePlansByDate(date: LocalDate): Flow<List<PlanDayTaskEntity>>

    @Query(
        """
        SELECT
            planDate,
            COUNT(*) AS totalCount,
            SUM(CASE WHEN isCompleted = 1 THEN 1 ELSE 0 END) AS completedCount
        FROM plan_day_task
        WHERE planDate BETWEEN :startDate AND :endDate
        GROUP BY planDate
        ORDER BY planDate ASC
    """
    )
    fun observeTaskStatistics(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<PlanDayTaskStatistics>>




    @Query("""
       SELECT
        t.id AS taskId,
        t.name AS name,
        t.type AS type,
        t.times AS times,

        -- 今天之前已经完成的次数：统计 startDate <= planDate < todayDate 且 isCompleted = 1 的次数
        SUM(
            CASE
                WHEN p.planDate < :todayDate
                    AND p.isCompleted = 1
                THEN 1
                ELSE 0
            END
        ) AS completedCount,

        -- 本周目标完成次数
        CASE
            WHEN t.type = 2 THEN 7 * t.times
            WHEN t.type = 3 THEN t.times
            WHEN t.type = 4 THEN t.times
            WHEN t.type = 5 THEN t.times
            ELSE 0
        END AS requiredCount,

        -- 今天及以后已经规划的次数：统计 todayDate <= planDate <= endDate 的计划次数，不区分 isCompleted
        SUM(
            CASE
                WHEN p.planDate >= :todayDate
                    AND p.planDate <= :endDate
                THEN 1
                ELSE 0
            END
        ) AS futurePlannedCount

    FROM target_task AS t

    LEFT JOIN plan_day_task AS p
        ON t.id = p.taskId
        AND p.planDate BETWEEN :startDate AND :endDate

    WHERE t.type IN (2, 3, 4, 5)
    GROUP BY t.id

    HAVING completedCount + futurePlannedCount < requiredCount
    ORDER BY t.id
""")
    suspend fun getIncompleteTasksByWeek(
        startDate: LocalDate,
        endDate: LocalDate,
        todayDate: LocalDate
    ): List<TaskCompletionResult>
}