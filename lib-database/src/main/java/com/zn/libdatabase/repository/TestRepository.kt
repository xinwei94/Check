package com.zn.libdatabase.repository

import com.zn.libdatabase.db.DatabaseManager
import com.zn.libdatabase.entity.TestEntity

class TestRepository {

    private val testDao = DatabaseManager
        .database()
        .testDao()

    suspend fun insert(
        user: TestEntity
    ) = testDao.insert(user)

    suspend fun update(
        user: TestEntity
    ) = testDao.update(user)

    suspend fun delete(
        user: TestEntity
    ) = testDao.delete(user)

    suspend fun queryAll() =
        testDao.queryAll()

    suspend fun searchByName(keyword: String) =
        testDao.searchByName(keyword)

    suspend fun exists(name: String) =
        testDao.exists(name)
}