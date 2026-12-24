package com.zn.libdatabase.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.zn.libdatabase.entity.TargetTaskDataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TargetTaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(type: TargetTaskDataEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<TargetTaskDataEntity>)

    @Update
    suspend fun update(type: TargetTaskDataEntity)

    @Delete
    suspend fun delete(type: TargetTaskDataEntity)

    @Query("SELECT * FROM target_task ORDER BY id")
    suspend fun queryTasks(): List<TargetTaskDataEntity>

    @Query("SELECT * FROM target_task WHERE id=:id")
    suspend fun queryById(id: Long): TargetTaskDataEntity?

    @Query(
        """
        SELECT * FROM target_task
        WHERE name LIKE '%' || :keyword || '%'
        """
    )
    suspend fun searchByName(keyword: String): List<TargetTaskDataEntity>

    @Query("SELECT COUNT(*) FROM target_task WHERE name = :name")
    suspend fun exists(name: String): Int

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
    @Query("SELECT * FROM target_task ORDER BY id")
    fun observeTasks(): Flow<List<TargetTaskDataEntity>>
}