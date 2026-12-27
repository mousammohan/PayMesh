package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.AccountBalance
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.R
import com.mousammohan.paymesh.data.model.TransactionEntity
import com.mousammohan.paymesh.data.model.formatInrSplit
import com.mousammohan.paymesh.ui.components.BentoWeeklyBarChart
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.HeroBalanceCard
import com.mousammohan.paymesh.ui.components.OfflineModeBadge
import com.mousammohan.paymesh.ui.components.PayMeshLogoMark
import com.mousammohan.paymesh.ui.components.PulsingAmberDot
import com.mousammohan.paymesh.ui.components.iosPressScale
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BentoCoral
import com.mousammohan.paymesh.ui.theme.BentoCream
import com.mousammohan.paymesh.ui.theme.BentoInk
import com.mousammohan.paymesh.ui.theme.BentoLavender
import com.mousammohan.paymesh.ui.theme.BentoMint
import com.mousammohan.paymesh.ui.theme.BentoSky
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.InterFamily
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.viewmodel.PayMeshUiState

/** Screen 08 (route 9): PayMesh Dark-Canvas Color-Block Bento Home Dashboard (Stitch 1:1). */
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
    onReceiveClick: () -> Unit = {},
    onComingSoonClick: (String) -> Unit = {},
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Top Header Bar — borderless Bold Voice P + Title Case PayMesh + Offline pill + Help + Avatar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PayMeshLogoMark(size = 34.dp)
                        Text(
                            text = "PayMesh",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                letterSpacing = (-0.4).sp,
                                color = TextPrimary
                            ),
                            maxLines = 1
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OfflineModeBadge(label = "Offline")
                        Surface(
                            onClick = onHelpClick,
                            shape = CircleShape,
                            color = CardSurface,
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("home_help_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.HelpOutline,
                                    contentDescription = "Help",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        com.mousammohan.paymesh.ui.ProfileAvatar(36.dp, onProfileClick)
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // 2. Signature Peach→Amber Hero Bento Card (honest Recorded this week + Check balance pill)
                HeroBalanceCard(
                    bankShortLabel = bankLabel,
                    wholeAmount = wholeAmt,
                    decimalAmount = decAmt,
                    isMasked = state.settings.maskBalanceByDefault,
                    isRefreshing = state.isRefreshingBalance,
                    onAccountClick = onAccountSwitcherClick,
                    onRefreshClick = onRefreshClick
                )

                // 3. Four Quick Action Bento Tiles (Receive QR, Scan PayMesh QR, Call to Pay, Balance)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "Scan QR",
                        icon = Icons.Filled.QrCodeScanner,
                        isPrimary = true,
                        iconTint = BentoInk,
                        onClick = onScanQrClick,
                        testTag = "quick_action_scan_qr",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = "Receive",
                        icon = Icons.Filled.PersonOutline,
                        isPrimary = false,
                        iconTint = BentoSky,
                        onClick = onReceiveClick,
                        testTag = "quick_action_receive_qr",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = "Call to Pay",
                        icon = Icons.Filled.AccountBalance,
                        isPrimary = false,
                        iconTint = BentoMint,
                        onClick = onPayContactClick,
                        testTag = "quick_action_call_pay",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        label = "Mini",
                        icon = Icons.Outlined.ReceiptLong,
                        isPrimary = false,
                        iconTint = BentoLavender,
                        onClick = onMiniStatementClick,
                        testTag = "quick_action_mini",
                        modifier = Modifier.weight(1f)
                    )
                }

                // 3b. Coming Soon Rails (safely disabled while pending research / authorisation)
                DarkBorderedCard(cornerRadius = 22.dp, backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "PENDING RESEARCH",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                color = TextMuted
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ComingSoonChip("USSD *99#", { onComingSoonClick("coming_soon_ussd") }, Modifier.weight(1f))
                            ComingSoonChip("UPI ID", { onComingSoonClick("coming_soon_upi_id") }, Modifier.weight(1f))
                            ComingSoonChip("UPI QR", { onComingSoonClick("coming_soon_upi_qr") }, Modifier.weight(1f))
                        }
                    }
                }

                // 4. Asymmetric Bento Middle Grid: This Week Bar Chart | Sky Pay Contact + Coral Waiting Stack
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Tall Dark Card: This week + striped peak vertical bar chart
                    DarkBorderedCard(
                        modifier = Modifier
                            .weight(1.12f)
                            .fillMaxHeight()
                            .testTag("weekly_spending_card"),
                        cornerRadius = 24.dp,
                        onClick = onWeeklyAnalyticsClick
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "This week",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        color = TextPrimary
                                    )
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF1F1C19),
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Text(
                                        text = "${state.weeklySummary.txnCount} TXNS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp,
                                            color = TextMuted
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            BentoWeeklyBarChart(
                                dayValues = state.weeklySummary.dayTotalsPaise,
                                dayLabels = state.weeklySummary.dayLabels,
                                peakDayIndex = state.weeklySummary.peakDayIndex,
                                onAmberCard = false
                            )
                        }
                    }

                    // Right Column: Solid Sky Pay Contact + Solid Coral/Mint Waiting Status
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top Sky Bento Tile: Pay contact
                        val skyInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .iosPressScale(skyInteraction, 0.97f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(BentoSky)
                                .clickable(
                                    interactionSource = skyInteraction,
                                    indication = null,
                                    onClick = onPayContactClick
                                )
                                .padding(16.dp)
                                .testTag("pay_contact_bento_card")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "QUICK",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = BentoInk.copy(alpha = 0.72f)
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(BentoInk),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NorthEast,
                                            contentDescription = "Pay contact",
                                            tint = BentoCream,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.pay_contact_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = BentoInk
                                    ),
                                    maxLines = 1
                                )
                            }
                        }

                        // Bottom Coral/Mint Bento Tile: Waiting status
                        val waitInteraction = remember { MutableInteractionSource() }
                        val waitBg = if (waitingCount > 0) BentoCoral else BentoMint
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .iosPressScale(waitInteraction, 0.97f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(waitBg)
                                .clickable(
                                    interactionSource = waitInteraction,
                                    indication = null,
                                    onClick = onWaitingCardClick
                                )
                                .padding(16.dp)
                                .testTag("waiting_status_card")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (waitingCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(BentoInk)
                                        )
                                    } else {
                                        PulsingAmberDot(size = 8.dp)
                                    }
                                    Text(
                                        text = if (waitingCount > 0) "ALERT" else "STATUS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = BentoInk.copy(alpha = 0.72f)
                                        )
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (waitingCount > 0) "$waitingCount Waiting" else "All clear",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlusJakartaSans,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = BentoInk
                                        ),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (waitingCount > 0) "Do not pay again" else "Ready to pay",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = BentoInk.copy(alpha = 0.8f)
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // 5. Recent Payments header + stacked Cream (first item) / Dark rows matching Stitch 08
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent payments",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            letterSpacing = 0.sp,
                            color = AmberPeach
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onSeeAllHistoryClick)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("see_all_recent_payments")
                    )
                }

                if (state.recentPaidTransactions.isEmpty()) {
                    DarkBorderedCard(cornerRadius = 22.dp, backgroundColor = CardSurface) {
                        Text(
                            text = "No recent payments yet. Scan a QR to start.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.recentPaidTransactions.forEachIndexed { idx, txn ->
                            RecentPaymentRow(
                                transaction = txn,
                                highlightCream = idx == 0,
                                onClick = { onTransactionClick(txn) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComingSoonChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF1B1815),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.sp,
                    color = TextPrimary.copy(alpha = 0.8f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "COMING SOON",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    letterSpacing = 0.5.sp,
                    color = AmberPeach.copy(alpha = 0.85f)
                ),
                maxLines = 1
            )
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
            .iosPressScale(interactionSource, 0.95f)
            .height(80.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = if (isPrimary) AmberPeach else CardSurface,
        border = if (isPrimary) null else BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = InterFamily,
                    fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.sp,
                    color = if (isPrimary) BentoInk else TextPrimary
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
    highlightCream: Boolean,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val bg = if (highlightCream) BentoCream else CardSurface
    val primaryInk = if (highlightCream) BentoInk else TextPrimary
    val mutedInk = if (highlightCream) BentoInk.copy(alpha = 0.65f) else TextMuted
    val badgeBg = if (highlightCream) BentoInk else Color(0xFF241F1B)
    val badgeText = if (highlightCream) BentoCream else TextPrimary
    val statusColor = if (highlightCream) BentoInk else BentoMint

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
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = if (highlightCream) null else BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = transaction.initials.take(2).uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = badgeText
                    )
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.counterpartyName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = primaryInk
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = transaction.dateBucket,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        color = mutedInk
                    ),
                    maxLines = 1
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹${transaction.amountPaise / 100}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        fontFeatureSettings = "tnum",
                        color = primaryInk
                    ),
                    maxLines = 1
                )
                Text(
                    text = transaction.statusLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = statusColor
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
