package com.mousammohan.paymesh.ui.screens

import com.mousammohan.paymesh.telephony.CallControls
import com.mousammohan.paymesh.telephony.CallUiState

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.model.BankAccountEntity
import com.mousammohan.paymesh.telephony.PaymentCallProgress
import com.mousammohan.paymesh.data.model.ConfirmationMode
import com.mousammohan.paymesh.data.model.PaySource
import com.mousammohan.paymesh.data.model.PendingPaymentDraft
import com.mousammohan.paymesh.data.model.TransactionEntity
import com.mousammohan.paymesh.data.model.computeInitials
import com.mousammohan.paymesh.data.model.formatInr
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.MonogramAvatar
import com.mousammohan.paymesh.ui.components.PayMeshBackButton
import com.mousammohan.paymesh.ui.components.PayMeshCapsuleButton
import com.mousammohan.paymesh.ui.components.PayMeshOutlinedPillButton
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.AmberPeachBright
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.CardSurfaceInset
import com.mousammohan.paymesh.ui.theme.ErrorBg
import com.mousammohan.paymesh.ui.theme.ErrorCoral
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.HeroBurntAmber
import com.mousammohan.paymesh.ui.theme.HeroCopperGlow
import com.mousammohan.paymesh.ui.theme.JetBrainsMono
import com.mousammohan.paymesh.ui.theme.MintPillBg
import com.mousammohan.paymesh.ui.theme.MintPillBorder
import com.mousammohan.paymesh.ui.theme.MintReady
import com.mousammohan.paymesh.ui.theme.ObsidianBg
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary

