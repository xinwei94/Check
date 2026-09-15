package com.zn.libdatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.zn.libdatabase.entity.CountdownInfoEntity
import com.zn.libdatabase.entity.PlanInfoEntity

@Dao
interface CountdownInfoDao {

    @Insert
    suspend fun insert(info: CountdownInfoEntity): Long

    @Delete
    suspend fun delete(info: CountdownInfoEntity)

    @Update
    suspend fun update(info: CountdownInfoEntity)

    @Query("SELECT * FROM countdown_info ORDER BY id")
    suspend fun queryAll(): List<CountdownInfoEntity>

    @Query("SELECT * FROM countdown_info WHERE text=:text")
    suspend fun queryByText(text: String): List<CountdownInfoEntity>

    @Query("""
        SELECT *
        FROM countdown_info
        ORDER BY id ASC
        LIMIT :limit OFFSET :offset
        """)
    suspend fun queryPage(
        offset: Int,
        limit: Int
    ): List<CountdownInfoEntity>

    @Query("""
        SELECT *
        FROM countdown_info
        ORDER BY deadline ASC
        LIMIT :limit OFFSET :offset
        """)
    suspend fun queryPageOrderByDeadline(
        offset: Int,
        limit: Int
    ): List<CountdownInfoEntity>

    @Query("SELECT COUNT(*) FROM countdown_info WHERE text = :text")
    suspend fun exists(text: String): Int
}