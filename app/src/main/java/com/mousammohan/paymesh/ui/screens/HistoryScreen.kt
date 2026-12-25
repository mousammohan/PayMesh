package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.model.TransactionEntity
import com.mousammohan.paymesh.data.model.TransactionStatus
import com.mousammohan.paymesh.data.model.formatInr
import com.mousammohan.paymesh.data.model.formatSignedInr
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.DotMatrixWeeklyChart
import com.mousammohan.paymesh.ui.components.EmptyStatePanel
import com.mousammohan.paymesh.ui.components.MonogramAvatar
import com.mousammohan.paymesh.ui.components.PulsingAmberDot
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.CardSurfaceInset
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.MintReady
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary
import com.mousammohan.paymesh.ui.viewmodel.PayMeshUiState

enum class HistoryFilter(val label: String) {
    ALL("ALL"),
    PAID("PAID"),
    WAITING("WAITING"),
    FAILED("FAILED")
}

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

    // Group by calendar date instead of exact minute so same-day payments stay together.
    val grouped = remember(filteredTransactions) {
        filteredTransactions.groupBy { it.dateBucket.substringBefore(" · ").uppercase() }
    }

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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "HISTORY",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = "Payments recorded on this phone",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (state.waitingTransactions.isNotEmpty()) {
                        Surface(
                            onClick = { activeFilter = HistoryFilter.WAITING },
                            shape = RoundedCornerShape(50),
                            color = BronzeBadgeBg,
                            border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PulsingAmberDot(size = 7.dp)
                                Text(
                                    text = "${state.waitingTransactions.size} Waiting",
                                    style = MaterialTheme.typography.labelMedium.copy(color = AmberPeach)
                                )
                            }
                        }
                    }
                }

                // Interactive Weekly Dot-Matrix Card
                DarkBorderedCard(cornerRadius = 16.dp, backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        val selIdx = state.selectedHistoryDayIndex
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = if (selIdx != null) {
                                        "${state.weeklySummary.dayLabels[selIdx]} payments"
                                    } else {
                                        "This week"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatInr(
                                        if (selIdx != null) {
                                            state.weeklySummary.dayTotalsPaise[selIdx]
                                        } else {
                                            state.weeklySummary.totalPaise
                                        }
                                    ),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = PlusJakartaSans,
                                        color = TextPrimary
                                    )
                                )
                            }
                            if (selIdx != null) {
                                Surface(
                                    onClick = { onSelectDay(null) },
                                    shape = RoundedCornerShape(50),
                                    color = BronzeBadgeBg
                                ) {
                                    Text(
                                        text = "Show week",
                                        style = MaterialTheme.typography.labelSmall.copy(color = AmberPeach),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "${state.weeklySummary.txnCount} PAYMENTS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        DotMatrixWeeklyChart(
                            dayDotCounts = state.weeklySummary.dayDotCounts,
                            peakDayIndex = state.weeklySummary.peakDayIndex,
                            selectedDayIndex = selIdx,
                            dotSize = 7.dp,
                            dotSpacing = 5.dp,
                            onDayClick = { onSelectDay(it) }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            state.weeklySummary.dayLabels.forEachIndexed { idx, day ->
                                val isActive = idx == (selIdx ?: state.weeklySummary.peakDayIndex)
                                Text(
                                    text = day,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isActive) AmberPeach else TextMuted,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier.weight(1f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search name, UPI ID or UTR", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AmberPeach) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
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

                // Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HistoryFilter.entries) { filter ->
                        val selected = activeFilter == filter
                        Surface(
                            onClick = { activeFilter = filter },
                            shape = RoundedCornerShape(50),
                            color = if (selected) AmberPeach else CardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) AmberPeach else HairlineBorder
                            ),
                            modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) com.mousammohan.paymesh.ui.theme.TextOnAmber else TextSecondary
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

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
                        DarkBorderedCard(cornerRadius = 16.dp, backgroundColor = CardSurface) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                txns.forEach { txn ->
                                    val isWaiting = txn.status == TransactionStatus.WAITING
                                    Surface(
                                        onClick = { onTransactionClick(txn) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = CardSurfaceInset,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isWaiting) AmberPeach.copy(alpha = 0.4f) else HairlineBorder
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            MonogramAvatar(initials = txn.initials, size = 40.dp)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = txn.counterpartyName,
                                                    style = MaterialTheme.typography.titleSmall,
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
                                                            fontSize = 11.5.sp,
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
                                                        color = if (txn.isCredit) MintReady else TextPrimary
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
                                                                fontSize = 10.sp
                                                            ),
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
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
    }
}
