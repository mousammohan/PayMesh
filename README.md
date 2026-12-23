# PayMesh

PayMesh by **Mousam Mohan** — a clean-room Android guide into India's existing
offline UPI rails: **\*99# USSD** (scan a UPI QR, pay a UPI ID) and
**UPI 123PAY IVR** (pay a phone number by voice call). No mobile data or
Wi-Fi is needed to pay; one bar of cellular signal starts the bank session.

PayMesh does not hold money, process payments, or read your UPI PIN. The
bank's USSD/IVR session moves the money between you, your telecom operator,
your bank and NPCI. The PIN is entered only inside that bank session.

## How it works

1. **Scan QR → \*99#.** PayMesh decodes the UPI QR offline (camera or gallery),
   shows the payee ID and amount, then dials \*99# with an on-screen guide.
   The name in a QR is not bank-verified; check the name the bank shows.
2. **Pay contact → 123PAY.** Pick a contact or type a mobile number, enter a
   whole-rupee amount (PayMesh cap ₹4,999), and PayMesh calls the 123PAY IVR
   number with step guidance.
3. **Bank SMS decides.** A payment is marked confirmed only when a bank
   confirmation SMS matches the exact amount inside the confirmation window.
   No SMS means unverified, never assumed success. You can also paste the
   bank message manually.

\*99# does not work on Jio (all-IP network, no GSM USSD); Jio users use the
123PAY call route. On dual-SIM phones the call leaves on the default voice
SIM, so PayMesh warns when that is not your bank-registered SIM.

## Privacy

- No `INTERNET` permission, no account, no analytics, no telemetry.
- `RECEIVE_SMS` only, never `READ_SMS`: confirmations are seen as they
  arrive during a payment window; the inbox is never read and the raw SMS
  body is never stored.
- History is encrypted at rest with an Android Keystore key and excluded
  from cloud backup and device transfer.
- No accessibility service, so PayMesh cannot read your screen or PIN.

## Build

Requires JDK 17 and Android SDK 34.

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Debug builds include an SMS-injection receiver for testing the confirmation
pipeline without a SIM; it is absent from release builds. Release signing
uses a gitignored `keystore.properties` (see `keystore.properties.example`).

Google Play restricts SMS permissions; distribution is build-from-source /
sideload unless a Play declaration for SMS-based financial transactions is
approved.

## Clean-room note

PayMesh was written from scratch from the general concept of offline UPI
payments over \*99#/123PAY. No source code, file structure, naming, copy or
design was copied from any existing project. Not affiliated with NPCI, UPI,
RBI, any bank or telecom operator.

## Licence

MIT — see `LICENSE`. Copyright (c) 2026 Mousam Mohan.
