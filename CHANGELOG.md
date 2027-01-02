## 0.16.4

- **The voice bar's chat opens whole in a Compose app, and works wherever the person leaves the bar**, on Android and on
  the iPhone. With `GraineAgentBar()` in a strip at the bottom of your layout, part of the chat could be cut off or not
  answer a tap. The bar now rises over that strip as far as it needs, your layout keeps its size, and a touch beside the
  bar goes to your app.
- **In a typed chat, the guide's answer stays in sight.** The ring stays on what the agent points at until the person
  touches the screen, writes again or is shown something else, for up to 30 seconds. While the chat is folded back to the
  bar, the agent's words stand on a card above it. A tap on the card brings the chat back, and the card gives way when it
  would cover what is ringed.
- **After a tap, the agent is told which screen opened.** The guide waits for the next screen to be there and sends what
  it shows before the agent speaks again, so your agent says something is in the basket when the basket shows it. Call
  `Graine.setScreen` with a title on each of your screens, and the agent hears that name too.
- **What the guide shows comes out from behind the voice bar.** When your list runs on under the bar, or under the agent's
  words above it, the guide scrolls the element clear of both before it rings it.
- **The chat steps aside when it is in the way, whatever its size.** On a phone it folds back to the bar while the guide
  shows something, the small window on Android too. On a tablet, a chat that fills the screen folds the same way, and one
  that stands beside your app folds only when it, or the keyboard, covers what the guide is about to show.
- **Fixed on the iPhone: VoiceOver reaches the voice bar, the chat and the call screen.** In a Compose app it reached none
  of their controls. In a sheet, a panel and a full screen it now reads the whole chat.
- **Fixed on the iPhone: a large or full-screen chat** keeps its header in sight while the person types, with the message
  field right above the keyboard, and the guide scrolls your app's list while it is open.
- **Fixed on Android: the keyboard closes with the chat**, and the voice bar no longer rises twice above the keyboard in
  an app that moves its own screen above it, with `imePadding()` for example.
- **Fixed on Android: the guide's first action works with a big chat open.** With the chat as a sheet or a full screen,
  the first thing the guide did after a message was refused, and the person had to ask again.
- **For a layout of your own on the iPhone**, `GraineViews.voiceBar(name, onReach, onClose, agent)` is new: it says how
  much room the bar takes. `GraineAgentBar()` uses it for you.
- There is nothing to change in your code. Set the iOS packages to 0.16.4 in Xcode in the same update: the iPhone's half
  of these changes is in them. Update `inapp-kmp` and `inapp-kmp-compose` together.

## 0.16.3

- **On Android, an app with two agents no longer closes by itself on a first launch.** When two agents used the same
  typeface and both loaded it for the first time at the same moment, Android could close the app. It was rare. One agent
  now loads the typeface and the other uses the same file, so both also show it straight away. There is nothing to change
  in your app.
- Nothing else changes. Set the iOS packages to 0.16.3 in Xcode in the same update.

## 0.16.2

- **A new chat under earlier messages is marked "New conversation".** When the conversation on screen can't go on and the
  agent starts a new one, a quiet line shows where it begins. The line used to say "Disconnected · new conversation",
  though the chat was connected. A screen reader says "A new conversation started." There is nothing to change in your
  app: a chat you draw with `GraineChatRows.build` shows the new words too.
- Nothing else changes. Set the iOS packages to 0.16.2 in Xcode in the same update.

## 0.16.1

- **The debug log no longer holds what was said, or any value.** With `debug = true`, the in-app voice bar wrote its
  messages with the words of the conversation and the values your app and the agent exchange. The log now shows what
  happened and in which order: a sentence is its length (`text=text(20)`), your app's data is its field names
  (`result={balance, name}`), and Graine's own words, such as a call's stage or how it travels, stay as they were.
- Calls, chats and the page guide work as in 0.16.0, and there is nothing to change in your app. Set the iOS
  packages to 0.16.1 in Xcode in the same update.

## 0.16.0

- **The page guide works in your app, on Android and iOS from shared code.** Turn on **In your apps** under **Embed &
  Widgets → Page guide**, and the agent shows people around your screens, as it does on your website: a ring closes in
  on the control it means, a small tag beside it says what it is doing ("Ava · Tapping Continue"), and where you allow
  it, it taps, types and chooses for them while they watch. There is no cursor on a phone. A touch of the person's own
  stops it at once, and it does nothing while your app is out of sight.
- **It can highlight a control with a few words beside it**, such as "Best for small teams". Ring and note follow the
  control as the screen scrolls, and the note keeps clear of the voice bar and the keyboard.
- **It scrolls for them**: to a control that is out of view, and up, down, to the top or to the bottom when they ask. It
  moves a Compose list through the marks in it, so mark something in each list it should scroll.
- **Mark what it may see in Compose with `Modifier.graineTarget(…)`** (`inapp-kmp-compose`): a button with its tap, a
  field with its text and `onText`, a switch with `onToggle`, a list with its options and `onChoose`.
  `GraineGuidePrivate { … }` keeps a part of a screen from it, and `GraineGuide.register(…)` marks anything you draw
  without Compose. Compose draws its own fields, so a field named like a password, a one-time code, a PIN such as a UPI
  PIN, or card details is protected by its name; mark any other secret field `protected = true`.
- **Your app decides.** `GraineGuide.beforeAction` is asked before every action, and only `true` lets it go.
  `GraineGuide.onNavigate` opens your screens; without it, the guide opens none. A chat your app shows itself gets
  `GraineGuide.onStepAside`; the SDK's own chat folds back to the bar on a phone by itself.
- Nothing changes until you turn it on in the dashboard; `GraineConfig(..., pageGuide = false)` keeps it off in a
  build. Builds on the platforms' 0.16.0: link `GraineInApp` and `GraineInAppRTC` 0.16.0 in your iOS app; the Android
  side builds on `ai.graine:inapp-android` 0.16.0. Update `inapp-kmp` and `inapp-kmp-compose` together.
- **Set the iOS packages to 0.16.0 in Xcode in the same update.** Gradle and Xcode resolve them separately. With an
  older `GraineInApp` the iPhone app's link stops at `Undefined symbol '_OBJC_CLASS_$_GraineObjCGuide'`.

## 0.15.13

- **An app on kotlinx-datetime 0.7 or newer runs with the SDK.** From 0.7 on, that library has no time type of its own:
  its `Instant` is Kotlin's, `kotlin.time.Instant`. The SDK used the type from 0.6, so an app that had moved on compiled,
  and stopped where it gave the SDK a time or took one from it, `Graine.schedulingRules.earliest()` for example: with
  `NoSuchMethodError` or `NoClassDefFoundError: kotlinx/datetime/Instant` on Android, and `IrLinkageError` on the iPhone.
  Every time in the SDK is now `kotlin.time.Instant`.
- **The SDK depends on less of that library.** It uses a `LocalDate` and a `TimeZone`, and calls none of its functions. An
  app with the SDK is also built and run on the newest Kotlin, kotlinx-datetime, kotlinx-coroutines and Compose
  Multiplatform before a version goes out (`version-check/run.sh`).
