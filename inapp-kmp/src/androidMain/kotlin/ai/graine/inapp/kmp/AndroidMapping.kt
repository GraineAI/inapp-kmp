package ai.graine.inapp.kmp

import ai.graine.inapp.ActionResult
import ai.graine.inapp.GraineAppVerdict as NativeAppVerdict
import ai.graine.inapp.GraineCallConnection as NativeCallConnection
import ai.graine.inapp.GraineDebugTokenMode as NativeDebugTokenMode
import ai.graine.inapp.GraineUserVerdict as NativeUserVerdict
import ai.graine.inapp.GraineVerification as NativeVerification
import ai.graine.inapp.GraineCallOutcome as NativeOutcome
import ai.graine.inapp.GraineCallPermission as NativeCallPermission
import ai.graine.inapp.GraineCallPermissions as NativeCallPermissions
import ai.graine.inapp.GraineCallSetupProblem as NativeCallSetupProblem
import ai.graine.inapp.GraineCallState as NativeCallState
import ai.graine.inapp.GraineCallTransport as NativeCallTransport
import ai.graine.inapp.GraineCallStatus as NativeCallStatus
import ai.graine.inapp.GraineCallingWindow as NativeCallingWindow
import ai.graine.inapp.GraineCallsConfig as NativeCallsConfig
import ai.graine.inapp.GraineChatPin as NativeChatPin
import ai.graine.inapp.GraineChatRating as NativeChatRating
import ai.graine.inapp.GraineChatSize as NativeChatSize
import ai.graine.inapp.GraineChatTurn as NativeChatTurn
import ai.graine.inapp.GraineConfig as NativeConfig
import ai.graine.inapp.GraineError
import ai.graine.inapp.GraineField as NativeField
import ai.graine.inapp.GraineMemory as NativeMemory
import ai.graine.inapp.GrainePastSessions as NativePastSessions
import ai.graine.inapp.GraineSessionSummary as NativeSessionSummary
import ai.graine.inapp.GraineSessionTranscript as NativeSessionTranscript
import ai.graine.inapp.GraineQuickReply as NativeQuickReply
import ai.graine.inapp.GraineScheduledCall as NativeScheduledCall
import ai.graine.inapp.GraineScreen as NativeScreen
import ai.graine.inapp.GraineTokenProvider as NativeTokenProvider
import ai.graine.inapp.GraineWidget
import ai.graine.inapp.Role
import ai.graine.inapp.SessionConfig
import ai.graine.inapp.Transport
import ai.graine.inapp.WidgetSelectAction
import ai.graine.inapp.WidgetStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.time.Instant
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

/** Where the app's suspending token provider runs when the Android SDK asks it: off the main thread, one scope for the process. */
internal object TokenScope {
    val scope: CoroutineScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
}

/*
 * THE ANDROID SDK'S TYPES ⇄ THE SHARED ONES — pure functions, proven on the
 * JVM with the Android SDK's real classes (androidUnitTest).
 */
internal object AndroidMapping {

    /** The shared configuration as the Android SDK's, field for field. */
    fun config(c: GraineConfig): NativeConfig = NativeConfig(
        baseUrl = c.baseUrl,
        publishableKey = c.publishableKey,
        variables = c.variables,
        transport = c.transport?.let { t -> if (t == GraineTransport.WEBRTC) Transport.WEBRTC else Transport.WEBSOCKET },
        appVersion = c.appVersion,
        endOnBackground = c.endOnBackground,
        debug = c.debug,
        captureTaps = c.captureTaps,
        chatSize = c.chatSize?.let { chatSize(it) },
        chatCloseDelaySeconds = ChatCloseDelay.clamp(c.chatCloseDelaySeconds),
        tokenProvider = c.tokenProvider?.let { tokenProvider(it) },
        pageGuide = c.pageGuide,
    )

