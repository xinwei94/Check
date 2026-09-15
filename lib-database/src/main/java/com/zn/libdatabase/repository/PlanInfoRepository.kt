package com.zn.libdatabase.repository

import com.zn.libdatabase.db.DatabaseManager
import com.zn.libdatabase.entity.PlanInfoEntity

class PlanInfoRepository {

    private val planInfoDao = DatabaseManager
        .database()
        .planInfoDao()

    suspend fun insert(
        info: PlanInfoEntity
    ) = planInfoDao.insert(info)

    suspend fun delete(
        info: PlanInfoEntity
    ) = planInfoDao.delete(info)

    suspend fun update(
        info: PlanInfoEntity
    ) = planInfoDao.update(info)

    suspend fun queryAll() =
        planInfoDao.queryAll()

    suspend fun queryByType(type: Int) =
        planInfoDao.queryByType(type)

    suspend fun queryPage(type: Int, offset: Int, limit: Int) =
        planInfoDao.queryPage(type, offset, limit)

    suspend fun exists(info: PlanInfoEntity) =
        planInfoDao.exists(info.type, info.startTime, info.endTime)

    suspend fun exists(type: Int, startTime: Long, endTime: Long) =
        planInfoDao.exists(type, startTime, endTime)
}