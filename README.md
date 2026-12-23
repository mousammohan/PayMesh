# PayMesh

**Pay without mobile data.** PayMesh by **Mousam Mohan** is a clean-room
Android guide into India's existing offline UPI rails — **\*99# USSD** for QR
payments and **UPI 123PAY** voice calls for phone-number payments. One bar of
cellular signal is enough to start the bank session; no Wi-Fi or mobile data
is needed to pay.

> PayMesh does not hold money, process payments, or read your UPI PIN. The
> bank's USSD/IVR session moves the money between you, your telecom operator,
> your bank and NPCI. Your PIN is entered only inside that bank session.
> PayMesh is not affiliated with NPCI, UPI, RBI, any bank or any telecom
> operator.

## Screenshots

<!-- TODO: add device screenshots (home light/dark, scan, waiting, history) -->

| Home | Scan | Waiting for bank | History |
|---|---|---|---|
| _coming soon_ | _coming soon_ | _coming soon_ | _coming soon_ |

## How it works

1. **Scan QR → \*99#.** PayMesh decodes a UPI QR code locally (camera or
   gallery), shows the full UPI ID, and guides you into the bank's \*99# menu.
   The name inside a QR is **not bank-verified** — check the name the bank
   shows before entering your PIN. A tampered sticker QR can point to a
   fraudster.
2. **Pay a phone number → 123PAY.** Pick a contact or type a number; PayMesh
   dials the 123PAY voice service and shows the steps on screen while you
   complete the call with your bank.
3. **The bank SMS decides.** A payment is marked *bank confirmed* only when
   your bank's confirmation SMS matches the exact amount inside the payment
   window. If no matching SMS arrives, PayMesh says **unverified** — never
   success. A call ending is not a confirmation.

## Features

- QR scanning with CameraX + ZXing: torch, gallery decode, dynamic (per-bill)
  QR fixed amounts, BharatQR rejection, tamper warnings
- Pay-contact flow with contacts search, whole-rupee amounts, ₹4,999 PayMesh
  safety cap (official 123PAY limit is ₹10,000)
- Bank + SIM setup with dual-SIM, Jio (\*99# does not work on Jio — routed to
  123PAY) and default-voice-SIM warnings
- One-time route tests that unlock Scan / Pay Contact only after each route
  answers on your SIM (skippable)
- \*99# language codes (including Malayalam `*99*25#`) and shared NPCI 123PAY
  numbers, with verify-before-you-pay notes
- Optional on-screen guide overlay during the dialler/call, end-call button,
  optional call-volume lowering
- Bank-SMS confirmation parsing: sender allowlist, promo (`-P`) rejection,
  amount-exact matching, balance-figure skipping, RRN replay protection,
  paste-the-SMS fallback, manual "I paid" always labelled unverified
- Recent payments, searchable grouped history, payment detail with copy/delete
- Encrypted local history (Android Keystore AES-GCM), backup exclusion,
  versioned storage schema, sensitive-marked clipboard copies cleared after
  the flow. See [SECURITY.md](SECURITY.md)
- Black + red-orange premium UI: gradient hero with bank-confirmed total,
  segmented *99# QR / 123PAY Phone switch, monthly confirmed chart from local
  history, categories grid, floating pill navigation. The black card visual
  is identity only — PayMesh has no wallet, balance, deposit or cards
- Light/dark themes, accent colours, dynamic colour, 48dp touch targets,
  screen-reader labels on key actions

## Limits — read before paying

- \*99# limit is ₹5,000 per transaction (often per day too) and needs a
  GSM SIM registered with your bank. **\*99# does not work on Jio** (VoLTE);
  use 123PAY there. USSD charges are nil since TRAI's April 2022 order, but
  your operator/bank terms still apply.
- 123PAY cannot pay a letter-based UPI ID from a QR — it pays mobile/account
  numbers. For QR codes, use \*99# or ask the merchant for their mobile number.
- Availability depends on your bank and operator. Test both routes in setup
  before relying on PayMesh.
- History is a personal record on your phone, not a bank receipt. If an
  outcome is unclear, check with your bank **before paying again**.
- Receiving money never needs a QR scan, PIN or OTP. PIN means money out.

## Install the APK

1. Download `paymesh-debug.apk` (or build from source below).
2. On the Android phone, allow installs from your browser/file manager when
   prompted, then open the APK. Keep Play Protect on.
3. Open PayMesh, finish bank/SIM setup, and test both routes once.
4. Grant only the permissions you are comfortable with — camera for QR,
   contacts for picking a recipient, SMS so PayMesh can hear the bank
   confirmation during a payment window. Everything works with typed/pasted
   fallbacks if you decline.

> Google Play listing would need an SMS-permission declaration approval;
> until then PayMesh is distributed as a direct APK / build-from-source.

## Build from source

Requires JDK 17 and the Android SDK (API 34).

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Release builds use minification; supply your own signing key via
`keystore.properties` (see `keystore.properties.example`) — never commit it.

## Security

- **No INTERNET permission** — the app cannot send your data anywhere.
- No accessibility service, no PIN handling, no `READ_SMS`/`SEND_SMS`;
  `RECEIVE_SMS` only, and only inside an open payment window. Raw SMS bodies
  are never stored.
- Spoofed/replayed confirmations are resisted with DLT sender checks, a
  bank-header allowlist, exact-amount + time-window matching and one-time RRN
  claims. Even so, a fake SMS can copy bank wording — verify in your bank
  app/statement before releasing goods.
- Exported components are only the launcher and the SMS receiver (guarded by
  `BROADCAST_SMS`); no deep links. History is encrypted at rest and excluded
  from cloud backup and device transfer.
- Install only from a source you trust. Sudden loss of network can mean SIM
  swap — contact your operator and bank.

## Privacy

PayMesh has no account, no analytics and no telemetry. Payment records, bank
name, SIM choice and route-test results stay on your phone. The install
counter is local-only and reports nothing. Clear history or reset all app
data any time in Settings; uninstalling removes everything.

## Licence

MIT — see [LICENSE](LICENSE). Copyright © 2026 Mousam Mohan.

PayMesh was written from scratch (clean-room) from the general concept of
offline UPI payments over USSD/IVR. No source code, file structure, naming,
text or design was copied from any existing project.
