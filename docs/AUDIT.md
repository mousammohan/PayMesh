> Historical document from the base repository. Consult TEST_REPORT.md for the current build and limitations.

# PayMesh engineering audit

The 66 entries below retain the supplied wording. Each quoted block is a prior allegation and requested change. The assessment immediately below it describes the actual code, severity and evidence. Findings were validated against GitHub main at 0b711b4, with startup recovery already introduced in de6e7ed. Static inspection alone does not establish device behavior.

49 fixed in code, 2 partial, 1 reset absent, 9 duplicate, 1 already persisted, 4 device validation required. This leaves 57 independent entries, including related subproblems. No entry was independently reproduced on a physical handset. Unverified runtime behavior is identified alongside each assessment. See TEST_REPORT.md for actual runs, limits and additional findings.

Kotlin paths are relative to app/src/main/java/com/mousammohan/paymesh unless stated. IncomingSms, SmsReceiver and ResultNotifier use app/src/sms/java with the same package root. Debug injection uses app/src/smsDebug. Tests use app/src/test/java.

## 1. Weak bank sender verification

**Critical · Fixed in code**

> Files: sms/ConfirmationParser.kt; sms/SmsIngestion.kt
>
> Problem: Ingestion uses plausible sender validation rather than strict known-bank sender validation.
>
> Why it matters: Arbitrary alphabetic sender IDs may resemble legitimate bank senders.
>
> Required fix:
>
> • Implement a strict maintained allowlist
>
> • normalise sender IDs
>
> • reject unknown senders from automatic confirmation
>
> • test known, unknown, malformed and spoofed IDs.
>

IncomingSms uses MessageReview.knownSender before reading the active window. DLT syntax and known core must both pass. Promotional, personal and malformed headers are rejected.

**Verification** — ReviewTest.senderMustBeKnown

## 2. Pasted failure SMS amount mismatch

**Critical · Fixed in code**

> Files: sms/SmsIngestion.kt
>
> Problem: A pasted failure message can change payment status without sufficient transaction matching.
>
> Why it matters: An unrelated failure message could affect another pending payment.
>
> Required fix:
>
> • Match amount and reference where available
>
> • validate context and pending state
>
> • leave ambiguous messages unverified.
>

MessageReview.problem rejects every supplied failure. No terminal write from that branch.

**Verification** — ReviewTest.rejectUnsafeMessages

## 3. Concurrent history updates can lose records

**Critical · Fixed in code**

> Files: data/PayMeshRepository.kt
>
> Problem: saveIntent reads, modifies and rewrites history outside one atomic operation.
>
> Why it matters: Concurrent writes can overwrite a different transaction update.
>
> Required fix:
>
> • Use atomic DataStore edits or safe serialisation
>
> • add concurrent-save tests.
>

PayMeshRepository.begin and finish read the current rows and encrypt the replacement in the same DataStore edit.

**Verification** — StoreRaceTest.oneSessionAndOneWinner

## 4. Weak SMS fingerprinting

**High · Fixed in code**

> Files: sms/ConfirmationParser.kt
>
> Problem: Fingerprint relies on Kotlin hashCode().
>
> Why it matters: It is not cryptographic and can collide.
>
> Required fix:
>
> • Use SHA-256
>
> • normalise sender/body deterministically
>
> • test duplicates and distinct similar messages.
>

ConfirmationParser.fingerprint now uses SHA-256 of canonical sender core and normalized body. A digest detects repeats but cannot authenticate text.

**Verification** — IntegrityTest.distinctEvents

## 5. QR image memory exhaustion

**High · Fixed in code**

> Files: qr/QrDecoder.kt
>
> Problem: Large image input can be allocated before safe bounds and downsampling.
>
> Why it matters: Malformed or huge images can exhaust memory or crash the app.
>
> Required fix:
>
> • Bound input size
>
> • inspect bounds first
>
> • downsample
>
> • handle malformed files
>
> • release resources
>
> • test oversized inputs.
>

QrDecoder.decodeStream bounds input at 8 MiB before decoding, checks dimensions, downsamples to about 1600 px and recycles. Peak memory still depends on codec.

**Verification** — Inspect stream loop. Large gallery stress test pending

## 6. Insufficient end-to-end confirmation tests

**High · Partial**

> Files: app/src/test/
>
> Problem: Parser tests do not adequately exercise the full confirmation pipeline.
>
> Why it matters: Integration defects can pass isolated parser tests.
>
> Required fix:
>
> • Test spoofed sender, wrong amount/recipient/reference, duplicates, expiry, concurrency, interruption, pasted SMS, refund/reversal and terminal-state protection.
>