/** Screen 14: After Scan (Payee verified + amount + wrapping rupee chips + sticky Continue) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AfterScanScreen(
    draft: PendingPaymentDraft,
    activeAccount: BankAccountEntity?,
    offlineLimitRupees: Long,
    onContinue: (PendingPaymentDraft) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCheckBalanceClick: (() -> Unit)? = null
) {
    val qrMobile = remember(draft.qr?.vpa) { draft.qr?.extractedMobile() }
    val isLetterVpa = draft.qr != null && qrMobile == null
    var recipient by remember(draft.payeePhone, qrMobile) {
        mutableStateOf(draft.payeePhone.ifBlank { qrMobile.orEmpty() })
    }
    var amountText by remember(draft.amountRupees) {
        mutableStateOf(draft.fixedPaise?.let { java.math.BigDecimal.valueOf(it, 2).stripTrailingZeros().toPlainString() } ?: draft.amountRupees.takeIf { it > 0 }?.toString().orEmpty())
    }
    var note by remember(draft.note) { mutableStateOf(draft.note) }
    var warning by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PayMeshBackButton(onClick = onBackClick, testTag = "after_scan_back")
                Spacer(modifier = Modifier.width(12.dp))
                Text("Pay merchant", style = MaterialTheme.typography.titleLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold))
            }

            // Payee card
            DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonogramAvatar(initials = computeInitials(draft.payeeName), size = 48.dp, filledAmber = true)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(draft.payeeName.ifEmpty { "Merchant" }, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = draft.payeeUpi,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, color = AmberPeach)
                        )
                    }
                }
            }

            if (qrMobile != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BronzeBadgeBg,
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(18.dp))
                        Text(
                            "Mobile number read from QR. Always check the recipient name spoken by your bank on the 123PAY call before entering your PIN.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                        )
                    }
                }
            } else if (isLetterVpa) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurfaceInset,
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(18.dp))
                        Text(
                            "This QR uses a letter UPI ID (${draft.payeeUpi}). 123PAY voice calls need a 10-digit mobile number. Enter the shop’s UPI-linked mobile number below or use Pay contact.",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                        )
                    }
                }
            } else {
                Text(
                    "Bank calls require the recipient’s UPI-linked mobile number. Verify it with the recipient before continuing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            if (draft.fixedPaise != null && draft.fixedPaise % 100L != 0L) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorBg,
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "This QR asks for an amount with paise. 123PAY supports whole rupees only — ask the merchant for a whole-rupee amount or another payment method.",
                        style = MaterialTheme.typography.bodySmall.copy(color = ErrorCoral),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            OutlinedTextField(
                value = recipient,
                onValueChange = { recipient = it.take(32); warning = null },
                label = { Text("Recipient mobile number") },
                prefix = {
                    Text("+91 ", style = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono, color = AmberPeach))
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("after_scan_mobile_input")
            )
            Text(
                "FIRST TIME? TEST ₹1–₹10 · MAX CAP ₹4,999",
                style = MaterialTheme.typography.labelSmall.copy(color = AmberPeachBright, letterSpacing = 0.7.sp)
            )
            if (onCheckBalanceClick != null) {
                Surface(
                    onClick = onCheckBalanceClick,
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LOW BALANCE? CHECK FIRST", style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary))
                            Text(
                                "If balance is low, the bank call declines before debiting.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("CHECK", style = MaterialTheme.typography.labelSmall.copy(color = AmberPeach))
                    }
                }
            }
            // Amount card
            DarkBorderedCard(cornerRadius = 26.dp, backgroundColor = CardSurface) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(if (draft.fixedPaise == null) "Amount in whole rupees" else "Amount from QR", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("₹", style = MaterialTheme.typography.displayLarge.copy(color = AmberPeach, fontSize = 38.sp))
                        Spacer(modifier = Modifier.width(6.dp))
                        BasicTextField(
                            readOnly = draft.fixedPaise != null,
                            value = amountText,
                            onValueChange = { raw ->
                                amountText = raw.filter(Char::isDigit).take(6)
                                warning = null
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp, color = TextPrimary),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            cursorBrush = SolidColor(AmberPeach),
                            decorationBox = { inner ->
                                if (amountText.isEmpty()) {
                                    Text("0", style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp, color = TextMuted.copy(alpha = 0.4f)))
                                }
                                inner()
                            },
                            modifier = Modifier.testTag("after_scan_amount_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    if (draft.fixedPaise == null) FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(50L, 100L, 200L, 500L, 1000L).forEach { chip ->
                            val selected = amountText == chip.toString()
                            Surface(
                                onClick = {
                                    amountText = chip.toString()
                                    warning = null
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) BronzeBadgeBg else CardSurfaceInset,
                                border = BorderStroke(1.dp, if (selected) AmberPeach else HairlineBorder)
                            ) {
                                Text(
                                    text = "₹$chip",
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (selected) AmberPeach else TextSecondary),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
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

            if (warning != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorBg,
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f))
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(18.dp))
                        Text(warning!!, style = MaterialTheme.typography.bodySmall.copy(color = ErrorCoral))
                    }
                }
            }
        }

        // Sticky bottom Continue CTA
        Surface(
            color = ObsidianBg.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                PayMeshCapsuleButton(
                    label = "Continue",
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        val mobile = com.mousammohan.paymesh.domain.Rails.normaliseIndianMobile(recipient)
                        when {
                            mobile == null -> warning = "Enter the verified mobile number."
                            draft.fixedPaise != null && draft.fixedPaise % 100L != 0L -> warning = "Calls require whole rupees. Ask the merchant for another method."
                            draft.fixedPaise != null && draft.fixedPaise > offlineLimitRupees * 100 -> warning = "Above the ₹$offlineLimitRupees payment limit."
                            draft.fixedPaise == null && amt !in 1..offlineLimitRupees -> warning = "Enter ₹1 to ₹$offlineLimitRupees."
                            else -> onContinue(draft.copy(payeePhone = mobile, amountRupees = amt, note = note.trim(), source = PaySource.QR))
                        }
                    },
                    modifier = Modifier.widthIn(max = 540.dp),
                    testTag = "after_scan_continue_button"
                )
            }
        }
    }
}

/** Screens 15 & 20: Confirm Payment / Confirm Contact Payment (no dialpad codes, no in-app PIN) */
@Composable
fun ConfirmPaymentScreen(
    draft: PendingPaymentDraft,
    activeAccount: BankAccountEntity?,
    confirmationMode: ConfirmationMode,
    onSwitchBankClick: () -> Unit,
    routeLabel: String,
    options: @Composable () -> Unit,
    onConfirmAndCall: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onCheckBalanceClick: (() -> Unit)? = null
) {
    val isContact = draft.source != PaySource.QR

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp).weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PayMeshBackButton(onClick = onBackClick, testTag = "confirm_pay_back")
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isContact) "Confirm contact payment" else "Confirm payment",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold)
                )
            }

            // Big centered review card
            DarkBorderedCard(cornerRadius = 28.dp, backgroundColor = CardSurface) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MonogramAvatar(initials = computeInitials(draft.payeeName.ifEmpty { draft.payeePhone }), size = 56.dp, filledAmber = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(draft.payeeName.ifEmpty { draft.payeePhone }, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (draft.payeePhone.isNotBlank()) "+91 ${draft.payeePhone}" else draft.payeeUpi,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, color = AmberPeach)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = formatInr(draft.fixedPaise ?: draft.amountRupees * 100L),
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = PlusJakartaSans, fontSize = 44.sp)
                    )
                    if (draft.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Note: ${draft.note}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            // Paying account selector
            Surface(
                onClick = onSwitchBankClick,
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeAccount?.shortChipLabel ?: "Select bank", style = MaterialTheme.typography.titleSmall)
                        Text(routeLabel, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Switch bank", tint = TextSecondary)
                }
            }

            // Bank PIN safety assurance (never asks/stores PIN inside app)
            DarkBorderedCard(cornerRadius = 20.dp, backgroundColor = CardSurfaceInset) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = MintReady, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = "Enter UPI PIN only with your bank",
                            style = MaterialTheme.typography.titleSmall.copy(color = MintReady)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Check the recipient and amount with the bank. Only enter or confirm a PIN in a trusted bank session you started. Never give it to a caller.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (onCheckBalanceClick != null) {
                PayMeshOutlinedPillButton(
                    label = "CHECK BANK BALANCE FIRST",
                    onClick = onCheckBalanceClick,
                    textColor = AmberPeach,
                    borderColor = AmberPeach.copy(alpha = 0.45f),
                    height = 46.dp
                )
            }
            options()
            PayMeshCapsuleButton(
                label = "Continue",
                onClick = onConfirmAndCall,
                testTag = "confirm_pay_auto_call_button"
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}


