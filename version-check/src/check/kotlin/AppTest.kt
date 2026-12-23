package shop

import ai.graine.inapp.kmp.GraineChatTurn
import ai.graine.inapp.kmp.GraineRole
import ai.graine.inapp.kmp.GraineSchedulingRules
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

class AppTest {
    private val now = Instant.parse("2026-10-12T10:00:00Z")
    private val rules = GraineSchedulingRules(minLeadMinutes = 30, maxDaysAhead = 7)

    @Test
    fun theSoonestTimeOfABooking() {
        val before = Clock.System.now()
        assertTrue(soonest(rules) >= before + 30.minutes)
        assertEquals(now + 7.days, last(rules, now))
    }

    @Test
    fun aBookedCallsTimeIsTheAppsOwn() {
        val call = booked(now)
        assertEquals(now, call.at)
        assertTrue(isLater(call, now - 1.minutes))
        assertEquals(call, booked(Instant.parse("2026-10-12T10:00:00Z")))
        assertEquals(call, booked(picked(LocalDate(2026, 10, 12), hour = 10, TimeZone.UTC)))
        assertEquals("2026-10-12T15:30", onTheClock(now, TimeZone.of("Asia/Kolkata")).toString())
    }

    @Test
    fun aDaysTimesBeforeAnAgentIsSetUp() {
        assertEquals(emptyList(), times(LocalDate(2026, 10, 22)))
    }

    @Test
    fun theDaysOfAChat() {
        val turns = listOf("2025-12-31T18:29:00Z", "2026-10-10T18:29:59Z", "2026-10-10T18:30:00Z", "2026-10-12T09:59:00Z")
            .mapIndexed { i, at -> GraineChatTurn(id = "t$i", role = GraineRole.USER, text = "hi", at = Instant.parse(at)) }
        assertEquals(
            listOf(
                "Wed 31 Dec 2025 (2025-12-31)", "23:59",
                "Sat 10 Oct (2026-10-10)", "23:59:59",
                "Yesterday (2026-10-11)", "00:00",
                "Today (2026-10-12)", "15:29",
            ),
            page(turns, now, TimeZone.of("Asia/Kolkata")),
        )
        assertTrue(page(turns, now, TimeZone.currentSystemDefault()).size > turns.size)
    }
}