- **What to change in your app:**
  - On kotlinx-datetime 0.7 or newer, or when your code handles none of the SDK's times: nothing.
  - On kotlinx-datetime 0.6: you can stay on it. Convert a time where it goes to the SDK or comes from it; [the guide has
    the two functions](https://www.graine.ai/docs/in-app/kotlin-multiplatform#times).
  - On a Kotlin older than 2.3: `kotlin.time.Instant` asks for an opt-in, [one line in
    Gradle](https://www.graine.ai/docs/in-app/kotlin-multiplatform#times).
- Builds on the platforms' 0.15.13: link `GraineInApp` and `GraineInAppRTC` 0.15.13 in your iOS app; the Android side
  builds on `ai.graine:inapp-android` 0.15.13. Update `inapp-kmp` and `inapp-kmp-compose` together. They are on Graine's own Maven repository, [maven.graine.ai](https://maven.graine.ai): your build needs the lines the
  [guide](https://www.graine.ai/docs/in-app/maven#add-it-to-your-build) shows.

## 0.15.12

- **A chat opened well after your app no longer waits on a dropped connection**, on Android and on the iPhone. A phone
  keeps a finished request's connection and puts the next request on it. A network may drop a connection that rests
  without telling the phone, and a request on it is never answered: a chat could then stay at
  `GraineChatStatus.CONNECTING` for half a minute. The SDK now uses a connection again for ten seconds only. When no
  answer comes within a second and a half, it asks once more on a new connection and takes the first answer.
- **A call placed after such a rest starts sooner on Android**: its second try goes on a connection of its own. Nothing is
  added when the user taps: a call's first request goes out as before.
- **An open chat notices when its connection has gone.** Graine answers the chat every 25 seconds. When nothing at all
  has arrived for 50 seconds, the chat reconnects by itself, and a message the user sent meanwhile goes again on the new
  connection.
- **With `debug = true`, the log says both**: `no answer yet: asked once more, on a new connection`, and
  `the connection closed` with `nothing arrived for 50 seconds`.
- Nothing to change in your app. Builds on the platforms' 0.15.12: link `GraineInApp` and `GraineInAppRTC` 0.15.12 in
  your iOS app; the Android side builds on `ai.graine:inapp-android` 0.15.12. Update `inapp-kmp` and `inapp-kmp-compose`
  together. They are on Graine's own Maven repository, [maven.graine.ai](https://maven.graine.ai): your build needs the
  lines the [guide](https://www.graine.ai/docs/in-app/maven#add-it-to-your-build) shows.

## 0.15.11

- **On Android, a chat opened during a call connects when the call is over.** One conversation runs at a time, so a chat
  waits while a phone-style call is on. One that your app opened during the call, or as the call ended, stayed at
  `GraineChatStatus.IDLE` afterwards, with no welcome. It now connects by itself once the call is over, and the agent's
  welcome follows. On the iPhone it already did.
- **On Android, an agent you add after your app's first screen keeps its chat.** When `Graine.configure` ran for an agent
  with a screen already open, the next change of screen counted as your app going to the background, and that agent's chat
  was closed. We still recommend configuring every agent at launch, on Android in `Application.onCreate`.
- **With `debug = true`, the log says what each chat is doing**, on the iPhone (the Xcode console) and on Android (logcat,
  the tag `Graine`): `chat "support": waiting for the call to end; it connects then`, `connected`, `the agent's first
  message arrived`, and the reason when a chat closes. What the user and the agent say is not in these lines.
- Nothing to change in your app. Builds on the platforms' 0.15.11: link `GraineInApp` and `GraineInAppRTC` 0.15.11 in your
  iOS app; the Android side builds on `ai.graine:inapp-android` 0.15.11. Update `inapp-kmp` and `inapp-kmp-compose`
  together. They are on Graine's own Maven repository, [maven.graine.ai](https://maven.graine.ai): your build needs the
  lines the [guide](https://www.graine.ai/docs/in-app/maven#add-it-to-your-build) shows.

## 0.15.10

- **On Android, "Couldn't load · tap to retry" works when your app was opened with no network.** The voice bar cannot load
  its agent then. Once the network was back, the tap did nothing: the bar stayed on "Still connecting…" until the app was
  started again. The tap now loads the agent, and the call the user asked for starts. On the iPhone it already did.
- **The same for a Talk button of your own**, on the iPhone and on Android. `Graine.voice.start()` after a failed load
  loads the agent again, and the call starts as soon as it is ready. Before, it waited for a page that never came.
- **On Android, `GraineVoiceInfo.status` is `FAILED` while the agent could not load, and `error` says why**, as on the
  iPhone: "The assistant could not load. Check your connection and try again." Before, the status stayed `IDLE`, and
  `RECONNECTING` after a tap on Talk.
- Nothing to change in your app. Builds on the platforms' 0.15.10: link `GraineInApp` and `GraineInAppRTC` 0.15.10 in your
  iOS app; the Android side builds on `ai.graine:inapp-android` 0.15.10. Update `inapp-kmp` and `inapp-kmp-compose`
  together. They are on Graine's own Maven repository, [maven.graine.ai](https://maven.graine.ai): your build needs the
  lines the [guide](https://www.graine.ai/docs/in-app/maven#add-it-to-your-build) shows.

## 0.15.9

- **A call tapped the moment your app opens is the signed-in user's**, on the iPhone and on Android. The agent's settings
  load as the app opens, and they say which of the traits you give `Graine.identify(...)` names the user. A call placed
  before they were there started without the user: Call History said that the app sent no user ID, and the agent did not
  remember them. The call still starts at once, on the settings the phone kept from the last launch, and it now carries
  the user, their memory choice, their identity token and the agent's default variables.
- **A call tapped in the first seconds after your app opens connects sooner.** What a call needs to reach the agent is
  now asked for as soon as your app says who the user is, instead of once the agent's settings have loaded. If the
  network loses that request, the SDK asks again after a second and a half.
- **A call that Graine rings starts the moment it is answered, as before.** When the ring woke a closed app, the call now
  carries all of that too.
- **On Android, the first launch after this update** still has what the earlier version kept, which does not say who the
  user is. A call tapped before the settings are there gives them a second at most to arrive, then starts as it did.
- Call `Graine.identify(...)` as soon as your app knows who is signed in. Nothing else to change.
- Builds on the platforms' 0.15.9: link `GraineInApp` and `GraineInAppRTC` 0.15.9 in your iOS app; the Android side
  builds on `ai.graine:inapp-android` 0.15.9. Update `inapp-kmp` and `inapp-kmp-compose` together. They are on Graine's
  own Maven repository, [maven.graine.ai](https://maven.graine.ai): your build needs the lines the
  [guide](https://www.graine.ai/docs/in-app/maven#add-it-to-your-build) shows.

## 0.15.8

- **On the iPhone Simulator, a call says that calls need a real iPhone** (iOS 0.15.8). Apple's Simulator has no call
  screen: it ends every call a moment after it starts, and an app that had placed one could close a few seconds later.
  The SDK now asks the Simulator for none. `Graine.calls.startCall(...)` returns the call's id, as on an iPhone, and the
  call ends at once: `Graine.calls.outcomes` has it as `FAILED`, with "Calls need a real iPhone: the iOS Simulator has no
  call screen and ends every call as it starts." in `reason`, and `GraineCallScreen()` says "Calls need a real iPhone"
  for four seconds. The microphone is not asked for, and nothing is sent.
- **Nothing changes on an iPhone or on Android**, where an emulator takes calls as before. On the iPhone Simulator, chat,
  the voice bar, the agent's components and booking a call work as before.
- Builds on the platforms' 0.15.8: link `GraineInApp` and `GraineInAppRTC` 0.15.8 in your iOS app; the Android side
  builds on `ai.graine:inapp-android` 0.15.8.
- `inapp-kmp` and `inapp-kmp-compose` 0.15.8 are on Graine's own Maven repository,
  [maven.graine.ai](https://maven.graine.ai): your build needs the lines the
  [guide](https://www.graine.ai/docs/in-app/maven#add-it-to-your-build) shows. Nothing to change in your code.

## 0.15.7

- **A user who signs out is signed out on the phone, even after the app restarts** (iOS and Android 0.15.7): the next
  `Graine.identify(...)` with someone else, or `Graine.identify(null)`, signs out the user who left, so the phone is no
  longer rung for their booked calls. A sign-out that got no answer (no network) is sent again when the app comes to the
  front, a few times while it stays open, and at the next launch. Call `Graine.identify(null)` when a user signs out,
  and `Graine.identify(...)` or `Graine.identify(null)` at every launch.
- **A user who signs out and back in is rung again straight away** (iOS and Android 0.15.7). Signing out takes the
  user's link off the phone, and the SDK now puts it back whenever they return. Until now that could wait for the next
  day's registration.
- **`Graine.identify(null)` counts without a network** (iOS and Android 0.15.7). Said before the agent's settings had
  loaded, with the app closed after it, it is kept: the user is signed out at the next launch that reaches Graine.
- **One user's calls never show for the next** (iOS and Android 0.15.7). `Graine.scheduledCalls()` asked for one user
  answers for whoever is signed in when it comes back. `Graine.chat.upcomingCalls` empties the moment the user changes,
  and fills with the new user's calls. `missedCall` in `Graine.calls.state` goes with the user it rang for.
- **The agent's welcome comes first in the chat** (iOS and Android 0.15.7): a message typed before the welcome is over,
  while the chat connects or just after, waits for it, at most 2 seconds, and goes right after it.
- **A busy moment adds no connections** (iOS and Android 0.15.7): when Graine answers the chat's ticket with 429, the
  chat waits and asks again on its usual back-off, never another way in.
- **`devicesPerUser` is the number set in the dashboard** (iOS and Android 0.15.7): an agent set to 6 to 10 devices per
  user was read as 5. Only the number your app reads was wrong: how many devices a user has is decided by Graine.
- Builds on the platforms' 0.15.7: link `GraineInApp` and `GraineInAppRTC` 0.15.7 in your iOS app; the Android side
  builds on `ai.graine:inapp-android` 0.15.7.
- **With CocoaPods, name the iOS SDK's repository and tag** in the `Podfile`:
  `pod 'GraineInApp', :git => 'https://github.com/GraineAI/inapp-ios.git', :tag => '0.15.7'`. The CocoaPods registry
  takes no new versions since 2 December 2026, and the newest `GraineInApp` there is too old for this library. The README
  has the line for Kotlin's CocoaPods plugin. Swift Package Manager is as before.
- **`ai.graine:inapp-kmp-compose` is 0.15.7 too**, so both lines have the same number. It is on Graine's own Maven
  repository, [maven.graine.ai](https://maven.graine.ai): your build needs the one line the
  [guide](https://www.graine.ai/docs/in-app/maven) shows. Nothing in it changed, and 0.15.6, on Maven Central, works with
  `inapp-kmp` 0.15.7 as well.

## 0.15.6

- **A WebRTC call to a server that is slow to answer connects** (iOS and Android 0.15.6): once a dial of a call has
  missed its half second, later dials of that call wait 3 seconds for the answer, and a registration refused on a
  fresh connection asks for a new credential, once per call. Nothing to change in your code.
- Builds on the platforms' 0.15.6: link `GraineInApp` and `GraineInAppRTC` 0.15.6 in your iOS app; the Android side
  builds on `ai.graine:inapp-android` 0.15.6.

## 0.15.5

- **The agent's greeting no longer waits out its hold when the call's control connection reconnects** (iOS and Android
  0.15.5). Nothing to change in your code.
- **An app on its own Graine install never falls back to Graine's own socket host** (iOS and Android 0.15.5): the
  multiplatform SDK hands your `baseUrl` to both as given.
- Builds on the platforms' 0.15.5: link `GraineInApp` and `GraineInAppRTC` 0.15.5 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.15.5.

## 0.15.4

- **The call over the agent's face.** `GraineAvatarStage()` (in `ai.graine:inapp-kmp-compose`): the agent's face edge
  to edge with the call drawn over it — name and role, LIVE and the call's duration, the line being said, the component
  the agent drew, and Call, Mute, Chat, End (Cancel, Decline) and Speaker; `onChat` and `onClose` for your navigation.
  On iOS, `GraineViews.avatarStage()` for UIKit.
- **All of it is public state:** `Graine.stage` (`GraineStage`, `GraineStageState`, `GraineStageCall`, `GraineStagePhase`,
  `GraineStageControl`, `GraineStageCalls`, `GraineStageCaption`) with the stage's actions — for a screen of your own
  over `GraineAvatarFace()`, which now draws the face inside itself on both platforms, so anything composed above it is
  drawn over the face.
- Builds on the platforms' 0.15.4: link `GraineInApp` and `GraineInAppRTC` 0.15.4 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.15.4. With an older iOS SDK the stage stays idle and `GraineAvatarStage()` draws the face alone.

## 0.15.3

- **Booked calls on iPhone have sound when the app was closed, and so does a call placed right after launch** (iOS
  0.15.3). Nothing to change in your code.
- **A booked call carries your app's variables** on both platforms: `scheduleCall` sends what `setVariables` set, so the
  agent greets the person by name even when the call is what starts your app.
- **Android: the brand's ring tone stops when the ring ends, and a booked call can be answered even when Android ended
  the app while it rang** (Android 0.15.3).
- Builds on the platforms' 0.15.3: link `GraineInApp` and `GraineInAppRTC` 0.15.3 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.15.3.

## 0.15.2

- **The agent's face shows on iOS.** `Graine.avatar.state` now follows the face for the whole session: it keeps its
  subscription to the iOS SDK, which before iOS 0.15.2 ended it, so the app never heard the face become available and
  `GraineAvatarFace` was never placed. Nothing to change in your code.
- Builds on the platforms' 0.15.2: link `GraineInApp` and `GraineInAppRTC` 0.15.2 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.15.2 (unchanged from 0.15.1).

## 0.15.1

- **Talk works on an agent that admits only your apps** (iOS and Android 0.15.1): the voice bar's call page asks the
  platform SDK for the agent's settings and the call's tickets, and the SDK fetches them as your app, with its
  declaration and proof. An agent with Allowed domains `app://` only, "Only my apps" and "Require a verified app" now
  places Talk calls, judged as your app; nothing in the agent's settings is relaxed. Nothing to change in your code.
- Builds on the platforms' 0.15.1: link `GraineInApp` and `GraineInAppRTC` 0.15.1 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.15.1 (and `inapp-android-rtc` 0.15.1 for calls over WebRTC).

## 0.15.0

- **The agent's face (Avatar).** When the agent has Avatar turned on in the dashboard, a call can show its live talking
  face. Compose: `GraineAvatarFace(modifier)` from `ai.graine:inapp-kmp-compose`, where the face should go; follow
  `Graine.avatar.state` (`OFF`, `AVAILABLE`, `LIVE`, with a `reason` when off). `Graine.calls.showsAvatar = true` lets
  the SDK's own call screen draw it (off by default). Native calls need the platform's WebRTC module
  (`inapp-android-rtc`, `GraineInAppRTC`) and a call on WebRTC; on iOS, update `GraineInApp` and `GraineInAppRTC` with
  this version — an older iOS SDK simply has no face.
- **The voice moves to the face at a pause, never mid-sentence,** and comes back to the call at once if the face's
  connection drops for 2 seconds, it cannot be shown, or the avatar view leaves the screen. The customer never hears the
  agent twice, and never hears nothing.
- **Nothing changes for an app that does not place an avatar view:** a face nobody can see is never connected, and the call
  stays voice-only, exactly as before.
- Builds on the platforms' 0.15.0: link `GraineInApp` and `GraineInAppRTC` 0.15.0 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.15.0 (and `inapp-android-rtc` 0.15.0 for calls over WebRTC).

## 0.14.13

- **A call the customer places reaches the agent's voice sooner** (iOS and Android 0.14.12): a tap no longer waits for what
  the dial does not need.
- **A call the person answers keeps its order, however long it rang.**
- Builds on the platforms' 0.14.12: link `GraineInApp` and `GraineInAppRTC` 0.14.12 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.14.12 (and `inapp-android-rtc` 0.14.12 for calls over WebRTC).

## 0.14.12

- **A call on an iPhone whose audio would not start now recovers** (`GraineInAppRTC` 0.14.11): the phone's audio unit is
  asked for again at once, instead of the call ending after about 5 seconds with "The call's audio could not start."
- Builds on the platforms' 0.14.11: link `GraineInApp` and `GraineInAppRTC` 0.14.11 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.14.11 (and `inapp-android-rtc` 0.14.11 for calls over WebRTC).

## 0.14.11

- **The app now says when Xcode links an older iOS SDK.** `inapp-kmp` and `GraineInApp` are separate dependencies: Gradle
  resolves one and Xcode the other, so Kotlin can move forward while the iOS SDK stays behind, with no build error, and
  the older SDK's bugs stay with it (calls that connect with no sound, for one). `GraineCalls.callSetupProblems` now
  reports `ios_sdk_older` with both versions and the fix, and the same sentence goes to the Xcode console at launch,
  with or without `debug`. Android is not affected.
- Builds on the platforms' 0.14.10: link `GraineInApp` and `GraineInAppRTC` 0.14.10 in your iOS app; the Android side builds
  on `ai.graine:inapp-android` 0.14.10 (and `inapp-android-rtc` 0.14.10 for calls over WebRTC).

## 0.14.10

- **The calls setup check names the app, not the agent.** `GraineCalls.callSetupProblems` reported `hosted_ringing_off`
  with "no push credentials … are uploaded for this agent". Push credentials belong to the workspace, one set per app,
  and Graine rings a phone only with the set saved for its own bundle ID (iOS) or package name (Android), so the
  sentence now says the agent's workspace has none for this app. The code and its fix are unchanged.
- Builds on the platforms' 0.14.9: link `GraineInApp` and `GraineInAppRTC` 0.14.9 in your iOS app; the Android side
  builds on `ai.graine:inapp-android` 0.14.9 (and `inapp-android-rtc` 0.14.9 for calls over WebRTC).

## 0.14.9

- **"Start blank" components appear in the SDK's own screens.** A component built with *Start blank* on the dashboard's *Web components* page — headings, text, pictures, dividers and buttons — is now drawn by the chat and the voice bar's call screen in the component's look (accent, corners, density, the button style, the picture size), on iOS and on Android, where it used to show only its fallback text. A button block answers the agent with its words, as the dashboard's preview does. Apps that draw components themselves keep reading `GraineComponent.blocks`, now checked against the same contract the native SDKs follow.
- Builds on the platforms' 0.14.8: link `GraineInApp` and `GraineInAppRTC` 0.14.8 in your iOS app; the Android side builds on `ai.graine:inapp-android` 0.14.8 (and `inapp-android-rtc` 0.14.8 for calls over WebRTC).

## 0.14.8

- **Draw the agent's components in your own design — their look, their content blocks and what a tap does — as the dashboard set them.** Every `GraineComponent` now carries what its *Web components* page sets, typed and read the way the SDK's own views read it:
  - **Its look**, `style` (a `GraineComponentStyle`): the *Look & feel* — `preset` (Gallery, Cards, List, Spotlight or Compact), `imageSize`, `density`, `button`, `facts`, `columns`, `surface` (the screen, a sheet or a card: by the component's kind unless the dashboard chose), `platform`, and `select` / `maxSelect` for a component where the user picks several. Each is a typed enum whose `wire` is the dashboard's word. A component with no look of its own is Cards, in the place its kind takes, and a value this version does not know is left out, never guessed. `radius` and `accent` are null unless the component sets them, so you draw it in your design (`Graine.theme`) otherwise.
  - **What a tap does**, `onSelect` (a `GraineComponentTap`): *When they tap* — open a screen (`path`, through the one `open_screen` handler your app registers, `GraineComponentTap.NAVIGATE_ACTION`) or run an action (`action`), with `args` and the sentence the agent hears (`say`); null when a tap only tells the agent. `tapFor(item, summary)` fills it for the item tapped (`{id}`, `{title}`, `{summary}`…) and returns a `GraineComponentTapCall` — the action to run, its arguments, the sentence: run it in your app first, then answer with `Graine.chat.answerWidget(id, data, call.say ?: summary)`, as the SDK's views do.
  - **Its content blocks**, `blocks` (a list of `GraineComponentBlock`): for a component built with *Start blank* (kind `blank`), its headings, text, images, dividers and buttons in order (`GraineComponentBlockType`), each with a unique `id`. Blocks of a type this version does not know, and blocks with nothing to draw, are left out.
  - **Its pictures** as full URLs: a picture the dashboard gave as a path on its own site (`/samples/car.png`) — in a component's data or a block — is on your `GraineConfig.baseUrl`, as the SDK's own views draw it.
- **Show that the agent is answering the user's choice.** `Graine.componentAwaitingReply` (and each agent's) is a `StateFlow<Boolean>` that is true from the moment your app answers a component with `Graine.chat.answerWidget` and a summary until the agent starts its reply — its first words in the chat, its voice or a caption on the voice bar's call, or its next component — so your own UI can show a “thinking” mark beside the choice instead of a tap that looks unheard. It goes back to false when the conversation ends, on `Graine.chat.dismissWidget`, and after 12 seconds with no reply, as the SDK's own views stop waiting then. An answer without a summary does not move the conversation, so it waits for nothing.
- Only the Kotlin Multiplatform library changes: it needs nothing new from the platforms. Keep `GraineInApp` and `GraineInAppRTC` 0.14.7 in your iOS app; the Android side builds on `ai.graine:inapp-android` 0.14.7, unchanged.

## 0.14.7

- **No anonymous call rows at launch while your app fetches the identity token.** The next call's credential, fetched ahead of the tap, and the call `Graine.calls.prepareCall` gets ready no longer go out without the identity token while `Graine.identityTokenRefresher` is fetching it, for an agent with *Verified users* on report or enforce: the SDK asks your refresher without waiting for it and sends them once the token arrives. Null, an exception, or no answer within 10 seconds lets them go without it, as before, so the first tap stays fast. The agent's Security log no longer shows anonymous call rows for these users at launch, and a prepared call now carries the token, so the tap uses it. Answering a call that rings never waits for the token. Through `ai.graine:inapp-android` 0.14.7 and, on iOS, `GraineInApp` 0.14.7.
- Link `GraineInApp` and `GraineInAppRTC` 0.14.7 in your iOS app. The Android side builds on `ai.graine:inapp-android` 0.14.7.

## 0.14.6

- **The first conversation waits for your refresher's token.** When you identify the user without an identity token, set `Graine.identityTokenRefresher`, and the agent checks its users (*Verified users* on report or enforce), the SDK now asks your refresher before a conversation starts — the chat, the voice bar, a call your app places — and before a request for the user (`memories()`, `Graine.chat.pastSessions`, `Graine.chat.newConversation()`, booked calls, `startWorkflow`), and waits up to 10 seconds for your answer. The user's first conversation is no longer answered anonymously: the token you return goes out with it and is kept, as `setIdentityToken` keeps one. Null, an exception, or no answer within 10 seconds lets the request go without a token, as before; a refresh that ran out its 10 seconds is not waited for again, and the token it brings later is used from then on. Requests waiting at the same moment share one refresh, and answering a call that rings never waits. Nothing changes when you pass the token to `identify` or `setIdentityToken`, when no refresher is set, or for an agent with *Verified users* off. Through `ai.graine:inapp-android` 0.14.6 and, on iOS, `GraineInApp` 0.14.6.
- **Another user gets their own token.** The refresher's "at most once every 30 seconds" now counts per user: another user signing in, or a sign-out, means the next user's first conversation asks at once, and a token still on its way for the last user never reaches the next one.
- **Users identified without a token are rung on their device.** Registering the device for the calls Graine rings waits for your refresher the same way, out of sight; and a registration that went without the token is made again, once, when a token for the same user arrives — by `setIdentityToken`, `identify` or the refresher. Never for a user who has since signed out.
- Link `GraineInApp` and `GraineInAppRTC` 0.14.6 in your iOS app. The Android side builds on `ai.graine:inapp-android` 0.14.6.

## 0.14.5

- **The chat's status in the words every Graine SDK uses.** `Graine.chat.status` says `IDLE`, `CONNECTING`, `CONNECTED`, `RECONNECTING`, `OFFLINE`, `FAILED` or `DISCONNECTED` (`GraineChatStatus.wire` spells each word): `CONNECTED` is what `ONLINE` was — `GraineChatStatus.ONLINE` still compiles, as a deprecated alias of `CONNECTED` — and a chat that gave up says `FAILED`, where it said `OFFLINE` beside `Graine.chat.failed` (still there, deprecated); `OFFLINE` now means a message waiting with nothing connecting it. A `when` over every case without an `else` needs the new ones. On iOS with `GraineInApp` 0.14.5 the words are the iOS SDK's own; with an older one they are worked out from what it reports.
- **A native call's phase.** `Graine.calls.phase` (a `StateFlow<GraineCallPhase>`) and `GraineCallInfo.phase` say where the call is in the word every Graine SDK uses: `IDLE`, `RINGING`, `CALLING` (the user's call before the agent answers), `CONNECTING`, `ACTIVE`, `RECONNECTING`, `ENDED` or `MISSED`.
- **`reportEvent` is held to 8 KB.** An event bigger than `Graine.REPORT_EVENT_MAX_BYTES` (8192 bytes of JSON — its name, detail, pacing keys and data) is never sent, on either platform: Graine would close the conversation it was sent on. `Graine.events` hears a `GraineEvent.Error` that says why, with its size.
- **`reportEvent` reaches a native call on iPhone.** With `GraineInApp` 0.14.5, an event reported while a native call with the agent is connected is told to that call's agent. On Android a native call does not hear it yet: it reaches the voice bar's call or the chat, as before.
- Link `GraineInApp` and `GraineInAppRTC` 0.14.5 in your iOS app. The Android side builds on `ai.graine:inapp-android` 0.14.4, unchanged.

## 0.14.4

- **`startWorkflow`: your app starts a workflow.** `Graine.startWorkflow(workflow, data, idempotencyKey)` (and each agent's) starts one of your outreach workflows for the signed-in user (the workflow needs **Your app can start this** on), with the fields the workflow allows — never who the run is for, never where it sends. It answers a `GraineWorkflowRun` (`runId`, `workflowId`, `alreadyRunning`): the user's run already under way comes back (`alreadyRunning`), never a second. Every call carries an idempotency key — yours, or one the SDK makes — and a request that got no answer is asked once more with it, never twice started. New codes: `GraineErrorCode.NotAllowed`, `NotVerified`. Through the Android and iOS SDKs of this release (iOS: `GraineInApp` 0.14.4).
- **Secure your agent: your app and your users.** Two protections, each switched on per agent in the dashboard and each off until you turn it on. *Your apps*: every request says which app it is, and with *Require a verified app* the app proves it — Play Integrity on Android (add `com.google.android.play:integrity` to the Android app), App Attest on iOS (add the App Attest capability) — through the Android and iOS SDKs. *Verified users*: `Graine.identify(traits, memory, identityToken)` proves the identity with an HMAC your server computes or your sign-in's ID token; `Graine.setIdentityToken(token)` replaces it, and `Graine.identityTokenRefresher` (a suspend function) gives the SDK a fresh one when it runs out. `Graine.prepareAppVerification()` proves the app on first launch; `Graine.verification` (and each agent's) is a `StateFlow<GraineVerification>` of what Graine has proven, with its reasons. Development mode: debug builds send a debug token instead of a proof — `Graine.debugToken`, `Graine.debugTokenMode` (`AUTOMATIC`, `ALWAYS`, `NEVER`). New error codes: `AppNotAllowed`, `AppNotVerified`, `IdentityUnverified`. On iOS it needs `GraineInApp` 0.14.4.
- **Server tokens.** `GraineConfig.tokenProvider` — a suspending function that returns a short-lived token your server mints for the signed-in user (`POST /v2/client-tokens`), or null — and every request to Graine carries it. The SDK asks at start, shortly before the token expires, when a call rings and when Graine refuses a token; a token that expires never ends a live chat or call. On Android through the Android SDK of this release; on iOS it needs `GraineInApp` 0.14.4. Without a provider nothing changes.
- **New codes:** `GraineErrorCode.TokenRequired`, `TokenInvalid`, `TokenExpired` (the SDK has already asked for a fresh token and tried once more), `TokenScope` and `KeyRevoked` (final: update the app with the agent's new key), and `BotCheckFailed` (websites only); `GraineException.reason` carries the server's word beside the code (`scope`, `user`, `signature`…).
- **`bookingState`: booking, as it changes.** `Graine.bookingState` (and each agent's) is a `StateFlow<GraineBookingState>` — `available`, and `reason` when it isn't — read again when the agent's settings arrive, after `identify` and `setMemory`, and when the settings could not be loaded. Collect it to show or hide your own booking button: read once before the settings loaded, `bookingAvailable` stayed `false`.
- **`reportEvent`: the agent may speak first.** `Graine.reportEvent(name, detail, data)` (and each agent's) — the user opened the chat from a reminder, and the agent opens with its check-in question. It reaches the live chat or call; open the chat and wait for `ONLINE` first. On iOS it needs `GraineInApp` 0.14.4.
- **Calls start with the agent's voice on iPhone, and the agent waits for the phone's audio** on both platforms — through the Android and iOS SDKs of this release.
- **The right reason while the agent's settings load.** `memories()`, `forgetMemory()` and booking wait for the settings and report why they could not load, never "nobody is identified" for a signed-in user — through the Android and iOS SDKs of this release.
- **Calls stay connected through weak and changing networks**, and slow or restrictive networks connect — a dropped or switched connection is reconnected inside the same call, and the fallback is used only when WebRTC truly cannot carry the audio — through the Android and iOS SDKs of this release.
- **A request is answered only for the user who asked, and a memory choice is the user's it was made for** — `memories()`, `forgetMemory()`, `scheduleCall` and `startWorkflow` asked for a user who signs out before the agent's settings arrive throw `IdentityRequired`, never acting for the next user — through the Android and iOS SDKs of this release. On Android, `reportEvent` and `track` with NaN or infinity in their data no longer throw.
- **A booking asked before the agent's settings arrive is never the next user's.** `scheduleCall` hands it to the native SDK at once, which waits for the settings, checks the agent's rules and refuses with `IdentityRequired` when someone else was identified meanwhile.
- **`bookingState` never keeps a stale answer.** Reading the native SDK and publishing the state are one step, so a refresh racing a sign-out on another thread can no longer leave it `available`.
- Through the Android and iOS SDKs of this release: the same user written another way is the same user (never signed out); one rule for a refusal's code (502–504 and 520–524 `Unavailable`, any other status `Unknown`); `reportEvent` data never renames the event.
- Link `GraineInApp` and `GraineInAppRTC` 0.14.4 in your iOS app.

## 0.14.3

- **Past sessions, like Execution History.** The signed-in user's earlier sessions with the agent, from Call History, newest first and paged: id, start and end, duration, chat / voice / call, direction, how it ended, message count and a preview, and each one's full transcript on request. Only the user's own sessions, only on a device bound to them. `Graine.chat.pastSessions`, `refreshPastSessions()`, `loadMorePastSessions()`, `sessionTranscript(id)`.
- **A chat session closes with its screen.** When no window shows the chat, its session closes `chatCloseDelaySeconds` later (15 by default, 0 = at once, at most 300), instead of staying connected for 5 idle minutes, so a chat nobody is looking at is never an open, billed session. Opening the chat again continues the conversation from its history. `GraineConfig.chatCloseDelaySeconds`.

## 0.14.1

- **Booking follows the agent's calling hours.** `bookingSlots(day)` and the SDK's booking sheet offer only times inside the agent's calling window, in the user's time zone, so a picker of your own never offers a time Graine would refuse. The window is part of the scheduling rules (`callingWindow`: start, end, days).
- **Talk levels on Android too:** `GraineVoiceInfo.agentLevel` and `micLevel` now move on both platforms.
- **The call's transcript:** `GraineCallInfo.captions`.
- **A chat whose retries are spent:** `Graine.chat.failed` (true until the user retries). `status` is unchanged.

## 0.14.0

- **The chat keeps its conversation.** Through the Android SDK 0.14.0 and, in the iOS app, `GraineInApp` 0.14.0, `GraineChat()` (and `GraineViews.chat()` on iOS) no longer ends the conversation when it leaves the screen: it stays connected until it has been idle for 5 minutes, so the chat opened again continues it, with no new welcome. When Graine ends an idle conversation the header reads *Disconnected* until the user opens the chat or writes again, and when a conversation cannot continue a line — *Disconnected · new conversation* — replaces a stacked second welcome. `Graine.chat.turns` is unchanged. Nothing to change in your app.
- **Every screen, drawn your own way.** Every state the SDK's own screens read is now public on both platforms, so your app can draw its own screens with no Graine-drawn view:
  - chat: `GraineChatStatus.DISCONNECTED`, `Graine.chat.newConversationBefore`, `Graine.chat.shown(visible)` (a chat screen of your own says when it shows, so the conversation lives as the SDK's own window's does), and `GraineChatRow.NewConversation` from `GraineChatRows.build(turns, newConversationBefore, …)`;
  - voice: `GraineVoiceInfo.status` (`GraineVoiceStatus`), `error`, `transport`, `transportFallbackReason`, `agentLevel` and `micLevel` (on iOS; 0 on Android for now);
  - calls: `GraineCallInfo.connection` (`GraineCallConnection`, the Connection card of Execution Logs, live and final), `reason`, `endReason`, `endCause`, `agentLevel` and `startedAt`, and `connection` on `GraineCallOutcome`;
  - booking: `Graine.bookingUnavailableReason` and `Graine.bookingSlots(day)` (also on `GraineAgent`);
  - components: `Graine.component` and `Graine.componentPending` (also on `GraineAgent`), `GraineComponent.data` and `fallbackText`, and `Graine.chat.dismissWidget(id)`.
  If your code matches `GraineChatStatus` or `GraineChatRow` exhaustively, add the new cases.
- **Calls start on the loudspeaker** unless a headset is connected; `Graine.calls.speakerByDefault = false` (set before configure) starts them on the earpiece on Android.
- **A call connects sooner on a slow network.** A call no longer waits on the background readiness check before it dials; the request that sets the call up gives up after 1.5 seconds and takes Graine's web route instead; and the 12-second dial budget starts once that request has answered, so a slow setup no longer eats the time a call has to connect.
- **Why a call ended:** `GraineCallInfo.endCause` and `GraineCallOutcome`'s cause (`local_end`, `remote_bye`, `media_drop`, `audio_watch`, `failed`).
- **A chat belongs to the user it was opened for.** Identifying the user after the chat opened reconnects it as that user at once, and their conversation continues; signing out or switching user closes the previous user's chat and clears its lines. Lines that had not gone out (sending or failed) are kept and sent on the next connection.
- **Chat sessions:** `Graine.chat.sessionId`, `Graine.chat.sessions` (`GraineChatSession`: id, start and end, chat or voice, message count, current) and `session` on every `GraineChatTurn` — the id Execution Logs shows, for a list of past conversations of your own.
- **Your own call screen on Android:** `GraineCallsConfig.androidCallActivity` names an activity of your app that opens for rings, calls and missed calls (ignored on iOS).

## 0.13.1

- **A WebRTC call no longer redials while the agent is picking up.** On a slow connection the half-second wait for the agent to answer could start before the server had the call, so a call about to be answered was cancelled and dialled again: a longer *Connecting…*, and at times the agent's greeting captioned twice and an extra, empty call in the call history. The wait now starts once the server confirms it has the call, and a dial that must be made again is always ended on the server first, so each call is answered by one agent. Nothing to change in your app. Through the Android SDK 0.13.1 and, in the iOS app, `GraineInApp` and `GraineInAppRTC` 0.13.1.

## 0.13.0

- **Chat window v2.** `GraineChat()` (and `GraineViews.chat()` on iOS) draws the chat style the dashboard sets (Chat window → Style): Classic — the chat as it has always looked, the default — Soft, Bold, Glass, Minimal, Crisp, Cozy, Calm, Compact or Lively, every piece tunable: the header, bubbles, times, wallpaper, chips, cards, composer, typing indicator, welcome, the end-of-chat rating and a call button. These are the Android and iOS SDKs' own windows, so nothing changes in your app; a design saved before draws exactly as it did.
- **New chat API, all optional** (each agent's chat has its own): `Graine.chat.quickReplies` (`GraineQuickReply`: `label`, `text`) and `sendQuickReply(reply)` — the replies the agent suggests for its turn, a tap the user's own message; `ended` — the agent ended the conversation; `rating` (`GraineChatRating`: `value`, `scale`, `style`), `rate(style, value)` and `onRated` — the user's end-of-chat rating, recorded on the conversation and heard once per rating; `pin(GraineChatPin(title, subtitle, imageUrl, badge))`, `pin(null)` and `pinned` — what the conversation is about, drawn under the header or atop the thread as the design says, never sent to the agent, each line one line (60, 80 and 24 characters); `onAttach` — the composer's paperclip, shown where the design has one and only while this is set (your app picks and sends the file; it may be set before `configure`).
- **The chat window's pieces, for UI of your own:** `GraineThemeTokens.Chat` gains `preset`, `header`, `bubbles`, `timestamps`, `wallpaper`, `chips`, `cards`, `composer`, `typing`, `density`, `welcome`, `rating`, `escalation` and `glass`, as the dashboard's style resolved them. A design from before chat styles carries the classic chat its own colours imply — the same values on Android and iOS. A `GraineThemeTokens.Chat` made by hand carries Graine Classic's.
- On iOS the new chat API needs the GraineInApp of this version: with an older one the new states stay empty and the new controls do nothing.

## 0.12.0

- **The call screen draws its look from the dashboard.** `GraineCallScreen()` hosts the platforms' own call screens, which draw the Garage's call screen design with no app release: ten ready looks, or your own backdrop, layout, avatar ring, voice, captions, buttons and type, and a look of its own for each moment of a call. Words and icons always read at 4.5:1 on the backdrop. A design saved before this draws exactly as before. Needs the Android and iOS SDKs of the same release.
- **`GraineThemeTokens.Call` carries the whole look** (`look`, `Backdrop`, `Stop`, `Action`, `Look`, `lookFor(moment)`; `statusText.outgoing` and `.reconnecting`), for an app that draws its own call screen.
- **A call that loses its connection says so.** While a connected call recovers a dropped connection, the platforms' call screens show the *Reconnecting* moment, and `GraineCallInfo.reconnecting` is `true` until the agent's audio is back, on Android and iOS alike — for an app that draws its own screen too.
- **The voice on the call screen is the agent's real voice level** on every transport, WebRTC and the standard connection alike.

## 0.11.0

- **Calls connect faster.** The SDK now sets each WebRTC call up with Graine's call servers directly, with a short-lived permission it fetches ahead in the background, instead of an extra hop through Graine's web service. A call that can't use it connects exactly as before. Nothing to change in your app. Through the Android SDK 0.11.0 and, in the iOS app, `GraineInApp` and `GraineInAppRTC` 0.11.0.
- **New, optional: `Graine.calls.prepareCall(reason, variables, agent)` (and each agent's `prepareCall`) — the next call set up before the tap.** Call it on a screen with a call button, each time the screen appears; the tap then only dials. Pass the same reason and variables you will pass to `startCall` — anything different and the call is set up at the tap, as before. Nothing is dialled, recorded or billed before the tap: the microphone stays off until the user taps Call. The prepared call is let go when the app goes to the background, when the signed-in user, their memory choice or their time zone changes, after 4 minutes, or when a call rings. On iOS it needs GraineInApp 0.11.0; with an older one it does nothing.
- **Every call reports how it connected**, shown in Execution Logs: WebRTC or the standard connection (and why), whether it was set up ahead, the time from the tap to the agent's first words, and the call's audio quality. Timings only — nothing personal. Nothing to change in your app.

## 0.10.3

- **A stalled WebRTC dial is redialled after half a second, not 3 seconds.** A dial the server has acknowledged is answered within a few dozen milliseconds; one still unanswered half a second after that is cancelled and made once more on a fresh connection, and a second stalled dial continues on the standard connection, with `transportFallbackReason` `no_answer`. 0.10.2's 3 seconds only delayed that fallback. Nothing to change in your app. Through the Android SDK 0.10.3 and, in the iOS app, `GraineInApp` and `GraineInAppRTC` 0.10.3.

## 0.10.2

- **Withdrawn the same day — use 0.10.3,** which redials after half a second.
- **A WebRTC call the server acknowledges but never answers is dialled again after 3 seconds.** The engine used to wait out the whole 12-second WebRTC attempt for such a call — a long *Connecting…*, then the call continued without WebRTC — because its 15-second answer ceiling could never fire inside that budget. Now, 3 s after the server's first reply with no answer, the stuck dial is cancelled and made once more on a fresh connection (what a second tap did by hand); a second stuck dial continues on the standard connection, with `transportFallbackReason` `no_answer`. Nothing to change in your app. Through the Android SDK 0.10.2 and, in the iOS app, `GraineInApp` and `GraineInAppRTC` 0.10.2.

## 0.10.1

- **On Android the SDK registers for pushes itself: no `FirebaseMessagingService` to write.** With Firebase Cloud Messaging in the Android app (`google-services.json`, the Google services plugin and `com.google.firebase:firebase-messaging`), the Android SDK's own messaging service — merged with it — receives every new token and rings Graine's call pushes, and the SDK reads the current token when it starts. Firebase stays optional. An app with its own `FirebaseMessagingService` keeps it: it outranks the SDK's, and hands Graine's pushes over with `Graine.calls.onNewToken(token)` and `Graine.calls.handlePush(message.data)`, as before. Needs the Android SDK of the same release.

## 0.10.0

- **Call permissions, asked when the app chooses.** `Graine.calls.requestCallPermissions()` (suspending) asks for what the system's dialog can still ask for — the microphone, and notifications on Android 13+ — never on its own at launch; `Graine.calls.callPermissions` reads the microphone, notifications and the full-screen ring (Android 14+), each `GRANTED`, `DENIED`, `BLOCKED` or `NOT_NEEDED`, with `allGranted`; `openCallSettings(GraineCallPermission)` opens the right Settings page. Types: `GraineCallPermission`, `GraineCallPermissionStatus`, `GraineCallPermissions`. On iOS they need GraineInApp of this version.
- **`Graine.calls.callSetupProblems`**: what the app's setup still lacks for calls — `GraineCallSetupProblem(code, message)`, each with the exact fix, the same codes as every platform SDK (Info.plist entries, the push entitlement, VoIP pushes and their token on iOS; a manifest entry, the push token, notifications and the full-screen ring on Android; the microphone blocked and Graine not ringing this phone on both). A problem is never an exception.

## 0.9.0

- **WebRTC calls.** `GraineCallsConfig(callTransport = …)`: `GraineCallTransport.AUTO` (the default — WebRTC when the app includes the platform's WebRTC module), `WEBSOCKET` or `WEBRTC`, mapped to each platform SDK's own setting. `GraineCallInfo.transport` (`WEBRTC` or `WEBSOCKET`) and `transportFallbackReason` say which one carried a call, and why a call that tried WebRTC is on the WebSocket. The WebRTC module is the app's choice: on Android `ai.graine:inapp-android-rtc` beside the SDK, on iOS the `GraineInAppRTC` package or pod beside `GraineInApp`. A call WebRTC cannot set up goes on over the WebSocket inside the same call.
- On Android, `chat.status` is `RECONNECTING` exactly when the Android SDK says its chat is being made again — after a first try that failed too, as on iOS — rather than only after the chat had been online.
- **`Graine.chat.clear()`** empties the chat on screen — the screen only: the conversation goes on, a message still waiting is still sent, and nothing Graine keeps is touched (`newConversation()` starts over). On iOS it needs GraineInApp of this version; an older one ignores it.
- **`Graine.chat.answerWidget(id, data, summary)`** answers a component the agent drew (`GraineEvent.Component`) from a UI of your own, on the conversation that is live; and **`Graine.chat.upcomingCalls`** (a `StateFlow`), `refreshUpcomingCalls()` and `cancelUpcomingCall(id)` give a chat of your own the SDK window's Upcoming calls card. On iOS they need GraineInApp of this version; with an older one the calls stay empty and the rest does nothing.
- **What was said on a call, and the captions switch**: `Graine.voice.state` carries `captionsOn` (on by default) and `captions` (the last 12 turns); `Graine.voice.setCaptionsOn(on)` and `clearCaptions()`, as React Native's. The native voice bars hide their caption while it is off. On iOS it needs GraineInApp of this version; an older one keeps its captions on.
- **The brand's design tokens, for UI of your own**: `Graine.theme` (and each agent's `theme`), a `StateFlow<GraineThemeTokens?>` — the colours, type, corners, depth, motion and icons the SDK draws with, the chat window's and the call screen's tokens too, for the device's light or dark appearance (or the brand's fixed scheme), following the device when it switches; null before the session and without a design. React Native's `useGraineTheme()`, iOS `theme`, Android `themeTokens()`, Flutter `tokens`. On iOS it needs GraineInApp of this version.
- **`Graine.currentVariables()`** (and each agent's): every variable the agent will receive — the dashboard's defaults, the config's `variables`, `setVariables`, then who is signed in — merged in that order, as iOS, Android and Flutter's `currentVariables()` give it. On iOS it needs GraineInApp of this version; an older one answers empty.
- **`scheduleCall`'s own refusals say the booking sheet's words.** Booking switched off, too soon and too far — refused before anything is sent — now read "Booking a call isn't available right now", "Pick a time at least 5 minutes from now" and "Pick a time within 14 days" (no closing full stop, no "the next"), the same on every SDK and the website.

## 0.8.0

- **Booking a call, drawn by the SDK.** `Graine.presentBooking(reason)` (and `GraineAgent.presentBooking`), a
  suspending call: the native SDK's own booking sheet — a sheet on a phone, a centred panel on a tablet — in the
  agent's design, with the day, the time (each platform's own time picker), the phone's time zone, "What's it about?
  (optional)" and Book call. It returns the booked call once the sheet closes, or null when the user closed it
  without booking; refusals stay in the sheet as one line. Android shows it over the activity in front (null when
  there is none); iOS over the key window's top view controller (the iOS SDK's `presentBookingWithReason:completion:`).
- **`bookingAvailable`**, on each agent and on `Graine`: the native SDK's own rule — Graine rings this phone, the
  agent lets users book, and the user is identified. Show your own "Call me" button only then.
- The native chat windows (`GraineChat()` in `inapp-kmp-compose`, `GraineViews.chat()`) offer **Book a call** in
  their Upcoming calls card by the same rule.
- On iOS the sheet is GraineInApp's, so the app links GraineInApp of this version. With one from before the
  sheet (0.7.0), `bookingAvailable` is false and `presentBooking` fails with `Unavailable` — the app keeps running.

## 0.7.0

The first release: the Graine in-app agent for Kotlin Multiplatform, on Android and iOS, from shared code.

- **One API in `commonMain`** over Graine's Android and iOS SDKs: `Graine.configure(config)`, `identify(traits, memory)`,
  `setMemory`, `memories()`, `forgetMemory()` (how many were deleted), the screen (`setScreen`, `updateField`,
  `removeField`, `clearScreen`, `track`), `registerAction(name) { args -> result }` (the handler may suspend),
  `installId`, and `events`.
- **Scheduled calls owned by the SDK**: `scheduleCall(at, reason)` checks the agent's rules (`schedulingRules`, with
  `earliest()` and `latest()`) before anything is sent — `scheduling_off`, `too_soon`, `too_far` — then the server's;
  `scheduledCalls()`, `cancelScheduledCall(id)` (the status afterwards). `GraineScheduledCall` has `status`
  (`GraineCallStatus`, with `Unknown(raw)`), `source`, `isUpcoming` and `canCancel`.
- **Calls like WhatsApp**: `Graine.calls` — `startCall(reason, variables)`, `outcomes` (`GraineCallOutcome`: outcome,
  reason, duration, whether Graine rang it), `state` for a call screen, `incoming`, the controls, `callBack()`; Android's
  `onNewToken` / `handlePush` from your messaging service, iOS's `enableVoIPPushes()`. Each outcome, ring and the
  call's state say which agent the call is with (`agent`, the name it was configured under), when it is known.
- **The chat** (`Graine.chat`: `turns`, `status`, `typing`, `open`, `send`, `close`, `retry`, `newConversation`) and
  **the voice bar** (`Graine.voice`).
- **How big the chat opens**: `GraineChatSize` (`COMPACT`, `LARGE`, `FULL`), `GraineConfig(chatSize = …)` and
  `chat.open(size)` — the open's size, then the app's, then the dashboard's Window size. The voice bar draws its chat
  at it: a sheet over most of a phone (a panel on a tablet) for `LARGE`, the whole screen for `FULL`.
- **Conversations continue**: where the agent remembers its users, a signed-in user who comes back finds the chat
  where they left it and the agent picks up from there — `GraineChatTurn.restored` and `channel` (`CHAT`, `VOICE`). `GraineChat()` shows the earlier messages
  under day separators, an earlier call as one "Voice call" row, without starters and with "New conversation" in its
  header; `GraineChatRows` lays the turns out the same way for a chat of your own. `chat.newConversation()` starts
  a fresh thread.
- **Several agents in one app**: `Graine.configure(config, name)`, `Graine.agent(name)` — each its own session, chat,
  voice bar, actions, scheduling and memory; identity, the install id and the screen shared;
  `calls.startCall(reason, agent = …)`; `GraineChat(agent = …)` and `GraineAgentBar(agent = …)`.
- **Typed errors**: `GraineException(code, message, retryAfterSeconds)` with the server's codes and `Unknown(raw)`.
- **`ai.graine:inapp-kmp-compose`**: `GraineChat()`, `GraineCallScreen()` and `GraineAgentBar()` host the SDKs' own
  screens, drawn in the brand's design.
- iOS goes through the iOS SDK's new Objective-C facade (`GraineObjC`), which Objective-C apps can use directly; the
  app links the iOS SDK itself, with Swift Package Manager or CocoaPods. The facade takes the chat's size
  (`configure…name:chatSize:`, `openWithSize:`), starts a new conversation (`newConversationWithCompletion:`), and
  names a call's agent (`agent` on `GraineObjCCalls` and `GraineObjCCallOutcome`, and in the calls' JSON).