Added real JVM Preferences DataStore race and rollback tests plus message and state cases. Android broadcast through real Keystore to notification remains untested.

**Verification** — StoreRaceTest, IntegrityTest and ReviewTest

## 7. Pasted SMS can falsely confirm payment

**Critical · Fixed in code**

> Files: ui/PayMeshApp.kt; sms/SmsIngestion.kt
>
> Problem: User-supplied text is not authenticated bank evidence.
>
> Why it matters: Fabricated text could make a payment appear bank-confirmed.
>
> Required fix:
>
> • Never allow pasted text alone to establish bank-confirmed success
>
> • use supporting evidence only
>
> • label it unverified
>
> • require independent verification.
>

SmsIngestion.match saves MESSAGE_MATCHED after explicit review only. No-SMS charts identify these records as unverified.

**Verification** — ReviewTest.matchedIsSeparateFromConfirmed and StoreRaceTest

## 8. Fixed QR amount can be edited

**High · Fixed in code**

> Files: domain/UpiQr.kt; ui/PayMeshApp.kt
>
> Problem: Amount editability is inferred from transaction-reference presence.
>
> Why it matters: A QR can contain a fixed amount without a transaction reference.
>
> Required fix:
>
> • Track whether am was supplied independently
>
> • lock fixed QR amounts
>
> • allow entry only when amount is absent
>
> • add tests.
>

UpiQrPayment.fixedAmount controls editing in PayQrScreen independently of tr.

**Verification** — IntegrityTest.lockAndMetadata

## 9. Confirmation flow is not atomic

**Critical · Fixed in code**

> Files: sms/SmsIngestion.kt; data/PayMeshRepository.kt
>
> Problem: Fingerprint claim, lookup, status check, reference claim, save and window close are separate operations.
>
> Why it matters: Concurrent events or cancellation can interrupt processing.
>
> Required fix:
>
> • Centralise and serialise transitions
>
> • make processing idempotent
>
> • prevent duplicate confirmation and terminal regression.
>

PayMeshRepository.finish atomically validates current state, window owner, replay keys and next state before commit. Failed edits roll back.

**Verification** — StoreRaceTest.oneSessionAndOneWinner and writeFailureRollsBack

## 10. Setup skip bypasses route tests

**Medium · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Skipping setup can make an untested route appear ready.
>
> Why it matters: Users may assume a route was tested when it was not.
>
> Required fix:
>
> • Keep skip if intended
>
> • distinguish setup completion from route verification
>
> • warn before first untested use
>
> • never mark it tested.
>

The former tested-or-skipped condition conflated availability with testing. PaymentReview warns on untested handoff and route testing requires opening the dialler before self-attestation.

**Verification** — Inspect TestRoutesScreen and PaymentReview. Real service check pending

## 11. Only one global SMS confirmation window

**High · Fixed in code**

> Files: data/PayMeshRepository.kt
>
> Problem: A new payment can overwrite the existing confirmation window.
>
> Why it matters: A message may be associated with the wrong payment.
>
> Required fix:
>
> • Enforce one active session or implement independent sessions
>
> • bind windows to payment IDs
>
> • cancellation affects only its owner.
>

Only one active payment is admitted. A second begin returns null until the first closes. The receiver rechecks ownership inside the edit.

**Verification** — StoreRaceTest.oneSessionAndOneWinner

## 12. Recipient matching is insufficient

**Critical · Fixed in code**

> Files: sms/SmsIngestion.kt
>
> Problem: Amount matching alone does not identify a recipient.
>
> Why it matters: Two same-amount payments can be confused.
>
> Required fix:
>
> • Match amount, recipient, reference, bank transaction ID and timestamp where available
>
> • ambiguous cases go to NEEDS_REVIEW.
>

MessageReview.automatic requires an explicit recipient after a transfer keyword and a matching amount. Ambiguity goes to review.

**Verification** — IntegrityTest.context and rejectNearMatches

## 13. SMS is not cryptographic payment proof

**High · Partial**

> Files: README.md; SECURITY.md; sms/ConfirmationParser.kt; UI
>
> Problem: SMS can be delayed, spoofed, duplicated or unrelated.
>
> Why it matters: A message match is not absolute proof of settlement.
>
> Required fix:
>
> • Use wording such as Bank SMS matched
>
> • explain bank-app/statement verification
>
> • do not claim guaranteed settlement.
>