@Composable
fun PayingPopupScreen(
    statusText: String, guidance: String,
    record: com.mousammohan.paymesh.domain.PaymentIntent?,
    canReview: Boolean, matching: Boolean, stopMatching: () -> Unit,
    onWaiting: () -> Unit, onPaste: () -> Unit,
    progress: PaymentCallProgress? = null, toggleHelp: () -> Unit = {},
    callState: CallUiState? = null, onContinueWaiting: (() -> Unit)? = null,
    waitingForCall: Boolean = false, cancelAnswer: () -> Unit = {},
    onBankSaidSuccess: (() -> Unit)? = null,
    onBankSaidFailed: (() -> Unit)? = null,
    onLowBalance: (() -> Unit)? = null,
    onKeepWaiting: (() -> Unit)? = null
) {
    val assist by com.mousammohan.paymesh.telephony.PaymentCallAssist.state.collectAsState()
    var showKeypad by remember(callState?.id) { mutableStateOf(false) }

    // Backend inbuilt dialer + Processing-only frontend (generic keypad only on explicit tap).
    if (callState != null && callState.live) {
        val ringing = callState.phase == com.mousammohan.paymesh.telephony.VoicePhase.RINGING
        val active = callState.phase == com.mousammohan.paymesh.telephony.VoicePhase.ACTIVE
        val held = callState.phase == com.mousammohan.paymesh.telephony.VoicePhase.HELD
        val controller = com.mousammohan.paymesh.telephony.InAppCallController
        val assisted = assist.id == callState.id && !callState.incoming && active

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            com.mousammohan.paymesh.ui.components.PayMeshProcessingOrb(size = 108.dp)

            Text(
                text = when {
                    ringing -> if (callState.autoAnswered) "CALLBACK CONNECTED" else "INCOMING CALL"
                    held -> "CALL ON HOLD"
                    showKeypad -> "KEYPAD"
                    else -> "PROCESSING"
                },
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlusJakartaSans,
                    letterSpacing = (-0.2).sp
                ),
                textAlign = TextAlign.Center
            )

            Text(
                text = when {
                    ringing -> "Caller ID is unverified. Answer only if you started this bank payment."
                    callState.autoAnswered -> com.mousammohan.paymesh.telephony.AUTO_NOTICE
                    assisted && assist.status.isNotBlank() -> assist.status
                    active && showKeypad -> "Digits go directly to the bank call only. Never shown, counted, stored, or logged."
                    active -> "Listen carefully to the bank voice and confirm the recipient name and amount before approving."
                    else -> "Calling your bank via 123PAY. Keep this screen open."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (ringing || callState.autoAnswered) AmberPeach else TextSecondary,
                textAlign = TextAlign.Center
            )

            // Compact speaker/volume indicator during active payment call
            if (active) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (callState.speaker && !callState.muted) MintPillBg else BronzeBadgeBg,
                    border = BorderStroke(1.dp, if (callState.speaker && !callState.muted) MintPillBorder else AmberPeach.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = buildString {
                            append(if (callState.speaker) "Speaker ON" else "Speaker OFF")
                            append(" · ")
                            append(if (callState.muted) "Muted" else "Mic unmuted")
                            if (callState.volumePercent > 0) append(" · Vol ${callState.volumePercent}%")
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (callState.speaker && !callState.muted) MintReady else AmberPeach
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            if (record != null) DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(record.amount.display(), style = MaterialTheme.typography.headlineSmall.copy(fontFamily = PlusJakartaSans, color = AmberPeach))
                        Text(record.reference, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, color = TextMuted))
                    }
                    Text(record.payeeName.ifBlank { record.payee }, style = MaterialTheme.typography.titleSmall)
                    if (record.payeeName.isNotBlank()) Text(record.payee, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, color = TextSecondary))
                }
            }

            // Dual-SIM inline line selection (never stall silently)
            if (callState.accountLabels.isNotEmpty()) {
                Text("Select your bank-registered SIM line", color = AmberPeach, style = MaterialTheme.typography.labelLarge)
                callState.accountLabels.forEachIndexed { index, label ->
                    PayMeshOutlinedPillButton(label = label, onClick = { controller.chooseLine(callState, index) }, height = 48.dp)
                }
            }

            // Auto-DTMF live controls (stop before confirmation/PIN)
            if (assisted && !showKeypad) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (assist.filling && assist.canSkip) {
                        androidx.compose.material3.AssistChip(
                            onClick = { com.mousammohan.paymesh.telephony.PaymentCallAssist.skip(callState.id) },
                            label = { Text("Send Next") }
                        )
                    }
                    if (assist.filling) {
                        androidx.compose.material3.AssistChip(
                            onClick = { com.mousammohan.paymesh.telephony.PaymentCallAssist.stop() },
                            label = { Text("Stop Auto-Fill") }
                        )
                    }
                }
            }

            if (ringing) {
                PayMeshCapsuleButton(label = "Continue to answer", onClick = { controller.act(callState.id, "answer") })
                PayMeshOutlinedPillButton(label = "Decline", onClick = { controller.act(callState.id, "decline") }, textColor = ErrorCoral, borderColor = ErrorCoral.copy(alpha = 0.5f))
            } else if (held) {
                PayMeshCapsuleButton(label = "Resume call", onClick = { controller.act(callState.id, "resume") })
            } else if (active) {
                // Step 10: Reveal generic keypad smoothly ONLY when user taps this explicit button
                AnimatedContent(
                    targetState = showKeypad,
                    transitionSpec = {
                        (fadeIn(tween(200, easing = com.mousammohan.paymesh.ui.components.PayMeshMotion.EaseOut)) +
                            scaleIn(tween(220, easing = com.mousammohan.paymesh.ui.components.PayMeshMotion.EaseOut), initialScale = 0.96f)) togetherWith
                            fadeOut(tween(150, easing = com.mousammohan.paymesh.ui.components.PayMeshMotion.EaseOut))
                    },
                    label = "processingToKeypad"
                ) { keypadOpen ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (!keypadOpen) {
                            PayMeshCapsuleButton(
                                label = "BANK IS ASKING FOR UPI PIN",
                                onClick = {
                                    com.mousammohan.paymesh.telephony.PaymentCallAssist.stop()
                                    showKeypad = true
                                },
                                testTag = "open_generic_keypad_button"
                            )
                            if (!callState.speaker || callState.muted) {
                                PayMeshOutlinedPillButton(
                                    label = "SPEAKER ON & RAISE VOLUME",
                                    onClick = { controller.ensureSpeakerAndVolume(callState.id) },
                                    height = 46.dp
                                )
                            }
                        } else {
                            // Generic 0-9 * # keypad — zero display, zero dots, zero count, zero logging/storage.
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf("123", "456", "789", "*0#").forEach { row ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        row.forEach { key ->
                                            androidx.compose.material3.FilledTonalButton(
                                                onClick = { controller.tap(callState.id, key) },
                                                enabled = !callState.toneBusy && !assist.filling,
                                                modifier = Modifier.weight(1f).height(58.dp),
                                                shape = RoundedCornerShape(14.dp),
                                                colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                                                    containerColor = com.mousammohan.paymesh.ui.theme.CardSurfaceElevated,
                                                    contentColor = AmberPeach
                                                )
                                            ) {
                                                Text(key.toString(), style = MaterialTheme.typography.headlineSmall.copy(fontFamily = PlusJakartaSans))
                                            }
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                androidx.compose.material3.AssistChip(
                                    enabled = !callState.toneBusy,
                                    onClick = { com.mousammohan.paymesh.telephony.PaymentCallAssist.run(callState.id, null, menuOnly = true) },
                                    label = { Text("SEND 1") }
                                )
                                androidx.compose.material3.AssistChip(
                                    enabled = !callState.toneBusy,
                                    onClick = { com.mousammohan.paymesh.telephony.PaymentCallAssist.run(callState.id, true) },
                                    label = { Text("SEND MOBILE") }
                                )
                                androidx.compose.material3.AssistChip(
                                    enabled = !callState.toneBusy,
                                    onClick = { com.mousammohan.paymesh.telephony.PaymentCallAssist.run(callState.id, false) },
                                    label = { Text("SEND AMOUNT") }
                                )
                            }
                            PayMeshOutlinedPillButton(label = "HIDE KEYPAD", onClick = { showKeypad = false }, height = 46.dp)
                        }
                    }
                }
                PayMeshOutlinedPillButton(
                    label = "END CALL",
                    onClick = { controller.act(callState.id, "end") },
                    textColor = ErrorCoral,
                    borderColor = ErrorCoral.copy(alpha = 0.5f),
                    height = 48.dp
                )
            } else {
                // Dialing
                PayMeshOutlinedPillButton(
                    label = "Cancel call",
                    onClick = { controller.act(callState.id, "end") },
                    textColor = ErrorCoral,
                    borderColor = ErrorCoral.copy(alpha = 0.5f),
                    height = 48.dp
                )
            }
        }
        return
    }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
    ) {
        Box(Modifier.size(100.dp), contentAlignment = Alignment.Center) {
            if (!canReview || progress == PaymentCallProgress.STARTING) androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.fillMaxSize(), color = AmberPeach,
                strokeWidth = 4.dp, trackColor = BronzeBadgeBg
            )
            com.mousammohan.paymesh.ui.components.PayMeshLogoMark(size = 56.dp)
        }
        Text(statusText, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        Text(guidance, color = TextSecondary, textAlign = TextAlign.Center)
        if (record != null) DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(record.amount.display(), style = MaterialTheme.typography.displayMedium)
                Text(record.payeeName.ifBlank { record.payee }, style = MaterialTheme.typography.titleMedium)
                if (record.payeeName.isNotBlank()) Text(record.payee, fontFamily = JetBrainsMono, color = AmberPeach)
                HorizontalDivider(color = HairlineBorder)
                Text(record.bankName, color = TextSecondary)
                Text(record.reference, fontFamily = JetBrainsMono, color = TextMuted)
            }
        }
        if (waitingForCall) {
            Text("Waiting for bank callback · Auto-answer armed (caller ID is unverified).", color = AmberPeach, textAlign = TextAlign.Center)
            PayMeshOutlinedPillButton(label = "Cancel auto-answer", onClick = cancelAnswer)
        }
        if (canReview && !waitingForCall && onBankSaidSuccess != null && onBankSaidFailed != null && onKeepWaiting != null) {
            Text(
                "BANK CONFIRMATION",
                style = MaterialTheme.typography.labelSmall.copy(color = AmberPeach, letterSpacing = 1.0.sp)
            )
            Text(
                "PayMesh cannot hear your bank call and does not auto-read SMS. What did the bank say?",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            PayMeshCapsuleButton(label = "BANK SAID SUCCESS", onClick = onBankSaidSuccess)
            PayMeshOutlinedPillButton(label = "NOT SURE · KEEP WAITING", onClick = onKeepWaiting)
            if (onLowBalance != null) {
                PayMeshOutlinedPillButton(
                    label = "INSUFFICIENT BALANCE",
                    onClick = onLowBalance,
                    textColor = AmberPeachBright,
                    borderColor = AmberPeach.copy(alpha = 0.45f)
                )
            }
            PayMeshOutlinedPillButton(
                label = "BANK SAID FAILED",
                onClick = onBankSaidFailed,
                textColor = ErrorCoral,
                borderColor = ErrorCoral.copy(alpha = 0.5f)
            )
        }
        if (matching) androidx.compose.material3.TextButton(onClick = stopMatching) {
            Text("Stop SMS matching")
        }
        if (canReview) {
            PayMeshOutlinedPillButton(label = "Check local status", onClick = onWaiting)
            PayMeshOutlinedPillButton(label = "Paste bank message (manual)", onClick = onPaste)
        }
    }
}

