// The iOS SDK's Objective-C facade (GraineObjC, in GraineInApp's ObjC folder),
// as Kotlin/Native binds it: the part this library calls. Every selector is
// fixed in Swift with @objc(…); scripts/check-objc-header.mjs holds the two
// together. View controllers are declared as NSObject so the binding needs no
// UIKit; they are UIViewControllers.
#import <Foundation/Foundation.h>

NS_ASSUME_NONNULL_BEGIN

@interface GraineObjCRegistration : NSObject
- (void)unregister;
@end

@interface GraineObjCScheduledCall : NSObject
@property (nonatomic, readonly) NSString *identifier;
@property (nonatomic, readonly, nullable) NSDate *at;
@property (nonatomic, readonly) NSString *status;
@property (nonatomic, readonly, nullable) NSString *source;
@property (nonatomic, readonly, nullable) NSString *reason;
@end

@interface GraineObjCQuickReply : NSObject
@property (nonatomic, readonly) NSString *label;
@property (nonatomic, readonly) NSString *text;
@end

@interface GraineObjCChat : NSObject
@property (nonatomic, readonly) NSString *snapshotJSON;
@property (nonatomic, readonly) NSArray<GraineObjCQuickReply *> *quickReplies;
@property (nonatomic, readonly) NSString *pastSessionsJSON;
@property (nonatomic) NSInteger closeDelaySeconds;
- (void)open;
- (void)openWithSize:(nullable NSString *)size;
- (void)newConversationWithCompletion:(void (^)(NSError * _Nullable error))completion;
- (void)close;
- (void)send:(NSString *)text;
- (void)retry;
- (void)clear;
- (void)answerWidgetWithId:(NSString *)widgetId dataJSON:(nullable NSString *)dataJSON summary:(NSString *)summary;
- (void)dismissWidgetWithId:(NSString *)widgetId;
- (void)refreshUpcomingCalls;
- (void)cancelUpcomingCall:(NSString *)callId;
- (void)sendQuickReply:(GraineObjCQuickReply *)reply;
- (void)rateWithStyle:(NSString *)style value:(NSInteger)value;
- (void)pinWithTitle:(NSString *)title subtitle:(nullable NSString *)subtitle imageUrl:(nullable NSString *)imageUrl badge:(nullable NSString *)badge;
- (void)clearPin;
- (void)setAttachHandler:(void (^ _Nullable)(void))handler;
- (void)setShown:(BOOL)visible;
- (void)refreshPastSessions;
- (void)loadMorePastSessions;
- (void)sessionTranscriptJSONWithId:(NSString *)sessionId completion:(void (^)(NSString * _Nullable json, NSError * _Nullable error))completion;
- (GraineObjCRegistration *)observe:(void (^)(void))observer;
@end

@interface GraineObjCCalls : NSObject
@property (nonatomic, readonly) NSString *snapshotJSON;
@property (nonatomic, copy) NSString *callTransport;
@property (nonatomic) BOOL speakerByDefault;
@property (nonatomic, readonly, nullable) NSString *transport;
@property (nonatomic, readonly, nullable) NSString *transportFallbackReason;
- (void)configureWithDisplayName:(NSString *)displayName ringtoneSound:(nullable NSString *)ringtoneSound ringTimeout:(double)ringTimeout includesCallsInRecents:(BOOL)includesCallsInRecents;
- (void)enableVoIPPushes;
- (nullable NSString *)startCallJSONWithReason:(nullable NSString *)reason variablesJSON:(nullable NSString *)variablesJSON;
- (void)prepareCallJSONWithReason:(nullable NSString *)reason variablesJSON:(nullable NSString *)variablesJSON;
- (void)answer;
- (void)decline;
- (void)end;
- (void)setMuted:(BOOL)muted;
- (void)setSpeaker:(BOOL)on;
- (nullable NSString *)callBack;
- (void)dismissMissedCall;
- (GraineObjCRegistration *)observe:(void (^)(void))observer;
- (GraineObjCRegistration *)observeOutcomes:(void (^)(NSString *json))observer;
- (GraineObjCRegistration *)observeIncoming:(void (^)(NSString *json))observer;
@property (nonatomic, readonly) NSString *callPermissionsJSON;
@property (nonatomic, readonly) NSString *callSetupProblemsJSON;
- (void)requestCallPermissionsJSONWithCompletion:(void (^)(NSString *json))completion;
- (BOOL)openCallSettings:(NSString *)item;
@end

@interface GraineObjCVoice : NSObject
@property (nonatomic, readonly) NSString *snapshotJSON;
- (void)attach;
- (void)start;
- (void)end;
- (void)setMuted:(BOOL)muted;
- (void)setCaptionsOn:(BOOL)on;
- (void)clearCaptions;
- (GraineObjCRegistration *)observe:(void (^)(void))observer;
@end

