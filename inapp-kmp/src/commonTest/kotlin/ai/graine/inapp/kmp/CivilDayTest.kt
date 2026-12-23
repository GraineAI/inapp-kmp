package ai.graine.inapp.kmp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.asTimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/** The days the library reckons itself ([CivilDay]) are the date library's own — in every time zone the platform knows. */
class CivilDayTest {

    private val epoch = LocalDate(1970, 1, 1)

    private fun assertTheDateLibrarys(days: Long) {
        val want = epoch.plus(days.toInt(), DateTimeUnit.DAY)
        val day = CivilDay.ofEpochDays(days)
        assertEquals(want, day.toLocalDate(), "day $days")
        assertEquals(want.dayOfWeek.ordinal, day.weekday, "the weekday of $want")
        assertEquals(days, day.epochDays, "$want, counted back")
        assertEquals(day, CivilDay.of(want), "$want, read from its text")
        assertEquals(epoch.plus((days - 1).toInt(), DateTimeUnit.DAY), day.before.toLocalDate(), "the day before $want")
    }

    @Test
    fun everyDayIsTheDateLibrarys() {
        // Every day from 1999 to 2061, then one in 97 from the year −700 to 4700.
        for (days in 10_592L..33_300L) assertTheDateLibrarys(days)
        for (days in -975_000L..1_000_000L step 97) assertTheDateLibrarys(days)
    }

    @Test
    fun aMomentsDayIsTheDateLibrarysInEveryZone() {
        val zones = TimeZone.availableZoneIds.sorted()
        assertTrue(zones.size > 400, "the platform's zones were read: ${zones.size}")
        // Some thirty moments a year, never at the same hour, 2021 to mid 2026: both sides of every clock change. Not the
        // years ahead: a country may yet change its mind, and the phone's list and the date library's hear of it apart.
        val moments = (0 until 160).map { Instant.fromEpochSeconds(1_609_459_200L + it * 1_055_555L + it * it * 13L) }
        assertTrue(moments.last() < Instant.parse("2026-07-01T00:00:00Z"), "${moments.last()}")
        for (id in zones) {
            val zone = TimeZone.of(id)
            val days = ZoneDays(zone)
            for (at in moments) assertEquals(at.toLocalDateTime(zone).date, days.dayOf(at).toLocalDate(), "$at in $id")
        }
    }

    @Test
    fun midnightTurnsTheDayInTheZoneItself() {
        val kolkata = ZoneDays(TimeZone.of("Asia/Kolkata"))
        assertEquals(CivilDay(2026, 10, 22), kolkata.dayOf(Instant.parse("2026-10-22T18:29:59.999Z")))
        assertEquals(CivilDay(2026, 10, 23), kolkata.dayOf(Instant.parse("2026-10-22T18:30:00Z")))
        // New York's clocks go back at 06:00Z on 1 November 2026: four hours behind before it, five after.
        val newYork = ZoneDays(TimeZone.of("America/New_York"))
        assertEquals(CivilDay(2026, 10, 31), newYork.dayOf(Instant.parse("2026-11-01T03:59:59Z")))
        assertEquals(CivilDay(2026, 11, 1), newYork.dayOf(Instant.parse("2026-11-01T04:00:00Z")))
        assertEquals(CivilDay(2026, 11, 1), newYork.dayOf(Instant.parse("2026-11-02T04:59:59Z")))
        assertEquals(CivilDay(2026, 11, 2), newYork.dayOf(Instant.parse("2026-11-02T05:00:00Z")))
    }

    @Test
    fun aZoneNamedByItsOffset() {
        val moments = listOf("2026-10-22T18:29:59Z", "2026-10-22T18:30:00Z", "2026-10-22T23:59:59Z", "2026-10-23T03:00:00Z", "1969-12-31T23:59:59Z")
        for (id in listOf("Z", "UTC", "GMT", "UT", "+05:30", "-08:00", "+5", "-11", "+0545", "UTC+05:30", "GMT-3", "UT+13:45", "+05:30:15")) {
            val zone = TimeZone.of(id)
            for (at in moments.map { Instant.parse(it) }) {
                assertEquals(at.toLocalDateTime(zone).date, ZoneDays(zone).dayOf(at).toLocalDate(), "$at in $id")
            }
        }
        for (minutes in -1_080..1_080 step 15) {
            val zone = UtcOffset(minutes = minutes).asTimeZone()
            assertEquals(minutes * 60, fixedOffsetSeconds(zone.id), zone.id)
        }
        for (place in listOf("Asia/Kolkata", "America/Port-au-Prince", "Etc/GMT+5", "GMT0", "+", "UTC+", "+5:3", "+abc", "")) assertNull(fixedOffsetSeconds(place), place)
    }

    @Test
    fun onlyADayThatExistsIsRead() {
        assertEquals(CivilDay(2028, 2, 29), CivilDay.parse("2028-02-29"))
        assertEquals(CivilDay(-44, 3, 15), CivilDay.parse("-0044-03-15"))
        assertEquals(CivilDay(12_345, 1, 1), CivilDay.of(LocalDate(12_345, 1, 1)))
        for (none in listOf("", "tomorrow", "2026-02-29", "2026-02-30", "2026-13-01", "2026-00-10", "2026-10-00", "2026-10-32", "2026-10-22T10:00", " 2026-10-22", "26-10-22", "2026/10/22", "२०२६-१०-२२")) {
            assertNull(CivilDay.parse(none), none)
        }
    }
}