    /**
     * The shared provider — a suspending function — as the Android SDK's
     * callback one: run on a scope of its own each time the SDK asks, its
     * answer handed back once; a throw is null, as the SDK reads it. The SDK
     * keeps every rule (when to ask, one question at a time, the timeout).
     */
    fun tokenProvider(fetch: suspend () -> String?, scope: CoroutineScope = TokenScope.scope): NativeTokenProvider =
        NativeTokenProvider { done ->
            scope.launch {
                val token = try {
                    fetch()
                } catch (e: Throwable) {
                    null
                }
                done(token)
            }
        }

    /** The same three sizes, by name. */
    fun chatSize(s: GraineChatSize): NativeChatSize = NativeChatSize.valueOf(s.name)

    fun screen(s: GraineScreen): NativeScreen = NativeScreen(
        screen = s.screen,
        title = s.title,
        journey = s.journey?.let { NativeScreen.Journey(it.name, it.step, it.of, it.next) },
        fields = s.fields.map { field(it) },
        error = s.error,
        data = s.data,
        availableActions = s.availableActions,
    )

    fun field(f: GraineField): NativeField = NativeField(
        name = f.name,
        label = f.label,
        value = f.value,
        status = f.status?.let { st -> NativeField.Status.entries.first { it.wire == st.wire } },
        error = f.error,
        optional = f.optional,
    )

    fun result(r: GraineActionResult): ActionResult = when (r.status) {
        GraineActionResult.Status.OK -> ActionResult.ok(r.message, r.data)
        GraineActionResult.Status.REFUSED -> ActionResult(ActionResult.Status.REFUSED, r.message, r.data)
        GraineActionResult.Status.ERROR -> ActionResult(ActionResult.Status.ERROR, r.message, r.data)
    }

    fun result(r: ActionResult): GraineActionResult = GraineActionResult(
        status = GraineActionResult.Status.entries.first { it.wire == r.status.wire },
        message = r.message,
        data = r.data,
    )

    /** An action's arguments as the shared code reads them on both platforms — through JSON, so the shapes are the same. */
    fun args(o: JSONObject?): Map<String, Any?> = Json.obj(o?.toString()) ?: emptyMap()

    /** A component frame (or any JSONObject) as a map. */
    fun map(o: JSONObject?): Map<String, Any?> = args(o)

    fun instant(d: Date?): Instant? = d?.let { Instant.fromEpochMilliseconds(it.time) }

    fun memory(m: NativeMemory): GraineMemory = GraineMemory(m.id, m.text, instant(m.createdAt), instant(m.updatedAt))

    /** The Android SDK's past sessions, field for field: the same words (channel, direction), its times as instants. */
    fun pastSessions(p: NativePastSessions): GrainePastSessions =
        GrainePastSessions(p.sessions.map { sessionSummary(it) }, p.loading, p.hasMore, p.error)

    fun sessionSummary(s: NativeSessionSummary): GraineSessionSummary = GraineSessionSummary(
        id = s.id,
        startedAt = Instant.fromEpochMilliseconds(s.startedAt.time),
        endedAt = instant(s.endedAt),
        durationSeconds = s.durationSeconds,
        channel = PastSessionsWire.channel(s.channel.wire),
        direction = PastSessionsWire.direction(s.direction?.wire),
        status = s.status,
        turns = s.turns,
        preview = s.preview,
    )

    fun transcript(t: NativeSessionTranscript): GraineSessionTranscript = GraineSessionTranscript(
        id = t.id,
        startedAt = instant(t.startedAt),
        endedAt = instant(t.endedAt),
        durationSeconds = t.durationSeconds,
        channel = PastSessionsWire.channel(t.channel.wire),
        direction = PastSessionsWire.direction(t.direction?.wire),
        status = t.status,
        turns = t.turns.map { GraineSessionTurn(role(it.role), it.text, Instant.fromEpochMilliseconds(it.at.time)) },
    )

    /** The Android SDK's booked call, word for word: the shared types read the same wire words. */
    fun scheduledCall(c: NativeScheduledCall): GraineScheduledCall = GraineScheduledCall(
        id = c.id,
        at = instant(c.at),
        status = callStatus(c.status),
        source = c.source?.let { GraineCallSource.from(it.wire) },
        reason = c.reason,
    )

