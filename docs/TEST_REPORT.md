# PayMesh 1.0 · Build 17

Based on PayMesh 1e9f230 and paymeshui 427709d. These are engineering builds for Android 10 and newer. No bank certification or live payment is claimed.

## Build and checks

| Edition | Unit tests | Android lint | Release APK | Debug APK |
| --- | --- | --- | --- | --- |
| voice | 71 passed | 0 errors, 20 warnings | 4.05 MB | 61.48 MB |
| noSms | 71 passed | 0 errors, 28 warnings | 4.05 MB | 61.48 MB |

Gradle 8.7, JDK 17, SDK 34. Both release builds use R8 code shrinking and resource shrinking. Debug builds include unoptimized libraries and debugging support. Total uncompressed DEX code fell from 60.15 MB in the main debug build to 3.30 MB in release. The earlier 15 MB APK was unavailable for a byte comparison. APK sizes above use decimal megabytes before any download ZIP compression.

Both release APKs passed apksigner verification. The packaged manifests exclude internet, accessibility, SMS inbox read and outgoing SMS permissions. Neither package has an SMS receiver, SMS receive permission, notification permission, overlay permission or call-answer permission. The only requested Android permissions are CALL_PHONE, READ_PHONE_STATE, CAMERA and READ_CONTACTS. There is also a package-specific receiver protection permission. No private signing material is distributed.

Release signing certificate SHA-256

`f41f2139573207bb50a17bb7821c03a0943a6e3574196d1aae6380a5e81f0e67`

## What changed

The photographed crash on build 12 was a synchronous CameraX initialization failure inside the scanner. Camera2 was already listed as a dependency. The provider lookup happened before the asynchronous error handler, leaving this failure uncaught. The application now provides the Camera2 configuration explicitly. Scanner startup and binding failures leave gallery and manual entry available. The exact device-specific cause of the failed default discovery is unknown.

The earlier project also depended on the Android coroutine dispatcher registration during launch. This branch keeps the merged service files. No separate launch trace was supplied to attribute an additional launch crash.

The bank voice service handles authorization. Android controls the outgoing line and incoming calls. PayMesh never collects a PIN, reads a call outcome or starts a retry on return. After a PIN, an unclear result stays waiting or needs review. Bank decline, network timeout, missing bank support and delayed confirmation cannot be distinguished from the scanner photograph. Check the bank statement before any retry.

## Automated coverage

- Real ZXing QR pixel decoding, including rotation, inversion and malformed frames. QR validation, exact paise and mobile number handling.
- Allowlisted service destinations, rejection of injected dial strings, amount limits, fixed QR values and protection against arbitrary dial strings.
- Bank-specific sender checks, debit parsing, recipient and reference checks, spoof examples, replay protection, timeouts and unverified shared text.
- Encrypted repository transitions, concurrent writes, stale records, migration, weekly activity and readiness invalidation after a carrier change.

## Device checks

Android 10 x86_64 emulator, 540 × 1150 at 210 dpi. Each installed release APK matched the SHA-256 recorded at build verification. Android reported these cold start times in a single software-emulated run.

| Package | First launch | Restart after force stop |
| --- | --- | --- |
| Main | 4571 ms | 3342 ms |
| Separate .nosms | 2736 ms | Home verified by screenshot¹ |

¹ The restart timer reported Android Launcher, so its time is excluded. The foreground activity and screenshot both showed PayMesh Home. Camera2 logged CameraDevice.onOpened() in each process. Both opened MainActivity. The welcome sequence, bank and carrier selection, method chooser, Explore Home, empty history, settings, camera preview, number entry and restart were checked from screenshots. Only the camera permission was pre-granted. The tests used the Explore Home path and did not register with a bank.

A synthetic plain-text Android share to the running main package opened Review bank message. The screen warned that shared text can be forged, reported no completed debit and offered no authenticated confirmation.

During emulator startup, Android System UI stalled before PayMesh opened. An emulator shell process also crashed during navigation. The PayMesh process stayed open. The main contact screen was checked separately after the missed tap. There was no PayMesh crash in the Android crash buffer. These timings do not predict physical device performance.


## Remaining verification

No real bank call, live SMS, PIN entry, linked account, settlement, dual-line selection or charge was attempted. Test on supported physical devices with bank approval before distributing as production software. Check real printed QR focus, gallery picker interoperability, service enrolment, operator support, bank-side PIN setup, callbacks and error responses. This build opens Android calls and requires manual interaction. There is no automatic answering or tone entry. PayMesh prepares the amount and recipient locally. A QR or UPI ID needs the recipient’s separately confirmed mobile number to use the voice service. A voice response cannot be converted into an authenticated in-app receipt. SMS headers can be spoofed and matching is conservative. For a waiting result, verify directly with the bank.

The screenshot gallery shows emulator screens. The bank and carrier selectors are test choices. The camera image is the Android emulator's synthetic scene. The 32-screen map describes source coverage and does not imply that every state was device-tested.

## Repository integration follow-up

The Build 17 source was imported into the existing PR with the additional conservative SMS parser checks, bounded QR frame validation and both-edition CI artifact checks. The release and emulator observations above describe the supplied engineering source; the integrated revision requires its own CI and device validation.
