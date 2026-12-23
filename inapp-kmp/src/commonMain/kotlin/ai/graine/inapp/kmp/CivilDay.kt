package ai.graine.inapp.kmp

import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

/**
 * A DAY ON THE CALENDAR, RECKONED HERE.
 *
 * kotlinx-datetime moves its functions between versions (0.7 renamed the type
 * of a time, 0.9 replaced how a time becomes a date), and it is the APP that
 * chooses the version: a function this library was built with can be gone when
 * the app runs, and the app stops there. So this library calls none of them.
 * What it uses of kotlinx-datetime is the two plain types its public API
 * carries: a [LocalDate], made of a year, a month and a day and read back as
 * its ISO text, and a [TimeZone], known by its id. DateLibraryTest holds the
 * shipped code to that; CivilDayTest holds the days here equal to the date
 * library's own, in every time zone.
 */
internal data class CivilDay(val year: Int, val month: Int, val day: Int) {

    /** Days since 1 January 1970, in the calendar every platform here uses (Gregorian, reckoned in years that begin in March). */
    val epochDays: Long
        get() {
            val y = if (month <= 2) year - 1L else year.toLong()
            val era = y.floorDiv(400)
            val yearOfEra = y - era * 400
            val dayOfYear = (153 * (if (month > 2) month - 3 else month + 9) + 2) / 5 + day - 1
            return era * DAYS_AN_ERA + yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear - ERA_TO_1970
        }

    /** 0 is Monday, 6 is Sunday (1 January 1970 was a Thursday). */
    val weekday: Int get() = (epochDays + 3).mod(7)

    val before: CivilDay get() = ofEpochDays(epochDays - 1)

    fun toLocalDate(): LocalDate = LocalDate(year, month, day)

    companion object {
        private const val DAYS_AN_ERA = 146_097L
        private const val ERA_TO_1970 = 719_468L
        // [0-9], never \d: Android's own regular expressions read other scripts' digits as \d too.
        private val ISO = Regex("([+-]?[0-9]{4,9})-([0-9]{2})-([0-9]{2})")

        fun ofEpochDays(days: Long): CivilDay {
            val z = days + ERA_TO_1970
            val era = z.floorDiv(DAYS_AN_ERA)
            val dayOfEra = z - era * DAYS_AN_ERA
            val yearOfEra = (dayOfEra - dayOfEra / 1_460 + dayOfEra / 36_524 - dayOfEra / 146_096) / 365
            val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
            val fromMarch = (5 * dayOfYear + 2) / 153
            val month = (if (fromMarch < 10) fromMarch + 3 else fromMarch - 9).toInt()
            return CivilDay(
                year = (yearOfEra + era * 400 + (if (month <= 2) 1 else 0)).toInt(),
                month = month,
                day = (dayOfYear - (153 * fromMarch + 2) / 5 + 1).toInt(),
            )
        }

        /** The day ISO writes as "2026-10-22"; null for anything else, a day that does not exist included. */
        fun parse(iso: String): CivilDay? {
            val (year, month, day) = ISO.matchEntire(iso)?.destructured ?: return null
            val read = CivilDay(year.toIntOrNull() ?: return null, month.toInt(), day.toInt())
            // 30 February, reckoned there and back, is another day.
            return read.takeIf { it.month in 1..12 && ofEpochDays(it.epochDays) == it }
        }

        fun of(date: LocalDate): CivilDay = requireNotNull(parse(date.toString())) { "A date that is not ISO: $date" }
    }
}

/** Which day it is at a moment, in one time zone. */
internal class ZoneDays(zone: TimeZone) {
    /** Seconds ahead of UTC at a moment (seconds since 1970). */
    private val offsetAt: (Long) -> Int = zone.id.let { id -> fixedOffsetSeconds(id)?.let { fixed -> { _: Long -> fixed } } ?: zoneOffsets(id) }

    fun dayOf(at: Instant): CivilDay {
        val seconds = at.epochSeconds
        return CivilDay.ofEpochDays((seconds + offsetAt(seconds)).floorDiv(86_400L))
    }
}

/**
 * The offset a zone's own name gives, in seconds: "Z", "UTC", "+05:30",
 * "GMT+0530", "UTC-3". Null for the name of a place ("Asia/Kolkata"), which the
 * platform knows; it does not read these ones (java.util answers GMT for them).
 */
internal fun fixedOffsetSeconds(zoneId: String): Int? {
    if (zoneId in UTC_NAMES) return 0
    val (sign, hours, minutes, seconds) = NAMED_OFFSET.matchEntire(zoneId)?.destructured ?: return null
    fun of(part: String) = part.ifEmpty { "0" }.toInt()
    val offset = of(hours) * 3_600 + of(minutes) * 60 + of(seconds)
    return if (sign == "-") -offset else offset
}

private val UTC_NAMES = setOf("Z", "z", "UTC", "GMT", "UT")
private val NAMED_OFFSET = Regex("(?:UTC|GMT|UT)?([+-])([0-9]{1,2})(?::?([0-9]{2})(?::?([0-9]{2}))?)?")

/** The offsets of a place's zone, from the platform's own time zones: looked up once, then asked for each moment (seconds since 1970). */
internal expect fun zoneOffsets(zoneId: String): (Long) -> Int
