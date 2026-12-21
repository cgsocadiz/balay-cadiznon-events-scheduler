package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ProjectedDayEvent(
    val sequenceNumber: Int,
    val event: EventBooking,
    val startMinute: Int,
    val endMinute: Int,
    val ringLevel: Int,
    val gapFromPreviousMinutes: Int?,
    val gapStartMinute: Int?,
    val gapEndMinute: Int?
) {
    val durationMinutes: Int
        get() = (endMinute - startMinute).coerceAtLeast(1)

    val overlapsPrevious: Boolean
        get() = (gapFromPreviousMinutes ?: 0) < 0
}

data class DayScheduleProjection(
    val activeEvents: List<ProjectedDayEvent>,
    val cancelledEvents: List<EventBooking>,
    val totalBookedMinutes: Int
)

object ScheduleProjection {
    private val shortTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)

    fun projectDay(
        events: List<EventBooking>,
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DayScheduleProjection {
        val sorted = events.sortedBy { it.startTime.seconds }
        val active = sorted.filter { it.status != EventStatus.CANCELLED }
        val cancelled = sorted.filter { it.status == EventStatus.CANCELLED }

        if (active.isEmpty()) {
            return DayScheduleProjection(
                activeEvents = emptyList(),
                cancelledEvents = cancelled,
                totalBookedMinutes = 0
            )
        }

        val dayStart = date.atStartOfDay()
        val dayEnd = date.plusDays(1).atStartOfDay()

        val rawWindows = active.map { event ->
            val startDt = event.startLocalDateTime(zoneId)
            val endDt = event.endLocalDateTime(zoneId)

            val clippedStartMin = when {
                startDt.isBefore(dayStart) -> 0
                startDt.isAfter(dayEnd) -> 1440
                else -> startDt.hour * 60 + startDt.minute
            }.coerceIn(0, 1439)

            val clippedEndMin = when {
                endDt.isAfter(dayEnd) || endDt == dayEnd -> 1440
                endDt.isBefore(dayStart) -> 0
                else -> endDt.hour * 60 + endDt.minute
            }.coerceIn(clippedStartMin + 1, 1440)

            event to (clippedStartMin to clippedEndMin)
        }.sortedWith(compareBy({ it.second.first }, { it.second.second }))

        // Assign ringLevel (0 = outer ring, 1 = inner ring when overlapping an earlier ring-0 interval)
        var ring0MaxEnd = -1
        var prevEndMax = -1
        val projected = mutableListOf<ProjectedDayEvent>()

        rawWindows.forEachIndexed { idx, (event, window) ->
            val (startMin, endMin) = window
            val ringLevel = if (startMin < ring0MaxEnd) 1 else 0
            if (ringLevel == 0) {
                ring0MaxEnd = maxOf(ring0MaxEnd, endMin)
            }

            val gapMinutes: Int?
            val gapStart: Int?
            val gapEnd: Int?
            if (idx == 0) {
                gapMinutes = null
                gapStart = null
                gapEnd = null
            } else {
                val delta = startMin - prevEndMax
                gapMinutes = delta
                if (delta > 0) {
                    gapStart = prevEndMax
                    gapEnd = startMin
                } else {
                    gapStart = minOf(startMin, prevEndMax)
                    gapEnd = maxOf(startMin, minOf(endMin, prevEndMax))
                }
            }
            prevEndMax = maxOf(prevEndMax, endMin)

            projected.add(
                ProjectedDayEvent(
                    sequenceNumber = idx + 1,
                    event = event,
                    startMinute = startMin,
                    endMinute = endMin,
                    ringLevel = ringLevel,
                    gapFromPreviousMinutes = gapMinutes,
                    gapStartMinute = gapStart,
                    gapEndMinute = gapEnd
                )
            )
        }

        val mergedMinutes = computeMergedMinutes(rawWindows.map { it.second })

        return DayScheduleProjection(
            activeEvents = projected,
            cancelledEvents = cancelled,
            totalBookedMinutes = mergedMinutes
        )
    }

    private fun computeMergedMinutes(intervals: List<Pair<Int, Int>>): Int {
        if (intervals.isEmpty()) return 0
        val sorted = intervals.sortedBy { it.first }
        var total = 0
        var curStart = sorted.first().first
        var curEnd = sorted.first().second
        for (i in 1 until sorted.size) {
            val (s, e) = sorted[i]
            if (s <= curEnd) {
                curEnd = maxOf(curEnd, e)
            } else {
                total += (curEnd - curStart)
                curStart = s
                curEnd = e
            }
        }
        total += (curEnd - curStart)
        return total
    }

    fun formatDuration(minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }
    }

    fun formatMinuteOfDay(minute: Int): String {
        val clamped = minute.coerceIn(0, 1440)
        if (clamped == 1440) return "12:00 MN"
        val time = LocalTime.of(clamped / 60, clamped % 60)
        return time.format(shortTimeFormatter)
    }
}

