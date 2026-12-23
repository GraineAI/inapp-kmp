package ai.graine.inapp.kmp.compose

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.unit.Velocity
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/*
 * THE LISTS A MARK IS IN (contract page-guide/1 §10.5) — Compose draws its lists itself, so there is no scroll view for
 * the guide to find: `page_scroll` up, down, to the top and to the bottom move them through the marks in them.
 *
 * A mark asks the way a mouse wheel does, through nested scrolling: the list it is in takes what it can, a top bar that
 * folds folds with it, and what is left goes to the list around that one. Never as a finger does (`UserInput`): past
 * its top, a finger pulls a list to refresh, and drags the sheet it is on away.
 */

/** A mark takes no scroll of its own: it only asks. */
internal object NothingScrolled : NestedScrollConnection

/** How long a list takes to move. */
private const val MOVE_MS = 300f

/**
 * Moves the lists around the mark by [distance] pixels (down is more than 0); [done] once with how far they went, when
 * they are still — or when the mark left the screen with its row: what is left is asked of another.
 */
@OptIn(ExperimentalFoundationApi::class)
internal fun CoroutineScope.moveLists(
    mark: GuideLive,
    lists: NestedScrollDispatcher,
    requester: BringIntoViewRequester,
    distance: Float,
    lessMotion: Boolean,
    done: (Float) -> Unit,
) {
    var went = 0f
    // A pager's page: how far one takes the mark is seen from where it was.
    var page = 0f
    val top = mark.top
    launch {
        try {
            lists.move(distance, lessMotion) { went += it }
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            // The mark is still there: a pager refused. It moves by whole pages, as it does for a field that is
            // brought into view: here, a point just past the edge of the screen.
            val at = mark.at?.takeIf { went == 0f && it.isAttached } ?: return@launch
            val height = at.findRootCoordinates().size.height.toFloat()
            page = min(abs(distance), height) * distance.sign
            val edge = if (distance > 0) height - top + 1 else -top - 2
            requester.bringIntoView(Rect(0f, edge, 1f, edge + 1))
        }
    }.invokeOnCompletion {
        if (page != 0f && abs(mark.top - top) >= 1) went = page
        done(went)
    }
}

/** The way of a wheel, eased out over [MOVE_MS]; [moved] with each step the lists took. */
private suspend fun NestedScrollDispatcher.move(distance: Float, lessMotion: Boolean, moved: (Float) -> Unit) {
    var sent = 0f
    /** On to [to] pixels of the way: false once they took less than was asked. They are at their end. */
    fun on(to: Float): Boolean {
        val step = to - sent
        sent = to
        val took = -dispatchPostScroll(Offset.Zero, Offset(0f, -step), NestedScrollSource.SideEffect).y
        // A top bar that folds with its list counts its own fold on top.
        moved(if (step > 0) took.coerceIn(0f, step) else took.coerceIn(step, 0f))
        return abs(took) >= abs(step) - 0.5f
    }
    // One pixel first: a mark in no list, or in one that is at its end, says so at once.
    if (!on(distance.sign)) return
    val ms = if (lessMotion) 0f else MOVE_MS * (currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f)
    val start = withFrameNanos { it }
    while (true) {
        val t = if (ms <= 0f) 1f else withFrameNanos { ((it - start) / 1_000_000f / ms).coerceIn(0f, 1f) }
        val to = distance * LinearOutSlowInEasing.transform(t)
        if (abs(to) > abs(sent) && !on(to)) break
        if (t >= 1f) break
    }
    // Let go: a list that rests on whole rows comes to rest on one, and a half-folded top bar opens or closes.
    dispatchPostFling(Velocity.Zero, Velocity.Zero)
}
