package com.mousammohan.paymesh.ui.viewmodel

import com.mousammohan.paymesh.data.AppSettings
import com.mousammohan.paymesh.data.model.*
import com.mousammohan.paymesh.domain.*
import java.time.*
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

internal fun activityState(prefs: AppSettings, rows: List<PaymentIntent>, today: LocalDate,
                           zone: ZoneId = ZoneId.systemDefault()): PayMeshUiState {
    val monday = today.with(DayOfWeek.MONDAY)
    val dates = DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm")
    val transactions = rows.mapIndexed { index, p ->
        val date = Instant.ofEpochMilli(p.createdAtMillis).atZone(zone)
        val status = when (p.displayStatus) {
            PaymentStatus.CONFIRMED -> TransactionStatus.PAID
            PaymentStatus.FAILED, PaymentStatus.CANCELLED -> TransactionStatus.FAILED
            else -> TransactionStatus.WAITING
        }
        val evidence = when {
            p.status == PaymentStatus.CONFIRMED && p.manuallyConfirmed -> "Reported paid on bank call · Verify statement"
            p.displayStatus == PaymentStatus.CONFIRMED -> "Incoming bank SMS matched"
            p.displayStatus == PaymentStatus.MESSAGE_MATCHED -> if (p.receivedSmsMatch) "Unverified · Incoming SMS matched" else "Unverified · Shared message"
            p.displayStatus == PaymentStatus.UNVERIFIED -> "Unverified · Check with bank"
            p.displayStatus == PaymentStatus.FAILED -> p.failureReason ?: "Bank reported failure"
            p.displayStatus == PaymentStatus.CANCELLED -> "Cancelled locally"
            p.displayStatus == PaymentStatus.NEEDS_REVIEW -> "Check bank statement"
            else -> "Waiting for bank confirmation"
        }
        val name = p.payeeName.ifBlank { p.payee }
        TransactionEntity(index.toLong(), name, p.payee, computeInitials(name), p.amount.paise,
            status = status, dateBucket = dates.format(date), timestampMillis = p.createdAtMillis,
            dayOfWeekIndex = if (date.toLocalDate() in monday..today) date.dayOfWeek.value - 1 else -1,
            utrRef = p.bankReference ?: "Unavailable",
            channelLabel = "Bank call",
            accountId = 1, note = p.note, localId = p.id, verificationSource = evidence, acceptsMessage = p.status == PaymentStatus.WAITING_CONFIRMATION)
    }
    val week = transactions.filter { it.dayOfWeekIndex >= 0 && it.status != TransactionStatus.FAILED }
    val totals = List(7) { i -> week.filter { it.dayOfWeekIndex == i }.sumOf { it.amountPaise } }
    val peak = totals.max().coerceAtLeast(1)
    val summary = WeeklySpendingSummary(totals.sum(), week.size, totals,
        totals.map { if (it == 0L) 0 else (it * 5.0 / peak).roundToInt().coerceAtLeast(1) },
        totals.indexOf(peak))
    val bank = prefs.bankName.takeIf { it.isNotBlank() }?.let { name ->
        val code = SupportedIndianBanks.firstOrNull { it.name == name }?.code ?: name.substringBefore(' ')
        BankAccountEntity(1, name, code, "", prefs.carrier, "", 0L, true)
    }
    val alerts = transactions.mapIndexed { index, t ->
        NotificationItem(t.id, t.verificationSource, t.counterpartyName + " · " + formatInr(t.amountPaise),
            t.dateBucket, rows[index].updatedAtMillis > (prefs.readUntil.toLongOrNull() ?: 0),
            when (t.status) {
                TransactionStatus.PAID -> NotificationKind.CONFIRMED
                TransactionStatus.FAILED -> NotificationKind.SECURITY
                else -> NotificationKind.WAITING
            })
    }
    return PayMeshUiState(false, listOfNotNull(bank), bank, transactions,
        notifications = alerts, unreadNotificationCount = alerts.count { it.isUnread },
        weeklySummary = summary, waitingTransactions = transactions.filter { it.status == TransactionStatus.WAITING },
        recentPaidTransactions = transactions.take(5), settings = PayMeshSettings(
            maskBalanceByDefault = prefs.maskAmount,
            offlineTxnLimitRupees = minOf(prefs.paymentLimit.toLong(), Rails.IVR_APP_CAP_RUPEES),
            language = "English"))
}
