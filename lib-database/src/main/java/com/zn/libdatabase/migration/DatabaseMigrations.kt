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

    val ALL: Array<Migration> = arrayOf(
        MIGRATION_1_2,
    )
}