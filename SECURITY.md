# PayMesh security boundary

The Android app uses native Kotlin and Compose. It has no internet permission, network backend, account or settlement API. The bank and telecom provider control every USSD or IVR prompt. The app cannot establish whether an account actually settled. Verify the destination, SIM, amount and service with the bank before entering a PIN. Never give a PIN to a person or paste an OTP into the app.

## Evidence and state

- DRAFT is the pre-save creation state. A serialized preferences edit validates amount, recipient, reference uniqueness and session exclusivity before writing QUEUED. The system dialler launch result moves that row to WAITING_CONFIRMATION or NEEDS_REVIEW. A crash between these steps can leave a queued record that requires review. No scheduled retry or background payment exists.
- Only the SMS variant declares RECEIVE_SMS, an incoming receiver protected by BROADCAST_SMS, and POST_NOTIFICATIONS. Android can deliver unrelated texts when permission is enabled. Filtering is local. Neither variant requests inbox read access. The debug-only injection component is private.
- A known DLT-style sender header, active session and timestamp, exact amount, recipient context and plausible bank reference are required for an automatic outgoing match. The sender list needs continuing bank review. The app compares PayMesh references when present. A sender header does not authenticate a bank. Same-recipient, same-amount payments and delayed or spoofed messages can be ambiguous. Reversals do not change earlier stored records automatically.
- The shared-text entry point is public. Any app can supply text. Only plain text up to 4096 characters is accepted for review. It cannot initiate dialling. Manual input never establishes automatic confirmation. The share dialog displays extracted details and warnings. It can record an unverified match only after the user selects a current record. A legacy confirmation with no evidence-origin field is displayed as unverified. The stored state is preserved.
- The repository rechecks the active record before writing. Its serialized edit saves the transition, reference and message replay keys and closes the owned window together. Terminal entries are immutable to later matches. The bounded replay ledger retains the latest 1000 keys. History clear retains replay protection. Full reset removes it. Older short fingerprint values provide limited protection after a hash format change.
- The window lasts ten minutes plus thirty seconds of grace. Timeout reconciliation runs during startup, when waiting and while the process tracks pending work. A suspended process can delay display updates. Stopping tracking only changes the local record.

## Storage, permissions and recovery

Payment data, queue records and new replay keys use AES-GCM with an Android Keystore key. Insights are computed from those records. Ordinary settings including bank and SIM slot and a temporary session identifier and deadline use private preferences. Raw SMS bodies and UPI PINs are not saved in payment history. Android may retain shared data outside the app. System notifications and optional overlays may expose payment details. Backups are disabled.

If storage is unreadable the application stops loading records, offers retry and avoids replacing them. Check available space, unlock the device and verify the debit with the bank. Key loss or permanent corruption may be irrecoverable. Avoid clearing app data. There is no remote backup or key escrow.

Camera, contacts, SIM information, overlay display, vibration, volume control and ending calls are separate capabilities. A user-initiated end-call action can affect the active phone call. The guide cannot identify which call belongs to a bank. It is collapsible, hides on request and times out after three minutes. A killed service may be unable to restore call volume. Android and bank UI restrictions take precedence.

Use private reporting through the repository owner for vulnerabilities. Never post bank SMS, financial records, credentials, private keys or identifiable logs in a public issue.
