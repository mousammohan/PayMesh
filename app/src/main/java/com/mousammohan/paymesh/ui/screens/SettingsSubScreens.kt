package com.mousammohan.paymesh.ui.screens

import com.mousammohan.paymesh.telephony.IvrSpeedPreset
import com.mousammohan.paymesh.telephony.ToneDuration
import com.mousammohan.paymesh.domain.Rails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.PayMeshLogoMark
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.CardSurfaceElevated
import com.mousammohan.paymesh.ui.theme.CardSurfaceInset
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.MintReady
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextOnAmber
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary
import com.mousammohan.paymesh.ui.viewmodel.PayMeshUiState
import kotlin.math.roundToLong

/** Screen 29: Bank & network Settings */
@Composable
fun BankSimSettingsScreen(
    state: PayMeshUiState,
    onSelectAccount: (Long) -> Unit,
    onOpenBankSelection: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    inApp: Boolean = false, cadence: ToneDuration = ToneDuration.STANDARD,
    onTone: (ToneDuration) -> Unit = {}, enable: () -> Unit = {},
    autoAnswerEnabled: Boolean = false, autoFillEnabled: Boolean = false,
    onAutoAnswerChanged: (Boolean) -> Unit = {}, onAutoFillChanged: (Boolean) -> Unit = {},
    onOpenAppInfo: () -> Unit = {},
    ivrNumber: String = Rails.IVR_NUMBERS.first(),
    onIvrNumberChanged: (String) -> Unit = {},
    ivrSpeed: IvrSpeedPreset = IvrSpeedPreset.STANDARD,
    onIvrSpeedChanged: (IvrSpeedPreset) -> Unit = {}
) {
    SettingsSubScaffold(title = "Bank & network", onBackClick = onBackClick, modifier = modifier) {
        DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("In-App Call Mode", style = MaterialTheme.typography.titleMedium)
                Text(if (inApp) "Active" else "System Phone", color = AmberPeach)
                Text("Making PayMesh your default phone app changes how you handle all calls. You can switch back in Android Settings.",
                    style = MaterialTheme.typography.bodySmall)
                if (!inApp) {
                    OutlinedButton(onClick = enable) { Text("Enable In-App Call Mode") }
                    TextButton(onClick = onOpenAppInfo) {
                        Text("Blocked on sideload? Unlock in App Info")
                    }
                }
                else {
                    ToggleLine(Icons.Filled.Info, "Auto-answer bank callback",
                        "Single-use 90s window after Continue (covers legs up to 30s including after DTMF completes) while visible and unlocked. Caller ID is unverified.",
                        autoAnswerEnabled, onAutoAnswerChanged)
                    ToggleLine(Icons.Filled.SignalCellularAlt, "Auto-fill menu, mobile & amount",
                        "Sends menu 1, recipient mobile and whole-rupee amount, then stops before confirmation/PIN. Adjust speed below if your bank speaks faster or slower.",
                        autoFillEnabled, onAutoFillChanged)
                    Text("IVR WAIT SPEED", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IvrSpeedPreset.values().take(2).forEach { preset ->
                            androidx.compose.material3.FilterChip(
                                selected = ivrSpeed == preset,
                                onClick = { onIvrSpeedChanged(preset) },
                                label = { Text(preset.label) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IvrSpeedPreset.values().drop(2).forEach { preset ->
                            androidx.compose.material3.FilterChip(
                                selected = ivrSpeed == preset,
                                onClick = { onIvrSpeedChanged(preset) },
                                label = { Text(preset.label) }
                            )
                        }
                    }
                    Text("KEYPAD TONE DURATION", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToneDuration.values().forEach { tone ->
                            androidx.compose.material3.FilterChip(selected = cadence == tone,
                                onClick = { onTone(tone) }, label = { Text("${tone.millis} ms") })
                        }
                    }
                }
                HorizontalDivider(color = HairlineBorder)
                Text("123PAY SERVICE NUMBER", style = MaterialTheme.typography.labelSmall)
                Rails.IVR_NUMBERS.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { num ->
                            androidx.compose.material3.FilterChip(
                                selected = ivrNumber == num,
                                onClick = { onIvrNumberChanged(num) },
                                label = { Text(num) }
                            )
                        }
                    }
                }
                Text(
                    "Confirm your bank's 123PAY number before calling. Changing the number resets setup verification.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Text("Selected bank", style = MaterialTheme.typography.labelLarge, color = TextSecondary, modifier = Modifier.padding(start = 4.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.accounts.forEach { acc ->
                val selected = acc.id == state.selectedAccount?.id
                Surface(
                    onClick = { onSelectAccount(acc.id) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) CardSurfaceElevated else CardSurface,
                    border = BorderStroke(1.dp, if (selected) AmberPeach.copy(alpha = 0.65f) else HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${acc.bankName}", style = MaterialTheme.typography.titleSmall)
                            Text("${acc.simLabel}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        if (selected) Icon(Icons.Filled.Check, contentDescription = "Active", tint = MintReady, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onOpenBankSelection,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
        ) {
            Text("Change bank or network", color = AmberPeach)
        }

    }
}

/** Screen 30: Language & Alerts */
@Composable
fun LanguageAlertsScreen(
    state: PayMeshUiState,
    onPaymentAlertsChanged: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsSubScaffold(title = "Bank messages", onBackClick = onBackClick, modifier = modifier) {
        DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
            Column(Modifier.padding(16.dp)) {
                Text(state.settings.confirmationMode.title)
                Text(state.settings.confirmationMode.description)
                androidx.compose.material3.TextButton(onClick = { onPaymentAlertsChanged(true) }) {
                    Text("How to share a message")
                }
            }
        }
    }
}

/** Screen 31: Security & Privacy */
@Composable
fun SecurityPrivacyScreen(
    state: PayMeshUiState,
    onMaskBalanceChanged: (Boolean) -> Unit,
    onOfflineLimitChanged: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsSubScaffold(title = "Security & privacy", onBackClick = onBackClick, modifier = modifier) {
        // Stitch 30: Lavender Bento Security Shield Hero Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(com.mousammohan.paymesh.ui.theme.BentoLavender)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = RoundedCornerShape(50), color = com.mousammohan.paymesh.ui.theme.BentoInk) {
                Text(
                    text = "SECURITY GUARANTEES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = com.mousammohan.paymesh.ui.theme.BentoCream
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = "Your bank holds all money",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    color = com.mousammohan.paymesh.ui.theme.BentoInk
                )
            )
            Text(
                text = "No INTERNET permission · No PIN or OTP stored · No accessibility service · No auto SMS read · ₹4,999 safety cap.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.85f)
                )
            )
        }

        DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                ToggleLine(
                    icon = Icons.Filled.VisibilityOff,
                    title = "Mask weekly amount on Home",
                    subtitle = "Hide the main amount card",
                    checked = state.settings.maskBalanceByDefault,
                    onCheckedChange = onMaskBalanceChanged
                )

            }
        }

        DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Per-payment safety limit", style = MaterialTheme.typography.titleSmall)
                    Text("₹${state.settings.offlineTxnLimitRupees}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans, color = AmberPeach))
                }
                Slider(
                    value = state.settings.offlineTxnLimitRupees.coerceIn(500L, 4999L).toFloat(),
                    onValueChange = {
                        val snapped = ((it / 500f).roundToLong() * 500L).coerceIn(500L, 4999L)
                        onOfflineLimitChanged(if (it >= 4750f) 4999L else snapped)
                    },
                    valueRange = 500f..4999f,
                    colors = SliderDefaults.colors(
                        thumbColor = AmberPeach,
                        activeTrackColor = AmberPeach,
                        inactiveTrackColor = CardSurfaceElevated
                    )
                )
            }
        }

        OutlinedButton(
            onClick = onClearHistory,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, com.mousammohan.paymesh.ui.theme.BentoCoral.copy(alpha = 0.65f))
        ) {
            Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = com.mousammohan.paymesh.ui.theme.BentoCoral, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Clear payment history", color = com.mousammohan.paymesh.ui.theme.BentoCoral)
        }
    }
}

