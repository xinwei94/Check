package com.zn.libdatabase.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.zn.libdatabase.db.AppDatabase
import com.zn.libdatabase.db.DatabaseManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest

/**
 * 备份、恢复、文件校验
 */


object DatabaseBackupManager {

    /**
     * 备份文件的文件标识（Magic Header / 魔数）
     * 作用：判断一个文件是不是由你的 App 生成的合法备份文件
     */
    private const val MAGIC = "PLNBACK1"
    private const val FORMAT_VERSION = 1

    private const val BUFFER_SIZE = 64 * 1024
    private const val MAX_METADATA_SIZE = 1024 * 1024

    private val mutex = kotlinx.coroutines.sync.Mutex()

    /**
     * 创建数据库备份
     *
     * @param context Context
     * @param uri SAF 创建的备份文件 Uri
     */
    suspend fun backup(
        context: Context,
        uri: Uri
    ): BackupResult = withContext(Dispatchers.IO) {
        mutex.withLock {
            val snapshot = File(
                context.cacheDir,
                "database_snapshot.tmp"
            )

            val backupFile = File(
                context.cacheDir,
                "database_backup.tmp"
            )

            var databaseClosed = false

            try {
                /*
                 * 1. 暂停数据库访问
                 *
                 * 调用前必须确保其他 Repository 写操作已经停止。
                 */
                val database = DatabaseManager.database()
                database.openHelper.writableDatabase
                    .query("PRAGMA wal_checkpoint(TRUNCATE)")
                    .use { cursor ->
                        check(
                            cursor.moveToFirst() &&
                                    cursor.getInt(0) == 0
                        ) {
                            "数据库 checkpoint 失败"
                        }
                    }

                /*
                 * 2. 关闭 Room
                 *
                 * 确保数据库文件不再被 Room 使用。
                 */
                DatabaseManager.close()
                databaseClosed = true
                val dbFile = DatabaseManager.databaseFile()
                check(dbFile.exists()) {
                    "数据库文件不存在"
                }
                DatabaseManager.deleteSidecarFiles()

                /*
                 * 3. 复制数据库快照
                 */
                dbFile.copyTo(
                    target = snapshot,
                    overwrite = true
                )

                val databaseSize = snapshot.length()
                check(databaseSize > 0) {
                    "数据库文件为空"
                }

                /*
                 * 4. 获取数据库版本
                 */
                val databaseVersion = SQLiteDatabase
                    .openDatabase(
                        snapshot.absolutePath,
                        null,
                        SQLiteDatabase.OPEN_READONLY
                    )
                    .use {
                        it.version
                    }

                /*
                 * 5. 计算 SHA-256
                 */
                val checksum = calculateSha256(snapshot)

                /*
                 * 6. 创建元数据
                 */
                val metadata = BackupMetadata(
                    formatVersion = FORMAT_VERSION,
                    databaseVersion = databaseVersion,
                    databaseName = DatabaseManager.databaseName(),
                    appVersion = getAppVersion(context),
                    backupTime = System.currentTimeMillis(),
                    databaseSize = databaseSize,
                    checksum = checksum
                )

                /*
                 * 7. 写入自定义备份文件
                 */
                writeBackupFile(
                    backupFile = backupFile,
                    metadata = metadata,
                    databaseFile = snapshot
                )

                /*
                 * 8. 输出到用户选择的位置
                 */
                val resolver = context.contentResolver

                val output = resolver.openOutputStream(uri, "w")
                    ?: error("无法创建备份文件")

                output.use {
                    backupFile.inputStream().use { input ->
                        input.copyTo(it, BUFFER_SIZE)
                    }
                }
                BackupResult.Success(metadata)

            } catch (e: Exception) {
                BackupResult.Failure(
                    message = e.message ?: "备份失败",
                    cause = e
                )

            } finally {
                snapshot.delete()
                backupFile.delete()

                /*
                 * 9. 备份结束后重新打开数据库
                 */
                if (databaseClosed) {
                    runCatching {
                        DatabaseManager.database()
                    }
                }
            }
        }
    }

