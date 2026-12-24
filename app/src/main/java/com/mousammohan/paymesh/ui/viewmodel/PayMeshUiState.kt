package com.mousammohan.paymesh.ui.viewmodel
import com.mousammohan.paymesh.data.model.*
data class PayMeshSettings(
    val userName: String = "My profile",
    val confirmationMode: ConfirmationMode = ConfirmationMode.NO_SMS_SHARE_PASTE,
    val maskBalanceByDefault: Boolean = false,
    val offlineTxnLimitRupees: Long = 5000,
    val language: String = "English",
    val lastSyncedLabel: String = "On device"
)
data class PayMeshUiState(
    val isLoading: Boolean = true,
    val accounts: List<BankAccountEntity> = emptyList(),
    val selectedAccount: BankAccountEntity? = null,
    val transactions: List<TransactionEntity> = emptyList(),
    val contacts: List<ContactEntity> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val settings: PayMeshSettings = PayMeshSettings(),
    val weeklySummary: WeeklySpendingSummary = WeeklySpendingSummary(
        totalPaise = 0L,
        txnCount = 0,
        dayTotalsPaise = List(7) { 0L },
        dayDotCounts = List(7) { 0 },
        peakDayIndex = 3
    ),
    val waitingTransactions: List<TransactionEntity> = emptyList(),
    val recentPaidTransactions: List<TransactionEntity> = emptyList(),
    val isRefreshingBalance: Boolean = false,
    val pendingDraft: PendingPaymentDraft = PendingPaymentDraft(),
    val activeOutcomeTransaction: TransactionEntity? = null,
    val selectedTransactionDetail: TransactionEntity? = null,
    val lastFailureReason: String = "Bank confirmation did not arrive in time.",
    val selectedHistoryDayIndex: Int? = null
)
