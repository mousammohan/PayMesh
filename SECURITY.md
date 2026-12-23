# Security

PayMesh is an offline guide into bank-run rails (*99# USSD and UPI 123PAY).
It holds no money, has no backend, no account, and no `INTERNET` permission.

## Rules the app is built on

- **PIN never enters PayMesh.** The UPI PIN is typed only inside the bank's
  USSD menu or 123PAY call. PayMesh has no PIN field and stores no PIN.
- **Success only from the bank SMS.** A payment is "bank confirmed" only when
  a bank-sender SMS matches the exact amount inside the payment window.
  Spoofed/promo senders are rejected, RRNs are claimed once (replay
  protection), and manual confirmation is always labelled unverified.
- **Minimal permissions.** `RECEIVE_SMS` only, used inside the payment
  window; no `READ_SMS`, no `SEND_SMS`, no accessibility service, no
  `CALL_PHONE`. Raw SMS bodies are never stored.
- **Local, encrypted history.** Payment history is encrypted on-device
  (Android Keystore AES-GCM) and excluded from backup. Copied payee IDs are
  marked sensitive on the clipboard and cleared when the flow ends.
- **QR honesty.** The name inside a QR is not bank-verified; the app shows
  the full UPI ID and warns about tampered sticker QRs before dialling.
- **Receiving money needs no PIN.** The app warns that a scan/PIN/OTP to
  receive money is a scam.

## Reporting a problem

Open a GitHub issue on this repository describing the problem. Do not post
your UPI PIN, OTPs, full bank account number, or screenshots showing them —
PayMesh will never ask for them. If money left your account unexpectedly,
contact your bank first; PayMesh cannot reverse bank transactions.
