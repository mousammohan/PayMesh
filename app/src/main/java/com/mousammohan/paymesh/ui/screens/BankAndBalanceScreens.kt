package com.mousammohan.paymesh.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.model.BankAccountEntity
import com.mousammohan.paymesh.data.model.BankOption
import com.mousammohan.paymesh.data.model.SupportedIndianBanks
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBorder
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextOnAmber
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary

/** Screen 22: Bank Selection */
@Composable
fun BankSelectionScreen(
    carrier: String,
    onBankPicked: (BankOption, String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedSim by remember { mutableStateOf(carrier) }
    val filtered = remember(query) {
        if (query.isBlank()) SupportedIndianBanks
        else SupportedIndianBanks.filter {
            it.name.contains(query, ignoreCase = true) || it.code.contains(query, ignoreCase = true)
        }
    }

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Select bank", style = MaterialTheme.typography.headlineSmall)
                }

                // SIM slot picker
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Airtel", "Jio", "Vi", "BSNL").forEach { sim ->
                        val selected = selectedSim == sim
                        Surface(
                            onClick = { selectedSim = sim },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) BronzeBadgeBg else CardSurface,
                            border = BorderStroke(1.dp, if (selected) AmberPeach else HairlineBorder)
                        ) {
                            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.SimCard, contentDescription = null, tint = if (selected) AmberPeach else TextMuted, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(sim, style = MaterialTheme.typography.labelLarge.copy(color = if (selected) AmberPeach else TextSecondary))
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search bank name", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AmberPeach) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedBorderColor = AmberPeach,
                        unfocusedBorderColor = HairlineBorder,
                        cursorColor = AmberPeach
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        items(filtered, key = { it.code }) { bank ->
            Box(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(vertical = 4.dp)) {
                Surface(
                    onClick = { if (selectedSim.isNotBlank()) onBankPicked(bank, selectedSim) },
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        val badgeColors = listOf(
                            com.mousammohan.paymesh.ui.theme.AmberPeach,
                            com.mousammohan.paymesh.ui.theme.BentoSky,
                            com.mousammohan.paymesh.ui.theme.BentoLavender,
                            com.mousammohan.paymesh.ui.theme.BentoMint
                        )
                        val badgeBg = badgeColors[kotlin.math.abs(bank.code.hashCode()) % badgeColors.size]
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = bank.code.take(2).uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    color = com.mousammohan.paymesh.ui.theme.BentoInk
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bank.name, style = MaterialTheme.typography.titleSmall)
                            Text("Choose network · $selectedSim", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Text("Select →", style = MaterialTheme.typography.labelMedium.copy(color = AmberPeach))
                    }
                }
            }
        }
    }
}

/** Screen 23: Balance Check (clean automated progress, zero technical dialpad codes) */
@Composable
fun BalanceCheckScreen(
    activeAccount: BankAccountEntity?,
    onResultReady: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {


    val infinite = rememberInfiniteTransition(label = "balPulse")
    val scale by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "balScale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Box(modifier = Modifier.size(136.dp), contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(116.dp).scale(scale).clip(CircleShape).background(AmberPeach.copy(alpha = 0.2f)))
                Box(
                    modifier = Modifier.size(78.dp).clip(CircleShape).background(BronzeBadgeBg).border(1.5.dp, AmberPeach, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(34.dp))
                }
            }

            // Stitch 22: Solid Sky Bento Hero Card for Balance Check
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(com.mousammohan.paymesh.ui.theme.BentoSky)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(50), color = com.mousammohan.paymesh.ui.theme.BentoInk) {
                    Text(
                        text = "123PAY BALANCE CHECK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = com.mousammohan.paymesh.ui.theme.BentoCream
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = "Check real balance with your bank",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        color = com.mousammohan.paymesh.ui.theme.BentoInk
                    )
                )
                Text(
                    text = "PayMesh has no internet and never shows a fake balance. Call your bank’s 123PAY number and choose Balance / Mini Statement.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.82f)
                    )
                )
                Surface(shape = RoundedCornerShape(50), color = com.mousammohan.paymesh.ui.theme.BentoCream) {
                    Text(
                        text = (activeAccount?.shortChipLabel ?: "SELECT BANK").uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = com.mousammohan.paymesh.ui.theme.BentoInk
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            com.mousammohan.paymesh.ui.components.PayMeshCapsuleButton(label = "Call to check balance", onClick = onResultReady)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onCancelClick,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Text("Cancel", color = TextSecondary)
            }
        }
    }
}

/** Screen 24: Balance Result */
@Composable
fun BalanceResultScreen(
    activeAccount: BankAccountEntity?,
    onMiniStatementClick: () -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier
) {


    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(com.mousammohan.paymesh.ui.theme.BentoCream)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(shape = RoundedCornerShape(50), color = com.mousammohan.paymesh.ui.theme.BentoSky) {
                    Text(
                        text = "BANK VOICE RESPONSE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = com.mousammohan.paymesh.ui.theme.BentoInk
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Check the bank response",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        color = com.mousammohan.paymesh.ui.theme.BentoInk
                    )
                )
                Text(
                    text = "Only your bank can display or speak your real balance. The mini statement in PayMesh shows activity recorded on this device.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.78f)
                    )
                )
            }

            Button(
                onClick = onDoneClick,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("balance_result_done"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = AmberPeach, contentColor = TextOnAmber)
            ) {
                Text("Done", style = MaterialTheme.typography.titleMedium.copy(color = TextOnAmber, fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = onMiniStatementClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
            ) {
                Text("Open mini statement", color = AmberPeach)
            }
        }
    }
}