    /**
     * 恢复数据库
     *
     * @param context Context
     * @param uri 用户选择的备份文件 Uri
     */
    suspend fun restore(
        context: Context,
        uri: Uri
    ): BackupResult = withContext(Dispatchers.IO) {

        mutex.withLock {
            val backupFile = File(
                context.cacheDir,
                "database_restore.backup"
            )

            val dbFile = DatabaseManager.databaseFile()
            val tempDatabase = File(
                dbFile.parentFile,
                "${dbFile.name}.restore"
            )

            val rollbackFile = File(
                dbFile.parentFile,
                "${dbFile.name}.rollback"
            )

            var oldDatabaseMoved = false
            var newDatabaseInstalled = false

            try {
                /*
                 * 1. 将用户选择的备份文件复制到内部临时文件
                 */
                val input = context.contentResolver
                    .openInputStream(uri)
                    ?: error("无法读取备份文件")

                input.use {
                    backupFile.outputStream().use { output ->
                        it.copyTo(output, BUFFER_SIZE)
                    }
                }

                /*
                 * 2. 解析备份文件并提取数据库
                 */
                val metadata = readBackupFile(
                    backupFile = backupFile,
                    databaseOutput = tempDatabase
                )

                /*
                 * 3. 验证数据库名称
                 */
                require(
                    metadata.databaseName ==
                            DatabaseManager.databaseName()
                ) {
                    "备份文件不属于当前数据库"
                }

                /*
                 * 4. 验证数据库版本
                 */
                require(
                    metadata.databaseVersion <=
                            AppDatabase.DATABASE_VERSION
                ) {
                    "备份数据库版本高于当前 App"
                }

                /*
                 * 5. SQLite 完整性检查
                 */
                checkSQLiteIntegrity(tempDatabase)

                /*
                 * 6. 关闭旧数据库
                 */
                DatabaseManager.close()

                /*
                 * 7. 清理旧数据库辅助文件
                 */
                DatabaseManager.deleteSidecarFiles()

                /*
                 * 8. 备份旧数据库
                 */
                rollbackFile.delete()

                if (dbFile.exists()) {
                    check(dbFile.renameTo(rollbackFile)) {
                        "保存原数据库失败"
                    }

                    oldDatabaseMoved = true
                }

                /*
                 * 9. 安装新数据库
                 */
                check(tempDatabase.renameTo(dbFile)) {
                    "安装数据库失败"
                }

                newDatabaseInstalled = true

                /*
                 * 10. 重新初始化 Room
                 *
                 * 如果备份数据库版本较低，
                 * 这里会执行配置好的 Migration。
                 */
                val database = DatabaseManager.database()

                val restoredVersion =
                    database.openHelper.writableDatabase.version

                check(
                    restoredVersion == AppDatabase.DATABASE_VERSION
                ) {
                    "数据库版本升级失败"
                }

                /*
                 * 11. 再次检查升级后的数据库
                 */
                checkSQLiteIntegrity(dbFile)

                /*
                 * 12. 恢复成功，删除旧数据库
                 */
                rollbackFile.delete()

                BackupResult.Success(metadata)

            } catch (e: Exception) {

                /*
                 * 13. 失败回滚
                 */
                try {
                    if (newDatabaseInstalled) {
                        DatabaseManager.close()
                        DatabaseManager.deleteSidecarFiles()
                        dbFile.delete()
                    }

                    if (oldDatabaseMoved && rollbackFile.exists()) {
                        check(rollbackFile.renameTo(dbFile)) {
                            "原数据库回滚失败"
                        }
                    }

                    /*
                     * 重新打开原数据库
                     */
                    if (dbFile.exists()) {
                        DatabaseManager.database()
                            .openHelper.writableDatabase
                    }

                } catch (rollbackError: Exception) {
                    e.addSuppressed(rollbackError)
                }

                BackupResult.Failure(
                    message = e.message ?: "恢复失败",
                    cause = e
                )

            } finally {

                backupFile.delete()
                tempDatabase.delete()

                /*
                 * 仅在没有完成新数据库安装时清理回滚文件。
                 */
                if (!newDatabaseInstalled) {
                    rollbackFile.delete()
                }
            }
        }
    }

