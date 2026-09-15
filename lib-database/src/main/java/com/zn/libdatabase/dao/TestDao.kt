package com.zn.libdatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.zn.libdatabase.entity.TestEntity

@Dao
interface TestDao {

    @Insert
    suspend fun insert(user: TestEntity): Long

    @Update
    suspend fun update(user: TestEntity)

    @Delete
    suspend fun delete(user: TestEntity)

    @Query("SELECT * FROM test")
    suspend fun queryAll(): List<TestEntity>

    @Query("SELECT * FROM test WHERE id=:id")
    suspend fun queryById(id: Long): TestEntity?

    @Query("""
        SELECT * FROM test
        WHERE name LIKE '%' || :keyword || '%'
        """)
    suspend fun searchByName(keyword: String): List<TestEntity>

    @Query("SELECT COUNT(*) FROM test WHERE name = :name")
    suspend fun exists(name: String): Int
}