// The guide in the app (iOS SDK 0.16.0): marks for what Compose draws, the app's veto, router and own chat.
@interface GraineObjCGuideMark : NSObject
- (void)remove;
- (void)changed;
@end

@interface GraineObjCGuide : NSObject
+ (GraineObjCGuideMark *)markJSON:(NSString *)json space:(nullable NSObject *)space state:(NSString * (^)(void))state onTap:(void (^ _Nullable)(void))onTap onText:(void (^ _Nullable)(NSString *text))onText onToggle:(void (^ _Nullable)(BOOL on))onToggle onChoose:(void (^ _Nullable)(NSString *option))onChoose scrollIntoView:(void (^ _Nullable)(void))scrollIntoView scrollBy:(void (^ _Nullable)(double distance, void (^done)(double went)))scrollBy;
+ (void)setBeforeAction:(void (^ _Nullable)(NSString *actionJSON, void (^answer)(BOOL allowed)))veto;
+ (void)setRouter:(BOOL (^ _Nullable)(NSString *to))router;
+ (void)setStepAside:(void (^ _Nullable)(void))stepAside;
@end

@interface GraineObjC : NSObject
+ (NSString *)errorDomain;
+ (GraineObjC *)configureWithBaseUrl:(NSString *)baseUrl publishableKey:(NSString *)publishableKey appVersion:(nullable NSString *)appVersion debug:(BOOL)debug endOnBackground:(BOOL)endOnBackground captureTaps:(BOOL)captureTaps transport:(nullable NSString *)transport variablesJSON:(nullable NSString *)variablesJSON;
+ (nullable GraineObjC *)configureWithBaseUrl:(NSString *)baseUrl publishableKey:(NSString *)publishableKey appVersion:(nullable NSString *)appVersion debug:(BOOL)debug endOnBackground:(BOOL)endOnBackground captureTaps:(BOOL)captureTaps transport:(nullable NSString *)transport variablesJSON:(nullable NSString *)variablesJSON name:(NSString *)name;
+ (nullable GraineObjC *)configureWithBaseUrl:(NSString *)baseUrl publishableKey:(NSString *)publishableKey appVersion:(nullable NSString *)appVersion debug:(BOOL)debug endOnBackground:(BOOL)endOnBackground captureTaps:(BOOL)captureTaps transport:(nullable NSString *)transport variablesJSON:(nullable NSString *)variablesJSON name:(NSString *)name chatSize:(nullable NSString *)chatSize;
+ (nullable GraineObjC *)configureWithBaseUrl:(NSString *)baseUrl publishableKey:(NSString *)publishableKey appVersion:(nullable NSString *)appVersion debug:(BOOL)debug endOnBackground:(BOOL)endOnBackground captureTaps:(BOOL)captureTaps transport:(nullable NSString *)transport variablesJSON:(nullable NSString *)variablesJSON name:(NSString *)name chatSize:(nullable NSString *)chatSize chatCloseDelaySeconds:(NSInteger)chatCloseDelaySeconds tokenProvider:(void (^ _Nullable)(void (^done)(NSString * _Nullable token)))tokenProvider;
+ (nullable GraineObjC *)configureWithBaseUrl:(NSString *)baseUrl publishableKey:(NSString *)publishableKey appVersion:(nullable NSString *)appVersion debug:(BOOL)debug endOnBackground:(BOOL)endOnBackground captureTaps:(BOOL)captureTaps transport:(nullable NSString *)transport variablesJSON:(nullable NSString *)variablesJSON name:(NSString *)name chatSize:(nullable NSString *)chatSize chatCloseDelaySeconds:(NSInteger)chatCloseDelaySeconds tokenProvider:(void (^ _Nullable)(void (^done)(NSString * _Nullable token)))tokenProvider pageGuide:(BOOL)pageGuide;
+ (nullable GraineObjC *)current;
+ (nullable GraineObjC *)named:(NSString *)name;

@property (nonatomic, readonly) NSString *sdkVersion;
@property (nonatomic, readonly) NSString *installId;
@property (nonatomic, readonly) BOOL memoryChoice;
@property (nonatomic, readonly, nullable) NSString *sessionJSON;
@property (nonatomic, readonly, nullable) NSString *themeJSON;
@property (nonatomic, readonly) NSString *currentVariablesJSON;
@property (nonatomic, readonly) GraineObjCChat *chat;
@property (nonatomic, readonly) GraineObjCCalls *calls;
@property (nonatomic, readonly) GraineObjCVoice *voice;
@property (nonatomic, readonly) BOOL bookingAvailable;
@property (nonatomic, readonly, nullable) NSString *bookingUnavailableReason;
@property (nonatomic, readonly) NSString *verificationJSON;
@property (nonatomic, copy) NSString *debugTokenMode;
@property (nonatomic, readonly, nullable) NSString *debugToken;
@property (nonatomic, readonly) BOOL hasIdentityTokenRefresher;