    fun callStatus(s: NativeCallStatus): GraineCallStatus = GraineCallStatus.from(s.wire)

    /** The Android SDK's error as the shared one: its code's word, its sentence, a rate limit's wait and the server's reason. */
    fun error(e: GraineError): GraineException = GraineException(GraineErrorCode.from(e.code.wire), e.message, e.retryAfterSeconds, e.reason)

    // Your app and your users: the same verdicts and modes on both sides, case for case (a new one fails to compile here).

    fun appVerdict(v: NativeAppVerdict): GraineAppVerdict = when (v) {
        NativeAppVerdict.OFF -> GraineAppVerdict.OFF
        NativeAppVerdict.CHECKING -> GraineAppVerdict.CHECKING
        NativeAppVerdict.VERIFIED -> GraineAppVerdict.VERIFIED
        NativeAppVerdict.TEST_BUILD -> GraineAppVerdict.TEST_BUILD
        NativeAppVerdict.DEBUG_TOKEN -> GraineAppVerdict.DEBUG_TOKEN
        NativeAppVerdict.UNVERIFIED -> GraineAppVerdict.UNVERIFIED
    }

    fun userVerdict(v: NativeUserVerdict): GraineUserVerdict = when (v) {
        NativeUserVerdict.OFF -> GraineUserVerdict.OFF
        NativeUserVerdict.VERIFIED -> GraineUserVerdict.VERIFIED
        NativeUserVerdict.TEST_USER -> GraineUserVerdict.TEST_USER
        NativeUserVerdict.UNVERIFIED -> GraineUserVerdict.UNVERIFIED
        NativeUserVerdict.INVALID -> GraineUserVerdict.INVALID
    }

    /** What the Android SDK says Graine has proven, verdict for verdict, with Graine's reasons. */
    fun verification(v: NativeVerification): GraineVerification = GraineVerification(
        app = appVerdict(v.app),
        appReason = v.appReason?.trim()?.takeIf { it.isNotEmpty() },
        user = userVerdict(v.user),
        userReason = v.userReason?.trim()?.takeIf { it.isNotEmpty() },
    )

    fun debugTokenMode(m: NativeDebugTokenMode): GraineDebugTokenMode = when (m) {
        NativeDebugTokenMode.AUTOMATIC -> GraineDebugTokenMode.AUTOMATIC
        NativeDebugTokenMode.ALWAYS -> GraineDebugTokenMode.ALWAYS
        NativeDebugTokenMode.NEVER -> GraineDebugTokenMode.NEVER
    }

    fun debugTokenMode(m: GraineDebugTokenMode): NativeDebugTokenMode = when (m) {
        GraineDebugTokenMode.AUTOMATIC -> NativeDebugTokenMode.AUTOMATIC
        GraineDebugTokenMode.ALWAYS -> NativeDebugTokenMode.ALWAYS
        GraineDebugTokenMode.NEVER -> NativeDebugTokenMode.NEVER
    }

    fun session(s: SessionConfig): GraineSession = s.schedulingRules.let { r ->
        sessionOf(
            agentId = s.agentId,
            memoryEnabled = s.memoryEnabled,
            identityField = s.identity?.field,
            devicesPerUser = s.identity?.devicesPerUser,
            hosted = r.hostedRinging,
            platforms = r.platforms,
            ringTimeoutSeconds = r.ringTimeoutSeconds,
            callName = r.callName,
            usersCanBook = r.usersCanBook,
            maxDaysAhead = r.maxDaysAhead,
            minLeadMinutes = r.minLeadMinutes,
            maxPendingPerUser = r.maxPendingPerUser,
            declaredActions = s.declaredActions,
            callingWindow = callingWindow(r.callingWindow),
        )
    }

