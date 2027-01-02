package ai.graine.inapp.kmp.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/*
 * The voice bar's place in a Compose layout on iPhone (Android's is BarStand.android.kt).
 *
 * Compose draws a hosted view only inside the room it has, and keeps every touch in that room from the app under it. The
 * bar is drawn at the bottom of its view and reaches higher when its chat opens and above the keyboard: in a band as high
 * as the bar its chat lost its head and its messages, and with the keyboard up the bar was out of sight. So the view gets
 * the height the bar says it takes, no more, standing on the lower edge of the place the app gives: the app's layout
 * keeps the size it had, and a touch beside the bar is the app's.
 */

/** The room the bar takes, in points from its lower edge: its own [height], and how far the keyboard has lifted it. */
internal data class BarRoom(val height: Double, val lift: Double)

internal class BarReach {
    /** What the bar said last; null until it does (never, with an iOS SDK from before 0.16.4). */
    var said by mutableStateOf<BarRoom?>(null)
        private set
    /** What its view has: more at once, less when the bar has come down. */
    var room by mutableStateOf<BarRoom?>(null)

    fun heard(height: Double, lift: Double) {
        said = BarRoom(height, lift)
        room = BarRoom(maxOf(height, room?.height ?: 0.0), maxOf(lift, room?.lift ?: 0.0))
    }
}

/** As long as the chat takes to leave, and the bar to come down with the keyboard. */
private const val COMES_DOWN_MS = 400L

/** The bar alone, in points, with the 8 under it and its shadow, in the tallest design: what it takes before it has said anything. */
private const val ALONE = 92.0

@Composable
internal fun rememberBarReach(): BarReach {
    val reach = remember { BarReach() }
    LaunchedEffect(reach.said) {
        delay(COMES_DOWN_MS)
        reach.room = reach.said
    }
    return reach
}

internal fun Modifier.barPlace(reach: BarReach): Modifier = layout { measurable, place ->
    val own = reach.room?.height?.dp?.roundToPx() ?: maxOf(ALONE.dp.roundToPx(), place.minHeight)
    val up = reach.room?.lift?.dp?.roundToPx() ?: 0
    val least = if (place.hasBoundedWidth) place.maxWidth else place.minWidth
    val bar = measurable.measure(place.copy(minWidth = least, minHeight = own + up, maxHeight = own + up))
    val height = place.constrainHeight(own)
    layout(bar.width, height) { bar.place(0, height - bar.height) }
}
