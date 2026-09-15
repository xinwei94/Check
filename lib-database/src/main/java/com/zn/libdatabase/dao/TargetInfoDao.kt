package com.zn.libdatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.zn.libdatabase.entity.TargetInfoEntity

@Dao
interface TargetInfoDao {

    @Insert
    suspend fun insert(type: TargetInfoEntity): Long

    @Delete
    suspend fun delete(user: TargetInfoEntity)

    @Update
    suspend fun update(user: TargetInfoEntity)

    @Query("SELECT * FROM target_info ORDER BY id")
    suspend fun queryAll(): List<TargetInfoEntity>

    @Query("SELECT * FROM target_info WHERE typeId=:typeId")
    suspend fun queryByType(typeId: Long): List<TargetInfoEntity>

    @Query(
        """
        SELECT *
        FROM target_info
        WHERE id IN (:ids)
        """
    )
    suspend fun queryByIds(ids: List<Long>): List<TargetInfoEntity>

    @Query(
        """
        SELECT * FROM target_info
        WHERE name LIKE '%' || :keyword || '%'
        """
    )
    suspend fun searchByName(keyword: String): List<TargetInfoEntity>

    @Query("SELECT COUNT(*) FROM target_info WHERE name = :name")
    suspend fun exists(name: String): Int
}