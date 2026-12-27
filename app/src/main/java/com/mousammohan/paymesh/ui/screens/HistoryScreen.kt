package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.model.TransactionEntity
import com.mousammohan.paymesh.data.model.TransactionStatus
import com.mousammohan.paymesh.data.model.formatInr
import com.mousammohan.paymesh.data.model.formatSignedInr
import com.mousammohan.paymesh.ui.components.BentoWeeklyBarChart
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.EmptyStatePanel
import com.mousammohan.paymesh.ui.components.MonogramAvatar
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BentoCoral
import com.mousammohan.paymesh.ui.theme.BentoCream
import com.mousammohan.paymesh.ui.theme.BentoInk
import com.mousammohan.paymesh.ui.theme.BentoMint
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.InterFamily
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary
import com.mousammohan.paymesh.ui.viewmodel.PayMeshUiState

enum class HistoryFilter(val label: String) {
    ALL("All"),
    PAID("Paid"),
    WAITING("Waiting"),
    FAILED("Failed")
}

/** Screen 24 (route 25): History & Weekly Analytics (Stitch Bento 1:1). */
@Composable
fun HistoryScreen(
    state: PayMeshUiState,
    initialFilter: HistoryFilter = HistoryFilter.ALL,
    onSelectDay: (Int?) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onRetryWaitingClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember(initialFilter) { mutableStateOf(initialFilter) }

    val filteredTransactions = remember(state.transactions, searchQuery, activeFilter, state.selectedHistoryDayIndex) {
        state.transactions.filter { txn ->
            val matchesFilter = when (activeFilter) {
                HistoryFilter.ALL -> true
                HistoryFilter.PAID -> txn.status == TransactionStatus.PAID
                HistoryFilter.WAITING -> txn.status == TransactionStatus.WAITING
                HistoryFilter.FAILED -> txn.status == TransactionStatus.FAILED
            }
            val matchesQuery = searchQuery.isBlank() ||
                txn.counterpartyName.contains(searchQuery, ignoreCase = true) ||
                txn.counterpartyUpi.contains(searchQuery, ignoreCase = true) ||
                txn.utrRef.contains(searchQuery, ignoreCase = true)
            val matchesDay = state.selectedHistoryDayIndex == null || txn.dayOfWeekIndex == state.selectedHistoryDayIndex
            matchesFilter && matchesQuery && matchesDay
        }
    }

    val grouped = remember(filteredTransactions) {
        filteredTransactions.groupBy { it.dateBucket.substringBefore(" · ").uppercase() }
    }
    val waitingTotalPaise = remember(state.waitingTransactions) {
        state.waitingTransactions.sumOf { it.amountPaise }
    }
    val activeIdx = state.selectedHistoryDayIndex ?: state.weeklySummary.peakDayIndex
    val peakAmountPaise = state.weeklySummary.dayTotalsPaise.getOrElse(activeIdx) { 0L }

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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "History",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            letterSpacing = (-0.7).sp,
                            color = TextPrimary
                        )
                    )
                    if (state.waitingTransactions.isNotEmpty()) {
                        Surface(
                            onClick = { activeFilter = HistoryFilter.WAITING },
                            shape = RoundedCornerShape(50),
                            color = BentoCoral
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(BentoInk)
                                )
                                Text(
                                    text = "${state.waitingTransactions.size} Waiting",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.sp,
                                        color = BentoInk
                                    )
                                )
                            }
                        }
                    }
                }

                // 1. Vivid Solid Amber Weekly Bar Chart Bento Card (black peak bar + floating pill)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(AmberPeach)
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Weekly Activity",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = BentoInk
                                )
                            )
                            if (state.selectedHistoryDayIndex != null) {
                                Surface(
                                    onClick = { onSelectDay(null) },
                                    shape = RoundedCornerShape(50),
                                    color = BentoInk
                                ) {
                                    Text(
                                        text = "SHOW WEEK",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            color = BentoCream
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = BentoInk
                                ) {
                                    Text(
                                        text = "LOCAL LOG",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            color = BentoCream
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        BentoWeeklyBarChart(
                            dayValues = state.weeklySummary.dayTotalsPaise,
                            dayLabels = state.weeklySummary.dayLabels,
                            peakDayIndex = state.weeklySummary.peakDayIndex,
                            selectedDayIndex = state.selectedHistoryDayIndex,
                            onAmberCard = true,
                            peakPillText = "₹${peakAmountPaise / 100}",
                            onDayClick = { onSelectDay(it) }
                        )
                    }
                }

                // 2. Warm Cream 3-Column Summary Stats Strip (Spent | Payments | Waiting)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(BentoCream)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SPENT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    color = BentoInk.copy(alpha = 0.6f)
                                )
                            )
                            Text(
                                text = formatInr(state.weeklySummary.totalPaise),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    fontFeatureSettings = "tnum",
                                    color = BentoInk
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PAYMENTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    color = BentoInk.copy(alpha = 0.6f)
                                )
                            )
                            Text(
                                text = "${state.weeklySummary.txnCount}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    fontFeatureSettings = "tnum",
                                    color = BentoInk
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WAITING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    color = BentoInk.copy(alpha = 0.6f)
                                )
                            )
                            Text(
                                text = formatInr(waitingTotalPaise),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    fontFeatureSettings = "tnum",
                                    color = BentoInk
                                )
                            )
                        }
                    }
                }

                // 3. Filter Pills (Stitch style: solid Cream active pill, dark bordered unselected)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HistoryFilter.entries) { filter ->
                        val selected = activeFilter == filter
                        Surface(
                            onClick = { activeFilter = filter },
                            shape = RoundedCornerShape(50),
                            color = if (selected) BentoCream else CardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) BentoCream else HairlineBorder
                            ),
                            modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.sp,
                                    color = if (selected) BentoInk else TextSecondary
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Compact Search Pill
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search name, UPI ID or UTR", color = TextMuted, fontSize = 13.5.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedBorderColor = AmberPeach,
                        unfocusedBorderColor = HairlineBorder,
                        cursorColor = AmberPeach
                    )
                )

                if (filteredTransactions.isEmpty()) {
                    EmptyStatePanel(
                        icon = Icons.Filled.ReceiptLong,
                        title = "No matching payments",
                        subtitle = "Try clearing your filter or search query"
                    )
                } else {
                    grouped.forEach { (bucket, txns) ->
                        Text(
                            text = bucket,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                letterSpacing = 0.9.sp
                            ),
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            txns.forEach { txn ->
                                val isWaiting = txn.status == TransactionStatus.WAITING
                                Surface(
                                    onClick = { onTransactionClick(txn) },
                                    shape = RoundedCornerShape(20.dp),
                                    color = CardSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isWaiting) AmberPeach.copy(alpha = 0.5f) else HairlineBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 13.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MonogramAvatar(initials = txn.initials, size = 40.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = txn.counterpartyName,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = PlusJakartaSans,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = TextPrimary
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                if (isWaiting) {
                                                    Icon(
                                                        Icons.Filled.HourglassTop,
                                                        contentDescription = null,
                                                        tint = AmberPeach,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "${txn.statusLabel} · ${txn.channelLabel}",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontSize = 12.sp,
                                                        color = if (isWaiting) AmberPeach else TextMuted
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = formatSignedInr(txn.amountPaise, txn.isCredit),
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = PlusJakartaSans,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum",
                                                    color = if (txn.isCredit) BentoMint else TextPrimary
                                                )
                                            )
                                            if (isWaiting) {
                                                Surface(
                                                    onClick = { onRetryWaitingClick(txn) },
                                                    shape = RoundedCornerShape(50),
                                                    color = BronzeBadgeBg
                                                ) {
                                                    Text(
                                                        text = "Review",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = AmberPeach,
                                                            fontSize = 10.sp,
                                                            letterSpacing = 0.sp
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = txn.statusLabel.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 9.5.sp,
                                                        letterSpacing = 0.6.sp,
                                                        color = if (txn.status == TransactionStatus.PAID) BentoMint else BentoCoral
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
            }
        }
    }
}