/** Screen 17: Payment Success */
@Composable
fun PaymentSuccessScreen(
    transaction: TransactionEntity?,
    onDoneClick: () -> Unit,
    onViewDetailsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stitch 17: Vivid Mint Hero Card + Warm Cream Receipt stacked cleanly
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(com.mousammohan.paymesh.ui.theme.BentoMint)
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(com.mousammohan.paymesh.ui.theme.BentoInk),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Success",
                        tint = com.mousammohan.paymesh.ui.theme.BentoMint,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = "Bank said Success",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        color = com.mousammohan.paymesh.ui.theme.BentoInk
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = formatInr(transaction?.amountPaise ?: 0L),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 42.sp,
                        fontFeatureSettings = "tnum",
                        color = com.mousammohan.paymesh.ui.theme.BentoInk
                    )
                )
                Text(
                    text = "Verify the debit in your bank statement.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.78f)
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(com.mousammohan.paymesh.ui.theme.BentoCream)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReceiptCreamLine("To", transaction?.counterpartyName ?: "Payee")
                HorizontalDivider(color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.12f))
                ReceiptCreamLine("Status", transaction?.verificationSource ?: "Bank confirmation")
                HorizontalDivider(color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.12f))
                ReceiptCreamLine("Reference", transaction?.utrRef ?: "-", mono = true)
                HorizontalDivider(color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.12f))
                ReceiptCreamLine("Mode", transaction?.channelLabel ?: "123PAY VOICE")
            }

            Spacer(modifier = Modifier.height(6.dp))
            PayMeshOutlinedPillButton(
                label = "View receipt",
                onClick = onViewDetailsClick,
                height = 52.dp,
                testTag = "success_details_button"
            )
            PayMeshCapsuleButton(
                label = "Done",
                onClick = onDoneClick,
                testTag = "success_done_button"
            )
        }
    }
}

