package com.zn.libdatabase.repository

import com.zn.libdatabase.db.DatabaseManager
import com.zn.libdatabase.entity.CountdownInfoEntity

class CountdownInfoRepository {

    private val countdownDao = DatabaseManager
        .database()
        .countdownInfoDao()

    suspend fun insert(
        info: CountdownInfoEntity
    ) = countdownDao.insert(info)

    suspend fun update(
        info: CountdownInfoEntity
    ) = countdownDao.update(info)

    suspend fun delete(
        info: CountdownInfoEntity
    ) = countdownDao.delete(info)

    suspend fun queryAll() =
        countdownDao.queryAll()

    suspend fun queryByText(text: String) =
        countdownDao.queryByText(text)

    suspend fun queryPage(offset: Int, limit: Int) =
        countdownDao.queryPage(offset, limit)

    suspend fun queryPageOrderByDeadline(offset: Int, limit: Int) =
        countdownDao.queryPageOrderByDeadline(offset, limit)

    suspend fun exists(text: String) =
        countdownDao.exists(text)
}