SMS alone cannot establish settlement. Replaced proof-like wording on the summary, added bank verification warnings, and separated manual observations. Legacy confirmations lack origin information and are now shown as unverified without changing the stored terminal state.

**Verification** — ReviewTest.matchedIsSeparateFromConfirmed. Bank verification external

## 14. QR URI validation is too broad

**High · Fixed in code**

> Files: domain/UpiQr.kt
>
> Problem: Broad URI matching may accept malformed or ambiguous payment input.
>
> Why it matters: A malformed QR can be interpreted inconsistently.
>
> Required fix:
>
> • Validate exact scheme/host and structure
>
> • reject duplicate sensitive parameters
>
> • validate encoded values
>
> • test malicious inputs.
>

UpiQrParser checks scheme and authority, rejects duplicate keys, fragments, invalid encoding and malformed payees.

**Verification** — IntegrityTest.strictUri and DomainTest

## 15. Encryption failure is silently ignored

**Critical · Fixed in code**

> Files: data/CryptoBox.kt; data/PayMeshRepository.kt
>
> Problem: Encryption can return null and repository writes may silently stop.
>
> Why it matters: The UI may imply data was saved when it was not.
>
> Required fix:
>
> • Return explicit persistence results
>
> • distinguish encryption/storage failures
>
> • surface errors
>
> • preserve prior history.
>

Repository.store throws IOException on null ciphertext. The DataStore transaction aborts and payment does not start.

**Verification** — StoreRaceTest.writeFailureRollsBack

## 16. Failed decryption treated as empty history

**Critical · Fixed in code**

> Files: data/CryptoBox.kt; data/PayMeshRepository.kt
>
> Problem: Decryption failure can look like no history.
>
> Why it matters: A later write may overwrite original encrypted data.
>
> Required fix:
>
> • Distinguish absent data, missing/invalidated key, corrupted ciphertext, authentication failure and unsupported format
>
> • preserve ciphertext.
>

CryptoBox.decrypt requires the original key and authenticated data. Failure stops the write and shows a storage error.

**Verification** — StoreRaceTest.writeFailureRollsBack injects a decryption failure. Physical key invalidation pending

## 17. Malformed history records silently discarded

**Critical · Fixed in code**

> Files: data/IntentCodec.kt
>
> Problem: Malformed records can be skipped and later removed by a write.
>
> Why it matters: User transaction history can be permanently lost.
>
> Required fix:
>
> • Detect malformed entries
>
> • preserve original source
>
> • provide safe recovery
>
> • test corruption.
>

IntentCodec.decodeAll rejects the entire payload on missing required fields, duplicate IDs or invalid enum values.

**Verification** — IntegrityTest.damagedRecordsRejected

## 18. Settings update race

**High · Fixed in code**

> Files: data/PayMeshRepository.kt
>
> Problem: Settings transform happens outside the atomic DataStore edit.
>
> Why it matters: Simultaneous updates can overwrite unrelated settings.
>
> Required fix:
>
> • Apply transformations atomically
>
> • test concurrent updates.
>

updateSettings transforms the most recent settings inside edit.

**Verification** — StoreRaceTest.concurrentSettings

## 19. Unsupported history schema versions

**High · Fixed in code**

> Files: data/IntentCodec.kt
>
> Problem: Stored schema versions are not adequately validated.
>
> Why it matters: Newer data may be interpreted and overwritten by an older decoder.
>
> Required fix:
>
> • Validate versions
>
> • migrate supported older versions
>
> • reject unsupported newer versions safely
>
> • preserve data on failure.
>

IntentCodec.checkedObject rejects explicit unsupported schemas, retaining prior bare arrays.

**Verification** — IntegrityTest.damagedRecordsRejected and CodecTest

## 20. DataStore corruption recovery

**High · Reset absent**

> Files: data/PayMeshRepository.kt
>
> Problem: Corruption handling may silently reset data.
>
> Why it matters: Payment history can disappear without a recovery path.
>
> Required fix:
>
> • Implement safe corruption handling
>
> • preserve recoverable data
>
> • report recovery outcome.
>

No automatic reset handler existed. Corrupt protobuf instead caused the launch exception described in the test report. Startup now offers retry without erasing records.

**Verification** — Original emulator corruption regression and scripts/test-launch.sh

## 21. Money arithmetic overflow

**High · Fixed in code**

> Files: domain/Money.kt
>
> Problem: Rupees multiplied by 100 can overflow.
>
> Why it matters: Amounts can become invalid or unexpectedly small/negative.
>
> Required fix:
>
> • Use checked arithmetic
>
> • enforce transaction limits
>
> • reject unsupported values
>
> • test extreme input.
>