@Composable
private fun ReceiptCreamLine(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.65f)
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = if (mono) JetBrainsMono else PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                color = com.mousammohan.paymesh.ui.theme.BentoInk
            )
        )
    }
}

/** Screen 21 (Stitch 20): Payment Failed / Insufficient Balance Bento Card */
@Composable
fun PaymentFailedScreen(
    draft: PendingPaymentDraft,
    reason: String,
    onRetryClick: () -> Unit,
    onCheckBalanceClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLowBalance = reason.contains("insufficient", ignoreCase = true) || reason.contains("low balance", ignoreCase = true)
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(com.mousammohan.paymesh.ui.theme.BentoCoral)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(com.mousammohan.paymesh.ui.theme.BentoInk),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Not completed",
                            tint = com.mousammohan.paymesh.ui.theme.BentoCoral,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = com.mousammohan.paymesh.ui.theme.BentoInk) {
                        Text(
                            text = if (isLowBalance) "NO MONEY SENT" else "NOT COMPLETED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                color = com.mousammohan.paymesh.ui.theme.BentoCream
                            ),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
                Text(
                    text = if (isLowBalance) "Insufficient balance" else "Payment not completed",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = com.mousammohan.paymesh.ui.theme.BentoInk
                    )
                )
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.86f)
                    )
                )
            }

            DarkBorderedCard(cornerRadius = 22.dp, backgroundColor = CardSurface) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(draft.payeeName.ifBlank { "Payee" }, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("123PAY Voice · Failed", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Text(
                        text = formatInr(draft.fixedPaise ?: draft.amountRupees * 100L),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Stitch 20: Solid Sky pill button for Check balance
            Surface(
                onClick = onCheckBalanceClick,
                shape = RoundedCornerShape(50),
                color = com.mousammohan.paymesh.ui.theme.BentoSky,
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("failed_check_balance_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Check balance",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = com.mousammohan.paymesh.ui.theme.BentoInk
                        )
                    )
                }
            }
            PayMeshCapsuleButton(
                label = "Try again",
                onClick = onRetryClick,
                testTag = "failed_retry_button"
            )
            PayMeshOutlinedPillButton(
                label = "Go home",
                onClick = onHomeClick,
                textColor = TextSecondary,
                borderColor = HairlineBorder,
                height = 50.dp,
                testTag = "failed_home_button"
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, mono: Boolean = false, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(
            value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = if (mono) JetBrainsMono else PlusJakartaSans,
                color = valueColor
            )
        )
    }
}
