package com.zn.libdatabase.db

import android.content.Context
import androidx.room.Room
import com.zn.libdatabase.migration.DatabaseMigrations

object DatabaseManager {

    @Volatile
    private var database: AppDatabase? = null

    fun init(context: Context) {

        if (database == null) {
            synchronized(this) {
                if (database == null) {
                    database = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "app.db"
                    )
                        .addMigrations(*DatabaseMigrations.ALL)
                        .build()
                }
            }
        }
    }

    fun database(): AppDatabase {
        return requireNotNull(database) {
            "DatabaseManager.init() must be called first."
        }
    }
}