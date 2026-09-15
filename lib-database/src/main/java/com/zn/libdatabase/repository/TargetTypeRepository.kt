package com.zn.libdatabase.repository

import com.zn.libdatabase.db.DatabaseManager
import com.zn.libdatabase.entity.TargetTypeEntity
import kotlinx.coroutines.flow.Flow

class TargetTypeRepository {

    private val targetTypeDao = DatabaseManager
        .database()
        .targetTypeDao()

    suspend fun insert(
        type: TargetTypeEntity
    ) = targetTypeDao.insert(type)

    suspend fun insertAll(
        list: List<TargetTypeEntity>
    ) = targetTypeDao.insertAll(list)

    suspend fun insertUserType(
        name: String
    ) {
        val nextId = targetTypeDao.getMaxUserTypeId() + 1
        targetTypeDao.insert(
            TargetTypeEntity(
                id = nextId,
                name = name,
                isSystem = false
            )
        )
    }

    suspend fun update(
        type: TargetTypeEntity
    ) = targetTypeDao.update(type)

    suspend fun delete(
        type: TargetTypeEntity
    ) = targetTypeDao.delete(type)

    suspend fun querySystemTypes() =
        targetTypeDao.querySystemTypes()

    suspend fun queryUserTypes() =
        targetTypeDao.queryUserTypes()

    suspend fun queryAllTypes() =
        targetTypeDao.queryAllTypes()

    suspend fun queryById(id: Long) =
        targetTypeDao.queryById(id)

    /**
     * 实时监听
     */
    fun observeSystemTypes(): Flow<List<TargetTypeEntity>> {
        return targetTypeDao.observeSystemTypes()
    }

    fun observeUserTypes(): Flow<List<TargetTypeEntity>> {
        return targetTypeDao.observeUserTypes()
    }

    fun observeAllTypes(): Flow<List<TargetTypeEntity>> {
        return targetTypeDao.observeAllTypes()
    }
}