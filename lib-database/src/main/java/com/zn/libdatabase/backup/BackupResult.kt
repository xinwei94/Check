package com.zn.libdatabase.backup


sealed class BackupResult {

    data class Success(
        val metadata: BackupMetadata
    ) : BackupResult()

    data class Failure(
        val message: String,
        val cause: Throwable? = null
    ) : BackupResult()
}
