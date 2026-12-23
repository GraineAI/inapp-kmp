package ai.graine.inapp.kmp.compose

import ai.graine.inapp.kmp.GraineGuide
import ai.graine.inapp.kmp.GraineGuideBounds
import ai.graine.inapp.kmp.GraineGuideMark
import ai.graine.inapp.kmp.GraineGuideRole
import ai.graine.inapp.kmp.GraineGuideTarget
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * THE PAGE GUIDE IN A SHARED COMPOSE UI (contract page-guide/1 §10) — mark what the guide may know by the name the
 * person sees on it, and give it the handlers it may use: it acts only through them, never with a touch of its own.
 * Nothing is listed or reached until the dashboard turns the guide on for apps and a conversation is open; your say
 * before each action is `GraineGuide.beforeAction`, your router `GraineGuide.onNavigate`.
 *
 *     Button(onClick = ::next, Modifier.graineTarget("Continue", onTap = ::next)) { Text("Continue") }
 *     TextField(name, { name = it }, Modifier.graineTarget("Your name", text = name, onText = { name = it }))
 *     Switch(alerts, { alerts = it }, Modifier.graineTarget("Alerts", isOn = alerts, onToggle = { alerts = it }))
 *     GraineGuidePrivate { CardForm() }
 */

/** Nothing inside is listed for the guide or reached by it, marked or not (a card form, a private note). */
@Composable
fun GraineGuidePrivate(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalGuidePrivate provides true, content = content)
}

internal val LocalGuidePrivate = staticCompositionLocalOf { false }

/**
 * A button, a link, a tab, or words the agent may read. [onTap] is what `page_click` runs — without it the guide only
 * points at it. [route]: the screen it opens ("/orders"), shown to the agent as a link. [text] with [readable]: words
 * `page_read` may answer (a total, a status). The role follows from what it has, unless you say.
 */
fun Modifier.graineTarget(
    name: String,
    role: GraineGuideRole? = null,
    description: String? = null,
    route: String? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    text: String? = null,
    readable: Boolean = false,
    onTap: (() -> Unit)? = null,
): Modifier = guideMark(
    MarkFacts(
        name = name,
        role = role ?: when {
            route != null -> GraineGuideRole.LINK
            onTap != null -> GraineGuideRole.BUTTON
            else -> GraineGuideRole.REGION
        },
        description = description, route = route, disabled = !enabled, selected = selected, text = text, readable = readable,
        taps = onTap != null,
    ),
    MarkHandlers(onTap = onTap),
)

/**
 * A text field: `page_fill` types into it through [onText], a few characters at a time — the whole new text each
 * time, as your field's own `onValueChange` gets it. [readable]: the agent may read what is in it. [protected]: a
 * password or payment field, listed by its name only — never read, typed into or changed.
 */
fun Modifier.graineTarget(
    name: String,
    text: String,
    onText: (String) -> Unit,
    description: String? = null,
    enabled: Boolean = true,
    required: Boolean = false,
    error: String? = null,
    readable: Boolean = false,
    protected: Boolean = false,
): Modifier = guideMark(
    MarkFacts(
        name = name, role = GraineGuideRole.TEXTBOX, description = description, disabled = !enabled, required = required,
        error = error, text = text, readable = readable, protected = protected, types = true,
    ),
    MarkHandlers(onText = onText),
)

/** A switch or checkbox: `page_select` turns it on or off through [onToggle]. */
fun Modifier.graineTarget(
    name: String,
    isOn: Boolean,
    onToggle: (Boolean) -> Unit,
    role: GraineGuideRole = GraineGuideRole.SWITCH,
    description: String? = null,
    enabled: Boolean = true,
): Modifier = guideMark(
    MarkFacts(name = name, role = role, description = description, disabled = !enabled, isOn = isOn, toggles = true),
    MarkHandlers(onToggle = onToggle),
)

