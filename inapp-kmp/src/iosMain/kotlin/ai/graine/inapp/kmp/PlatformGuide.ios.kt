package ai.graine.inapp.kmp

import ai.graine.inapp.kmp.objc.GraineObjCGuide
import platform.darwin.NSObject

/*
 * iOS: THE GUIDE IS THE iOS SDK'S (GraineObjCGuide, iOS SDK 0.16.0). A mark crosses once as JSON — what it is — and is
 * asked what it holds now, as JSON, each time the guide looks; the guide acts through the mark's own functions.
 */
internal actual object PlatformGuide {
    actual fun register(target: GraineGuideTarget): GraineGuideMark {
        val described = buildMap<String, Any?> {
            put("name", target.name)
            put("role", target.kind.wire)
            target.description?.let { put("description", it) }
            target.route?.let { put("route", it) }
            if (target.readable) put("readable", true)
            if (target.protected) put("protected", true)
        }
        val mark = GraineObjCGuide.markJSON(
            Json.write(described),
            space = target.host() as? NSObject,
            state = { state(target) },
            onTap = target.onTap?.let { tap -> { tap() } },
            onText = target.onText?.let { set -> { text -> set(text.orEmpty()) } },
            onToggle = target.onToggle?.let { set -> { on -> set(on) } },
            onChoose = target.onChoose?.let { set -> { option -> set(option.orEmpty()) } },
            scrollIntoView = target.scrollIntoView?.let { scroll -> { scroll() } },
            scrollBy = target.scrollBy?.let { move -> { distance, done -> move(distance) { went -> done?.invoke(went) } } },
        )
        return GraineGuideMark({ mark.remove() }, { mark.changed() })
    }

    /** What the mark holds now, as the iOS SDK reads it. A mark that cannot say is not laid out. */
    private fun state(t: GraineGuideTarget): String = runCatching {
        val b = t.bounds()
        val o = linkedMapOf<String, Any?>(
            "frame" to b?.let { listOf(it.x, it.y, it.width, it.height) },
            "shown" to t.shown(),
            "disabled" to t.disabled(),
            "selected" to t.selected(),
            "required" to t.required(),
            "error" to t.error(),
        )
        t.text?.let { o["text"] = it() }
        t.isOn?.let { o["on"] = it() }
        t.options?.let { o["options"] = it() }
        t.chosen?.let { o["chosen"] = it() }
        Json.write(o)
    }.getOrDefault("{\"frame\":null}")

    actual fun veto(veto: ((GraineGuideAction, (Boolean) -> Unit) -> Unit)?) {
        GraineObjCGuide.setBeforeAction(
            veto?.let { ask -> { json, answer -> ask(action(json)) { ok -> answer?.invoke(ok) } } },
        )
    }

    actual fun router(router: ((String) -> Boolean)?) {
        GraineObjCGuide.setRouter(router?.let { open -> { to -> open(to.orEmpty()) } })
    }

    actual fun stepAside(handler: (() -> Unit)?) {
        GraineObjCGuide.setStepAside(handler?.let { run -> { run() } })
    }

    private fun action(json: String?): GraineGuideAction {
        val o = Json.obj(json) ?: emptyMap()
        @Suppress("UNCHECKED_CAST")
        return GraineGuideAction(
            name = o["name"] as? String ?: "",
            ref = o["ref"] as? String,
            target = o["target"] as? String,
            screen = o["screen"] as? String,
            arguments = o["arguments"] as? Map<String, Any?> ?: emptyMap(),
        )
    }
}
