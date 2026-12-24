# PayMesh 1.0 for Android · Build 18

PayMesh prepares payment details offline and starts a bank voice call from Android after you tap Continue. It requires mobile signal and a supported bank service. No sign-in, internet permission, accessibility service, overlay, dialpad or PIN entry in PayMesh.

## Download Build 18 for Android

**[Download Voice APK (ZIP)](https://github.com/mousammohan/PayMesh/actions/runs/51514467162/artifacts/17738434682)** · [Download No-SMS APK (ZIP)](https://github.com/mousammohan/PayMesh/actions/runs/51514467162/artifacts/17737579299)

Sign in to GitHub, download one ZIP, extract it and open the APK on Android 10 or newer. Voice offers optional bank SMS matching. Choose No-SMS if you prefer to share messages manually.

These are debug builds for testing. Avoid live payments. If Android reports a signature mismatch, keep your existing installation to preserve local history.

[Build and test results](https://github.com/mousammohan/PayMesh/actions/runs/51514467162) · Downloads expire 7 January 2027 at 05:06 UTC.

## Use

1. Choose your bank and the mobile carrier registered with it. Confirm the service number and availability independently with your bank. Android selects the outgoing line. If you have multiple lines, set your registered line as the default for calls.
2. Select Scan and pay or Pay a contact and start setup. Follow the voice instructions. Continue stays locked until Android reports the call ended. Mark setup complete only if your bank confirmed it. Explore Home lets you look around without authorizing a payment. There is no test debit.
3. Scan a UPI QR, choose a gallery image, type a UPI ID, enter a mobile number or choose a contact. Review the details. A QR name can be misleading. This service requires a mobile number. Confirm it separately with the recipient. A separate mobile transfer may not fulfil a merchant QR order. The app accepts whole rupees up to ₹4,999 subject to your lower local and bank limits.
4. Continue starts the service call. Android shows call controls. PayMesh cannot authenticate a caller or hear bank prompts. Enter payment details yourself when prompted by the official service. Check the spoken payee and amount. Only enter a PIN in the trusted bank session you initiated. Never give it to a person or an unexpected caller.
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
