package com.ksheerasagara.app.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun todayMillis(): Long = Calendar.getInstance().timeInMillis

fun monthRange(time: Long = todayMillis()): Pair<Long, Long> {
    val start = Calendar.getInstance().apply {
        timeInMillis = time
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val end = start.clone() as Calendar
    end.add(Calendar.MONTH, 1)
    end.add(Calendar.MILLISECOND, -1)
    return start.timeInMillis to end.timeInMillis
}

fun formatDate(time: Long): String = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(time)
fun formatMonth(time: Long): String = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(time)