/** Screen 32: Help & About */
@Composable
fun HelpAboutScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsSubScaffold(title = "Help & about", onBackClick = onBackClick, modifier = modifier) {
        DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
            Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                PayMeshLogoMark(size = 52.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("PayMesh", style = MaterialTheme.typography.titleLarge.copy(fontFamily = PlusJakartaSans))
                    Text("Version v1.0 · Mobile signal UPI", style = MaterialTheme.typography.bodySmall, color = AmberPeach)
                    Text("Zero data · No internet permission", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }

        DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                FaqItem("Why is a payment stuck on Waiting?", "PayMesh cannot read a bank call result. Your bank may send a separate confirmation. Never pay again while waiting—check your balance first.")
                HorizontalDivider(color = HairlineBorder)
                FaqItem("Are pasted bank SMS messages verified?", "No. Messages you paste or share manually are always marked Unverified so you know to confirm directly with your bank.")
                HorizontalDivider(color = HairlineBorder)
                FaqItem("Does PayMesh store my UPI PIN?", "Never. You only enter your UPI PIN when your bank asks directly during confirmation.")
                HorizontalDivider(color = HairlineBorder)
                FaqItem("How do bank calls work?", "PayMesh starts a 123PAY voice call after you confirm, keeps the screen on Processing, turns speaker ON (≥70% volume), and sends menu/mobile/amount via DTMF. Tap \"Bank is asking for UPI PIN\" only when the bank prompts you. Never give your PIN to a caller.")
                HorizontalDivider(color = HairlineBorder)
                FaqItem("App not installed / package conflict when updating?", "If Android reports a signature conflict, the new APK was signed with a different key than your installed app. Do not blindly uninstall if you need local history. Note: Voice (com.mousammohan.paymesh) and No-SMS (com.mousammohan.paymesh.nosms) are separate packages.")
                HorizontalDivider(color = HairlineBorder)
                FaqItem("Android blocks Default Phone App on sideloaded APK?", "Open App Info → tap ⋮ (top right) → Allow restricted settings → confirm lock screen → return and open Default Apps → Phone app → PayMesh.")
                HorizontalDivider(color = HairlineBorder)
                FaqItem("Why is there no automatic Success/Failed?", "Android does not allow apps to hear bank call audio, and PayMesh does not auto-read SMS. Always verify the bank announcement or your bank statement before paying again.")
            }
        }
    }
}

@Composable
private fun SettingsSubScaffold(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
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
                    Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontFamily = PlusJakartaSans))
                }
                content()
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ToggleLine(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = AmberPeach, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextOnAmber,
                checkedTrackColor = AmberPeach,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = CardSurfaceElevated
            )
        )
    }
}

@Composable
private fun PrivacyBullet(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, contentDescription = null, tint = MintReady, modifier = Modifier.size(20.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun FaqItem(question: String, answer: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(16.dp))
            Text(question, style = MaterialTheme.typography.titleSmall)
        }
        Text(answer, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