- (void)identifyJSON:(nullable NSString *)traitsJSON;
- (void)identifyJSON:(nullable NSString *)traitsJSON memory:(BOOL)memory;
- (void)identifyJSON:(nullable NSString *)traitsJSON identityToken:(nullable NSString *)identityToken;
- (void)identifyJSON:(nullable NSString *)traitsJSON memory:(BOOL)memory identityToken:(nullable NSString *)identityToken;
- (void)setIdentityToken:(nullable NSString *)token;
- (void)setIdentityTokenRefresher:(void (^ _Nullable)(void (^done)(NSString * _Nullable token)))refresher;
- (void)prepareAppVerificationWithCompletion:(void (^)(NSString *verdict))completion;
- (GraineObjCRegistration *)observeVerification:(void (^)(NSString *json))observer;
- (void)setMemory:(BOOL)enabled;
- (void)forgetMemoryWithCompletion:(void (^)(NSInteger deleted, NSError * _Nullable error))completion;
- (void)memoriesJSONWithCompletion:(void (^)(NSString * _Nullable json, NSError * _Nullable error))completion;
- (void)setVariablesJSON:(nullable NSString *)json;
- (void)setScreenJSON:(nullable NSString *)json;
- (void)updateFieldJSON:(NSString *)json;
- (void)removeField:(NSString *)name;
- (void)clearScreen:(nullable NSString *)screenId;
- (void)trackEvent:(NSString *)name dataJSON:(nullable NSString *)dataJSON;
- (void)reportEvent:(NSString *)name detail:(nullable NSString *)detail dataJSON:(nullable NSString *)dataJSON;
- (void)tap:(NSString *)name;
- (void)noteInteraction;
- (GraineObjCRegistration *)registerJSONAction:(NSString *)name handler:(void (^)(NSString *argsJSON, void (^answer)(NSString *status, NSString *message, NSString * _Nullable dataJSON)))handler;
- (void)scheduleCallJSONAt:(NSDate *)at reason:(nullable NSString *)reason completion:(void (^)(NSString * _Nullable json, NSError * _Nullable error))completion;
- (void)scheduledCallsJSONWithCompletion:(void (^)(NSString * _Nullable json, NSError * _Nullable error))completion;
- (void)cancelScheduledCall:(NSString *)callId completion:(void (^)(NSString * _Nullable status, NSError * _Nullable error))completion;
- (void)startWorkflowJSON:(NSString *)workflow dataJSON:(nullable NSString *)dataJSON idempotencyKey:(nullable NSString *)idempotencyKey completion:(void (^)(NSString * _Nullable json, NSError * _Nullable error))completion;
- (void)presentBookingWithReason:(nullable NSString *)reason completion:(void (^)(GraineObjCScheduledCall * _Nullable call))completion;
- (NSString *)bookingSlotsJSONForDay:(NSString *)isoDay;
- (GraineObjCRegistration *)observeEvents:(void (^)(NSString *name, NSString *json))observer;
- (NSObject *)chatViewControllerWithOnClose:(void (^ _Nullable)(void))onClose;
- (NSObject *)callViewController;
- (NSObject *)voiceBarViewControllerWithName:(nullable NSString *)name onClose:(void (^ _Nullable)(void))onClose;
// The bar that says how much room it takes (iOS SDK 0.16.4; asked for with respondsToSelector: before its use).
- (NSObject *)voiceBarViewControllerWithName:(nullable NSString *)name onReach:(void (^)(double height, double lift))onReach onClose:(void (^ _Nullable)(void))onClose;
@property (nonatomic, readonly) NSString *avatarStateJSON;
- (GraineObjCRegistration *)observeAvatar:(void (^)(NSString *json))observer;
- (NSObject *)avatarView;
- (void)setShowsAvatarOnCallScreen:(BOOL)on;
// The face stage (iOS SDK 0.15.4; asked for with respondsToSelector: before each use).
@property (nonatomic, readonly) NSString *stageStateJSON;
- (GraineObjCRegistration *)observeStage:(void (^)(NSString *json))observer;
- (void)stageCall;
- (void)stageAnswer;
- (void)stageEnd;
- (void)stageSetMuted:(BOOL)muted;
- (void)stageSetSpeaker:(BOOL)on;
- (void)setStageName:(nullable NSString *)name role:(nullable NSString *)role;
- (void)setStageCalls:(NSString *)calls;
- (void)setStageChat:(void (^ _Nullable)(void))onChat;
- (NSObject *)avatarStageViewControllerWithName:(nullable NSString *)name role:(nullable NSString *)role calls:(nullable NSString *)calls onChat:(void (^ _Nullable)(void))onChat onClose:(void (^ _Nullable)(void))onClose;
@end

NS_ASSUME_NONNULL_END
