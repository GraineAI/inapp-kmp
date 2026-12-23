package ai.graine.inapp.kmp

/*
 * THE PAGE GUIDE IN YOUR APP (contract page-guide/1 §10) — what the app marks, and its say.
 *
 * The guide sees only what you mark (in a shared Compose UI, `Modifier.graineTarget` from ai.graine:inapp-kmp-compose)
 * and acts only through your own code: a tap runs the action you gave, typing goes through your field's setter, a choice
 * through yours. It never makes a touch of its own, never takes a picture of the screen and never uses accessibility
 * automation. Nothing here does anything until the dashboard turns the guide on for apps (Embed & Widgets → Page guide
 * → In your apps) and a conversation is open. On Android it is the Android SDK's guide, on iOS the iOS SDK's.
 *
 * Main thread, all of it.
 */

/** What a marked element is (contract §10.2). */
enum class GraineGuideRole {
    BUTTON, LINK, TEXTBOX, SWITCH, CHECKBOX, RADIO, COMBOBOX, TAB, MENUITEM, REGION;

    /** As the contract writes it. */
    val wire: String get() = name.lowercase()

    /** A switch, checkbox, radio button or list: what `page_select` changes. */
    val choosable: Boolean get() = this == SWITCH || this == CHECKBOX || this == RADIO || this == COMBOBOX
}

/** One of the guide's actions, as your veto sees it (contract §10.7): asked before it happens, on the main thread. */
class GraineGuideAction(
    /** "page_click", "page_fill", … */
    val name: String,
    /** The element's ref ("e12"), when the action names one. */
    val ref: String?,
    /** The mark's name, when the action names one: what you called it. */
    val target: String?,
    /** The screen you set (`setScreen`), when there is one. */
    val screen: String?,
    /** What the agent asked, as it asked it: `value`, `option`, `to`, `direction`, `note`. */
    val arguments: Map<String, Any?>,
) {
    override fun toString(): String = "GraineGuideAction($name, ref=$ref, target=$target, screen=$screen)"
}

/** Where a mark is: in its host view's points on iOS, in its window's pixels on Android. */
data class GraineGuideBounds(val x: Double, val y: Double, val width: Double, val height: Double)

/**
 * A MARK FOR SOMETHING YOUR APP DRAWS ITSELF — what `Modifier.graineTarget` registers, for a toolkit of your own.
 * Every function is asked on the main thread, when the guide looks. [host]: on iOS the `UIView` the bounds are
 * measured in, on Android a `View` in the window they are measured in.
 */
class GraineGuideTarget(
    /** What the person sees on it, and what the agent calls it. */
    val name: String,
    /**
     * What it is. Null, the default, follows from what it has: a text it can set is a textbox, on/off a switch,
     * options a combobox, a route a link, a tap a button, a text it may not read out a textbox, anything else a region.
     */
    val role: GraineGuideRole? = null,
    /** Told to the agent beside it (at most 160 characters). */
    val description: String? = null,
    /** The screen it opens ("/orders"): shown to the agent as a link. */
    val route: String? = null,
    /** `page_read` answers its text. Never for a protected one. */
    val readable: Boolean = false,
    /** A password or payment field: listed by its name only — never read, typed into or changed. */
    val protected: Boolean = false,
    /** Where it is now; null while it is not laid out. */
    val bounds: () -> GraineGuideBounds?,
    val host: () -> Any?,
    val shown: () -> Boolean = { true },
    val disabled: () -> Boolean = { false },
    /** A tab or radio button that is the current one. */
    val selected: () -> Boolean = { false },
    val required: () -> Boolean = { false },
    /** Why it is invalid, in your words: invalid while there is one. */
    val error: () -> String? = { null },
    /** A field's text, or a block's words. */
    val text: (() -> String?)? = null,
    /** A switch or checkbox: on or off. */
    val isOn: (() -> Boolean)? = null,
    /** A list's options' words, and the chosen one. */
    val options: (() -> List<String>)? = null,
    val chosen: (() -> String?)? = null,
    /** Run by `page_click`. None: the guide never taps it — the person does. */
    val onTap: (() -> Unit)? = null,
    /** Set by `page_fill`, a few characters at a time: the whole new text each time. */
    val onText: ((String) -> Unit)? = null,
    /** Set by `page_select` with on / off. */
    val onToggle: ((Boolean) -> Unit)? = null,
    /** Set by `page_select` with an option's words (one of [options]). */
    val onChoose: ((String) -> Unit)? = null,
    /** Brings it into view (its list scrolled). Asked before each action on it: one that is in view already stays put. */
    val scrollIntoView: (() -> Unit)? = null,
    /**
     * Moves the list it is in by so much — down is more than 0, in the units of its [bounds] — and answers how far it
     * went once it is still: 0 when the list can't go that way, or it is in none. For a list you draw yourself:
     * `page_scroll` up, down, to the top and to the bottom move it through the marks in it.
     */
    val scrollBy: ((distance: Double, done: (Double) -> Unit) -> Unit)? = null,
) {
    /** The role it is: the one given, else what follows from what it has — the native SDKs' rule, in their order. */
    internal val kind: GraineGuideRole
        get() = role ?: when {
            onText != null -> GraineGuideRole.TEXTBOX
            isOn != null || onToggle != null -> GraineGuideRole.SWITCH
            options != null || onChoose != null -> GraineGuideRole.COMBOBOX
            route != null -> GraineGuideRole.LINK
            onTap != null -> GraineGuideRole.BUTTON
            text != null && !readable -> GraineGuideRole.TEXTBOX
            else -> GraineGuideRole.REGION
        }
}

