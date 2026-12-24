package com.zn.libdatabase.backup

/**
 * 备份文件的元数据
 */

data class BackupMetadata(

    /**
     * 备份文件格式版本
     */
    val formatVersion: Int,

    /**
     * Room 数据库版本
     */
    val databaseVersion: Int,

    /**
     * 数据库名称
     */
    val databaseName: String,

    /**
     * App 版本
     */
    val appVersion: String,

    /**
     * 备份时间
     */
    val backupTime: Long,

    /**
     * 数据库文件大小
     */
    val databaseSize: Long,

    /**
     * SHA-256
     */
    val checksum: String
)
