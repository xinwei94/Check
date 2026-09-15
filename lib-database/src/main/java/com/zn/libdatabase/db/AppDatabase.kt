package com.zn.libdatabase.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.zn.libdatabase.converter.AppConverters
import com.zn.libdatabase.dao.CountdownInfoDao
import com.zn.libdatabase.dao.PlanInfoDao
import com.zn.libdatabase.dao.TargetInfoDao
import com.zn.libdatabase.dao.TargetTypeDao
import com.zn.libdatabase.dao.TestDao
import com.zn.libdatabase.entity.CountdownInfoEntity
import com.zn.libdatabase.entity.PlanInfoEntity
import com.zn.libdatabase.entity.TargetInfoEntity
import com.zn.libdatabase.entity.TargetTypeEntity
import com.zn.libdatabase.entity.TestEntity


@Database(
    entities = [
        TestEntity::class,
        TargetTypeEntity::class,
        TargetInfoEntity::class,
        PlanInfoEntity::class,
        CountdownInfoEntity::class,
    ],
    version = 2,
    exportSchema = false //TODO
)
@TypeConverters(AppConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun testDao(): TestDao

    abstract fun targetTypeDao(): TargetTypeDao

    abstract fun targetInfoDao(): TargetInfoDao

    abstract fun planInfoDao(): PlanInfoDao

    abstract fun countdownInfoDao(): CountdownInfoDao
}