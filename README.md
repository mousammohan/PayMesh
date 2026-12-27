# PayMesh 1.0 for Android · Build 35 (Full Stitch Dark Bento Edition)

PayMesh prepares UPI 123PAY payment details offline and places a bank voice call from Android after you tap **Continue**. It requires mobile signal only (no mobile data/Wi-Fi). **No `INTERNET` permission**, no sign-in, no accessibility service, no overlay, no wallet balance, and no PIN/OTP storage.

> Distributed via **GitHub only** (no Google Play publish).

## Download Build 35 APK (Android 10–16 / API 29–36)

- **Latest Build 35 APKs (GitHub Release — direct download):** [PayMesh Build 35 Release](https://github.com/mousammohan/PayMesh/releases/tag/v1.0-build35)
  - `PayMesh-nosms-debug.apk` (`com.mousammohan.paymesh.nosms`) — **recommended** (zero SMS permission)
  - `PayMesh-voice-debug.apk` (`com.mousammohan.paymesh`) — separate package ID (auto SMS read disabled on Confirm)
- **Previous Releases:** [Build 34](https://github.com/mousammohan/PayMesh/releases/tag/v1.0-build34) · [Build 31](https://github.com/mousammohan/PayMesh/releases/tag/v1.0-build31) · [Build 30](https://github.com/mousammohan/PayMesh/releases/tag/v1.0-build30)
- **GitHub Actions builds & unit-test reports:** [Open Android builds](https://github.com/mousammohan/PayMesh/actions/workflows/android.yml)

### Low Balance? How to Know
- PayMesh has **no internet** and **never shows a fake balance**.
- Tap **CHECK BALANCE** on Home, Amount, or Confirm to call your bank's 123PAY balance menu directly inside PayMesh.
- If your balance is low during a payment call, the bank announces *"Insufficient balance"* or declines before debiting. You can record **`INSUFFICIENT BALANCE`** honestly in local history after the call.

### UI & Features (Build 34)
- **Stitch Dark-Canvas Color-Block Bento UI:** `#050403` obsidian canvas, `#F7944A` Primary Amber, `#FAB888` Secondary Peach, `#F6EFE7` Warm Cream, `#120E0B` dark ink, and semantic Bento accents (`#9EF0A6` Mint, `#A7DCFA` Sky, `#C7A8FF` Lavender, `#FF725E` Coral).
- **Bold Voice P Icon-Only Logo:** Zero text, zero border, zero box, zero frame across Splash, launcher icon, and header.
- **PayMesh-to-PayMesh QR Receiving (offline, zero `INTERNET`):** Unique `PM-XXXX-XXXX` receiving ID, local ZXing QR bitmap, copy/share details, and editable receiving profile.
- **Symmetric 5-slot Bento Nav:** `Home | Receive | Scan (circular Amber QR FAB) | Activity | Profile`.
- **Coming Soon Safeguards:** `*99# USSD Runner`, `Pay by UPI ID`, and `Ordinary UPI QR` stay safely visible as **`COMING SOON`** pending carrier reliability / NPCI authorisation.

### Android 16 (API 36) Compatibility
- Compiled and targeted for **Android 16 (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 29`)** with **AGP 8.9.1 / Gradle 8.11.1**.
- Uses modern **`CallEndpoint` API** (`onCallEndpointChanged`, `onAvailableCallEndpointsChanged`, `onMuteStateChanged`, `requestCallEndpointChange`) on Android 14–16 with `CallAudioState` fallback on Android 10–13.
- Mandatory **edge-to-edge** enabled (`enableEdgeToEdge` with `#050403` dark system bars) and safe Compose system-bar insets across all screens.
- **16 KB memory page size** ready (`CameraX 1.4.1`, `jniLibs.useLegacyPackaging = false`).

> **Updating over an older build / signature conflict:** If Android says *"App not installed / package conflicts with existing package"*, the APK was signed with a different key. Do **not** blindly uninstall if you need your local encrypted payment history. Voice (`com.mousammohan.paymesh`) and No-SMS (`com.mousammohan.paymesh.nosms`) install side-by-side.

> **Sideloaded Default Phone App (Android 13/14+ Restricted Settings):** If Android blocks PayMesh from becoming the default Phone app, tap **Open App Info** → `⋮` (top right) → **Allow restricted settings** → confirm PIN/fingerprint → **Open Default Apps → Phone app → PayMesh** → return and tap **Check again**.

Use a test phone and **small amounts (₹1–₹10)** first. Maximum safety cap in PayMesh: **₹4,999** (whole rupees only).

## Exact Workflow (123PAY Only)

1. **Splash:** PayMesh icon only on `#050403` (no border, no box, no frame).
2. **Non-dismissible permission gate:** Requires `CALL_PHONE`, `READ_PHONE_STATE`, and default Phone app (`ROLE_DIALER`) with Restricted Settings guidance, **Open App Info**, **Open Default Apps**, and **Check again**. **Continue** stays blocked until done.
3. **Home:** Scan QR, Pay mobile, History, Settings, and Help.
4. **QR camera & gallery:** Parses VPA / name / amount / note (retries inverted dark-mode & rotated gallery images). Mobile VPAs auto-fill the 10-digit number with a bank-name check warning. Letter VPAs show an honest prompt to enter the shop's UPI-linked mobile number or use Pay contact.
5. **Amount & confirm:** Whole rupees up to **₹4,999**, small-amount test warning, and Airplane mode / active-SIM check.
6. **Inbuilt dialer backend + Processing frontend:** Places the 123PAY call via `InCallService` inside PayMesh (no system dialer screen). Keeps the screen awake and `FLAG_SECURE` active during the call.
7. **Auto speaker & volume:** Turns speaker **ON**, keeps mic unmuted, raises voice call volume to **≥ 70%** of max, and restores original volume after the call ends.
8. **Auto DTMF:** Uses centralized `IvrTimingConfig` (ready to plug in exact bank audio timings once recorded), handles OEMs that strip `EXTRA_OUTGOING_CALL_EXTRAS` or reformat tel handles (`+91`/leading `0`), stays bound by call identity so `onDetailsChanged` cannot interrupt DTMF, and **stops before confirmation and PIN**. Manual recovery chips (`Send Next`, `Stop Auto-Fill`, `Send 1`, `Send Mobile`, `Send Amount`) work on both outbound calls and callbacks.
9. **Bank callback (no system dialer popup):** Single-use 90-second auto-answer window (covers legs up to 30s including after DTMF completes) while PayMesh is visible and unlocked. Suppresses `ExternalDialActivity`, ringtone, and full-screen incoming popup on payment calls & callbacks so the user stays silently on **Processing**. Disarms after 1 answer, timeout, or cancel (caller ID is unverified).
10. **Generic keypad (on demand only):** Hidden until you tap **Bank is asking for UPI PIN**. Sends live DTMF `0–9 * #` directly to the bank call only — digits are never shown, counted, stored, logged, or captured.
11. **Honest outcome (no auto SMS read, no fake success):** Android blocks apps from hearing bank call audio and PayMesh does not auto-read SMS. After the call ends, PayMesh lands on **Waiting** with **Bank said Success**, **Not sure · Keep Waiting**, and **Bank said Failed** (plus manual bank SMS paste/share review). Self-reported entries stay marked unverified until you check your bank statement.
12. **Local encrypted history:** No PIN, OTP, or raw SMS stored.

## Branding

- **Primary:** `#F7944A` · **Secondary:** `#FAB888` · **Surface:** `#050403`
- **Fonts:** Plus Jakarta Sans (display) · Inter (body) · JetBrains Mono (references)
- **Logo:** Icon only — no border, no box, no frame.

## Build

Requires JDK 17, Android SDK 34, and Gradle 8.7 (or run GitHub Actions `android.yml`):

```sh
./gradlew testNoSmsDebugUnitTest testVoiceDebugUnitTest lintNoSmsDebug lintVoiceDebug
./gradlew assembleDebug assembleNoSmsRelease assembleVoiceRelease
```

Read [SECURITY.md](SECURITY.md) before testing on a real phone. For UI guidance, see [.agents/skills/paymesh-openui/SKILL.md](.agents/skills/paymesh-openui/SKILL.md).

---

## Tech stack
Kotlin, Jetpack Compose, Android (minSdk 29, target/compile SDK 36), Gradle, CameraX, ZXing for QR. No `INTERNET` permission in the app.

## Installation / setup
- Easiest: download the latest APK from [Releases](https://github.com/mousammohan/PayMesh/releases) and install it on Android 10+.
- From source: open the project in Android Studio, let Gradle sync, then run the `app` module on a real device (telephony features need a real phone with mobile signal).

## Live demo / download
Latest release: [https://github.com/mousammohan/PayMesh/releases](https://github.com/mousammohan/PayMesh/releases)
UI preview: [https://mousammohan.github.io/paymeshui/](https://mousammohan.github.io/paymeshui/)
