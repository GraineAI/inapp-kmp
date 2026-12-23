package shop

import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

// kotlinx-datetime 0.6 has a time type of its own: a time is converted where it goes to the SDK or comes from it.

fun onTheClock(at: Instant, zone: TimeZone): LocalDateTime =
    kotlinx.datetime.Instant.fromEpochMilliseconds(at.toEpochMilliseconds()).toLocalDateTime(zone)

fun timeOf(clock: LocalDateTime, zone: TimeZone): Instant =
    Instant.fromEpochMilliseconds(clock.toInstant(zone).toEpochMilliseconds())
