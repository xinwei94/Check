package com.zn.libcommont.ext

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")

/**
 * 获取某天开始结束时间戳
 *
 * 1.获取今天
 * val today = LocalDate.now() //LocalDate.of(2026, 7, 3)
 * val start = today.startOfDayMillis()
 * val end = today.endOfDayMillis()
 *
 * 2.根据时间戳获取当天开始结束
 * val timestamp = System.currentTimeMillis()
 * val start = timestamp.startOfDayMillis()
 * val end = timestamp.endOfDayMillis()
 */
fun LocalDate.startMillis(): Long =
    atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

fun LocalDate.endMillis(): Long =
    atTime(LocalTime.MAX)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

fun Long.dayStartMillis(): Long =
    toLocalDate().startMillis()

fun Long.dayEndMillis(): Long =
    toLocalDate().endMillis()

/**
 * 获取当前年月日
 */
fun currentYear() = LocalDate.now().year

fun currentMonth() = LocalDate.now().monthValue

fun currentDay() = LocalDate.now().dayOfMonth

fun currentDateString() = LocalDate.now().format(DATE_FORMATTER)

fun currentYmd(): Triple<Int, Int, Int> {
    val date = LocalDate.now()
    return Triple(date.year, date.monthValue, date.dayOfMonth)
}

/**
 * 获取当前日期往后 n 天
 */
fun Int.daysLater(): LocalDate =
    LocalDate.now().plusDays(toLong())

/**
 * 获取当前日期往前 n 天
 */
fun Int.daysAgo(): LocalDate =
    LocalDate.now().minusDays(toLong())

/**
 * 毫秒时间戳转换为 "yyyy-MM-dd" 格式
 */
fun Long.toDateString(
    zoneId: ZoneId = ZoneId.systemDefault()
): String {
    return Instant.ofEpochMilli(this)
        .atZone(zoneId)
        .toLocalDate()
        .format(DATE_FORMATTER)
}

/**
 * 支持任意格式
 *
 * timestamp.format("yyyy-MM-dd")
 * timestamp.format("yyyy/MM/dd")
 * timestamp.format("yyyy-MM-dd HH:mm:ss")
 * timestamp.format("MM月dd日")
 * timestamp.format("EEEE")      // 星期几
 */
fun Long.format(
    pattern: String,
    zoneId: ZoneId = ZoneId.systemDefault()
): String {
    return Instant.ofEpochMilli(this)
        .atZone(zoneId)
        .format(DateTimeFormatter.ofPattern(pattern))
}

fun Long.toDateString() = format("yyyy-MM-dd")

fun Long.toDateTimeString() = format("yyyy-MM-dd HH:mm:ss")

fun Long.toTimeString() = format("HH:mm:ss")

/**
 * 昨天 今天 明天
 */
fun Long.isToday(): Boolean {
    return toLocalDate() == LocalDate.now()
}

fun Long.isYesterday(): Boolean {
    return toLocalDate() == LocalDate.now().minusDays(1)
}

fun Long.isTomorrow(): Boolean {
    return toLocalDate() == LocalDate.now().plusDays(1)
}

/**
 * 计算日期差，判断「前天」「后天」
 *
 * when (timestamp.dayOffset()) {
 *     -2L -> "前天"
 *     -1L -> "昨天"
 *      0L -> "今天"
 *      1L -> "明天"
 *      2L -> "后天"
 *     else -> timestamp.toDateString()
 * }
 */
fun Long.dayOffset(): Long {
    return ChronoUnit.DAYS.between(
        LocalDate.now(),
        toLocalDate()
    )
}