/** A mark you made: keep it while its element is on screen, [remove] it when it goes. */
class GraineGuideMark internal constructor(private val removing: () -> Unit, private val changing: () -> Unit) {
    private var removed = false

    /** The guide no longer sees it. */
    fun remove() {
        if (removed) return
        removed = true
        removing()
    }

    /** What it holds changed — its text, state or place: the screen goes to the agent again. */
    fun changed() {
        if (!removed) changing()
    }
}

/** The guide's API for your app (contract §10.2, §10.7). Main thread. */
object GraineGuide {
    private var stepAside: (() -> Unit)? = null

    /** Mark something you draw yourself ([GraineGuideTarget]); `Modifier.graineTarget` does this for Compose. */
    fun register(target: GraineGuideTarget): GraineGuideMark = PlatformGuide.register(target)

    /**
     * Asked before every action the guide takes in this app, after the dashboard and the mark allowed it: only `true`
     * lets it go (`false`, or a throw, refuses it: `vetoed`). Null removes it.
     */
    fun beforeAction(veto: ((GraineGuideAction) -> Boolean)?) {
        PlatformGuide.veto(veto?.let { check -> { action, done -> done(runCatching { check(action) }.getOrDefault(false)) } })
    }

    /** The same, answered later (a question to your server): `done(true)` within 2 seconds lets it go. */
    fun beforeActionDeferred(veto: ((GraineGuideAction, (Boolean) -> Unit) -> Unit)?) {
        PlatformGuide.veto(veto)
    }

    /** Your router, for `page_navigate`: open the screen `to` names (a route, or a screen's name), and answer whether it did. */
    fun onNavigate(router: ((String) -> Boolean)?) {
        PlatformGuide.router(router)
    }

    /**
     * A chat your app shows in its own screen: called as the guide is about to show the person something, so the chat
     * can step aside (fold to its button) the way the SDK's own chat does on a phone. Once an answer, and only while
     * the chat is open: one the person opens again during the same answer stays. The conversation is kept until 30
     * seconds after the guide's last action. The SDK's own chat needs none.
     */
    var onStepAside: (() -> Unit)?
        get() = stepAside
        set(value) {
            stepAside = value
            PlatformGuide.stepAside(value)
        }
}

/** The platform SDK's guide. */
internal expect object PlatformGuide {
    fun register(target: GraineGuideTarget): GraineGuideMark
    fun veto(veto: ((GraineGuideAction, (Boolean) -> Unit) -> Unit)?)
    fun router(router: ((String) -> Boolean)?)
    fun stepAside(handler: (() -> Unit)?)
}
