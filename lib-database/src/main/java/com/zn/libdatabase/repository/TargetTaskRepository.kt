package com.zn.libdatabase.repository

import com.zn.libdatabase.db.DatabaseManager
import com.zn.libdatabase.entity.TargetTaskDataEntity
import kotlinx.coroutines.flow.Flow

class TargetTaskRepository {

    private val targetTaskDao = DatabaseManager
        .database()
        .targetTaskDao()

    suspend fun insert(
        type: TargetTaskDataEntity
    ) = targetTaskDao.insert(type)

    suspend fun insertAll(
        list: List<TargetTaskDataEntity>
    ) = targetTaskDao.insertAll(list)

    suspend fun update(
        type: TargetTaskDataEntity
    ) = targetTaskDao.update(type)

    suspend fun delete(
        type: TargetTaskDataEntity
    ) = targetTaskDao.delete(type)

    suspend fun queryTasks() =
        targetTaskDao.queryTasks()

    suspend fun queryById(id: Long) =
        targetTaskDao.queryById(id)

    suspend fun searchByName(keyword: String) =
        targetTaskDao.searchByName(keyword)

    suspend fun exists(name: String) =
        targetTaskDao.exists(name) > 0

    /**
     * 实时监听
     */
    fun observeTasks(): Flow<List<TargetTaskDataEntity>> {
        return targetTaskDao.observeTasks()
    }
}