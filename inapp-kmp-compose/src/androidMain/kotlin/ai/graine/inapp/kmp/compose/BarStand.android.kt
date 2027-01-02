package ai.graine.inapp.kmp.compose

import ai.graine.inapp.GraineAgentBarView
import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.ViewTreeObserver
import android.widget.FrameLayout
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import kotlin.math.ceil

/*
 * What the SDK's Android views need from a Compose layout that a layout of plain views gives by itself.
 *
 * TOUCHES. Compose offers a finger's movement to whatever it scrolls itself, a list behind the chat included, before the
 * view under the finger: the chat's messages, and the bar under a drag, lost it to the app's list. A view that took the
 * touch keeps it (HeldTouches).
 *
 * THE BAR'S PLACE. The bar stands at the bottom of the place the app gives it and needs more height than that when its
 * chat opens; and it moves itself, by drawing itself higher, when the customer drags it and above the keyboard. Compose
 * hands a view only the height of its place, and only the touches inside it: the chat was cut off above its message
 * field, and a bar that had moved was drawn and heard nothing. So the bar stands on a view that is as high as the bar is
 * and reaches up as far as the bar has risen (BarStand), from the bottom of a place whose size the app's layout still
 * decides: nothing around the bar moves, and a touch beside the bar or below it goes on to the app's own content.
 */

/** A view of the SDK's that took a touch keeps it until the finger lifts. */
internal open class HeldTouches(context: Context) : FrameLayout(context) {
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        val taken = super.dispatchTouchEvent(ev)
        if (taken && ev.actionMasked == MotionEvent.ACTION_DOWN) parent?.requestDisallowInterceptTouchEvent(true)
        return taken
    }
}

/** How far the bar has risen above its place, in pixels, once it has come to rest. */
internal class BarRise {
    var px by mutableIntStateOf(0)
    var stand: BarStand? = null
}

/** The place the app gives the bar: as wide as it may be, with the bar standing on its lower edge. */
internal fun Modifier.barPlace(rise: BarRise): Modifier = layout { measurable, place ->
    val up = rise.px
    rise.stand?.reach(up)
    val most = when {
        !place.hasBoundedHeight -> Constraints.Infinity
        // A band of the app's own height: the chat may be higher than it, never higher than the screen.
        place.hasFixedHeight -> maxOf(place.maxHeight, rise.stand?.resources?.displayMetrics?.heightPixels ?: 0) + up
        else -> place.maxHeight + up
    }
    val least = if (place.hasBoundedWidth) place.maxWidth else place.minWidth
    val stand = measurable.measure(place.copy(minWidth = least, minHeight = 0, maxHeight = most))
    val height = place.constrainHeight(stand.height - up)
    layout(stand.width, height) { stand.place(0, height - stand.height) }
}

@SuppressLint("ViewConstructor")
internal class BarStand(val bar: GraineAgentBarView, private val rise: BarRise) : HeldTouches(bar.context) {
    private var up = 0
    private var seen = 0
    private val watch = ViewTreeObserver.OnPreDrawListener { follow(); true }

    init {
        rise.stand = this
        // The bar's shadow falls outside it.
        clipChildren = false
        clipToPadding = false
        addView(bar)
    }

    /** A bar on the move, under a finger or with the keyboard, is followed once it rests: the same height two frames running. */
    private fun follow() {
        val now = ceil(-bar.translationY).toInt().coerceAtLeast(0)
        if (now != seen) { seen = now; postInvalidateOnAnimation() } else if (now != rise.px) rise.px = now
    }

    fun reach(up: Int) {
        if (up == this.up) return
        this.up = up
        forceLayout()
        (parent as? View)?.forceLayout()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val mode = MeasureSpec.getMode(heightMeasureSpec)
        val room = if (mode == MeasureSpec.UNSPECIFIED) heightMeasureSpec
        else MeasureSpec.makeMeasureSpec((MeasureSpec.getSize(heightMeasureSpec) - up).coerceAtLeast(0), mode)
        bar.measure(widthMeasureSpec, room)
        setMeasuredDimension(bar.measuredWidth, bar.measuredHeight + up)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) =
        bar.layout(0, up, bar.measuredWidth, up + bar.measuredHeight)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        viewTreeObserver.addOnPreDrawListener(watch)
    }

    override fun onDetachedFromWindow() {
        viewTreeObserver.removeOnPreDrawListener(watch)
        super.onDetachedFromWindow()
    }
}
