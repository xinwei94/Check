package com.zn.libdatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.zn.libdatabase.entity.PlanInfoEntity

@Dao
interface PlanInfoDao {

    @Insert
    suspend fun insert(info: PlanInfoEntity): Long

    @Delete
    suspend fun delete(info: PlanInfoEntity)

    @Update
    suspend fun update(info: PlanInfoEntity)

    @Query("SELECT * FROM plan_info ORDER BY id")
    suspend fun queryAll(): List<PlanInfoEntity>

    @Query("SELECT * FROM plan_info WHERE type=:type")
    suspend fun queryByType(type: Int): List<PlanInfoEntity>

    @Query("""
        SELECT *
        FROM plan_info
        WHERE type=:type
        ORDER BY id ASC
        LIMIT :limit OFFSET :offset
        """)
    suspend fun queryPage(
        type: Int,
        offset: Int,
        limit: Int
    ): List<PlanInfoEntity>

    @Query("SELECT COUNT(*) FROM plan_info WHERE type = :type and startTime = :startTime and endTime = :endTime")
    suspend fun exists(type: Int, startTime: Long, endTime: Long): Int
}