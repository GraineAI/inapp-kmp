package ai.graine.inapp.kmp

import ai.graine.inapp.kmp.objc.GraineObjC
import kotlinx.cinterop.BetaInteropApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import platform.Foundation.NSDate
import platform.Foundation.NSRecursiveLock
import platform.Foundation.NSString
import platform.Foundation.NSTimeZone
import platform.Foundation.create
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.localTimeZone
import platform.Foundation.precomposedStringWithCanonicalMapping
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.timeZoneWithName
import platform.UIKit.UIView
import platform.UIKit.UIViewController
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round
import kotlin.time.Instant

internal actual fun createPlatformEngine(config: GraineConfig, name: String): GraineEngine {
    val variables = Bridge.json(config.variables.takeIf { it.isNotEmpty() })
    val size = config.chatSize
    val provider = config.tokenProvider
    // The iOS SDK's agent under that name: made here, or the one the app already configured from Swift.
    // Server tokens ride the selector that carries the provider (new in 0.14.4, with the chat's size and close delay);
    // without them, without a chat size, the selector every facade answers.
    // An app that keeps the page guide off says so on the selector new in 0.16.0; every other app on the ones before.
    val facade = when {
        !config.pageGuide -> GraineObjC.configureWithBaseUrl(
            config.baseUrl, config.publishableKey, config.appVersion, config.debug, config.endOnBackground, config.captureTaps,
            config.transport?.wire, variables, name, size?.wire, ChatCloseDelay.clamp(config.chatCloseDelaySeconds).toLong(),
            provider?.let { IosTokens.block(it) }, false,
        )
        provider != null -> GraineObjC.configureWithBaseUrl(
            config.baseUrl, config.publishableKey, config.appVersion, config.debug, config.endOnBackground, config.captureTaps,
            config.transport?.wire, variables, name, size?.wire, ChatCloseDelay.clamp(config.chatCloseDelaySeconds).toLong(),
            IosTokens.block(provider),
        )
        size == null -> GraineObjC.configureWithBaseUrl(
            config.baseUrl, config.publishableKey, config.appVersion, config.debug, config.endOnBackground, config.captureTaps,
            config.transport?.wire, variables, name,
        )
        else -> GraineObjC.configureWithBaseUrl(
            config.baseUrl, config.publishableKey, config.appVersion, config.debug, config.endOnBackground, config.captureTaps,
            config.transport?.wire, variables, name, size.wire,
        )
    } ?: throw IllegalStateException("The iOS SDK did not configure the agent \"$name\".")
    // How long the chat stays connected once no screen shows it: the app's, read at configure (a GraineInApp
    // from before 0.14.3 keeps its own).
    return IosEngine(facade).also { it.chatCloseDelaySeconds = ChatCloseDelay.clamp(config.chatCloseDelaySeconds) }
}

/**
 * SERVER TOKENS ON iOS: the shared provider — a suspending function — as the
 * facade's block. Each time the iOS SDK asks, it runs on a scope of its own,
 * off the main thread, and its answer is handed to `done` once; a throw is
 * null, as the SDK reads it. The iOS SDK keeps every rule: when to ask, one
 * question at a time, the 15-second timeout.
 */
internal object IosTokens {
    private val scope: CoroutineScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    fun block(fetch: suspend () -> String?, on: CoroutineScope = scope): (((String?) -> Unit)?) -> Unit = { done ->
        on.launch {
            val token = try {
                fetch()
            } catch (e: Throwable) {
                null
            }
            done?.invoke(token)
        }
    }
}

internal actual class GraineLock actual constructor() {
    private val lock = NSRecursiveLock()
    actual fun <T> locked(block: () -> T): T {
        lock.lock()
        try {
            return block()
        } finally {
            lock.unlock()
        }
    }
}

internal actual val graineMainDispatcher: CoroutineDispatcher = Dispatchers.Main

/** The system's pow, as the iOS SDK reckons the chat's colours. */
internal actual fun platformPow(x: Double, y: Double): Double = x.pow(y)

@OptIn(BetaInteropApi::class)
internal actual fun composed(text: String): String = NSString.create(string = text).precomposedStringWithCanonicalMapping

/** iOS's own time zones; a name it does not know is the phone's own zone. */
internal actual fun zoneOffsets(zoneId: String): (Long) -> Int {
    val zone = NSTimeZone.timeZoneWithName(zoneId) ?: NSTimeZone.localTimeZone
    return { seconds -> zone.secondsFromGMTForDate(NSDate.dateWithTimeIntervalSince1970(seconds.toDouble())).toInt() }
}

/** A time as Foundation keeps it. */
internal fun Instant.asNSDate(): NSDate = NSDate.dateWithTimeIntervalSince1970(epochSeconds + nanosecondsOfSecond / 1.0e9)

