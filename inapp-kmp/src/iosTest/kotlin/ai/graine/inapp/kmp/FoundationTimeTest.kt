package ai.graine.inapp.kmp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.microseconds
import kotlin.time.Instant
import kotlinx.datetime.toKotlinInstant
import kotlinx.datetime.toNSDate
import platform.Foundation.NSDate
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.isEqualToDate

/** A time crosses to Foundation and back as the time it was: the call an app books is the call it reads. */
class FoundationTimeTest {

    @Test
    fun aTimeCrossesToFoundationAndBackAsItself() {
        var at = Instant.parse("2026-10-22T10:00:00Z")
        // Times to the microsecond, spread over about three years.
        repeat(5_000) {
            assertEquals(at, at.asNSDate().asInstant())
            at += (20_000_000_000L + it * 7_919L).microseconds
        }
        for (iso in listOf("2026-10-22T10:00:00.123Z", "2026-10-22T10:00:00.999999Z", "2027-01-01T00:00:00Z", "1970-01-01T00:00:00Z", "1969-12-31T23:59:59.500Z")) {
            assertEquals(Instant.parse(iso), Instant.parse(iso).asNSDate().asInstant(), iso)
        }
    }

    @Test
    fun itIsTheTimeTheDateLibraryReads() {
        for (iso in listOf("2026-10-22T10:00:00Z", "2026-10-22T10:00:00.250Z", "1969-12-31T23:59:59.500Z", "2031-05-06T07:08:09Z")) {
            val at = Instant.parse(iso)
            assertTrue(at.toNSDate().isEqualToDate(at.asNSDate()), iso)
            assertEquals(at.toNSDate().toKotlinInstant(), at.toNSDate().asInstant(), iso)
        }
        assertEquals(Instant.fromEpochSeconds(1_761_100_200), NSDate.dateWithTimeIntervalSince1970(1_761_100_200.0).asInstant())
    }
}
