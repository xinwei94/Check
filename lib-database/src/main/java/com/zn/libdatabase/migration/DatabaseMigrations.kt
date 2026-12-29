package com.zn.libdatabase.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * 数据库升级
 */
object DatabaseMigrations {

    /**
     * 示例1: 表中新增字段
     */
    val EXAMPLE_MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                ALTER TABLE user
                ADD COLUMN phone TEXT
                """
            )
        }
    }

    /**
     * 示例2: 新增表
     */
    val EXAMPLE_MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE address(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    city TEXT
                )
                """
            )
        }
    }

    private val MIGRATION_1_2 = object : Migration(1, 2) {

        override fun migrate(db: SupportSQLiteDatabase) {

            db.execSQL(
                """
            CREATE TABLE IF NOT EXISTS countdown_info (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                text TEXT NOT NULL,
                createTime INTEGER NOT NULL,
                deadline INTEGER NOT NULL,
                style INTEGER NOT NULL
            )
            """.trimIndent()
            )
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS target_task (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    `desc` TEXT NOT NULL,
                    iconId INTEGER NOT NULL,
                    colorId INTEGER NOT NULL,
                    type INTEGER NOT NULL,
                    times INTEGER NOT NULL,
                    startTime INTEGER NOT NULL,
                    duration INTEGER NOT NULL,
                    createTime INTEGER NOT NULL,
                    updateTime INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS index_target_task_name ON target_task(name)"
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS plan_day (
                    date TEXT NOT NULL,
                    PRIMARY KEY(date)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS plan_day_task (
                    planDate TEXT NOT NULL,
                    taskId INTEGER NOT NULL,
                    startTime INTEGER NOT NULL,
                    duration INTEGER NOT NULL,
                    `desc` TEXT NOT NULL,
                    isCompleted INTEGER NOT NULL,
                    sortOrder INTEGER NOT NULL,
                    subtasks TEXT NOT NULL,
                    PRIMARY KEY(planDate, taskId, startTime),
                    FOREIGN KEY(planDate) REFERENCES plan_day(date) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(taskId) REFERENCES target_task(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_plan_day_task_taskId ON plan_day_task(taskId)")
        }
    }

    val ALL: Array<Migration> = arrayOf(
        MIGRATION_1_2,
        MIGRATION_2_3,
    )
}
