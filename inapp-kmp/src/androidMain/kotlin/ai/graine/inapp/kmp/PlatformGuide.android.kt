package ai.graine.inapp.kmp

import ai.graine.inapp.GraineGuide as NativeGuide
import ai.graine.inapp.GraineGuideRole as NativeRole
import ai.graine.inapp.GraineGuideTarget as NativeTarget
import android.graphics.Rect
import android.view.View
import kotlin.math.roundToInt

/** Android: THE GUIDE IS THE ANDROID SDK'S — a mark is its `GraineGuideTarget`, the app's say its `GraineGuide`'s. */
internal actual object PlatformGuide {
    actual fun register(target: GraineGuideTarget): GraineGuideMark {
        val native = NativeTarget(target.name) {
            role = NativeRole.valueOf(target.kind.name)
            description = target.description
            route = target.route
            readable = target.readable
            protected = target.protected
            bounds = {
                target.bounds()?.let { b ->
                    Rect(b.x.roundToInt(), b.y.roundToInt(), (b.x + b.width).roundToInt(), (b.y + b.height).roundToInt())
                }
            }
            root = { target.host() as? View }
            shown = target.shown
            disabled = target.disabled
            selected = target.selected
            required = target.required
            invalid = { target.error() != null }
            error = target.error
            text = target.text
            isOn = target.isOn
            options = target.options
            chosen = target.chosen
            onTap = target.onTap
            onText = target.onText
            onSwitch = target.onToggle
            onChoose = target.onChoose
            scrollIntoView = target.scrollIntoView
            scrollBy = target.scrollBy?.let { move ->
                { distance, done -> move(distance.toDouble()) { went -> done(went.toFloat()) } }
            }
        }
        val mark = NativeGuide.register(native)
        // The same target again: what it reads is read afresh, and the screen goes to the agent again.
        return GraineGuideMark({ mark.remove() }, { mark.update(native) })
    }

    actual fun veto(veto: ((GraineGuideAction, (Boolean) -> Unit) -> Unit)?) {
        NativeGuide.beforeActionDeferred(
            veto?.let { ask ->
                { a, done -> ask(GraineGuideAction(a.name, a.ref, a.target, a.screen, a.arguments), done) }
            },
        )
    }

    actual fun router(router: ((String) -> Boolean)?) {
        NativeGuide.onNavigate(router)
    }

    actual fun stepAside(handler: (() -> Unit)?) {
        NativeGuide.onStepAside = handler
    }
}
