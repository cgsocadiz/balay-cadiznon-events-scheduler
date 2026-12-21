package com.cgso.balaycadiznoneventsscheduler

import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.MemberRole
import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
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
}
