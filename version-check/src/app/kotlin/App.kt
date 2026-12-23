package shop

import ai.graine.inapp.kmp.Graine
import ai.graine.inapp.kmp.GraineCallStatus
import ai.graine.inapp.kmp.GraineChatRow
import ai.graine.inapp.kmp.GraineChatRows
import ai.graine.inapp.kmp.GraineChatTurn
import ai.graine.inapp.kmp.GraineScheduledCall
import ai.graine.inapp.kmp.GraineSchedulingRules
import ai.graine.inapp.kmp.compose.GraineAgentBar
import ai.graine.inapp.kmp.compose.GraineAvatarFace
import ai.graine.inapp.kmp.compose.GraineCallScreen
import ai.graine.inapp.kmp.compose.GraineChat
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone

/*
 * An app's own lines around the SDK: its dates and its clock are those of its own version of kotlinx-datetime
 * (onTheClock and timeOf, in on06 and on07), its times are Kotlin's.
 */

fun soonest(rules: GraineSchedulingRules): Instant = rules.earliest()

fun last(rules: GraineSchedulingRules, now: Instant): Instant = rules.latest(now)

/** The times a day's picker offers: the SDK's, on the quarter hours. */
fun times(day: LocalDate): List<Instant> = Graine.bookingSlots(day).filter { it.epochSeconds % (15 * 60) == 0L }

/** A time the user picked: a day in the calendar, an hour on the clock. */
fun picked(day: LocalDate, hour: Int, zone: TimeZone): Instant = timeOf(LocalDateTime(day, LocalTime(hour, 0)), zone)

suspend fun book(at: Instant): GraineScheduledCall = Graine.scheduleCall(at, reason = "Follow-up")

fun booked(at: Instant): GraineScheduledCall = GraineScheduledCall(id = "c1", at = at, status = GraineCallStatus.Scheduled)

fun isLater(call: GraineScheduledCall, now: Instant = Clock.System.now()): Boolean = call.at?.let { it > now } == true

/** A day at the top of the app's own chat, and the time beside a line. */
fun heading(row: GraineChatRow, now: Instant, zone: TimeZone): String = when (row) {
    is GraineChatRow.Day -> GraineChatRows.dayLabel(row, now, zone) + " (" + row.date.toString() + ")"
    is GraineChatRow.Turn -> onTheClock(row.turn.at, zone).time.toString()
    is GraineChatRow.VoiceCall -> GraineChatRows.callLabel(onTheClock(row.at, zone).time.toString())
    is GraineChatRow.NewConversation -> GraineChatRows.NEW_CONVERSATION
}

fun page(turns: List<GraineChatTurn>, now: Instant, zone: TimeZone): List<String> =
    GraineChatRows.build(turns, now, zone).map { heading(it, now, zone) }

@Composable
fun Screens() {
    val booking by Graine.bookingState.collectAsState()
    val chat by Graine.chat.status.collectAsState()
    Column {
        GraineChat(onClose = {})
        GraineCallScreen()
        if (booking.available && chat.name.isNotEmpty()) GraineAgentBar()
        GraineAvatarFace()
    }
}
