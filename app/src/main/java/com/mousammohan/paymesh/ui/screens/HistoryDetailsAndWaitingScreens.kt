package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.model.TransactionEntity
import com.mousammohan.paymesh.data.model.TransactionStatus
import com.mousammohan.paymesh.data.model.formatSignedInr
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.EmptyStatePanel
import com.mousammohan.paymesh.ui.components.MonogramAvatar
import com.mousammohan.paymesh.ui.components.PulsingAmberDot
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.CardSurfaceInset
import com.mousammohan.paymesh.ui.theme.ErrorBg
import com.mousammohan.paymesh.ui.theme.ErrorCoral
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.JetBrainsMono
import com.mousammohan.paymesh.ui.theme.MintPillBg
import com.mousammohan.paymesh.ui.theme.MintReady
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextOnAmber
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary

/** Screen 26: Transaction Details */
@Composable
fun TransactionDetailsScreen(
    transaction: TransactionEntity?,
    onConfirmWaiting: (TransactionEntity) -> Unit,
    onPasteSmsClick: (TransactionEntity) -> Unit,
    onCheckBalanceClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    matching: Boolean = false,
    stopMatching: () -> Unit = {},
    onBankSaidSuccess: ((TransactionEntity) -> Unit)? = null,
    onBankSaidFailed: ((TransactionEntity) -> Unit)? = null,
    onLowBalance: ((TransactionEntity) -> Unit)? = null
) {
    if (transaction == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Transaction not found", color = TextSecondary)
        }
        return
    }

    val isWaiting = transaction.status == TransactionStatus.WAITING
    val isFailed = transaction.status == TransactionStatus.FAILED
    val statusColor = when (transaction.status) {
        TransactionStatus.PAID, TransactionStatus.RECEIVED -> MintReady
        TransactionStatus.WAITING -> AmberPeach
        TransactionStatus.FAILED -> ErrorCoral
    }
    val isUnverified = transaction.verificationSource.contains("Unverified", ignoreCase = true)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Transaction details", style = MaterialTheme.typography.headlineSmall)
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isWaiting -> BronzeBadgeBg
                                isFailed -> ErrorBg
                                else -> MintPillBg
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isWaiting -> Icons.Filled.HourglassTop
                            isFailed -> Icons.Filled.Close
                            else -> Icons.Filled.CheckCircle
                        },
                        contentDescription = transaction.statusLabel,
                        tint = statusColor,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = formatSignedInr(transaction.amountPaise, transaction.isCredit),
                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = PlusJakartaSans)
                )
                Text(
                    text = "${transaction.counterpartyName} · ${transaction.statusLabel}",
                    style = MaterialTheme.typography.titleMedium.copy(color = statusColor)
                )

                if (isUnverified) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BronzeBadgeBg,
                        border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Check your bank statement. A message alone cannot prove payment.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                            )
                        }
                    }
                }

                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TxnDetailRow("Verification", transaction.verificationSource, if (isUnverified) AmberPeach else statusColor)
                        HorizontalDivider(color = HairlineBorder)
                        TxnDetailRow("Recipient", transaction.counterpartyUpi, mono = true)
                        HorizontalDivider(color = HairlineBorder)
                        TxnDetailRow("Reference", transaction.utrRef, mono = true)
                        HorizontalDivider(color = HairlineBorder)
                        TxnDetailRow("Route", transaction.channelLabel)
                        HorizontalDivider(color = HairlineBorder)
                        TxnDetailRow("When", transaction.dateBucket)
                        if (transaction.note.isNotBlank()) {
                            HorizontalDivider(color = HairlineBorder)
                            TxnDetailRow("Note", transaction.note)
                        }
                    }
                }

                if (matching) OutlinedButton(onClick = stopMatching) { Text("Stop SMS matching") }
                if (isWaiting && transaction.acceptsMessage) {
                    DarkBorderedCard(cornerRadius = 18.dp, backgroundColor = CardSurfaceInset) {
                        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            PulsingAmberDot(size = 9.dp)
                            Text(
                                text = "Do not pay again while waiting for bank confirmation.",
                                style = MaterialTheme.typography.bodySmall.copy(color = AmberPeach)
                            )
                        }
                    }
                    if (onBankSaidSuccess != null && onBankSaidFailed != null) {
                        DarkBorderedCard(cornerRadius = 16.dp, backgroundColor = CardSurface) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "BANK CALL OUTCOME",
                                    style = MaterialTheme.typography.labelSmall.copy(color = AmberPeach, letterSpacing = 0.9.sp)
                                )
                                Text(
                                    "Did the bank confirm this payment on the call?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onBankSaidSuccess(transaction) },
                                        modifier = Modifier.weight(1f).height(46.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberPeach, contentColor = TextOnAmber)
                                    ) {
                                        Text("SUCCESS", style = MaterialTheme.typography.labelMedium.copy(color = TextOnAmber, fontWeight = FontWeight.Bold))
                                    }
                                    OutlinedButton(
                                        onClick = { onBankSaidFailed(transaction) },
                                        modifier = Modifier.weight(1f).height(46.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.55f))
                                    ) {
                                        Text("FAILED", style = MaterialTheme.typography.labelMedium.copy(color = ErrorCoral, fontWeight = FontWeight.Bold))
                                    }
                                }
                                if (onLowBalance != null) {
                                    OutlinedButton(
                                        onClick = { onLowBalance(transaction) },
                                        modifier = Modifier.fillMaxWidth().height(44.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
                                    ) {
                                        Text("INSUFFICIENT BALANCE", style = MaterialTheme.typography.labelMedium.copy(color = AmberPeach, fontWeight = FontWeight.Bold))
                                    }
                                }
                                Text(
                                    "Self-reported entries stay marked unverified until you check your bank statement.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { onConfirmWaiting(transaction) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPeach, contentColor = TextOnAmber)
                    ) {
                        Text("How to share bank SMS", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber, fontWeight = FontWeight.Bold))
                    }
                    OutlinedButton(
                        onClick = { onPasteSmsClick(transaction) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Icon(Icons.Filled.Sms, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Paste bank SMS (unverified)", color = TextSecondary)
                    }
                    OutlinedButton(
                        onClick = { onCheckBalanceClick() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f))
                    ) {
                        Text("Check bank balance", color = ErrorCoral)
                    }
                } else {
                    Button(
                        onClick = onCheckBalanceClick,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberPeach, contentColor = TextOnAmber)
                    ) {
                        Text("Check bank balance", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

/** Screen 27: Payment Waiting */
@Composable
fun PaymentWaitingScreen(
    waitingTransactions: List<TransactionEntity>,
    onConfirmWaiting: (TransactionEntity) -> Unit,
    onPasteSmsClick: (TransactionEntity) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onCheckBalanceClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Payment waiting", style = MaterialTheme.typography.headlineSmall)
                }

                // Stitch 26: Prominent Coral Do Not Pay Again Bento banner
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(com.mousammohan.paymesh.ui.theme.BentoCoral)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(com.mousammohan.paymesh.ui.theme.BentoInk)
                        )
                        Text(
                            text = "DO NOT PAY AGAIN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = com.mousammohan.paymesh.ui.theme.BentoInk
                            )
                        )
                    }
                    Text(
                        text = "Check the result with your bank before making another payment.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.88f)
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (waitingTransactions.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Filled.CheckCircle,
                    title = "All clear",
                    subtitle = "No payments are waiting for bank confirmation."
                )
            }
        } else {
            items(waitingTransactions, key = { it.id }) { txn ->
                Box(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(vertical = 5.dp)) {
                    DarkBorderedCard(
                        cornerRadius = 22.dp,
                        backgroundColor = CardSurface,
                        borderColor = AmberPeach.copy(alpha = 0.4f),
                        onClick = { onTransactionClick(txn) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MonogramAvatar(initials = txn.initials, size = 42.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(txn.counterpartyName, style = MaterialTheme.typography.titleMedium)
                                    Text("${txn.verificationSource} · ${txn.channelLabel}", style = MaterialTheme.typography.bodySmall, color = AmberPeach)
                                }
                                Text(
                                    text = formatSignedInr(txn.amountPaise, false),
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans)
                                )
                            }
                            if (txn.acceptsMessage) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onConfirmWaiting(txn) },
                                    modifier = Modifier.weight(1f).height(44.dp).testTag("waiting_confirm_btn"),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberPeach, contentColor = TextOnAmber)
                                ) {
                                    Text("Share guide", style = MaterialTheme.typography.labelLarge.copy(color = TextOnAmber))
                                }
                                OutlinedButton(
                                    onClick = { onPasteSmsClick(txn) },
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Text("Paste SMS", style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
                OutlinedButton(
                    onClick = onCheckBalanceClick,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
                ) {
                    Text("Check bank balance to verify", color = AmberPeach)
                }
            }
        }
    }
}

@Composable
private fun TxnDetailRow(label: String, value: String, valueColor: Color = TextPrimary, mono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, letterSpacing = 0.8.sp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = if (mono) JetBrainsMono else PlusJakartaSans,
                color = valueColor
            )
        )
    }
}
