# Feature parity checklist (original implementation)

Checked against the reference app's README/docs/screen names only.
No code, text or design copied.

| Feature | PayMesh |
|---|---|
| Scan UPI QR → *99# | Yes, CameraX + ZXing, guide steps |
| QR from gallery | Yes, photo picker, no storage permission |
| Torch, scanner errors | Yes |
| Pay contact / paste number → 123PAY | Yes, contacts search, whole rupees, ₹4,999 cap |
| Bank + SIM setup, dual SIM | Yes, carrier/Jio + default-voice warnings |
| Route connectivity test | Yes, locks routes until tested (skip possible) |
| Onboarding + disclaimer | Yes |
| Appearance (theme/accent/dynamic) | Yes |
| Call overlay guide + end call | Yes, classic View overlay, optional |
| Call-state tracking, short-call cancel | Yes (IVR only) |
| Lower call volume + restore | Yes, opt-in |
| Bank SMS confirmation, window, dedup | Yes, amount-exact, sender checks, RRN replay claim |
| Paste confirmation fallback | Yes |
| Result screen + notification + vibrate | Yes, honest unverified state |
| Recent payments + history search/grouping | Yes |
| Transaction detail, copy, delete | Yes |
| Encrypted local history, backup exclusion | Yes, Keystore AES-GCM over DataStore |
| Privacy screen | Yes |
| Clear history / reset app data | Yes |
| Debug SMS injection (debug only) | Yes |
| No INTERNET / no accessibility / no PIN | Yes |
| Install-count opt-in | Local counter only; reporting impossible without INTERNET (deliberate) |
| SQLCipher Room DB | Equivalent: encrypted DataStore; no Room |
| Play Store release | Not possible without SMS-permission declaration approval |
| Real-device verification | Pending physical Android phone |
