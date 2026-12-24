package com.zn.check.target.utils

private const val MILLIS_PER_MINUTE = 60_000L
private const val MINUTES_PER_DAY = 24 * 60

/**
 * 一天内时间转换（00：00~23：59）
 * 毫秒数：`00:00` = 0L，`23:59` = 86_340_000L
 */
fun timeToLong(hour: Int, minute: Int): Long {
    if (hour in 0..23 && minute in 0..59) {
        return (hour * 60L + minute) * MILLIS_PER_MINUTE
    }
    return 0L
}

fun longToTime(value: Long): Pair<Int, Int> {
    if (value !in 0 until MINUTES_PER_DAY * MILLIS_PER_MINUTE) {
        return 0 to 0
    }
    val totalMinutes = value / MILLIS_PER_MINUTE
    return (totalMinutes / 60).toInt() to (totalMinutes % 60).toInt()

}

fun longToTimeStr(value: Long): String {
    val (hour, minute) = longToTime(value)
    return "%02d:%02d".format(hour, minute)
}