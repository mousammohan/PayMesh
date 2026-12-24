# PayMesh

## About

PayMesh is a free Android app for offline UPI payments in India — no mobile
data or internet needed, only mobile signal. It guides you through your
bank's *99# menu or 123PAY voice call, and your PIN stays only in the bank
session.

**Pay without mobile data.**

PayMesh by Mousam Mohan is a free Android app that guides you through paying
with your bank's offline UPI menu (`*99#`) or voice call (UPI 123PAY) when
you have no mobile data and no Wi-Fi. You only need normal mobile signal —
even one line is enough. The bank still moves the money; PayMesh is the
guide, not a wallet.

> **Honest status:** v1.0.0 is an engineering test build for supervised
> testing. Check every debit against your bank statement. Never repeat a
> payment because a call dropped, a timer expired or a message was missing.

## How it works

1. **Scan a UPI QR**, enter a UPI ID, or pay a phone number / contact.
   A QR with a fixed amount locks that amount.
2. **Review** the amount, recipient, calling SIM and route in PayMesh.
3. **Pay in your bank session.** PayMesh opens the bank menu or call in the
   system dialler, with an optional on-screen guide. You check the name and
   amount the bank shows, and you enter your UPI PIN **only in the bank
   session** — PayMesh never sees, asks for, or stores your PIN.
4. **Confirm.** Share the bank debit SMS to PayMesh (or paste it), or let
   the SMS edition match it automatically. A shared/pasted match is always
   labelled **unverified** — only a directly received SMS from a known bank
   sender can be labelled a bank SMS match. SMS is evidence, not proof;
   your bank statement is the final truth.

No mobile data, no Wi-Fi and no PayMesh account are needed. The app has
**no internet permission**, so it cannot send your data anywhere. Payment
history stays encrypted on your phone.

## Features