/** A list to choose from: `page_select` chooses one of [options] — by its words — through [onChoose]. */
fun Modifier.graineTarget(
    name: String,
    options: List<String>,
    chosen: String?,
    onChoose: (String) -> Unit,
    description: String? = null,
    enabled: Boolean = true,
    required: Boolean = false,
    error: String? = null,
): Modifier = guideMark(
    MarkFacts(
        name = name, role = GraineGuideRole.COMBOBOX, description = description, disabled = !enabled, required = required,
        error = error, options = options, chosen = chosen, chooses = true,
    ),
    MarkHandlers(onChoose = onChoose),
)

/** What a mark says: when it changes, the screen goes to the agent again. */
internal data class MarkFacts(
    val name: String,
    val role: GraineGuideRole,
    val description: String? = null,
    val route: String? = null,
    val disabled: Boolean = false,
    val selected: Boolean = false,
    val required: Boolean = false,
    val error: String? = null,
    val text: String? = null,
    val readable: Boolean = false,
    val protected: Boolean = false,
    val isOn: Boolean? = null,
    val options: List<String>? = null,
    val chosen: String? = null,
    val taps: Boolean = false,
    val types: Boolean = false,
    val toggles: Boolean = false,
    val chooses: Boolean = false,
)

/** What the guide may do with it — the latest of each, whatever recomposition made them. */
internal class MarkHandlers(
    val onTap: (() -> Unit)? = null,
    val onText: ((String) -> Unit)? = null,
    val onToggle: ((Boolean) -> Unit)? = null,
    val onChoose: ((String) -> Unit)? = null,
)

/**
 * Where the composition is drawn: the view the bounds are measured in, how they are measured, the pixels in one of their
 * units, whether the person asked the phone for less motion, and whether something of Compose's own is open over what is
 * at these coordinates — a dialog, a menu, a sheet.
 */
internal class GuideHost(
    val view: Any?,
    val pixels: Float,
    val lessMotion: () -> Boolean,
    val under: (LayoutCoordinates) -> Boolean,
    val measure: (LayoutCoordinates) -> GraineGuideBounds?,
)

/** iOS: the Compose host's view, in points. Android: the Compose view, in its window's pixels. */
@Composable
internal expect fun rememberGuideHost(): GuideHost

/**
 * ONE MARK, AS COMPOSITION KEEPS IT — what it says now, where it was last placed, and the text the guide typed until
 * the field's own state comes back with it (a recomposition later): read back at once, the field would still hold the
 * text before, and the guide would take that for the person typing over it.
 */
internal class GuideLive(private val scope: CoroutineScope) {
    var facts: MarkFacts? = null
        private set
    var handlers = MarkHandlers()
        private set
    var bounds: GraineGuideBounds? = null
        private set
    /** Where it was last laid out. Kept when it leaves the screen: how far the list took it is read from it. */
    var at: LayoutCoordinates? = null
        private set
    var top = 0f
        private set
    var mark: GraineGuideMark? = null
    private var told: MarkFacts? = null
    /** What the guide typed that the field's own state has not come back with, tick by tick. */
    private val typed = ArrayList<String>()
    private var hold: Job? = null

    fun update(next: MarkFacts, h: MarkHandlers) {
        // The field's own state moved: to the last tick's text, or to something else — what it holds is its own again.
        // To an earlier tick's (an app that takes its time): the rest is on its way.
        val now = next.text
        if (now != facts?.text && (typed.none { sameText(it, now) } || sameText(typed.last(), now))) typed.clear()
        facts = next
        handlers = h
    }

    /** After the composition is applied: the screen goes again when what the mark says changed. */
    fun tell() {
        val now = facts ?: return
        if (now == told) return
        told = now
        mark?.changed()
    }

    fun place(c: LayoutCoordinates, next: GraineGuideBounds?) {
        if (c.isAttached) {
            at = c
            top = c.positionInRoot().y
        }
        if (next == bounds) return
        bounds = next
        mark?.changed()
    }

    fun text(): String? = typed.lastOrNull() ?: facts?.text

