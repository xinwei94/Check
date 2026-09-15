package com.zn.libdatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.zn.libdatabase.entity.TargetTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TargetTypeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(type: TargetTypeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<TargetTypeEntity>)

    @Update
    suspend fun update(user: TargetTypeEntity)

    @Delete
    suspend fun delete(user: TargetTypeEntity)

    @Query("SELECT * FROM target_type WHERE isSystem = 1")
    suspend fun querySystemTypes(): List<TargetTypeEntity>

    @Query("SELECT * FROM target_type WHERE isSystem = 0")
    suspend fun queryUserTypes(): List<TargetTypeEntity>

    @Query("SELECT * FROM target_type ORDER BY id")
    suspend fun queryAllTypes(): List<TargetTypeEntity>

    @Query("SELECT * FROM target_type WHERE id=:id")
    suspend fun queryById(id: Long): TargetTypeEntity?

    @Query("""
        SELECT COALESCE(MAX(id), 999) FROM target_type
        WHERE id >= 1000
    """)
    suspend fun getMaxUserTypeId(): Long

    /**
     * 实时监听
     *
     * Fragment 中：
     * lifecycleScope.launch {
     *     typeDao.observeSystemTypes().collect { list ->
     *         adapter.submitList(list)
     *     }
     * }
     */
    @Query("SELECT * FROM target_type WHERE isSystem = 1")
    fun observeSystemTypes(): Flow<List<TargetTypeEntity>>

    @Query("SELECT * FROM target_type WHERE isSystem = 0")
    fun observeUserTypes(): Flow<List<TargetTypeEntity>>

    @Query("SELECT * FROM target_type ORDER BY id")
    fun observeAllTypes(): Flow<List<TargetTypeEntity>>
}