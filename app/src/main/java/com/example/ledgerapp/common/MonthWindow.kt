package com.example.ledgerapp.common

import java.time.LocalDate
import java.time.ZoneId

data class MonthWindow(
    val monthKey: String,
    val startAt: Long,
    val endAtExclusive: Long,
)

fun currentMonthWindow(zoneId: ZoneId = ZoneId.systemDefault()): MonthWindow {
    return monthWindow(0, zoneId)
}

fun monthWindow(offsetMonths: Int, zoneId: ZoneId = ZoneId.systemDefault()): MonthWindow {
    val today = LocalDate.now(zoneId)
    val monthStart = today.withDayOfMonth(1).plusMonths(offsetMonths.toLong())
    val nextMonthStart = monthStart.plusMonths(1)

    return MonthWindow(
        monthKey = "%04d-%02d".format(monthStart.year, monthStart.monthValue),
        startAt = monthStart.atStartOfDay(zoneId).toInstant().toEpochMilli(),
        endAtExclusive = nextMonthStart.atStartOfDay(zoneId).toInstant().toEpochMilli(),
    )
}