enum class TodayEventPhase {
    LIVE,
    UPCOMING,
    COMPLETED
}

data class TodayScheduleItem(
    val event: EventBooking,
    val phase: TodayEventPhase,
    val progressFraction: Float,
    val remainingMinutes: Long,
    val minutesUntilStart: Long
)

data class DashboardSnapshot(
    val today: LocalDate,
    val todayItems: List<TodayScheduleItem>,
    val liveNowItems: List<TodayScheduleItem>,
    val upcomingTodayItems: List<TodayScheduleItem>,
    val completedTodayItems: List<TodayScheduleItem>,
    val nextUpcomingEvent: EventBooking?,
    val minutesUntilNextUpcoming: Long?,
    val upcomingAfterToday: List<EventBooking>,
    val next7DaysCount: Int,
    val thisMonthCount: Int,
    val tentativeActiveCount: Int
)

object DashboardProjection {
    fun build(
        events: List<EventBooking>,
        now: LocalDateTime = LocalDateTime.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DashboardSnapshot {
        val today = now.toLocalDate()
        val currentMonth = YearMonth.from(today)

        val activeSorted = events
            .asSequence()
            .filter { it.status != EventStatus.CANCELLED }
            .sortedBy { it.startTime.seconds }
            .toList()

        val todayItems = activeSorted
            .filter { it.coversDate(today, zoneId) }
            .map { event ->
                val startDt = event.startLocalDateTime(zoneId)
                val endDt = event.endLocalDateTime(zoneId)
                val phase = when {
                    !now.isBefore(startDt) && now.isBefore(endDt) -> TodayEventPhase.LIVE
                    startDt.isAfter(now) -> TodayEventPhase.UPCOMING
                    else -> TodayEventPhase.COMPLETED
                }
                val totalMinutes = Duration.between(startDt, endDt).toMinutes().coerceAtLeast(1L)
                val elapsedMinutes = Duration.between(startDt, now).toMinutes().coerceIn(0L, totalMinutes)
                val progress = if (phase == TodayEventPhase.LIVE) {
                    (elapsedMinutes.toFloat() / totalMinutes.toFloat()).coerceIn(0f, 1f)
                } else if (phase == TodayEventPhase.COMPLETED) {
                    1f
                } else {
                    0f
                }
                val remaining = Duration.between(now, endDt).toMinutes().coerceAtLeast(0L)
                val untilStart = Duration.between(now, startDt).toMinutes().coerceAtLeast(0L)
                TodayScheduleItem(
                    event = event,
                    phase = phase,
                    progressFraction = progress,
                    remainingMinutes = remaining,
                    minutesUntilStart = untilStart
                )
            }

        val liveNowItems = todayItems.filter { it.phase == TodayEventPhase.LIVE }
        val upcomingTodayItems = todayItems.filter { it.phase == TodayEventPhase.UPCOMING }
        val completedTodayItems = todayItems.filter { it.phase == TodayEventPhase.COMPLETED }

        val nextUpcomingEvent = activeSorted.firstOrNull {
            it.startLocalDateTime(zoneId).isAfter(now)
        }
        val minutesUntilNextUpcoming = nextUpcomingEvent?.let {
            Duration.between(now, it.startLocalDateTime(zoneId)).toMinutes().coerceAtLeast(0L)
        }

        val upcomingAfterToday = activeSorted
            .filter { it.startLocalDateTime(zoneId).toLocalDate().isAfter(today) }
            .take(5)

        val next7DaysDates = (0L..6L).map { today.plusDays(it) }.toSet()
        val next7DaysCount = activeSorted.count { event ->
            event.coveredDates(zoneId).any { it in next7DaysDates }
        }

        val thisMonthCount = activeSorted.count { event ->
            event.coveredDates(zoneId).any { YearMonth.from(it) == currentMonth }
        }

        val tentativeActiveCount = activeSorted.count { event ->
            event.status == EventStatus.TENTATIVE && event.endLocalDateTime(zoneId).isAfter(now)
        }

        return DashboardSnapshot(
            today = today,
            todayItems = todayItems,
            liveNowItems = liveNowItems,
            upcomingTodayItems = upcomingTodayItems,
            completedTodayItems = completedTodayItems,
            nextUpcomingEvent = nextUpcomingEvent,
            minutesUntilNextUpcoming = minutesUntilNextUpcoming,
            upcomingAfterToday = upcomingAfterToday,
            next7DaysCount = next7DaysCount,
            thisMonthCount = thisMonthCount,
            tentativeActiveCount = tentativeActiveCount
        )
    }
}