- Clean two-method flow: Scan and pay (*99#) or Pay a contact (123PAY), with a popup that dials and fills payee + amount automatically
- QR scan (camera or gallery), enter UPI ID, pay phone number or contact
- QR Pay / Phone Pay routes: `*99#` USSD menu and 123PAY voice call
  (Jio users: use the 123PAY route — `*99#` does not work on Jio)
- Bank & SIM setup with route checks before you pay
- Optional overlay guide during the bank session (it cannot hide or
  operate the bank PIN dialog)
- Share-SMS and paste-SMS confirmation with exact-amount, reference and
  payee checks; duplicate/replayed messages are claimed only once
- Queue & review for pending payments, Activity history, Insights with
  local totals (personal records only — **not a wallet balance**)
- Balance and mini-statement guides through the bank menu
- Fraud warnings: QR names are not bank-verified, check for tampered
  sticker QRs, never share an OTP, receiving money never needs a PIN
- Crash screen with a copyable error report instead of a silent close
- Dark, minimal, one-hand-friendly design with Inter type

## Two editions

| | No-SMS edition | SMS edition |
| --- | --- | --- |
| Package | `com.mousammohan.paymesh.nosms` | `com.mousammohan.paymesh` |
| SMS permission | None | `RECEIVE_SMS` |
| Confirmation | Share or paste the bank SMS; always **unverified** | Automatic match from known bank senders only |
| Install | Sideload-friendly | Play Protect may block sideloading in India; Play Store route |

Both editions have no internet permission, no `READ_SMS`/`SEND_SMS`, and no
accessibility service. Unknown or promotional SMS senders never
auto-confirm a payment.

## Install (test builds)

Test APKs are shared as `.apk.zip` files because Gmail blocks `.apk`
attachments:

1. Download the file, e.g. `PayMesh-nosms.apk.zip`.
2. **Rename** it to `PayMesh-nosms.apk`. Do **not** extract it.
3. Install from My Files → Downloads on an Android phone (Android 10+).
   iPhone cannot install Android apps.
4. Open PayMesh, set up your bank and SIM, and check the routes first.
5. Try a ₹1 test payment and send a home screenshot. If it crashes, use
   **Copy error** on the error screen and send that text.

Keep Play Protect enabled. There is no Google approval or guarantee
against install warnings for test builds.

## In-app flow (honest limit)

Continue dials directly into the bank session (CALL_PHONE permission):
no dialler app opens and there is no extra call tap. The USSD menu /
123PAY call screen and PIN entry are Android/bank-owned — Android does
not let any app embed them, and PayMesh must never see your PIN. The
guide overlay floats over that screen. Making PayMesh the default
dialer (InCallService) could restyle the call screen only after the
user replaces their phone app; it still could not embed USSD/PIN, so
it is not used. Without CALL_PHONE, Continue falls back to the
prefilled dialler.

## Safety rules

- Your money stays in your bank. PayMesh stores no balance and holds no
  funds.
- Enter your UPI PIN only in the verified bank menu/call. PayMesh never
  asks for it.
- Always check the payee name and amount **the bank shows** before PIN.
  A name inside a QR code is self-asserted, not bank-verified.
- Never paste or share an OTP. OTP messages are rejected by the app.
- If a payment looks stuck, check your bank records first. A missing SMS
  is not proof of failure. Reopening a waiting payment opens only the plain
  dialler after an explicit check; switching routes requires a new review.
- Raw SMS bodies and PINs are never stored. History is encrypted on the
  device (AES-GCM with Android Keystore) and excluded from backup.

## Limits — please read

- **Signal is required.** No data is fine; no signal at all means the
  bank cannot be reached.
- **India only.** `*99#` and 123PAY are Indian bank rails. There is no US
  equivalent; a US version would need a bank partner.
- Bank/operator limits apply (for example `*99#` transaction caps), and
  menus, IVR numbers and SMS formats vary by bank. Verify service numbers
  with your bank.
- The overlay guide cannot hide, read or operate the bank PIN dialog.
- SMS confirmation is not cryptographic proof. Sender checks use known
  bank headers; an unlisted bank will not auto-confirm (share/paste still
  works as unverified).
- Physical-device validation (dual SIM, Jio, camera, overlay, bank SMS
  timing) is still in progress. No financial or security certification
  is implied.

## Free, with ads later

PayMesh is free. The plan is to keep normal payments free for everyone,
and support the app later with small ad banners on non-payment screens
(such as Home or History) — never during PIN entry, waiting or
confirmation — and possibly premium or business features. No ads are in
the current build.

## Build from source

Requirements: JDK 17, Android SDK Platform 34, Build Tools 34.0.0,
Gradle 8.7 (wrapper included). Dependency downloads need network access
on the build machine; the app itself works offline.

```sh
./gradlew testNoSmsDebugUnitTest testSmsDebugUnitTest
./gradlew lint lintNoSmsDebug lintSmsDebug
./gradlew assembleDebug assembleRelease
```

APKs land in `app/build/outputs/apk/{noSms,sms}/{debug,release}/`.
GitHub Actions runs both editions' JVM test suites and uploads each debug APK
as a separate artifact, along with test reports.
Debug builds use the Android debug key. For your own signed release, copy
`keystore.properties.example` to `keystore.properties` locally and supply
your private key path and credentials; without it, release output is
unsigned. No signing keys or passwords are distributed. Keep the same
signing identity for updates, and never uninstall over valuable local
history to work around a signature mismatch.

For an isolated launch regression check, run `bash scripts/test-launch.sh`
after `assembleDebug`, on a fresh unlocked disposable emulator with no
PayMesh installed. It writes malformed preferences to the test packages
and uninstalls them afterwards. Never run destructive storage tests on a
personal device.

## Docs

- [Tests and limits](docs/TEST_REPORT.md)
- [Audit finding register](docs/AUDIT.md)
- [Screen map](docs/FEATURE_PARITY.md) and [design system](docs/DESIGN_SYSTEM.md)
- [Security and recovery](SECURITY.md)
- [v1.0.0 merge notes](docs/MERGE_V100.md)

## Licence

MIT © Mousam Mohan. See [LICENSE](LICENSE). Inter font is used under the
SIL Open Font Licence; see `licenses/Inter-OFL.txt`.