    /**
     * 查看备份信息
     *
     * 不恢复数据库，不修改当前数据库。
     */
    suspend fun inspect(
        context: Context,
        uri: Uri
    ): BackupResult = withContext(Dispatchers.IO) {

        val tempFile = File(
            context.cacheDir,
            "database_inspect.tmp"
        )

        try {
            val input = context.contentResolver
                .openInputStream(uri)
                ?: error("无法读取备份文件")
            val metadata = input.use {
                readBackupMetadata(it)
            }

            BackupResult.Success(metadata)

        } catch (e: Exception) {
            BackupResult.Failure(
                message = e.message ?: "读取备份信息失败",
                cause = e
            )

        } finally {

            tempFile.delete()
        }
    }

    // =========================================================
    // 备份文件写入
    // =========================================================

    private fun writeBackupFile(
        backupFile: File,
        metadata: BackupMetadata,
        databaseFile: File
    ) {

        val json = JSONObject().apply {
            put("formatVersion", metadata.formatVersion)
            put("databaseVersion", metadata.databaseVersion)
            put("databaseName", metadata.databaseName)
            put("appVersion", metadata.appVersion)
            put("backupTime", metadata.backupTime)
            put("databaseSize", metadata.databaseSize)
            put("checksum", metadata.checksum)
        }

        val metadataBytes =
            json.toString().toByteArray(Charsets.UTF_8)

        DataOutputStream(
            backupFile.outputStream()
        ).use { output ->

            output.write(MAGIC.toByteArray(Charsets.US_ASCII))
            output.writeInt(FORMAT_VERSION)
            output.writeInt(metadataBytes.size)
            output.writeLong(databaseFile.length())

            output.write(metadataBytes)

            databaseFile.inputStream().use {
                it.copyTo(output, BUFFER_SIZE)
            }

            output.flush()
        }
    }

    // =========================================================
    // 备份文件读取
    // =========================================================

    private fun readBackupFile(
        backupFile: File,
        databaseOutput: File
    ): BackupMetadata {

        val metadata = DataInputStream(
            backupFile.inputStream()
        ).use { input ->

            val metadata = readHeaderAndMetadata(input)

            require(metadata.databaseSize > 0) {
                "数据库文件为空"
            }

            databaseOutput.outputStream().use { output ->

                copyExactly(
                    input = input,
                    output = output,
                    size = metadata.databaseSize
                )
            }

            require(input.read() == -1) {
                "备份文件包含异常尾部数据"
            }

            metadata
        }

        /*
         * 验证 SHA-256
         */
        require(
            calculateSha256(databaseOutput)
                .equals(metadata.checksum, ignoreCase = true)
        ) {
            "备份文件校验失败"
        }

        return metadata
    }

    /**
     * 只读取 Header 和 Metadata
     *
     * inspect() 使用，不提取数据库内容。
     */
    private fun readBackupMetadata(
        input: InputStream
    ): BackupMetadata {

        return DataInputStream(input).use { data ->

            val metadata = readHeaderAndMetadata(data)
            require(metadata.databaseSize > 0) {
                "数据库文件为空"
            }

            val remaining = metadata.databaseSize
            val digest = MessageDigest.getInstance("SHA-256")

            val buffer = ByteArray(BUFFER_SIZE)

            var countTotal = 0L
            var remainingBytes = remaining

            while (remainingBytes > 0) {
                val count = data.read(
                    buffer,
                    0,
                    minOf(buffer.size.toLong(), remainingBytes).toInt()
                )

                require(count > 0) {
                    "备份文件不完整"
                }

                digest.update(buffer, 0, count)

                countTotal += count
                remainingBytes -= count
            }

            require(data.read() == -1) {
                "备份文件包含异常尾部数据"
            }

            val checksum = digest.digest().joinToString("") {
                "%02x".format(it)
            }

            require(
                checksum.equals(metadata.checksum, ignoreCase = true)
            ) {
                "备份文件校验失败"
            }

            metadata
        }
    }

