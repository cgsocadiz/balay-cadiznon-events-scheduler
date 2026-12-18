package com.cgso.balaycadiznoneventsscheduler.util

import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

object Formatters {
    private val philippinesLocale = Locale.forLanguageTag("en-PH")
    private val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
    private val fullDateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH)
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

    fun formatPeso(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(philippinesLocale).apply {
            minimumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
            maximumFractionDigits = 2
        }
        return "₱${formatter.format(amount)}"
    }

    fun formatPesoDetailed(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(philippinesLocale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "₱${formatter.format(amount)}"
    }

    fun formatDate(date: LocalDate): String = date.format(dateFormatter)

    fun formatFullDate(date: LocalDate): String = date.format(fullDateFormatter)

    fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

    fun formatTime(time: LocalTime): String = time.format(timeFormatter)

    fun formatMonthYear(yearMonth: YearMonth): String = yearMonth.format(monthYearFormatter)

    fun formatTimestampDate(timestamp: Timestamp, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val dt = timestampToLocalDateTime(timestamp, zoneId)
        return dt.toLocalDate().format(dateFormatter)
    }

    fun formatEventTimeRange(
        start: Timestamp,
        end: Timestamp,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val startDt = timestampToLocalDateTime(start, zoneId)
        val endDt = timestampToLocalDateTime(end, zoneId)
        return if (startDt.toLocalDate() == endDt.toLocalDate()) {
            "${startDt.toLocalTime().format(timeFormatter)} – ${endDt.toLocalTime().format(timeFormatter)}"
        } else {
            "${startDt.toLocalDate().format(shortDateFormatter)} ${startDt.toLocalTime().format(timeFormatter)} – " +
                "${endDt.toLocalDate().format(shortDateFormatter)} ${endDt.toLocalTime().format(timeFormatter)}"
        }
    }

    fun formatEventDateAndTime(
        start: Timestamp,
        end: Timestamp,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val startDt = timestampToLocalDateTime(start, zoneId)
        val endDt = timestampToLocalDateTime(end, zoneId)
        return if (startDt.toLocalDate() == endDt.toLocalDate()) {
            "${startDt.toLocalDate().format(fullDateFormatter)} • ${startDt.toLocalTime().format(timeFormatter)} – ${endDt.toLocalTime().format(timeFormatter)}"
        } else {
            "${startDt.toLocalDate().format(dateFormatter)} ${startDt.toLocalTime().format(timeFormatter)} – " +
                "${endDt.toLocalDate().format(dateFormatter)} ${endDt.toLocalTime().format(timeFormatter)}"
        }
    }

    fun timestampToLocalDateTime(
        timestamp: Timestamp,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalDateTime = LocalDateTime.ofInstant(
        Instant.ofEpochSecond(timestamp.seconds, timestamp.nanoseconds.toLong()),
        zoneId
    )

    fun localDateTimeToTimestamp(
        date: LocalDate,
        time: LocalTime,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Timestamp {
        val instant = LocalDateTime.of(date, time).atZone(zoneId).toInstant()
        return Timestamp(Date.from(instant))
    }
}