Money.ofRupees checks multiplication. Money.parse limits input and validates grouping.

**Verification** — IntegrityTest.checkedTotals

## 22. Dashboard total overflow

**High · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Aggregating paise values can overflow Long.
>
> Why it matters: Dashboard totals can be wrong.
>
> Required fix:
>
> • Use checked aggregation and safe error handling
>
> • test large histories.
>

PaymentRules.total checks each addition. Dashboard and Insights display unavailable when aggregation fails.

**Verification** — IntegrityTest.checkedTotals

## 23. Payment reference collisions

**High · Fixed in code**

> Files: domain/PaymentIntent.kt
>
> Problem: Weak random generation can produce duplicate references.
>
> Why it matters: Transactions can become ambiguous.
>
> Required fix:
>
> • Use SecureRandom
>
> • check uniqueness
>
> • retry safely
>
> • preserve readable format.
>

ReferenceGenerator uses SecureRandom. PaymentRules.prepare checks local uniqueness and refuses after bounded retries.

**Verification** — IntegrityTest.validatesDomainAndUniqueReference

## 24. Notification identifier collisions

**Medium · Fixed in code**

> Files: notify/ResultNotifier.kt
>
> Problem: hashCode is used for notification IDs and PendingIntent request codes.
>
> Why it matters: Distinct payments can share notification identity.
>
> Required fix:
>
> • Use stable collision-resistant mapping
>
> • test multiple notifications.
>

ResultNotifier uses UUID notification tags and unique immutable PendingIntent data URIs.

**Verification** — Inspect notifyResult. Multiple live notifications pending

## 25. History writes need stronger recovery

**High · Fixed in code**

> Files: data/PayMeshRepository.kt
>
> Problem: Persistence operations can fail partially or silently.
>
> Why it matters: History may be lost or inconsistent.
>
> Required fix:
>
> • Review every write, delete and clear operation
>
> • expose errors
>
> • preserve existing data on failure.
>

The shared edit boundary preserves previous ciphertext on failed writes. Retry never resubmits a payment. Lost Keystore keys cannot be reconstructed.

**Verification** — StoreRaceTest.writeFailureRollsBack

## 26. Failure SMS without amount

**High · Fixed in code**

> Files: sms/ConfirmationParser.kt; sms/SmsIngestion.kt
>
> Problem: A vague failure message may mark a payment failed.
>
> Why it matters: Unrelated messages can alter payment state.
>
> Required fix:
>
> • Require sufficient context and exact amount where available.
>

MessageReview.automatic requires a nonnull matching amount on failure. Pasted failure is rejected.

**Verification** — IntegrityTest.context

## 27. SMS claiming is not atomic

**Critical · Duplicate of 9**

> Files: data/PayMeshRepository.kt
>
> Problem: Fingerprint read/check/write are separate operations.
>
> Why it matters: Concurrent receivers can both claim one message.
>
> Required fix:
>
> • Make duplicate claiming atomic and concurrency-safe.
>

Same atomicity failure as 9. Claimed hashes and bank references now commit with the transition.

**Verification** — StoreRaceTest.oneSessionAndOneWinner

## 28. Cancellation closes another payment window

**High · Fixed in code**

> Files: sms/SmsIngestion.kt
>
> Problem: Cancellation can affect the global window.
>
> Why it matters: One payment can cancel another session.
>
> Required fix:
>
> • Bind cancellation to exact payment and session ID.
>

Cancellation calls finish with the exact id. It only removes the window owned by that record.

**Verification** — StoreRaceTest.oneSessionAndOneWinner

## 29. Exported debug SMS receiver

**High · Fixed in code**

> Files: debug/DebugSmsReceiver.kt; debug/AndroidManifest.xml
>
> Problem: An external app may inject fake SMS data into ingestion.
>
> Why it matters: A distributed debug build could be abused to simulate confirmations.
>
> Required fix:
>
> • Restrict receiver
>
> • use authenticated internal test mechanism
>
> • ensure release excludes it
>
> • inspect merged release manifest.
>

smsDebug manifest now marks the injection component private. Neither release includes it.

**Verification** — Inspect debug and release manifests

## 30. Extracted reference is not compared

**High · Fixed in code**

> Files: sms/SmsIngestion.kt
>
> Problem: Parser extracts a PayMesh reference but ingestion does not consistently match it.
>
> Why it matters: Amount-only matching can associate the wrong message.
>
> Required fix:
>
> • Compare references whenever present
>
> • do not ignore stronger identifiers.
>

