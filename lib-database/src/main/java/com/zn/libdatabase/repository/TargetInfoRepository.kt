package com.zn.libdatabase.repository

import com.zn.libdatabase.db.DatabaseManager
import com.zn.libdatabase.entity.TargetInfoEntity

class TargetInfoRepository {

    private val targetInfoDao = DatabaseManager
        .database()
        .targetInfoDao()

    suspend fun insert(
        info: TargetInfoEntity
    ) = targetInfoDao.insert(info)

    suspend fun delete(
        info: TargetInfoEntity
    ) = targetInfoDao.delete(info)

    suspend fun update(
        info: TargetInfoEntity
    ) = targetInfoDao.update(info)

    suspend fun queryAll() =
        targetInfoDao.queryAll()

    suspend fun queryByType(typeId: Long) =
        targetInfoDao.queryByType(typeId)

    suspend fun queryByIds(ids: List<Long>) =
        targetInfoDao.queryByIds(ids)

    suspend fun searchByName(keyword: String) =
        targetInfoDao.searchByName(keyword)

    suspend fun exists(name: String) =
        targetInfoDao.exists(name)
}