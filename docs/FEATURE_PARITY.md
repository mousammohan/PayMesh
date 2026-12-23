# Native screen inventory

32 references found and mapped. 31 have native equivalents in the app, including shared panels and dialogs. Screen 24 has a partial equivalent because the bank owns the actual balance result. These are functional mappings, not 32 separate Android activities. The export repeats navigation and transaction patterns. The app reuses them, retains setup, permissions, route testing, SMS review and error states, and does not import sample transactions or fabricate a linked account. This inventory describes implementation coverage, independent of device-test coverage.

| Stitch file | Native destination |
| --- | --- |
| 01_welcome.html | OnboardingScreen · page 1 |
| 02_offline_payment.html | OnboardingScreen · page 2 |
| 03_qr_payment.html | OnboardingScreen · page 3 |
| 04_phone_payment.html | OnboardingScreen · page 4 |
| 05_security.html | OnboardingScreen · page 5 |
| 06_sms_confirmation.html | OnboardingScreen · page 6 |
| 07_no_wallet_architecture.html | OnboardingScreen · page 7 |
| 08_final_onboarding.html | OnboardingScreen · page 8 |
| 09_main_dashboard.html | Dashboard · local summary and recent payments |
| 10_dashboard_analytics.html | Insights · 3, 6 or 12 months and route totals |
| 11_notifications.html | Updates · local records, with optional Android alerts in SMS edition |
| 12_quick_actions.html | Dashboard · four direct actions |
| 13_qr_scanner.html | ScannerScreen · camera, torch, QR gallery, error and manual fallback via Home |
| 14_qr_scan_result.html | PayQrScreen · payee, identifier, amount and note |
| 15_qr_payment_details.html | PaymentReview · details and route warning |
| 16_qr_processing.html | PayMeshContent.submit · progress and dialler handoff |
| 17_qr_payment_result.html | WaitingScreen · persisted status and review |
| 18_phone_number_entry.html | PayContactScreen · +91 number and amount |
| 19_contact_selection.html | ContactPickerDialog · search and return selection |
| 20_phone_payment_details.html | PaymentReview · phone and route |
| 21_phone_payment_processing_result.html | WaitingScreen · IVR or mobile USSD and result |
| 22_bank_selection.html | SetupScreen · search bank and set SIM |
| 23_balance_check.html | BankGuide · balance and mini statement instructions |
| 24_balance_result.html | BankGuide · dialler outcome and retry guidance only. Actual bank result is external |
| 25_transaction_history.html | HistoryScreen · grouping, filters and search |
| 26_transaction_details.html | DetailScreen · source, references, route, timestamp, status |
| 27_pending_review_payments.html | QueueScreen, WaitingScreen and ReviewDialog · inspect pending records or compare evidence |
| 28_profile.html | SettingsScreen · local profile and preferences |
| 29_bank_sim_settings.html | SetupScreen, TestRoutesScreen and SettingsScreen |
| 30_appearance_notifications.html | SettingsScreen · color and motion. SMS result notification permission is in WaitingScreen |
| 31_security_privacy.html | PrivacyScreen and SettingsScreen · permissions and local storage |
| 32_help_support.html | Help, PrivacyScreen and SettingsScreen · FAQs, reporting, terms and credits |