    /** The Android SDK's calling window, one for one: it has already read the session's with the shared rule. */
    fun callingWindow(w: NativeCallingWindow?): GraineCallingWindow? = w?.let { GraineCallingWindow(it.start, it.end, it.days) }

    /**
     * A chat turn, one for one: the user's carry where they are, the agent's
     * the component drawn with them, and a turn from an earlier conversation
     * that it was restored and where it was said.
     */
    fun turn(t: NativeChatTurn): GraineChatTurn {
        val user = t.role == Role.CUSTOMER
        return GraineChatTurn(
            id = t.id,
            role = if (user) GraineRole.USER else GraineRole.AGENT,
            text = t.text,
            at = Instant.fromEpochMilliseconds(t.at.time),
            delivery = if (!user) null else when (t.delivery) {
                NativeChatTurn.Delivery.SENDING -> GraineDelivery.SENDING
                NativeChatTurn.Delivery.SENT -> GraineDelivery.SENT
                NativeChatTurn.Delivery.FAILED -> GraineDelivery.FAILED
            },
            proactive = !user && t.proactive,
            component = t.component?.let { component(it) },
            live = t.live,
            restored = t.restored,
            channel = if (t.channel == NativeChatTurn.Channel.VOICE) GraineChatChannel.VOICE else GraineChatChannel.CHAT,
            session = t.session,
        )
    }

    // Chat window v2: the same fields on both sides, one for one.

    fun quickReply(r: NativeQuickReply): GraineQuickReply = GraineQuickReply(r.label, r.text)

    fun quickReply(r: GraineQuickReply): NativeQuickReply = NativeQuickReply(r.label, r.text)

    fun rating(r: NativeChatRating): GraineChatRating = GraineChatRating(r.value, r.scale, r.style)

    fun pin(p: NativeChatPin): GraineChatPin = GraineChatPin(p.title, p.subtitle, p.imageUrl, p.badge)

    fun pin(p: GraineChatPin): NativeChatPin = NativeChatPin(p.title, p.subtitle, p.imageUrl, p.badge)

    /** The chat window v2 state the Android SDK's chat holds. */
    fun extras(replies: List<NativeQuickReply>, ended: Boolean, rated: NativeChatRating?, pinned: NativeChatPin?): ChatExtras =
        ChatExtras(replies.map { quickReply(it) }, ended, rated?.let { rating(it) }, pinned?.let { pin(it) })

    /** A component the Android SDK adopted, as the shared one: what it is, and all of it as plain values — its look too. */
    fun component(w: GraineWidget): GraineComponent {
        val data = map(w.data)
        val payload = linkedMapOf<String, Any?>("widget_id" to w.id, "kind" to w.kind, "data" to data, "fallback_text" to w.fallbackText)
        // As the frame carried them: only when the component has a look, or a tap that does something in the app, of its own.
        style(w.style).takeIf { it.isNotEmpty() }?.let { payload["style"] = it }
        onSelect(w.onSelect).takeIf { it.isNotEmpty() }?.let { payload["on_select"] = it }
        return GraineComponent(
            id = w.id,
            kind = w.kind.takeIf { it.isNotBlank() },
            title = (data["title"] as? String)?.takeIf { it.isNotBlank() },
            payload = payload,
        )
    }

    /** The look the Android SDK kept for a component (already allowlisted), in the frame's own words: what it chose, nothing else. */
    fun style(s: WidgetStyle): Map<String, Any?> = linkedMapOf<String, Any?>(
        "preset" to s.preset, "imageSize" to s.imageSize, "density" to s.density, "button" to s.button, "facts" to s.facts,
        "columns" to s.columns, "surface" to s.surface, "radius" to s.radius, "accent" to s.accent, "platform" to s.platform,
        "select" to s.select, "maxSelect" to s.maxSelect,
    ).filterValues { it != null }

    /** The tap the Android SDK kept for a component (already allowlisted), in the frame's own words: empty when a tap only tells the agent. */
    fun onSelect(s: WidgetSelectAction): Map<String, Any?> = linkedMapOf<String, Any?>(
        "path" to s.path, "action" to s.action, "args" to s.args?.takeIf { it.isNotEmpty() }, "say" to s.say,
    ).filterValues { it != null }

