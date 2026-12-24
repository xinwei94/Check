package com.zn.libdatabase.backup

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

/**
 * 恢复成功后，需要重新启动 App。
 *
 * 这里使用 AlarmManager 安排一个新的启动请求，然后结束当前进程
 */
object AppRestartManager {

    fun restart(context: Context) {

        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?: return

        launchIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        )

        val pendingIntent = PendingIntent.getActivity(
            context,
            1001,
            launchIntent,
            PendingIntent.FLAG_CANCEL_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC,
            System.currentTimeMillis() + 1000,
            pendingIntent
        )

        kotlin.system.exitProcess(0)
    }
}