MessageReview compares any extracted PayMesh reference against the pending one on both paths. A bank RRN is separate and replay checked.

**Verification** — IntegrityTest.context

## 31. Offline queue is in-memory

**Medium · Already persisted**

> Files: queue/OfflineQueue.kt
>
> Problem: InMemoryOfflineQueue loses data on process death.
>
> Why it matters: Queued work can disappear.
>
> Required fix:
>
> • Persist queue records or ensure production uses persistent repository
>
> • never auto-retry uncertain payments.
>

The original runtime queue already read DataStore history. InMemoryOfflineQueue is an isolated helper. Production persists QUEUED before opening the dialler.

**Verification** — Inspect QueueScreen and begin. RestartWaitingTest

## 32. Call-state executor leak

**Medium · Fixed in code**

> Files: telephony/CallStateWatcher.kt
>
> Problem: Executor is not retained and shut down.
>
> Why it matters: Repeated monitoring can leak resources.
>
> Required fix:
>
> • Retain executor
>
> • unregister callbacks
>
> • shut down
>
> • prevent duplicate registrations.
>

CallStateWatcher now reuses Android’s main executor. Payment tracking no longer registers an unrelated call listener.

**Verification** — Inspect start and stop. API 31+ telephony profiling pending

## 33. Incorrect overlay volume restoration

**Medium · Device validation required**

> Files: services/GuideOverlayService.kt
>
> Problem: Repeated starts can overwrite original call volume.
>
> Why it matters: User volume may not be restored correctly.
>
> Required fix:
>
> • Capture once
>
> • track restoration
>
> • restore exactly once
>
> • handle destruction.
>

GuideOverlayService restores the previous level before another start and on normal destruction. Abrupt process kill can skip cleanup.

**Verification** — Inspect onStartCommand and onDestroy. Hardware volume checks pending

## 34. Refund/reversal misclassification

**High · Fixed in code**

> Files: sms/ConfirmationParser.kt
>
> Problem: Refund and reversal phrases are mixed with failure keywords.
>
> Why it matters: An incoming credit can be mistaken for an outgoing payment result.
>
> Required fix:
>
> • Separate outgoing success/failure, refund, reversal, incoming credit and generic debit event types.
>

ConfirmationParser returns Reversal before evaluating success or failure. No automatic debit or rewrite of a historical payment follows.

**Verification** — IntegrityTest.distinctEvents and context

## 35. Money limits and references need domain protection

**High · Fixed in code**

> Files: domain/Money.kt; domain/PaymentIntent.kt
>
> Problem: UI-only validation or weak generation is insufficient.
>
> Why it matters: Invalid values or duplicate references can enter storage.
>
> Required fix:
>
> • Enforce domain-level limits and secure uniqueness.
>

Amount caps and supported recipient types are checked at the persisted entry point alongside local reference uniqueness.

**Verification** — IntegrityTest.validatesDomainAndUniqueReference and DomainTest

## 36. YUV image layout assumption

**Medium · Fixed in code**

> Files: ui/ScannerScreen.kt
>
> Problem: Scanner assumes the first plane is tightly packed.
>
> Why it matters: Some devices use row padding or non-unit pixel stride; decoding fails or reads incorrect pixels.
>
> Required fix:
>
> • Respect row stride, pixel stride, crop rectangle, image dimensions and rotation.
>

ScannerScreen passes row stride, pixel stride, crop and rotation through Luma.unpack.

**Verification** — IntegrityTest.paddedFrames

## 37. CameraX cleanup incomplete

**Medium · Fixed in code**

> Files: ui/ScannerScreen.kt
>
> Problem: Analyzer/use cases may remain bound after disposal.
>
> Why it matters: Camera resources or executors can leak.
>
> Required fix:
>
> • Clear analyzer
>
> • unbind owned use cases
>
> • shut down executor
>
> • prevent duplicate sessions.
>

DisposableEffect clears the analyzer, unbinds its own use cases and shuts down the executor.

**Verification** — Inspect ScannerScreen. Physical camera rotation and repeated opening pending

## 38. Temporary bitmap retention

**Medium · Fixed in code**

> Files: qr/QrDecoder.kt
>
> Problem: Temporary bitmap resources are not explicitly released.
>
> Why it matters: Repeated scans may increase memory pressure.
>
> Required fix:
>
> • Release safely after decoding
>
> • test repeated gallery scanning.
>

QrDecoder releases its private gallery bitmap in finally.

**Verification** — Inspect decodeStream. Repeated image memory profiling pending