    fun role(r: Role): GraineRole = if (r == Role.AGENT) GraineRole.AGENT else GraineRole.USER

    /** The Android SDK's connection report, fact for fact: the same facts, the transport by its word. */
    fun connection(c: NativeCallConnection): GraineCallConnection = GraineCallConnection(
        transport = GraineCallTransport.ofCall(c.transport),
        prepared = c.prepared,
        preparedAgeSeconds = c.preparedAgeSeconds,
        credential = c.credential,
        setupMs = c.setupMs,
        loginMs = c.loginMs,
        answerMs = c.answerMs,
        firstWordsMs = c.firstWordsMs,
        tapToVoiceMs = c.tapToVoiceMs,
        audio = c.audio?.let { GraineCallConnection.Audio(it.lossPct, it.jitterAvgMs, it.jitterPeakMs, it.rttMs, it.quality) },
        recoveries = c.recoveries,
    )

    fun callState(s: NativeCallState): GraineCallState = GraineCallState.valueOf(s.name)

    fun outcomeKind(o: NativeOutcome): GraineCallOutcome.Kind = GraineCallOutcome.Kind.valueOf(o.kind.name)

    /**
     * The shared calls configuration as the Android SDK's. An empty display
     * name is the app's own name ([appName]) — the agent's call name still wins
     * for a call Graine rang, as it does on iOS.
     */
    /** The Android SDK's permissions, by their words: the same four on every SDK. */
    fun permissions(p: NativeCallPermissions): GraineCallPermissions = GraineCallPermissions(
        microphone = GraineCallPermissionStatus.of(p.microphone.wire),
        notifications = GraineCallPermissionStatus.of(p.notifications.wire),
        fullScreen = GraineCallPermissionStatus.of(p.fullScreen.wire),
    )

    fun permission(item: GraineCallPermission): NativeCallPermission = NativeCallPermission.of(item.wire) ?: NativeCallPermission.MICROPHONE

    fun problem(p: NativeCallSetupProblem): GraineCallSetupProblem = GraineCallSetupProblem(p.code, p.message)

    fun callsConfig(c: GraineCallsConfig, appName: String?, ringtone: (String) -> android.net.Uri?): NativeCallsConfig = NativeCallsConfig(
        displayName = c.displayName.takeIf { it.isNotBlank() } ?: appName?.takeIf { it.isNotBlank() } ?: "Assistant",
        smallIcon = c.smallIcon,
        ringtone = c.ringtone?.takeIf { it.isNotBlank() }?.let(ringtone),
        ringTimeoutMs = c.ringTimeoutSeconds.coerceIn(5, 300) * 1000L,
        callTransport = NativeCallTransport.valueOf(c.callTransport.name),
        callActivity = callActivity(c.androidCallActivity),
    )

    /**
     * The app's own call screen, by its class name ([GraineCallsConfig.androidCallActivity]):
     * an Activity of the app's, else null — the SDK's call screen, and a warning in the log.
     */
    @Suppress("UNCHECKED_CAST")
    fun callActivity(name: String?): Class<out android.app.Activity>? {
        val n = name?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val c = runCatching { Class.forName(n, false, AndroidMapping::class.java.classLoader) }.getOrNull()
        if (c == null || !android.app.Activity::class.java.isAssignableFrom(c)) {
            runCatching { android.util.Log.w("GraineInApp", "androidCallActivity \"$n\" is not an Activity of this app: the SDK's call screen is used.") }
            return null
        }
        return c as Class<out android.app.Activity>
    }

    /** A JSON value from the Android SDK (org.json) as plain Kotlin values, for anything not read through [args]. */
    fun plain(v: Any?): Any? = when (v) {
        null, JSONObject.NULL -> null
        is JSONObject -> map(v)
        is JSONArray -> Json.array(v.toString())
        else -> v
    }
}
