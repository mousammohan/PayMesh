package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.model.BankAccountEntity
import com.mousammohan.paymesh.data.model.NotificationItem
import com.mousammohan.paymesh.data.model.NotificationKind
import com.mousammohan.paymesh.data.model.TransactionEntity
import com.mousammohan.paymesh.data.model.formatInrSplit
import com.mousammohan.paymesh.data.model.formatSignedInr
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.DotMatrixWeeklyChart
import com.mousammohan.paymesh.ui.components.PayMeshBackButton
import com.mousammohan.paymesh.ui.components.iosPressScale
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBorder
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.HairlineBorderStrong
import com.mousammohan.paymesh.ui.theme.InterFamily
import com.mousammohan.paymesh.ui.theme.JetBrainsMono
import com.mousammohan.paymesh.ui.theme.MintPillBg
import com.mousammohan.paymesh.ui.theme.MintPillBorder
import com.mousammohan.paymesh.ui.theme.MintReady
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary

/** Screen 10: Mini Statement — 1:1 reproduction of Stitch 10 design */
@Composable
fun MiniStatementScreen(
    activeAccount: BankAccountEntity?,
    transactions: List<TransactionEntity>,
    weeklyTotalPaise: Long,
    summary: com.mousammohan.paymesh.data.model.WeeklySpendingSummary,
    onTransactionClick: (TransactionEntity) -> Unit,
    onFullHistoryClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (wholeWeekly, decWeekly) = formatInrSplit(weeklyTotalPaise)
    val bankChip = activeAccount?.shortChipLabel ?: "Select bank"
    val bankEntries = transactions.take(5)
    val dotCounts = summary.dayDotCounts
    val dayLabels = remember { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Bar: Back circle | Mini Statement | HDFC •• 4821 pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        PayMeshBackButton(onClick = onBackClick, testTag = "mini_statement_back")
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Mini Statement",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                color = TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x8814100C),
                        border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = bankChip,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                color = TextPrimary.copy(alpha = 0.9f)
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Card 1: Recorded this week + 6-dot Mon–Sun DotMatrixWeeklyChart
                DarkBorderedCard(
                    cornerRadius = 28.dp,
                    backgroundColor = Color(0xCC110D0A),
                    borderColor = HairlineBorderStrong.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "Recorded this week",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = InterFamily,
                                        fontSize = 13.5.sp,
                                        color = TextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = wholeWeekly,
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 36.sp,
                                            letterSpacing = (-1.1).sp,
                                            color = TextPrimary
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = decWeekly,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 20.sp,
                                            color = TextMuted
                                        ),
                                        modifier = Modifier.padding(bottom = 4.dp, start = 1.dp),
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MintPillBg,
                                border = BorderStroke(1.dp, MintPillBorder)
                            ) {
                                Text(
                                    text = "Local",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = InterFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp,
                                        color = MintReady
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        DotMatrixWeeklyChart(
                            dayDotCounts = dotCounts,
                            peakDayIndex = summary.peakDayIndex,
                            dotSize = 7.5.dp,
                            dotSpacing = 5.dp,
                            maxDots = 6,
                            dayLabels = dayLabels,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                // Card 2: Latest PayMesh activity (clean inset rows, no avatars)
                DarkBorderedCard(
                    cornerRadius = 28.dp,
                    backgroundColor = Color(0xCC110D0A),
                    borderColor = HairlineBorderStrong.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = "Latest PayMesh activity",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.5.sp,
                                color = TextPrimary
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            bankEntries.forEach { txn ->
                                val interactionSource = remember { MutableInteractionSource() }
                                val subtext = if (txn.note.isNotBlank()) {
                                    "${txn.dateBucket} · ${txn.note}"
                                } else {
                                    "${txn.dateBucket} · ${txn.statusLabel}"
                                }
                                Surface(
                                    onClick = { onTransactionClick(txn) },
                                    interactionSource = interactionSource,
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xCC0A0705),
                                    border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .iosPressScale(interactionSource, 0.98f)
                                        .testTag("mini_entry_${txn.initials}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 18.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = txn.counterpartyName,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = PlusJakartaSans,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 15.sp,
                                                    color = TextPrimary
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = subtext,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = InterFamily,
                                                    fontSize = 12.5.sp,
                                                    color = TextSecondary.copy(alpha = 0.85f)
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = formatSignedInr(txn.amountPaise, txn.isCredit),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = PlusJakartaSans,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 16.sp,
                                                color = if (txn.isCredit) MintReady else TextPrimary
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Subtle link to view complete history
                        Surface(
                            onClick = onFullHistoryClick,
                            shape = RoundedCornerShape(50),
                            color = BronzeBadgeBg.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("mini_full_history_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "View full transaction history",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = PlusJakartaSans,
                                        color = AmberPeach,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Screen 11: Notifications */
@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onMarkAllRead: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PayMeshBackButton(onClick = onBackClick, testTag = "notifications_back")
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Notifications",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp
                        )
                    )
                }
                IconButton(onClick = onMarkAllRead, modifier = Modifier.testTag("mark_all_read_button")) {
                    Icon(Icons.Filled.DoneAll, contentDescription = "Mark all read", tint = AmberPeach)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(notifications, key = { it.id }) { item ->
            val icon = when (item.kind) {
                NotificationKind.CONFIRMED -> Icons.Filled.CheckCircle
                NotificationKind.WAITING -> Icons.Filled.HourglassTop
                NotificationKind.ROUTE -> Icons.Filled.SignalCellularAlt
                NotificationKind.SECURITY -> Icons.Filled.Shield
            }
            val tint = when (item.kind) {
                NotificationKind.CONFIRMED -> MintReady
                NotificationKind.WAITING -> AmberPeach
                NotificationKind.ROUTE -> AmberPeach
                NotificationKind.SECURITY -> MintReady
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(vertical = 5.dp)
            ) {
                DarkBorderedCard(
                    cornerRadius = 22.dp,
                    backgroundColor = CardSurface.copy(alpha = 0.88f),
                    borderColor = if (item.isUnread) AmberPeach.copy(alpha = 0.45f) else HairlineBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (tint == MintReady) MintPillBg else BronzeBadgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(item.timeLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(item.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

/** Screen 12: Quick Actions Hub */
@Composable
fun QuickActionsScreen(
    waitingCount: Int,
    onScanQr: () -> Unit,
    onPayPhone: () -> Unit,
    onChooseContact: () -> Unit,
    onCheckBalance: () -> Unit,
    onMiniStatement: () -> Unit,
    onMyQr: () -> Unit,
    onWaitingQueue: () -> Unit,
    onPasteSms: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val actions = listOf(
        QuickActionEntry("Scan QR", "Pay any shop code", Icons.Filled.QrCodeScanner, onScanQr),
        QuickActionEntry("Pay number", "Mobile +91 & amount", Icons.Filled.PhoneAndroid, onPayPhone),
        QuickActionEntry("Choose contact", "Pick saved payee", Icons.Filled.PersonOutline, onChooseContact),
        QuickActionEntry("Check balance", "Confirm with bank", Icons.Filled.AccountBalanceWallet, onCheckBalance),
        QuickActionEntry("Mini statement", "Last 5 transactions", Icons.Filled.ReceiptLong, onMiniStatement),
        QuickActionEntry("Enter UPI ID", "Pay by UPI ID", Icons.Filled.QrCode2, onMyQr),
        QuickActionEntry("Waiting queue", "$waitingCount pending now", Icons.Filled.HourglassTop, onWaitingQueue),
        QuickActionEntry("Paste bank SMS", "Manual unverified note", Icons.Filled.Sms, onPasteSms)
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PayMeshBackButton(onClick = onBackClick, testTag = "quick_actions_back")
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Quick actions",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp
                        )
                    )
                }

                actions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { entry ->
                            val interactionSource = remember { MutableInteractionSource() }
                            Surface(
                                onClick = entry.onClick,
                                interactionSource = interactionSource,
                                shape = RoundedCornerShape(24.dp),
                                color = CardSurface.copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .iosPressScale(interactionSource, 0.96f)
                                    .height(122.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(BronzeBadgeBg)
                                            .border(1.dp, BronzeBadgeBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(entry.icon, contentDescription = entry.title, tint = AmberPeach, modifier = Modifier.size(20.dp))
                                    }
                                    Column {
                                        Text(entry.title, style = MaterialTheme.typography.titleSmall.copy(fontFamily = PlusJakartaSans))
                                        Text(entry.subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp), color = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class QuickActionEntry(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)