## 39. Gallery QR recorded as camera QR

**Medium · Fixed in code**

> Files: ui/ScannerScreen.kt; ui/PayMeshApp.kt
>
> Problem: Callback does not preserve source.
>
> Why it matters: History attribution is wrong.
>
> Required fix:
>
> • Pass explicit camera/gallery source and persist it.
>

Scanner callback includes QR_GALLERY or QR_CAMERA. Manual entry is separate.

**Verification** — IntegrityTest.lockAndMetadata covers codec. Inspect callback

## 40. QR transaction metadata discarded

**Medium · Fixed in code**

> Files: domain/UpiQr.kt; ui/PayMeshApp.kt; domain/PaymentIntent.kt
>
> Problem: tr and mc can be parsed but are lost in payment creation.
>
> Why it matters: Merchant context is unavailable later.
>
> Required fix:
>
> • Preserve supported metadata through model and storage
>
> • keep migrations compatible
>
> • do not claim unsupported bank transmission.
>

PaymentIntent and IntentCodec preserve transaction reference and merchant code with defaults for old records.

**Verification** — IntegrityTest.lockAndMetadata

## 41. Dynamic QR amount handling is coupled to transaction reference

**High · Duplicate of 8**

> Files: domain/UpiQr.kt; ui/PayMeshApp.kt
>
> Problem: A reference can make amount entry unavailable even when amount is absent.
>
> Why it matters: Valid merchant QR may become unusable.
>
> Required fix:
>
> • Separate fixed amount, reference, merchant metadata and user-entered amount.
>

The same amount-presence condition as 8 controlled the inverse case. A reference without an amount now allows entry.

**Verification** — IntegrityTest.lockAndMetadata

## 42. Call-state executor leak

**Medium · Duplicate of 32**

> Files: telephony/CallStateWatcher.kt
>
> Problem: Executor lifecycle is not managed.
>
> Why it matters: Repeated starts can leak resources.
>
> Required fix:
>
> • Retain, unregister and shut down safely.
>

Same executor lifetime as 32.

**Verification** — Inspect CallStateWatcher

## 43. Overlay service lifecycle

**Medium · Device validation required**

> Files: services/GuideOverlayService.kt
>
> Problem: Background service may be stopped or restricted during long sessions.
>
> Why it matters: Guide may disappear unexpectedly.
>
> Required fix:
>
> • Review Android background restrictions
>
> • implement valid lifecycle
>
> • use foreground service only when justified
>
> • handle cleanup.
>

The service is bounded to three minutes, stops on hide or missing overlay, and remains optional. Android or the bank may suppress it earlier.

**Verification** — Inspect GuideOverlayService. OEM and background restrictions pending

## 44. Unrelated calls can cancel payment

**High · Fixed in code**

> Files: telephony/CallStateWatcher.kt; ui/PayMeshApp.kt
>
> Problem: General phone-state changes are treated as PayMesh call events.
>
> Why it matters: Incoming/unrelated calls may cancel the payment.
>
> Required fix:
>
> • Correlate calls where possible
>
> • otherwise require user confirmation.
>

Removed the rule that cancelled a waiting payment after any short phone call. Only explicit local actions or a qualifying result change it before expiry.

**Verification** — Inspect WaitingScreen. Call interruption on hardware pending

## 45. Route test flags remain after IVR/USSD changes

**Medium · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Changing route settings can leave previous test status valid.
>
> Why it matters: A new untested route appears verified.
>
> Required fix:
>
> • Reset the corresponding test flag and require retesting.
>

AppSettings.afterChange resets only the affected route when a number or code changes.

**Verification** — IntegrityTest.changingRouteResetsTests

## 46. Secondary SIM selection is misleading

**Medium · Device validation required**

> Files: telephony/SimInfo.kt; ui/PayMeshApp.kt
>
> Problem: Saved SIM preference does not guarantee Android dialler uses that SIM.
>
> Why it matters: User may dial from the wrong bank-registered number.
>
> Required fix:
>
> • Implement supported routing or clearly state default voice SIM behaviour.
>

SIM preferences are explicitly advisory. ACTION_DIAL leaves selection to Android.

**Verification** — Inspect SetupScreen and PaymentReview. Dual-SIM test pending

## 47. SIM selection can be skipped silently

**Medium · Device validation required**

> Files: telephony/SimInfo.kt; ui/PayMeshApp.kt
>
> Problem: Setup can save without a valid selection or adequate warning.
>
> Why it matters: Payment may use an unexpected SIM.
>
> Required fix:
>
> • Warn if SIM unavailable
>
> • explain default voice SIM
>
> • revalidate subscriptions.
>

