# PayMesh 1.0 for Android · Build 24

PayMesh prepares payment details offline and starts a bank voice call from Android after you tap Continue. It requires mobile signal and a supported bank service. No sign-in, internet permission, accessibility service, overlay or payment credential form in PayMesh.

## Download Build 24 for Android

[Open Android builds](https://github.com/mousammohan/PayMesh/actions/workflows/android.yml?query=branch%3Amain). Sign in to GitHub, select the latest successful run and download one debug ZIP under Artifacts. Extract the APK on Android 10 or newer. Choose Voice for optional SMS matching or No-SMS for manual message sharing. Unsigned release artifacts require signing before installation.

Use a test phone and ordinary test calls. Avoid live payments. If Android reports a signature mismatch, keep your existing installation to preserve local history.

## Mandatory In-App Call Mode (Build 24)

On each fresh launch, new and existing users must choose **Set PayMesh as default** or **Keep current phone app** if the phone role is available and PayMesh does not hold it. Returning from the background does not repeat the prompt. You can also use **Settings → Bank & network → Enable In-App Call Mode**. Allow notifications for incoming call alerts. Android asks which app should manage all voice calls. Declining keeps your existing phone app. To switch back, use Android Settings → Apps → Default apps → Phone app. On Android 14, check full-screen notification access if the incoming screen fails to appear while locked.

When PayMesh is the default phone app, tap **Continue to answer** once to pick up a ringing call. Decline rejects it. Use Mute, Speaker and Keypad during an active call. Each tap sends one tone, with a session choice of 140 or 180 ms. Wait for the keys to re-enable between taps. Manual keypad taps are never saved. Caller ID cannot prove who is calling. Only answer or respond if you recognize the call. Viewing waiting payments leaves the call connected. Use the ongoing notification to return to the call.

### Experimental call assistance

Auto-answer and auto-fill are ON by default for fresh installs (an explicitly stored off choice is kept) and can be turned off in Bank & network. Before the first payment PayMesh shows a disclosure and requires acceptance plus the default Phone app role; without that permission payment Continue is blocked (exploring the app stays open). Test on a controlled line first. The 90-second window starts at payment launch. After a short outgoing call (under 12 seconds active, incomplete sequence), auto-answer can open the microphone to **any caller** on the same phone account while the payment screen is visible and the device is unlocked. The first incoming attempt consumes the window. Caller ID is unverified. Use Cancel auto-answer to disarm it.

Auto-fill uses fixed delays on the original outgoing call only. It sends menu 1, mobile and whole rupees, then stops. If Android omits the launch token or the destination changes, use the manual keypad. Never rely on timing to identify an IVR prompt. Stop if the menu differs. Send Next advances a wait. Send Mobile and Send Amount interrupt the sequence and send only the selected field. No automated tones are sent to callbacks.

For UI work, follow the [offline Compose development guide](.agents/skills/paymesh-openui/SKILL.md).

## Use

1. Choose your bank and the mobile carrier registered with it. Confirm the service number and availability independently with your bank. Android selects the outgoing line. If you have multiple lines, set your registered line as the default for calls.
2. Select Scan and pay or Pay a contact and start setup. Follow the voice instructions. Continue stays locked until Android reports the call ended. Mark setup complete only if your bank confirmed it. Explore Home lets you look around without authorizing a payment. There is no test debit.
3. Scan a UPI QR, choose a gallery image, type a UPI ID, enter a mobile number or choose a contact. Review the details. A QR name can be misleading. This service requires a mobile number. Confirm it separately with the recipient. A separate mobile transfer may not fulfil a merchant QR order. The app accepts whole rupees up to ₹4,999 subject to your lower local and bank limits.
4. Continue starts the service call. The selected phone app shows call controls. PayMesh cannot authenticate a caller or hear bank prompts. Enter payment details yourself when prompted by the official service. Check the spoken payee and amount. Only enter a PIN in the trusted bank session you initiated. Never give it to a person or an unexpected caller.
5. If the outcome is unclear after entering a PIN, check your bank statement or contact your bank with the reference. **Do not pay again while uncertain.** You can share a bank debit message from Messages or paste it for an unverified comparison. Never share an OTP or PIN.

## Packages

| Build | Application ID | Purpose |
| --- | --- | --- |
| voice | com.mousammohan.paymesh | Main download, replaces the old SMS build |
| noSms | com.mousammohan.paymesh.nosms | Same features for the separate no-SMS installation |

Each installation has its own encrypted local history. Voice offers per-payment SMS matching, off by default. With RECEIVE_SMS granted, Android may deliver unrelated incoming SMS. PayMesh only parses messages during an opted-in window of up to 10 minutes 30 seconds. Stop matching from payment progress or transaction details. Revoke SMS access in Android settings to stop delivery. No-SMS has no SMS permission. Matches remain unverified. Google Play distribution of Voice requires review for restricted SMS permission eligibility. The local mini statement and weekly figures can include waiting attempts. They do not represent your bank balance or proof of payment. Older confirmed records are retained. New calls and shared messages cannot prove settlement.

## Build

Use JDK 17, Android SDK 34 and the included Gradle 8.7 wrapper. Dependencies need network access during the first build. The app itself runs offline.

```sh
./gradlew testNoSmsDebugUnitTest testVoiceDebugUnitTest lintNoSmsDebug lintVoiceDebug
./gradlew assembleDebug assembleNoSmsRelease assembleVoiceRelease
```

Look under `app/build/outputs/apk`. GitHub Actions builds and tests both editions and uploads separate debug APK artifacts and unit-test reports. The release build uses code and resource shrinking. For installable releases configure your own signing key using `keystore.properties.example`. Never publish the private key or passwords. Test APKs distributed with this source use an engineering certificate. Existing installations signed by someone else cannot be upgraded in place with that certificate. Removing an installation erases local data.

## Source and credits

This branch integrates PayMesh at `1e9f230` and the native Compose UI from `mousammohan/paymeshui` at `427709d`. The original PayMesh licence and credit remain in LICENSE. Font licences for Inter, Plus Jakarta Sans and JetBrains Mono are in app/src/main/assets/licenses. No Flowpay source, comments or identifiers were imported.

Read SECURITY.md and docs/TEST_REPORT.md before testing on a phone. The older audit and merge notes are historical records.

## Testing a local build

Use a disposable Android emulator with neither package installed for `scripts/test-launch.sh`. It installs each debug APK, starts PayMesh, and checks that deliberately unreadable test data produces a recovery screen and is preserved. Do not run it against a real installation.

For the release smoke test, use each signed release APK on a fresh emulator. Check Welcome, Skip, choose a carrier and bank, Continue, Explore Home, History, Settings, Scan, phone entry and a cold restart. Use only synthetic QR codes and bank messages. Avoid making bank calls during smoke tests. See docs/FEATURE_PARITY.md for the route map.

The Git bundle is incremental. In a clone containing the base revision, use these commands to inspect it on a new branch.

```sh
git bundle verify /path/to/PayMesh-ui-v1.bundle
git fetch /path/to/PayMesh-ui-v1.bundle refs/heads/camera-bank-return:refs/heads/paymesh-build-17
git diff --stat 1e9f230 paymesh-build-17
```
