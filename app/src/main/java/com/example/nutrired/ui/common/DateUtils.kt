package com.example.nutrired.ui.common

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val PATTERN = "yyyy-MM-dd"
private const val DAY_MILLIS = 86_400_000L

private fun utcFormat() = SimpleDateFormat(PATTERN, Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
    isLenient = false
}

fun formatDate(millis: Long): String = utcFormat().format(Date(millis))

fun daysUntil(date: String): Int? {
    val parsed = runCatching { utcFormat().parse(date) }.getOrNull() ?: return null
    val local = Calendar.getInstance()
    val todayUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH)
        )
    }
    return ((parsed.time - todayUtc.timeInMillis) / DAY_MILLIS).toInt()
}