    fun type(value: String) {
        typed += value
        handlers.onText?.invoke(value)
        hold?.cancel()
        hold = scope.launch {
            // Time for the app, and a frame for the composition: by then the field says what it made of the text.
            delay(TYPED_HOLD_MS)
            withFrameNanos { }
            if (typed.isEmpty()) return@launch
            typed.clear()
            // It never took it: the screen goes to the agent again, as it is.
            mark?.changed()
        }
    }

    /** Taken back: the mark left the screen, or is registered again — where it is stays true until it is placed anew. */
    fun gone() {
        mark = null
        told = null
    }

    companion object {
        /** A field that never takes the guide's text is read as it is after this long: before the guide reads it back (120 ms). */
        const val TYPED_HOLD_MS = 80L

        /** The same letters and digits, however the app writes them. */
        private fun sameText(a: String, b: String?): Boolean {
            fun plain(s: String) = s.filter { it.isLetterOrDigit() }.lowercase()
            return b != null && (a == b || plain(a) == plain(b))
        }
    }
}

/** The mark this composition registers, reading [live] each time the guide looks. */
internal fun guideTarget(
    live: GuideLive,
    facts: MarkFacts,
    host: GuideHost,
    scroll: () -> Unit,
    scrollBy: (Double, (Double) -> Unit) -> Unit,
): GraineGuideTarget =
    GraineGuideTarget(
        name = facts.name,
        role = facts.role,
        description = facts.description,
        route = facts.route,
        readable = facts.readable,
        protected = facts.protected,
        bounds = { live.bounds },
        host = { host.view },
        shown = { live.bounds != null && live.at?.let { !host.under(it) } ?: true },
        disabled = { live.facts?.disabled ?: false },
        selected = { live.facts?.selected ?: false },
        required = { live.facts?.required ?: false },
        error = { live.facts?.error },
        text = if (facts.text != null || facts.types) ({ live.text() }) else null,
        isOn = if (facts.isOn != null) ({ live.facts?.isOn ?: false }) else null,
        options = if (facts.options != null) ({ live.facts?.options.orEmpty() }) else null,
        chosen = if (facts.options != null) ({ live.facts?.chosen }) else null,
        onTap = if (facts.taps) ({ live.handlers.onTap?.invoke() }) else null,
        onText = if (facts.types) ({ value -> live.type(value) }) else null,
        onToggle = if (facts.toggles) ({ on -> live.handlers.onToggle?.invoke(on) }) else null,
        onChoose = if (facts.chooses) ({ option -> live.handlers.onChoose?.invoke(option) }) else null,
        scrollIntoView = scroll,
        scrollBy = scrollBy,
    )

@OptIn(ExperimentalFoundationApi::class)
private fun Modifier.guideMark(facts: MarkFacts, handlers: MarkHandlers): Modifier = composed {
    if (LocalGuidePrivate.current) return@composed Modifier
    val host = rememberGuideHost()
    val scope = rememberCoroutineScope()
    val live = remember { GuideLive(scope) }
    live.update(facts, handlers)
    val requester = remember { BringIntoViewRequester() }
    val lists = remember { NestedScrollDispatcher() }
    // What the guide is told once — its name, kind and what it may do — registers it again when it changes.
    DisposableEffect(host, facts.name, facts.role, facts.description, facts.route, facts.readable, facts.protected,
        facts.taps, facts.types, facts.toggles, facts.chooses, facts.text != null, facts.isOn != null, facts.options != null) {
        val mark = GraineGuide.register(
            guideTarget(live, facts, host, scroll = { scope.launch { requester.bringIntoView() } }) { distance, done ->
                scope.moveLists(live, lists, requester, (distance * host.pixels).toFloat(), host.lessMotion()) { went ->
                    done((went / host.pixels).toDouble())
                }
            },
        )
        live.mark = mark
        onDispose {
            mark.remove()
            live.gone()
        }
    }
    SideEffect { live.tell() }
    Modifier
        .bringIntoViewRequester(requester)
        .nestedScroll(NothingScrolled, lists)
        .onGloballyPositioned { c -> live.place(c, host.measure(c)) }
}
