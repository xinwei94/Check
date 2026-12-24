package com.zn.check.person.backup

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.zn.check.base.fragment.BindingFragment
import com.zn.check.person.databinding.PersonFragmentBackupDatabaseBinding
import com.zn.libcommont.ext.click
import com.zn.libcommont.ext.showIfText
import com.zn.libcommont.ext.toDateString
import com.zn.libcommont.ext.toDateTimeString
import com.zn.libdatabase.backup.AppRestartManager
import com.zn.libdatabase.backup.BackupResult
import com.zn.libdatabase.backup.DatabaseBackupManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BackupDatabaseFragment : BindingFragment<PersonFragmentBackupDatabaseBinding>() {

    private val backupLauncher =
        registerForActivityResult(
            ActivityResultContracts.CreateDocument(
                "application/octet-stream"
            )
        ) { uri ->
            uri ?: return@registerForActivityResult
            lifecycleScope.launch {

                val result = DatabaseBackupManager.backup(
                    context = requireContext(),
                    uri = uri
                )

                when (result) {
                    is BackupResult.Success -> {
                        Toast.makeText(
                            requireContext(),
                            "备份成功",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    is BackupResult.Failure -> {
                        Toast.makeText(
                            requireContext(),
                            result.message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

    private val restoreLauncher =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            uri ?: return@registerForActivityResult
            lifecycleScope.launch {
                // 实际项目中这里应先进入恢复状态，
                // 暂停所有 Repository 写入及数据库 Flow。
                val result = DatabaseBackupManager.restore(
                    context = requireContext(),
                    uri = uri
                )

                when (result) {
                    is BackupResult.Success -> {
                        Toast.makeText(
                            requireContext(),
                            "恢复成功，即将重新启动应用",
                            Toast.LENGTH_SHORT
                        ).show()

                        delay(500)
                        AppRestartManager.restart(requireContext())
                    }

                    is BackupResult.Failure -> {
                        Toast.makeText(
                            requireContext(),
                            result.message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }

    private val inspectLauncher =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            uri ?: return@registerForActivityResult
            lifecycleScope.launch {

                val result = DatabaseBackupManager.inspect(
                    context = requireContext(),
                    uri = uri
                )

                if (result is BackupResult.Success) {
                    val metadata = result.metadata
                    Log.d("Backup", "数据库版本：${metadata.databaseVersion}")
                    Log.d("Backup", "App版本：${metadata.appVersion}")
                    Log.d("Backup", "备份时间：${metadata.backupTime}")
                    Log.d("Backup", "数据库大小：${metadata.databaseSize}")

                    setDescText(
                        "数据库版本：${metadata.databaseVersion}" + "\n" +
                                "App版本：${metadata.appVersion}" + "\n" +
                                "备份时间：${metadata.backupTime.toDateTimeString()}" + "\n" +
                                "数据库大小：${metadata.databaseSize}" + "\n"
                    )
                }
            }
        }

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ) = PersonFragmentBackupDatabaseBinding.inflate(inflater, container, false)

    override fun initView() {
        super.initView()
        binding.btnBackup.click {
            backup()
        }

        binding.btnInspect.click {
            inspect()
        }

        binding.btnRestore.click {
            restore()
        }
    }

    private fun backup() {
        backupLauncher.launch(
            "CheckApp_${System.currentTimeMillis()}.backup"
        )
    }

    private fun restore() {
        restoreLauncher.launch(
            arrayOf(
                "application/octet-stream",
                "*/*"
            )
        )
    }

    private fun inspect() {
        inspectLauncher.launch(
            arrayOf(
                "application/octet-stream",
                "*/*"
            )
        )
    }

    private fun setDescText(text: String) {
        binding.tvLoading.showIfText(text)
    }
}