Setup and review warn when a primary SIM is missing or unavailable. No permission is required to explore.

**Verification** — Inspect SetupScreen and SimInfo.warnings. Hardware pending

## 48. Changing primary SIM does not invalidate route tests

**Medium · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Route tests remain valid after primary SIM changes.
>
> Why it matters: Previously tested configuration may no longer apply.
>
> Required fix:
>
> • Reset relevant route tests and require retesting.
>

afterChange invalidates both tests on saved slot, dual mode or bank change. SIM swaps in the same slot may not be detected.

**Verification** — IntegrityTest.changingRouteResetsTests

## 49. Failed dialler launch leaves payment waiting

**High · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Waiting state/window can be created even if dialler launch fails.
>
> Why it matters: Unrelated SMS may be matched to a payment that was never handed off.
>
> Required fix:
>
> • Check launch result
>
> • do not imply handoff
>
> • close owned window
>
> • preserve transaction in safe retry/review state.
>

A failed dialler launch persists NEEDS_REVIEW and opens no confirmation window.

**Verification** — StoreRaceTest.handoffFailure

## 50. Retry button ignores dialler failure

**Medium · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Retry may fail without clear feedback.
>
> Why it matters: User thinks bank session reopened when it did not.
>
> Required fix:
>
> • Check return value
>
> • show error
>
> • preserve state
>
> • prevent duplicate attempts.
>

WaitingScreen asks before reopening, reports failure and does not extend the original window.

**Verification** — Inspect retryError branch. Missing dialler device pending

## 51. Notification navigation state can become stale

**Medium · Fixed in code**

> Files: MainActivity.kt; ui/PayMeshApp.kt
>
> Problem: New intent ID may not update Compose selected state.
>
> Why it matters: Notification opens the wrong payment.
>
> Required fix:
>
> • Observe incoming IDs and update navigation
>
> • test cold, foreground and background cases.
>

MainActivity accepts new intents. PayMeshContent consumes each requested id so the same notification can be opened again.

**Verification** — Inspect receive and LaunchedEffect. Real notification taps pending

## 52. History shortcuts open Queue

**Medium · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Home History/Confirmed actions route to Queue.
>
> Why it matters: Users cannot reach expected history from shortcuts.
>
> Required fix:
>
> • Route to actual history screen.
>

Dashboard history and See all open HISTORY. Queue and review has its own destination.

**Verification** — Inspect Dashboard callbacks

## 53. Bottom navigation bypasses route readiness

**Medium · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Navigation can reach QR flow despite route lock.
>
> Why it matters: Critical validation can be bypassed.
>
> Required fix:
>
> • Enforce readiness in payment initiation, not only UI navigation.
>

All launcher paths converge on PaymentReview. The scanner is usable before testing, with explicit untested consent before dialling.

**Verification** — Inspect startPayment and submit

## 54. Install-count opt-in ignored

**Medium · Fixed in code**

> Files: data/AppSettings.kt; ui/PayMeshApp.kt
>
> Problem: Launch count increments regardless of opt-in.
>
> Why it matters: User preference is not respected.
>
> Required fix:
>
> • Only increment when enabled.
>

Launch count changes only when the persisted opt-in is enabled.

**Verification** — Inspect PayMeshApp startup

## 55. Empty custom bank name accepted

**Medium · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: Other bank selection can save blank custom name.
>
> Why it matters: Settings become incomplete.
>
> Required fix:
>
> • Require non-empty trimmed value.
>

SetupScreen rejects whitespace-only Other and trims the value before saving.

**Verification** — Inspect save predicate

## 56. Payment timeout does not update status

**High · Fixed in code**

> Files: ui/PayMeshApp.kt; data/PayMeshRepository.kt
>
> Problem: Countdown can reach zero without persisted state transition.
>
> Why it matters: Payment remains pending indefinitely.
>
> Required fix:
>
> • Persist expiry
>
> • reconcile while open and after restart
>
> • transition to NEEDS_REVIEW, never success.
>

WaitingScreen computes remaining time from stored timestamps. Startup and a pending-only timer also reconcile overdue records to NEEDS_REVIEW. No background alarm is promised.

**Verification** — RestartWaitingTest and IntegrityTest.context

## 57. History deletion leaves active resources

**High · Fixed in code**

