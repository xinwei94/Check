package com.zn.libdatabase.db

import android.content.Context
import androidx.room.Room
import com.zn.libdatabase.migration.DatabaseMigrations
import java.io.File

object DatabaseManager {

    private const val DATABASE_NAME = "app.db"

    @Volatile
    private var instance: AppDatabase? = null

    private lateinit var appContext: Context

    /**
     * Application 中初始化
     */
    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    /**
     * 获取数据库实例
     */
    fun database(): AppDatabase {
        check(::appContext.isInitialized) {
            "DatabaseManager has not been initialized"
        }

        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .addMigrations(*DatabaseMigrations.ALL)
                .build()
                .also {
                    instance = it
                }
        }
    }

    /**
     * 关闭数据库
     */
    @Synchronized
    fun close() {
        instance?.close()
        instance = null
    }

    /**
     * 获取数据库文件
     */
    fun databaseFile(): File {
        check(::appContext.isInitialized)
        return appContext.getDatabasePath(DATABASE_NAME)
    }

    /**
     * 清理 SQLite 辅助文件
     */
    fun deleteSidecarFiles() {
        val dbFile = databaseFile()
        File("${dbFile.path}-wal").delete()
        File("${dbFile.path}-shm").delete()
        File("${dbFile.path}-journal").delete()
    }

    fun databaseName() = DATABASE_NAME
}