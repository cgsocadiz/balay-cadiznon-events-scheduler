package com.cgso.balaycadiznoneventsscheduler

import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.MemberRole
import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.DashboardProjection
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.ScheduleProjection
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.TodayEventPhase
import com.cgso.balaycadiznoneventsscheduler.ui.theme.UiScale
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class EventBookingTest {

    @Test
    fun balanceDue_isZeroForExemptWaivedAndCancelled() {
        val exempt = EventBooking(
            category = EventCategory.GOVERNMENT,
            status = EventStatus.CONFIRMED,
            paymentStatus = PaymentStatus.EXEMPT,
            amountDue = 15000.0,
            amountPaid = 0.0
        )
        val waived = exempt.copy(paymentStatus = PaymentStatus.WAIVED)
        val cancelled = EventBooking(
            category = EventCategory.PRIVATE,
            status = EventStatus.CANCELLED,
            paymentStatus = PaymentStatus.UNPAID,
            amountDue = 15000.0,
            amountPaid = 0.0
        )
        val partial = EventBooking(
            category = EventCategory.PRIVATE,
            status = EventStatus.CONFIRMED,
            paymentStatus = PaymentStatus.PARTIAL,
            amountDue = 15000.0,
            amountPaid = 5000.0
        )

        assertEquals(0.0, exempt.balanceDue, 0.001)
        assertEquals(0.0, waived.balanceDue, 0.001)
        assertEquals(0.0, cancelled.balanceDue, 0.001)
        assertEquals(10000.0, partial.balanceDue, 0.001)
    }

    @Test
    fun overlapsWith_detectsOverlapAndIgnoresCancelled() {
        val date = LocalDate.of(2026, 6, 15)
        val existing = EventBooking(
            status = EventStatus.CONFIRMED,
            startTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(9, 0)),
            endTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(13, 0))
        )

        val overlappingStart = Formatters.localDateTimeToTimestamp(date, LocalTime.of(12, 0))
        val overlappingEnd = Formatters.localDateTimeToTimestamp(date, LocalTime.of(16, 0))
        assertTrue(existing.overlapsWith(overlappingStart, overlappingEnd))

        val adjacentStart = Formatters.localDateTimeToTimestamp(date, LocalTime.of(13, 0))
        val adjacentEnd = Formatters.localDateTimeToTimestamp(date, LocalTime.of(17, 0))
        assertFalse(existing.overlapsWith(adjacentStart, adjacentEnd))

        val cancelled = existing.copy(status = EventStatus.CANCELLED)
        assertFalse(cancelled.overlapsWith(overlappingStart, overlappingEnd))
    }

    @Test
    fun officeMemberPermissions_respectRoleAndActiveFlag() {
        val activeManager = OfficeMember(role = MemberRole.MANAGER, isActive = true)
        val activeAdmin = OfficeMember(role = MemberRole.ADMIN, isActive = true)
        val activeStaff = OfficeMember(role = MemberRole.STAFF, isActive = true)
        val inactiveAdmin = OfficeMember(role = MemberRole.ADMIN, isActive = false)

        assertTrue(activeManager.canManage)
        assertTrue(activeAdmin.canManage)
        assertFalse(activeStaff.canManage)
        assertFalse(inactiveAdmin.canManage)
    }

    @Test
    fun appUpdateInfo_requiresHigherVersionCodeAndHttpsUrl() {
        val validUpdate = com.cgso.balaycadiznoneventsscheduler.data.model.AppUpdateInfo(
            latestVersionCode = 2L,
            latestVersionName = "1.1",
            apkUrl = "https://example.com/balay-cadiznon-v1.1.apk"
        )
        val sameVersion = validUpdate.copy(latestVersionCode = 1L)
        val insecureHttp = validUpdate.copy(apkUrl = "http://example.com/app.apk")

        assertTrue(validUpdate.isNewerThan(1L))
        assertFalse(sameVersion.isNewerThan(1L))
        assertFalse(insecureHttp.isNewerThan(1L))
    }

    @Test
    fun coveredDates_handlesMultiDayAndMidnightBoundary() {
        val day1 = LocalDate.of(2026, 12, 21)
        val day2 = LocalDate.of(2026, 12, 22)
        val day3 = LocalDate.of(2026, 12, 23)

        val multiDay = EventBooking(
            startTime = Formatters.localDateTimeToTimestamp(day1, LocalTime.of(8, 0)),
            endTime = Formatters.localDateTimeToTimestamp(day3, LocalTime.of(17, 0))
        )
        assertEquals(listOf(day1, day2, day3), multiDay.coveredDates())
        assertTrue(multiDay.coversDate(day2))

        val endsAtMidnight = EventBooking(
            startTime = Formatters.localDateTimeToTimestamp(day1, LocalTime.of(18, 0)),
            endTime = Formatters.localDateTimeToTimestamp(day2, LocalTime.MIDNIGHT)
        )
        assertEquals(listOf(day1), endsAtMidnight.coveredDates())
        assertFalse(endsAtMidnight.coversDate(day2))
    }

    @Test
    fun projectDay_ordersChronologicallyDetectsGapsAndOverlapsAndMergesBookedMinutes() {
        val date = LocalDate.of(2026, 12, 21)
        val e1 = EventBooking(
            id = "e1",
            title = "Morning Hearing",
            status = EventStatus.CONFIRMED,
            startTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(8, 0)),
            endTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(12, 0))
        )
        val e2 = EventBooking(
            id = "e2",
            title = "Afternoon Reception",
            status = EventStatus.CONFIRMED,
            startTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(14, 0)),
            endTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(21, 0))
        )
        val e3 = EventBooking(
            id = "e3",
            title = "Evening Assembly",
            status = EventStatus.TENTATIVE,
            startTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(18, 0)),
            endTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(20, 0))
        )
        val cancelled = EventBooking(
            id = "e4",
            title = "Cancelled Event",
            status = EventStatus.CANCELLED,
            startTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(9, 0)),
            endTime = Formatters.localDateTimeToTimestamp(date, LocalTime.of(11, 0))
        )

        // Pass unsorted to verify chronological sorting
        val projection = ScheduleProjection.projectDay(listOf(e3, cancelled, e2, e1), date)

        assertEquals(3, projection.activeEvents.size)
        assertEquals(1, projection.cancelledEvents.size)
        assertEquals(listOf("e1", "e2", "e3"), projection.activeEvents.map { it.event.id })

        // First event: 8:00 AM - 12:00 PM (ring 0, no gap before)
        assertEquals(480, projection.activeEvents[0].startMinute)
        assertEquals(720, projection.activeEvents[0].endMinute)
        assertEquals(0, projection.activeEvents[0].ringLevel)
        assertEquals(null, projection.activeEvents[0].gapFromPreviousMinutes)

        // Second event: 2:00 PM - 9:00 PM -> 120m (2h) free gap from 12:00 PM to 2:00 PM
        assertEquals(120, projection.activeEvents[1].gapFromPreviousMinutes)
        assertEquals(0, projection.activeEvents[1].ringLevel)
        assertFalse(projection.activeEvents[1].overlapsPrevious)

        // Third event: 6:00 PM - 8:00 PM -> overlaps e2, assigned inner ring 1
        assertTrue(projection.activeEvents[2].overlapsPrevious)
        assertEquals(-180, projection.activeEvents[2].gapFromPreviousMinutes)
        assertEquals(1, projection.activeEvents[2].ringLevel)

        // Merged booked time = (8:00-12:00 = 4h) + (14:00-21:00 = 7h) = 11h = 660m
        assertEquals(660, projection.totalBookedMinutes)
        assertEquals("11h", ScheduleProjection.formatDuration(projection.totalBookedMinutes))
        assertEquals("8:00 AM", ScheduleProjection.formatMinuteOfDay(480))
    }

    @Test
    fun dashboardProjection_identifiesLiveUpcomingCompletedAndWeeklyCounts() {
        val today = LocalDate.of(2026, 12, 21)
        val now = LocalDateTime.of(today, LocalTime.of(14, 0))

        val completedToday = EventBooking(
            id = "done",
            title = "Morning Flag Ceremony",
            status = EventStatus.CONFIRMED,
            startTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(8, 0)),
            endTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(11, 0))
        )
        val liveNow = EventBooking(
            id = "live",
            title = "Afternoon Summit",
            status = EventStatus.CONFIRMED,
            startTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(13, 0)),
            endTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(15, 0))
        )
        val laterToday = EventBooking(
            id = "later",
            title = "Evening Fellowship",
            status = EventStatus.TENTATIVE,
            startTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(18, 0)),
            endTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(20, 0))
        )
        val cancelledLive = EventBooking(
            id = "cancelled",
            title = "Cancelled Overlap",
            status = EventStatus.CANCELLED,
            startTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(13, 30)),
            endTime = Formatters.localDateTimeToTimestamp(today, LocalTime.of(16, 0))
        )
        val nextWeekDay = EventBooking(
            id = "next3",
            title = "Christmas Eve Program",
            status = EventStatus.TENTATIVE,
            startTime = Formatters.localDateTimeToTimestamp(today.plusDays(3), LocalTime.of(10, 0)),
            endTime = Formatters.localDateTimeToTimestamp(today.plusDays(3), LocalTime.of(14, 0))
        )
        val outside7Days = EventBooking(
            id = "future",
            title = "New Year Assembly",
            status = EventStatus.CONFIRMED,
            startTime = Formatters.localDateTimeToTimestamp(today.plusDays(10), LocalTime.of(9, 0)),
            endTime = Formatters.localDateTimeToTimestamp(today.plusDays(10), LocalTime.of(12, 0))
        )

        val snapshot = DashboardProjection.build(
            events = listOf(outside7Days, laterToday, cancelledLive, completedToday, nextWeekDay, liveNow),
            now = now
        )

        assertEquals(3, snapshot.todayItems.size)
        assertEquals(1, snapshot.completedTodayItems.size)
        assertEquals(1, snapshot.liveNowItems.size)
        assertEquals(1, snapshot.upcomingTodayItems.size)

        val liveItem = snapshot.liveNowItems.first()
        assertEquals("live", liveItem.event.id)
        assertEquals(TodayEventPhase.LIVE, liveItem.phase)
        assertEquals(0.5f, liveItem.progressFraction, 0.01f)
        assertEquals(60L, liveItem.remainingMinutes)

        assertEquals("later", snapshot.nextUpcomingEvent?.id)
        assertEquals(240L, snapshot.minutesUntilNextUpcoming)

        assertEquals(listOf("next3", "future"), snapshot.upcomingAfterToday.map { it.id })
        assertEquals(4, snapshot.next7DaysCount)
        assertEquals(5, snapshot.thisMonthCount)
        assertEquals(2, snapshot.tentativeActiveCount)
    }

    @Test
    fun uiScale_defaultsToSmallAndScalesMonotonicallyWithCap() {
        assertEquals(UiScale.SMALL, UiScale.fromName(null))
        assertEquals(UiScale.SMALL, UiScale.fromName("UNKNOWN"))
        assertEquals(UiScale.MEDIUM, UiScale.fromName("MEDIUM"))
        assertEquals(UiScale.LARGE, UiScale.fromName("LARGE"))

        assertEquals(1.0f, UiScale.SMALL.textMultiplier, 0.0001f)
        assertEquals(1.0f, UiScale.SMALL.dimenMultiplier, 0.0001f)
        assertEquals(1.0f, UiScale.SMALL.iconMultiplier, 0.0001f)

        assertTrue(UiScale.SMALL.dp(40.dp).value < UiScale.MEDIUM.dp(40.dp).value)
        assertTrue(UiScale.MEDIUM.dp(40.dp).value < UiScale.LARGE.dp(40.dp).value)

        assertTrue(UiScale.SMALL.iconDp(20.dp).value < UiScale.MEDIUM.iconDp(20.dp).value)
        assertTrue(UiScale.MEDIUM.iconDp(20.dp).value < UiScale.LARGE.iconDp(20.dp).value)

        assertTrue(UiScale.SMALL.sp(14f).value < UiScale.MEDIUM.sp(14f).value)
        assertTrue(UiScale.MEDIUM.sp(14f).value < UiScale.LARGE.sp(14f).value)

        // Respects maxMultiplier cap for compact phone layouts
        assertEquals(14f * 1.24f, UiScale.LARGE.sp(14f, maxMultiplier = 1.24f).value, 0.001f)
    }
}