> Files: data/PayMeshRepository.kt; ui/PayMeshApp.kt
>
> Problem: Deleting history may not close owned session/window/overlay.
>
> Why it matters: Orphaned session can affect later payments.
>
> Required fix:
>
> • Coordinate deletion and session cleanup
>
> • preserve uncertain evidence.
>

Pending rows block deletion or reset. finish closes only the owning window and the UI stops the overlay when nothing remains active.

**Verification** — Inspect deleteIntent, clearHistory and clearAllData. Overlay lifecycle pending

## 58. Rapid taps create duplicate payment sessions

**Critical · Fixed in code**

> Files: ui/PayMeshApp.kt
>
> Problem: No shared initiation guard protects all entry points.
>
> Why it matters: Multiple intents/dialler launches/windows may be created.
>
> Required fix:
>
> • Add shared lock
>
> • disable controls
>
> • repository guard
>
> • test rapid taps.
>

UI submission lock and serialized begin protect all entry points against double starts.

**Verification** — StoreRaceTest.oneSessionAndOneWinner

## 59. Corrupt settings silently reset

**High · Fixed in code**

> Files: data/IntentCodec.kt
>
> Problem: Malformed JSON returns defaults.
>
> Why it matters: Later save can overwrite original settings.
>
> Required fix:
>
> • Preserve raw value and expose safe recovery.
>

Settings decoding fails on malformed JSON, incompatible field types and unsupported routes. Absent optional fields retain defaults.

**Verification** — IntegrityTest.damagedRecordsRejected

## 60. Unsupported history schema accepted

**High · Duplicate of 19**

> Files: data/IntentCodec.kt
>
> Problem: Older decoder can interpret newer data.
>
> Why it matters: Future-version history may be overwritten.
>
> Required fix:
>
> • Validate schema and preserve unsupported source.
>

Same schema validation as 19.

**Verification** — IntegrityTest.damagedRecordsRejected

## 61. Pasted SMS can overwrite terminal status

**Critical · Fixed in code**

> Files: sms/SmsIngestion.kt
>
> Problem: Pasted path may not verify pending state.
>
> Why it matters: Late text can change CONFIRMED/CANCELLED/FAILED status.
>
> Required fix:
>
> • Re-read latest state
>
> • allow only valid pending transitions
>
> • test terminal protection.
>

finish reloads the current pending row and rejects terminal updates even after stale selection.

**Verification** — IntegrityTest.states and StoreRaceTest.oneSessionAndOneWinner

## 62. Gallery QR bitmap lifecycle

**Medium · Duplicate of 38**

> Files: qr/QrDecoder.kt
>
> Problem: Temporary bitmaps may remain until GC.
>
> Why it matters: Repeated imports can increase memory pressure.
>
> Required fix:
>
> • Release resources safely.
>

Same bitmap cleanup as 38.

**Verification** — Inspect QrDecoder.decodeStream

## 63. QR transaction reference blocks amount entry

**High · Duplicate of 8**

> Files: domain/UpiQr.kt; ui/PayMeshApp.kt
>
> Problem: Reference presence is conflated with amount presence.
>
> Why it matters: QR without amount may be impossible to pay.
>
> Required fix:
>
> • Separate amount presence from transaction reference.
>

Same reference-only QR condition as 41 and 8.

**Verification** — IntegrityTest.lockAndMetadata

## 64. Changing primary SIM leaves route tests valid

**Medium · Duplicate of 48**

> Files: ui/PayMeshApp.kt
>
> Problem: SIM change does not reset test flags.
>
> Why it matters: Route readiness may be stale.
>
> Required fix:
>
> • Invalidate and retest.
>

Same SIM change handling as 48.

**Verification** — IntegrityTest.changingRouteResetsTests

## 65. Gallery QR recorded as camera QR

**Medium · Duplicate of 39**

> Files: ui/ScannerScreen.kt; ui/PayMeshApp.kt
>
> Problem: Scanner callback does not identify source.
>
> Why it matters: Payment history source is incorrect.
>
> Required fix:
>
> • Pass and persist explicit source.
>

Same source callback as 39.

**Verification** — IntegrityTest.lockAndMetadata

## 66. Dynamic QR metadata discarded

**Medium · Duplicate of 40**

> Files: domain/UpiQr.kt; ui/PayMeshApp.kt; domain/PaymentIntent.kt
>
> Problem: tr and mc are lost when constructing payment intent.
>
> Why it matters: Merchant context is discarded.
>
> Required fix:
>
> • Preserve metadata end-to-end with backward-compatible storage.
>

Same merchant metadata as 40.

**Verification** — IntegrityTest.lockAndMetadata
