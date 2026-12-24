# PayMesh security boundary

The Android app uses native Kotlin and Compose. It has no internet permission, network backend, account or settlement API. The bank and telecom provider control every voice prompt. The app cannot establish whether an account actually settled. Verify the destination, SIM, amount and service with the bank before entering a PIN. Never give a PIN to a person or paste an OTP into the app.

## Evidence and state

- DRAFT is the pre-save creation state. A serialized preferences edit validates amount, recipient, reference uniqueness and session exclusivity before writing QUEUED. The Android call launch result moves that row to WAITING_CONFIRMATION or NEEDS_REVIEW. A crash between these steps can leave a queued record that requires review. No scheduled retry or background payment exists.
- Voice alone declares RECEIVE_SMS and a BROADCAST_SMS-protected receiver. Consent is per payment. Android may deliver unrelated messages while permission remains granted. The receiver checks the active window before decoding. Matching requires bank header, time, recipient, amount, reference and replay checks. An incoming match records MESSAGE_MATCHED, never settlement. No inbox access. No-SMS omits the receiver. A call ending or a sender name never proves settlement.
- The shared-text entry point is public. Any app can supply text. Only plain text up to 4096 characters is accepted for review. It cannot initiate dialling. Manual input never establishes automatic confirmation. The share dialog displays extracted details and warnings. It can record an unverified match only after the user selects a current record. A legacy confirmation with no evidence-origin field is displayed as unverified. The stored state is preserved.
- The repository rechecks the active record before writing. Its serialized edit saves the transition, reference and message replay keys and closes the owned window together. Terminal entries are immutable to later matches. The bounded replay ledger retains the latest 1000 keys. History clear retains replay protection. Full reset removes it. Older short fingerprint values provide limited protection after a hash format change.
- The window lasts ten minutes plus thirty seconds of grace. Timeout reconciliation runs during startup, when waiting and while the process tracks pending work. A suspended process can delay display updates. Stopping tracking only changes the local record.

## Storage, permissions and recovery

Payment data, queue records and new replay keys use AES-GCM with an Android Keystore key. Insights are computed from those records. Ordinary settings including bank and SIM slot and a temporary session identifier and deadline use private preferences. Raw SMS bodies and UPI PINs are not saved in payment history. Android may retain shared data outside the app. Bank details may be visible in the Android call interface or recent calls. Backups are disabled.

If storage is unreadable the application stops loading records, offers retry and avoids replacing them. Check available space, unlock the device and verify the debit with the bank. Key loss or permanent corruption may be irrecoverable. Avoid clearing app data. There is no remote backup or key escrow.

The camera, contacts, phone state and direct calling have separate purposes. Android decides which line to use for outgoing calls. The phone state listener can observe an unrelated call and cannot authenticate the service. A completed call is only one step in local setup. The user must check the bank result. There is no call interception, automated answering, tone injection or in-app PIN interface. A bank-approved integration would be required for secure embedded authorisation and signed transaction outcomes. A chosen profile photo is stored as a resized JPEG in private app storage outside encrypted history.

Use private reporting through the repository owner for vulnerabilities. Never post bank SMS, financial records, credentials, private keys or identifiable logs in a public issue.
