package com.mousammohan.paymesh.data.model

import java.text.NumberFormat
import java.util.Locale

enum class TransactionStatus(val label: String) {
    PAID("Paid"),
    WAITING("Waiting"),
    RECEIVED("Received"),
    FAILED("Failed")
}

enum class ConfirmationMode(val title: String, val shortLabel: String, val description: String) {
    NO_SMS_SHARE_PASTE(
        title = "Share or paste",
        shortLabel = "Share / Paste",
        description = "Manually share or paste bank messages (shown as unverified)."
    )
}

enum class PreferredStartMode(val label: String, val subtitle: String) {
    SCAN_AND_PAY("Scan and pay", "Open QR camera faster for shop payments"),
    PAY_CONTACT("Pay a contact", "Jump straight to mobile number or contacts")
}

enum class PaySource {
    QR, PHONE, CONTACT
}

data class BankAccountEntity(
    val id: Long = 0,
    val bankName: String,
    val bankCode: String,
    val lastFour: String,
    val simLabel: String,
    val upiId: String,
    val balancePaise: Long,
    val isPrimary: Boolean = false
) {
    val shortChipLabel: String
        get() = "$bankCode · $simLabel"
}

data class TransactionEntity(
    val id: Long = 0,
    val counterpartyName: String,
    val counterpartyUpi: String,
    val initials: String,
    val amountPaise: Long,
    val isCredit: Boolean = false,
    val status: TransactionStatus = TransactionStatus.WAITING,
    val dateBucket: String,
    val dayOfWeekIndex: Int, // 0 = Mon .. 6 = Sun
    val timestampMillis: Long,
    val utrRef: String,
    val channelLabel: String,
    val accountId: Long,
    val note: String = "",
    val localId: String,
    val verificationSource: String,
    val acceptsMessage: Boolean = false
) {
    val statusLabel: String get() = if (verificationSource.startsWith("Unverified")) "Unverified" else status.label
}

data class ContactEntity(
    val id: Long = 0,
    val name: String,
    val initials: String,
    val phone: String,
    val upiId: String,
    val isFavorite: Boolean = false
)

data class NotificationItem(
    val id: Long,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean,
    val kind: NotificationKind
)

enum class NotificationKind {
    CONFIRMED, WAITING, ROUTE, SECURITY
}

data class BankOption(
    val name: String,
    val code: String,
    val suffixSample: String
)

data class PendingPaymentDraft(
    val payeeName: String = "",
    val payeePhone: String = "",
    val payeeUpi: String = "",
    val amountRupees: Long = 0L,
    val note: String = "",
    val source: PaySource = PaySource.PHONE,
    val fixedPaise: Long? = null,
    val qr: com.mousammohan.paymesh.domain.UpiQrPayment? = null,
    val origin: com.mousammohan.paymesh.domain.PaymentSource = com.mousammohan.paymesh.domain.PaymentSource.MANUAL
)

data class WeeklySpendingSummary(
    val totalPaise: Long,
    val txnCount: Int,
    val dayTotalsPaise: List<Long>,
    val dayDotCounts: List<Int>,
    val peakDayIndex: Int,
    val dayLabels: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
)

fun formatInr(paise: Long) = com.mousammohan.paymesh.domain.Money(paise).display()

fun formatInrSplit(paise: Long): Pair<String, String> {
    val whole = paise / 100
    val dec = kotlin.math.abs(paise % 100)
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(whole)}" to ".${dec.toString().padStart(2, '0')}"
}

fun formatSignedInr(paise: Long, isCredit: Boolean): String {
    val formatted = formatInr(paise)
    return if (isCredit) "+$formatted" else "-$formatted"
}

fun computeInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "PM"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

val SupportedIndianBanks = listOf(
    BankOption("HDFC Bank", "HDFC", ""),
    BankOption("ICICI Bank", "ICICI", ""),
    BankOption("State Bank of India", "SBI", ""),
    BankOption("Axis Bank", "AXIS", ""),
    BankOption("Kotak Mahindra", "KOTAK", ""),
    BankOption("Punjab National Bank", "PNB", ""),
    BankOption("Bank of Baroda", "BOB", ""),
    BankOption("Canara Bank", "CAN", ""),
    BankOption("IndusInd Bank", "INDUS", ""),
    BankOption("Union Bank of India", "UBI", ""),
    BankOption("IDFC FIRST Bank", "IDFC", ""),
    BankOption("Federal Bank", "FED", "")
)
