package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.R
import com.mousammohan.paymesh.data.model.TransactionEntity
import com.mousammohan.paymesh.data.model.formatInr
import com.mousammohan.paymesh.data.model.formatInrSplit
import com.mousammohan.paymesh.data.model.formatSignedInr
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.DotMatrixWeeklyChart
import com.mousammohan.paymesh.ui.components.HeroBalanceCard
import com.mousammohan.paymesh.ui.components.MonogramAvatar
import com.mousammohan.paymesh.ui.components.OfflineModeBadge
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.mousammohan.paymesh.ui.components.PayMeshLogoMark
import com.mousammohan.paymesh.ui.components.PulsingAmberDot
import com.mousammohan.paymesh.ui.components.iosPressScale
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBorder
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.CardSurfaceInset
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.InterFamily
import com.mousammohan.paymesh.ui.theme.MintReady
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextOnAmber
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary
import com.mousammohan.paymesh.ui.viewmodel.PayMeshUiState

@Composable
fun HomeScreen(
    state: PayMeshUiState,
    onAccountSwitcherClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onScanQrClick: () -> Unit,
    onPayContactClick: () -> Unit,
    onBalanceClick: () -> Unit,
    onMiniStatementClick: () -> Unit,
    onWeeklyAnalyticsClick: () -> Unit,
    onWaitingCardClick: () -> Unit,
    onSeeAllHistoryClick: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onProfileClick: () -> Unit,
    onHelpClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeAccount = state.selectedAccount
    val (wholeAmt, decAmt) = formatInrSplit(state.weeklySummary.totalPaise)
    val bankLabel = activeAccount?.shortChipLabel ?: "Select bank"
    val waitingCount = state.waitingTransactions.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PayMeshLogoMark(size = 38.dp)
                        Text(
                            text = "PayMesh",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                letterSpacing = (-0.3).sp,
                                color = TextPrimary
                            ),
                            maxLines = 1
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OfflineModeBadge(label = "OFFLINE")
                        androidx.compose.material3.IconButton(
                            onClick = onHelpClick,
                            modifier = Modifier.size(38.dp).testTag("home_help_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HelpOutline,
                                contentDescription = "Help",
                                tint = AmberPeach,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        com.mousammohan.paymesh.ui.ProfileAvatar(38.dp, onProfileClick)
                    }
                }

                // 2. Hero Mesh Gradient Balance Card
                HeroBalanceCard(
                    bankShortLabel = bankLabel,
                    wholeAmount = wholeAmt,
                    decimalAmount = decAmt,
                    isMasked = state.settings.maskBalanceByDefault,
                    isRefreshing = state.isRefreshingBalance,
                    onAccountClick = onAccountSwitcherClick,
                    onRefreshClick = onRefreshClick
                )

                // 3. Section Header + Four Quick Action Tiles
                Text(
                    text = "QUICK ACTIONS",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, letterSpacing = 1.0.sp),
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = stringResource(R.string.action_scan_qr),
                        icon = Icons.Filled.QrCodeScanner,
                        isPrimary = true,
                        iconTint = TextOnAmber,
                        onClick = onScanQrClick,
                        testTag = "quick_action_scan_qr",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = stringResource(R.string.action_contact),
                        icon = Icons.Filled.PersonOutline,
                        isPrimary = false,
                        iconTint = AmberPeach,
                        onClick = onPayContactClick,
                        testTag = "quick_action_contact",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = stringResource(R.string.action_balance),
                        icon = Icons.Filled.AccountBalanceWallet,
                        isPrimary = false,
                        iconTint = AmberPeach,
                        onClick = onBalanceClick,
                        testTag = "quick_action_balance",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = stringResource(R.string.action_mini),
                        icon = Icons.Outlined.ReceiptLong,
                        isPrimary = false,
                        iconTint = TextPrimary,
                        onClick = onMiniStatementClick,
                        testTag = "quick_action_mini",
                        modifier = Modifier.weight(1f)
                    )
                }

                // 4. Bento Middle Grid: This Week Dot-Matrix | Pay Contact + Waiting Stack
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Tall Card: This week
                    DarkBorderedCard(
                        modifier = Modifier
                            .weight(1.02f)
                            .fillMaxHeight()
                            .testTag("weekly_spending_card"),
                        cornerRadius = 26.dp,
                        onClick = onWeeklyAnalyticsClick
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "THIS WEEK",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextMuted,
                                        letterSpacing = 0.9.sp
                                    )
                                )
                                Icon(
                                    imageVector = Icons.Filled.NorthEast,
                                    contentDescription = "Open weekly spending",
                                    tint = AmberPeach,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            DotMatrixWeeklyChart(
                                dayDotCounts = state.weeklySummary.dayDotCounts,
                                peakDayIndex = state.weeklySummary.peakDayIndex,
                                dotSize = 6.dp,
                                dotSpacing = 4.5.dp,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = if (state.settings.maskBalanceByDefault) "••••" else formatInr(state.weeklySummary.totalPaise),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = TextPrimary
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = "${state.weeklySummary.txnCount} PAYMENTS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = InterFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp,
                                        letterSpacing = 0.5.sp,
                                        color = TextMuted
                                    ),
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                        }
                    }

                    // Right Column: Stacked Pay Contact + Waiting Status
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DarkBorderedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("pay_contact_bento_card"),
                            cornerRadius = 24.dp,
                            onClick = onPayContactClick
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.pay_contact_title),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.5.sp,
                                            color = TextPrimary
                                        ),
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = stringResource(R.string.pay_contact_subtitle),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = TextMuted,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(BronzeBadgeBg)
                                        .border(1.dp, BronzeBadgeBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Pay contact",
                                        tint = AmberPeach,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        DarkBorderedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("waiting_status_card"),
                            cornerRadius = 24.dp,
                            onClick = onWaitingCardClick
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (waitingCount > 0) "$waitingCount Waiting" else "All clear",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.5.sp,
                                            color = TextPrimary
                                        ),
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (waitingCount > 0) {
                                            stringResource(R.string.check_status_label)
                                        } else {
                                            "Quick actions"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (waitingCount > 0) AmberPeach else MintReady,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (waitingCount > 0) {
                                    PulsingAmberDot(size = 9.dp)
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(MintReady)
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Recent Payments Container Card
                DarkBorderedCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 26.dp,
                    backgroundColor = CardSurface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RECENT PAYMENTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp,
                                    color = TextMuted
                                )
                            )
                            Text(
                                text = "SEE ALL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = AmberPeach,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.7.sp
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onSeeAllHistoryClick)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("see_all_recent_payments")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (state.recentPaidTransactions.isEmpty()) {
                            Text(
                                text = "No recent payments yet. Scan a QR to start.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                state.recentPaidTransactions.forEach { txn ->
                                    RecentPaymentRow(
                                        transaction = txn,
                                        onClick = { onTransactionClick(txn) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    isPrimary: Boolean,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = modifier
            .iosPressScale(interactionSource, 0.96f)
            .height(96.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (isPrimary) AmberPeach.copy(alpha = 0.4f) else HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isPrimary) AmberPeach else BronzeBadgeBg)
                    .border(
                        width = if (isPrimary) 0.dp else 1.dp,
                        color = if (isPrimary) Color.Transparent else BronzeBadgeBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = TextPrimary.copy(alpha = 0.9f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentPaymentRow(
    transaction: TransactionEntity,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .iosPressScale(interactionSource, 0.98f)
            .testTag("recent_txn_${transaction.initials}"),
        shape = RoundedCornerShape(18.dp),
        color = CardSurfaceInset.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MonogramAvatar(initials = transaction.initials, size = 40.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.counterpartyName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        color = TextPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${transaction.dateBucket} · ${transaction.statusLabel}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFamily,
                        fontSize = 12.5.sp,
                        color = TextMuted
                    ),
                    maxLines = 1
                )
            }
            Text(
                text = formatSignedInr(transaction.amountPaise, transaction.isCredit),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp,
                    color = if (transaction.isCredit) MintReady else TextPrimary
                ),
                maxLines = 1
            )
        }
    }
}
