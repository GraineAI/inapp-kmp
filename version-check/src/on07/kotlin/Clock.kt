package shop

import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

// kotlinx-datetime 0.7 and newer: its times are Kotlin's own, the SDK's too. Nothing to convert.

fun onTheClock(at: Instant, zone: TimeZone): LocalDateTime = at.toLocalDateTime(zone)

fun timeOf(clock: LocalDateTime, zone: TimeZone): Instant = clock.toInstant(zone)