    private fun readHeaderAndMetadata(
        input: DataInputStream
    ): BackupMetadata {

        /*
         * Magic Header
         */
        val magic = ByteArray(8)

        input.readFully(magic)
        require(
            String(magic, Charsets.US_ASCII) == MAGIC
        ) {
            "无效的备份文件"
        }

        /*
         * Format Version
         */
        val formatVersion = input.readInt()
        require(formatVersion == FORMAT_VERSION) {
            "不支持的备份文件格式"
        }

        /*
         * Metadata Length
         */
        val metadataLength = input.readInt()
        require(metadataLength in 1..MAX_METADATA_SIZE) {
            "备份元数据长度异常"
        }

        /*
         * Database Length
         */
        val databaseLength = input.readLong()
        require(databaseLength > 0) {
            "数据库长度异常"
        }

        /*
         * Metadata JSON
         */
        val metadataBytes = ByteArray(metadataLength)
        input.readFully(metadataBytes)

        val json = JSONObject(
            String(metadataBytes, Charsets.UTF_8)
        )

        val metadata = BackupMetadata(
            formatVersion = json.getInt("formatVersion"),
            databaseVersion = json.getInt("databaseVersion"),
            databaseName = json.getString("databaseName"),
            appVersion = json.getString("appVersion"),
            backupTime = json.getLong("backupTime"),
            databaseSize = json.getLong("databaseSize"),
            checksum = json.getString("checksum")
        )

        require(metadata.formatVersion == formatVersion) {
            "备份格式版本不匹配"
        }

        require(metadata.databaseSize == databaseLength) {
            "数据库文件大小不匹配"
        }

        return metadata
    }

    /**
     * 精确复制指定字节数
     */
    private fun copyExactly(
        input: InputStream,
        output: OutputStream,
        size: Long
    ) {

        val buffer = ByteArray(BUFFER_SIZE)
        var remaining = size
        while (remaining > 0) {
            val count = input.read(
                buffer,
                0,
                minOf(buffer.size.toLong(), remaining).toInt()
            )

            require(count > 0) {
                "备份文件不完整"
            }

            output.write(buffer, 0, count)

            remaining -= count
        }
    }

    // =========================================================
    // 数据校验
    // =========================================================

    private fun calculateSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count == -1) break
                digest.update(buffer, 0, count)
            }
        }

        return digest.digest().joinToString("") {
            "%02x".format(it)
        }
    }

    /**
     * SQLite 完整性检查
     */
    private fun checkSQLiteIntegrity(file: File) {
        val header = ByteArray(16)
        DataInputStream(file.inputStream()).use {
            it.readFully(header)
        }

        require(
            String(header, Charsets.US_ASCII) ==
                    "SQLite format 3\u0000"
        ) {
            "不是有效的 SQLite 数据库"
        }

        SQLiteDatabase.openDatabase(
            file.absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY
        ).use { db ->

            db.rawQuery(
                "PRAGMA integrity_check",
                null
            ).use { cursor ->

                require(cursor.moveToFirst()) {
                    "SQLite 完整性检查失败"
                }

                require(cursor.getString(0) == "ok") {
                    "SQLite 数据库已损坏"
                }
            }
        }
    }

    // =========================================================
    // 其他
    // =========================================================

    private fun getAppVersion(context: Context): String {
        return context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "unknown"
    }
}