/** And back, to the microsecond: a Double of seconds holds no finer, so a time an app booked is the time it reads. */
internal fun NSDate.asInstant(): Instant {
    val seconds = timeIntervalSince1970
    val whole = floor(seconds)
    return Instant.fromEpochSeconds(whole.toLong(), round((seconds - whole) * 1.0e6).toLong() * 1_000)
}

/** iOS rings through PushKit: the SDK registers the VoIP token itself (`Graine.calls.enableVoIPPushes()`), so there is nothing to hand over. */
internal actual object PlatformPush {
    actual fun onNewToken(token: String) = Unit
    actual fun handlePush(data: Map<String, String>): Boolean = false
}

/**
 * iOS: THE SDK'S OWN SCREENS AS VIEW CONTROLLERS, drawn in the brand's design —
 * for an app that presents UIKit itself (Compose Multiplatform apps use
 * `GraineChat()`, `GraineCallScreen()` and `GraineAgentBar()` from
 * `ai.graine:inapp-kmp-compose`, which host these). After [Graine.configure].
 */
object GraineViews {
    /** An agent's chat as a screen. `onClose`: the header's close control (null: none — the navigation closes it). */
    fun chat(onClose: (() -> Unit)? = null, agent: String = Graine.DEFAULT_AGENT): UIViewController =
        facade(agent).chatViewControllerWithOnClose(onClose) as UIViewController

    /** The call screen for while the app is open: the ring, the call, and a missed ring with Call back. The app's, whichever agent calls. */
    fun callScreen(): UIViewController = facade(null).callViewController() as UIViewController

    /** An agent's voice bar, drawn at the bottom of the view it fills. `onClose`: hung up, or closed with no call. */
    fun voiceBar(name: String? = null, onClose: (() -> Unit)? = null, agent: String = Graine.DEFAULT_AGENT): UIViewController =
        facade(agent).voiceBarViewControllerWithName(name, onClose) as UIViewController

    /**
     * The same bar for a layout that draws it only inside the room it gives, as Compose does. `onReach` hears, on the
     * main thread, the room the bar takes, in points from the lower edge of its view: `height`, about 90 alone and more with
     * its chat or a component above it, and `lift`, how far the keyboard has raised it. Give the view both together and
     * keep its lower edge where it is. An iOS SDK from before 0.16.4 does not say: `onReach` is never called.
     */
    fun voiceBar(name: String?, onReach: (height: Double, lift: Double) -> Unit, onClose: (() -> Unit)?, agent: String = Graine.DEFAULT_AGENT): UIViewController {
        val f = facade(agent)
        if (!f.respondsToSelector(IosEngine.VOICE_BAR_REACH)) return voiceBar(name, onClose, agent)
        return f.voiceBarViewControllerWithName(name, onReach, onClose) as UIViewController
    }

    /**
     * A view that draws the agent's face during calls whose agent has one (the
     * iOS SDK's GraineAvatarView) — transparent when there is none; null with
     * an iOS SDK from before the face.
     */
    fun avatarView(): UIView? {
        val f = facade(null)
        return if (f.respondsToSelector(IosEngine.AVATAR_VIEW)) f.avatarView() as? UIView else null
    }

    /**
     * The face stage (the iOS SDK's GraineAvatarStage): the agent's face edge to
     * edge with the header, the line being said, the component and the call's
     * buttons over it. `calls`: what the Call button places. `onChat`: your chat
     * (null: no Chat button). `onClose`: a close control leading the header (null:
     * none); it never ends a call. Null with an iOS SDK from before 0.15.4.
     */
    fun avatarStage(
        name: String? = null,
        role: String? = null,
        calls: GraineStageCalls = GraineStageCalls.VOICE,
        onChat: (() -> Unit)? = null,
        onClose: (() -> Unit)? = null,
    ): UIViewController? {
        val f = facade(Graine.DEFAULT_AGENT)
        if (!f.respondsToSelector(IosEngine.AVATAR_STAGE_VIEW)) return null
        return f.avatarStageViewControllerWithName(name, role, calls.wire, onChat, onClose) as? UIViewController
    }

    private fun facade(agent: String?): GraineObjC {
        val found = if (agent == null) GraineObjC.current() else GraineObjC.named(Graine.normalise(agent))
        return found ?: throw IllegalStateException(
            if (agent == null || Graine.normalise(agent) == Graine.DEFAULT_AGENT) "Graine.configure(GraineConfig(…)) has not been called. Call it once, at launch."
            else "The agent \"$agent\" is not configured: call Graine.configure(config, name = \"$agent\") first."
        )
    }
}
