> Historical document from the base repository. Consult TEST_REPORT.md for the current build and limitations.

# v1.0.0 Codex zip merge (23 Dec 2026)

Mousam approved processing PayMesh_Complete_Updated_Source.zip (Codex fix/redesign,
based on GitHub main 0b711b4) and said give Codex update priority.

Codex wins: UI/redesign (PayMeshApp, PaymentTools, ReviewDialog, Theme, icon),
domain/data/sms/telephony/qr code, PaymentRules, MessageReview, HandoffComposer,
Luma, sms/noSms flavour split with .nosms applicationId, AUTO_SMS, docs/screens,
AUDIT/TEST_REPORT, workflow, tests (58 Codex cases).

Safety kept from v1.0.8 where Codex base was older:
- CrashActivity + uncaught-exception error screen (copyable trace)
- MainDispatcher META-INF/services packaging merges in build.gradle.kts
- Inter fonts + OFL licence, wired in Theme
- PaymentGuide/IvrCallString domain + PaymentGuideTest (5 cases)
- versionCode 11 (zip had 3; installed v1.0.8 was 10, downgrade would not install)
- smsDebug DebugSmsReceiver removed entirely (debug SMS injector must not ship
  in debug APKs given to testers; Codex had it sms-debug only)
- Proguard keeps for manifest entry points

Removed as superseded by Codex: old notify/receivers locations, src/nosms,
AuditFixTest/InspectionFixTest/QrDecoderTest (old APIs; Codex Integrity/Review/
StoreRace cover the same ground).

Verified here: 63/63 unit tests, both APKs built/gate-checked (launchable,
signed, no INTERNET/READ_SMS/SEND_SMS, RECEIVE_SMS only sms flavour,
MainDispatcherFactory service + AndroidDispatcherFactory in dex,
MainActivity/CrashActivity in dex, no DebugSmsReceiver, SmsReceiver only sms).
Gradle daemon IPC blocked in this sandbox, so manual kotlinc/R8 builder used;
CI workflow will run Gradle on push. No physical-device run yet.
