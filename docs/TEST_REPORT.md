# PayMesh 1.0.0 test report

**Verdict — engineering build for supervised testing.** The project builds and the tested launch and message-review paths work on an Android 10 emulator. Bank settlement, carrier interoperability and physical device reliability remain unverified. Keep Play Protect enabled. There is no Google approval or guarantee against warnings.

## Provenance and scope

A complete non-shallow clone of [mousammohan/PayMesh](https://github.com/mousammohan/PayMesh) at main `0b711b456c5817d94eef5a869167b3c586e19fd0` supplied the base. The full project was carried into a separate checkout on `redesign-audit`. The Android code tested is `6fa8edaf02dbcd036dc4f6baf3bfe92383ee02d8`. Documentation and screenshots follow that revision. Main and GitHub releases were left untouched. The branch bundle can be fetched in a clone with that base. The full project archive is `PayMesh_Complete_Updated_Source.zip`. Its comment identifies the final commit. See CHANGES.txt for the file list.

This remains a single Android application module. MainActivity routes launcher, notification and plain-text shares into Jetpack Compose. PayMeshRepository serializes changes to encrypted history using Preferences DataStore. The gateway to a payment is an explicit review before ACTION_DIAL. No automatic payment submission, retry, bank connection, internet permission or sign-in was added. The system controls the SIM picker, dial codes and bank prompts. The overlay has a collapsed guide and Hide action. It cannot isolate or mask a bank PIN dialog.

## Launch investigation

The Android system message alone does not identify a failing line. In the original startup flow, unguarded preference reads in PayMeshApp and its collectors could fail before the UI loaded. A deliberately invalid paymesh_store.preferences_pb on an isolated test emulator reproduced a main-thread fatal CorruptionException with “Unable to parse preferences proto”. The original clean launch did not establish a universal startup failure. No stack trace from the reporting phone was supplied.

The recovery gate reads and validates storage before enabling live collectors. Unreadable storage shows a retry screen and the existing file remains intact. Earlier recovery builds for both package IDs cold-started with the injected invalid data and preserved the invalid marker. Those destructive corruption checks were run at the initial fix stage. The final builds were tested with clean emulator data. Storage failure and rollback also have JVM tests. Lost Keystore credentials and damaged data may still need separate recovery.

## Build and unit tests

Gradle 8.7, JDK 17, platform and Build Tools 34 were used locally. Gradle ran directly from an installed distribution. The project includes the wrapper, checksum and launchers. The original single debug test task is flavor-specific here.

```sh
gradle testNoSmsDebugUnitTest testSmsDebugUnitTest lint lintNoSmsDebug lintSmsDebug assembleDebug assembleRelease
```

| Check | No SMS | SMS |
| --- | --- | --- |
| Debug JVM tests | 58 passed | 58 passed |
| Failures, errors, skips | 0, 0, 0 | 0, 0, 0 |
| Android lint | 0 errors, 13 warnings | 0 errors, 14 warnings |
| Debug APK | 60,736,544 bytes | 60,755,528 bytes |
| Optimized release APK | 3,734,068 bytes | 3,750,600 bytes |
| Signature verified | Both build types | Both build types |

The same 58 test cases ran under both flavors. ConfirmationParserTest has 18 cases, CodecTest 3, DomainTest 6, OfflineQueueTest 2, RestartWaitingTest 5, ReviewTest 8, IntegrityTest 12 and StoreRaceTest 4. The last three suites are new. They cover malformed, spoofed and mismatched inputs, QR metadata and crop rotation, legacy evidence, terminal state protection, overflow, route invalidation, concurrency, replay, rollback and unavailable dialler handling. Race tests exercise the actual JVM Preferences DataStore with injected crypto behavior. They do not exercise an Android hardware-backed key.

An initial SMS lint failure about optional telephony hardware was resolved in the SMS manifest. Remaining lint warnings concern dependency updates, redundant minimum-SDK checks and resource qualifiers, and translatable overlay labels. Compiler warnings include deprecated Android phone APIs, the notification icon and an arrow icon. Local verification did not execute hosted GitHub Actions, a physical device farm or a Play review.

R8 minification and resource shrinking are enabled for release. For no-SMS the uncompressed DEX total drops from 59,405,068 to 3,068,500 bytes, measured inside the corresponding APKs. Debug ZIP packaging also compresses the large unoptimized binary. The original 15 MB file was unavailable for comparison, so its exact contents cannot be inferred. The two optimized builds differ by 16,532 bytes. SMS code by itself does not explain a multi-megabyte reduction.

## Artifact and permission inspection

Android apksigner validated both release APKs against the PayMesh test certificate with SHA-256 fingerprint `f41f2139573207bb50a17bb7821c03a0943a6e3574196d1aae6380a5e81f0e67`. It is separate from an owner’s production signing key. Android cannot upgrade a differently signed package in place. Uninstalling deletes local data. Debug builds use the standard developer key and are packaged separately.

AAPT inspection found no internet, SMS, notification or accessibility permission in the no-SMS debug or release manifests. No incoming SMS receiver was present there. The SMS edition adds RECEIVE_SMS and POST_NOTIFICATIONS. Neither requests READ_SMS or SEND_SMS. Both have optional camera, contacts, SIM information, end-call, overlay, audio and vibration capabilities. Release manifests exclude the debug injection receiver and are not debuggable. The SMS receiver requires the Android broadcast permission. See SECURITY.md for the evidence and recovery model.

## Additional findings

| Severity and location | Evidence and impact | Remediation and verification |
| --- | --- | --- |
| High · ui/PayMeshApp.kt, startup | A corrupt preferences protobuf escaped the initial read. The process terminated before showing the app. | Recovery gate, retry and read-error UI. Emulator reproduction and earlier two-package corruption regression described above. |
| High · domain/PaymentIntent.kt, data/IntentCodec.kt | Older pasted success and received SMS used the same stored status. Aggregate totals could imply independent receipt. | Persist origin on new automatic matches and display legacy records as unverified without overwriting their terminal state. IntegrityTest.legacyMatchesCannotInflateTotals passed. |
| High · sms/MessageReview.kt and ConfirmationParser.kt | Prefix-only recipient checks and partial decimal parsing could match a longer ID or fractional value. | Check recipient boundaries and grouped currency input. IntegrityTest.rejectNearMatches passed. |
| Medium · ui/ScannerScreen.kt, deliver | First unsupported QR consumed the one-result latch. A valid second code could be ignored. | Validate before setting delivered. URI tests passed. A mixed sequence in a physical camera feed is still pending. |
| Medium · telephony/Dialer.kt, clearClipboard | Blind clearing could erase another app’s later copy. Comparing only value also risks deleting identical copied text. | Require the random ownership tag and same text. Code inspected. Cross-app device test pending. |
| Medium · services/GuideOverlayService.kt, lowerCallVolume | Setting a fraction of max volume could increase an already quiet call. | Clamp to at most the previous level and restore on normal shutdown. Audio hardware test pending. |
| Medium · ui/Theme.kt, PayMeshApp.kt | The transparent scaffold inherited dark text during an upgrade test. Labels disappeared against the dark canvas. | Explicit foreground and scaffold colors. Rechecked screenshots on the final build. |

## Audit and design coverage

The finding register retains each original ID and wording, including requested remedies. Of 66 entries, 9 repeat another root cause. Of the remaining 57, 49 were addressed in code, 2 are partial, 4 need device validation, 1 was already persistent and 1 alleged automatic reset was absent. The last case exposed a separate startup crash. These are code-review classifications. They do not assert 49 separately reproduced runtime failures. The 32 Stitch references map to 31 native equivalents and one partial, bank-controlled balance result. DESIGN_SYSTEM.md and FEATURE_PARITY.md describe the mapping.

## Emulator evidence

The two optimized APKs were installed with ADB on a disposable Android 10 API 29 emulator, software rendering at 540 × 1150. After clearing only the artificial test data, am start -W -S reported cold launch OK for each package. The emulator reported 6034 ms for no-SMS and 3673 ms for SMS. Those figures are software-emulator observations, unsuitable as phone performance targets.

Both processes remained alive after the welcome page, setup, Home, Insights, Activity and a warm ACTION_SEND share. Screenshots are in docs/screens. The synthetic message contained AD-HDFCBK-T, Rs 250 and UTR 612345678901. In both variants the Android UI tree showed the expected sender, amount, reference, fraud warning and no eligible waiting row. The Confirm match container was disabled. No real bank text, phone number or account was used. No PayMesh crash appeared in the emulator crash buffer during these runs.

The SMS build also opened Phone, the UPI ID dialog, Profile and Scan. Denying camera permission kept the scanner open and displayed an explanation, a gallery fallback and a way to request permission again. The gallery button was visible. Image selection and actual optical scanning were not exercised.

## Before field use

Test on physical Android 10 and newer phones, including Android 13+ notification behavior, OEM overlay restrictions, lock screen privacy, camera focus, torch, rotation, process recreation, contact selection, SIM replacement, dual SIM and Jio. Use bank-approved test arrangements for USSD syntax, numeric shortcuts, IVR service numbers, charges, PIN visibility, SMS sender templates, delayed failures and reversals. Exercise the entire Android SMS broadcast, Keystore, notification and history pipeline. Verify offline behavior on a cellular-only phone. Complete accessibility, long-history performance, low-memory and independent security reviews before broader use. No call was placed and no money was moved during testing.
