package com.mousammohan.paymesh.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.AppSettings
import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.IvrCallString
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.Rails
import com.mousammohan.paymesh.domain.UpiQrParser
import com.mousammohan.paymesh.telephony.Dialer
import com.mousammohan.paymesh.telephony.SimInfo

/**
 * Inbuilt dialpad: enter mobile / UPI ID + amount in PayMesh, then one tap
 * opens the prefilled bank route. The PIN screen is always the bank's own,
 * outside PayMesh. Quick keys open *99#, 123PAY, balance and mini statement.
 */
@Composable
internal fun DialpadScreen(
    settings: AppSettings,
    onPay: (String, Money, HandoffChannel, String?) -> Unit,
) {
    val context = LocalContext.current
    var pendingPay by remember { mutableStateOf<(() -> Unit)?>(null) }
    val callPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { pendingPay?.invoke(); pendingPay = null }
    fun withCallPermission(action: () -> Unit) {
        if (Dialer.hasCallPermission(context)) action()
        else { pendingPay = action; callPermission.launch(Manifest.permission.CALL_PHONE) }
    }
    var upiMode by remember { mutableStateOf(false) }
    var payee by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var amountFocus by remember { mutableStateOf(false) }
    val sims = remember { SimInfo.activeSims(context) }
    val jio = sims.any { it.isJio && (it.slot == settings.primarySimSlot || it.isDefaultVoice) }
    var ussd by remember { mutableStateOf(!jio) }
    if (upiMode) ussd = true

    val mobile = if (upiMode) null else Rails.normaliseIndianMobile(payee)
    val vpaOk = upiMode && UpiQrParser.isValidVpa(payee)
    val amount = Money.parse(amountText)
    val route = if (ussd) HandoffChannel.USSD_99 else HandoffChannel.IVR_123PAY
    val check = Rails.checkAmount(amount, route)
    val ready = (mobile != null || vpaOk) && check is Rails.AmountCheck.Ok && amount != null

    fun key(k: String) {
        if (amountFocus) {
            amountText = when {
                k == "⌫" -> amountText.dropLast(1)
                k == "." && (amountText.contains('.') || amountText.isEmpty()) -> amountText
                amountText.length >= 7 -> amountText
                else -> amountText + k
            }
        } else if (!upiMode) {
            payee = when {
                k == "⌫" -> payee.dropLast(1)
                k == "." -> payee
                payee.filter { it.isDigit() }.length >= 10 -> payee
                else -> payee + k
            }
            if (payee.filter { it.isDigit() }.length == 10) amountFocus = true
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Mode + route, one segmented control each. Nothing else competes.
        Row(Modifier.background(MaterialTheme.colorScheme.surface, CircleShape).padding(4.dp)) {
            listOf("Mobile number", "UPI ID").forEachIndexed { i, name ->
                val chosen = (i == 1) == upiMode
                Box(
                    Modifier.weight(1f).heightIn(min = 46.dp)
                        .background(if (chosen) Amber else Color.Transparent, CircleShape)
                        .clip(CircleShape)
                        .clickable { upiMode = i == 1; payee = ""; amountFocus = false }
                        .semantics { selected = chosen },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(name, color = if (chosen) Ink else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Display: payee then amount, tap either to type into it.
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Tile).border(1.dp, Edge, RoundedCornerShape(28.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(if (upiMode) "UPI ID" else "Mobile number", color = Quiet,
                style = MaterialTheme.typography.labelMedium)
            if (upiMode) {
                OutlinedTextField(
                    payee, { payee = it.trim().take(100) }, singleLine = true,
                    placeholder = { Text("name@bank") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("@okhdfcbank", "@okicici", "@okaxis", "@ybl", "@paytm").forEach { suffix ->
                        AssistChip(onClick = {
                            payee = payee.substringBefore('@') + suffix
                            amountFocus = true
                        }, label = { Text(suffix) })
                    }
                }
            } else {
                Text(
                    payee.ifBlank { "Enter number" },
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .clickable { amountFocus = false }.padding(vertical = 4.dp),
                    fontSize = 34.sp, fontWeight = FontWeight.SemiBold,
                    color = if (payee.isBlank()) Quiet else Paper,
                )
            }
            Text("Amount", color = Quiet, style = MaterialTheme.typography.labelMedium)
            Text(
                if (amountText.isBlank()) "₹0" else "₹$amountText",
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(if (amountFocus) Edge else Color.Transparent)
                    .clickable { amountFocus = true }.padding(vertical = 4.dp, horizontal = 6.dp),
                fontSize = 40.sp, fontWeight = FontWeight.SemiBold, color = Peach,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50, 100, 200, 500, 1000).forEach { value ->
                    AssistChip(onClick = { amountText = value.toString(); amountFocus = true },
                        label = { Text("₹$value") })
                }
            }
            if (check is Rails.AmountCheck.Error && amountText.isNotBlank()) {
                Text(check.message, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
            if (!upiMode && payee.isNotBlank() && mobile == null) {
                Text("Enter a valid 10-digit Indian mobile number",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
        }

        // Keypad
        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "⌫")
        keys.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { k ->
                    Box(
                        Modifier.size(72.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, Edge, CircleShape)
                            .clickable { key(k) }
                            .semantics { contentDescription = if (k == "⌫") "Delete" else "Key $k" },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (k == "⌫") Icon(Icons.Outlined.Backspace, contentDescription = null, tint = Peach)
                        else Text(k, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // Route
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(ussd, { ussd = true }, label = { Text("*99# menu") }, enabled = true)
            FilterChip(!ussd, { ussd = false }, label = { Text("123PAY call") }, enabled = !upiMode)
        }
        if (jio && ussd) Text("Jio does not support *99#. Use 123PAY for this SIM.",
            color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        if (upiMode) Text("UPI ID payments use the *99# menu. On Jio, pay the mobile number with 123PAY instead.",
            style = MaterialTheme.typography.bodySmall, color = Quiet)

        Button(
            onClick = {
                if (amount == null) return@Button
                val target = if (upiMode) payee.trim() else mobile ?: return@Button
                val shortcut = when {
                    ussd && upiMode -> Rails.prefilledUpiShortcut(target, amount)
                    ussd -> Rails.prefilledMobileShortcut(target, amount)
                    else -> IvrCallString.build(settings.ivrNumber, target, amount)
                }
                onPay(target, amount, route, shortcut)
            },
            enabled = ready,
            modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
        ) {
            Icon(Icons.Outlined.Call, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(if (ussd) "Continue" else "Continue",
                fontWeight = FontWeight.SemiBold)
        }
        Text(
            "One tap: PayMesh prefills payee + amount and dials for you — no manual *99# menu typing. " +
                "Fastest on SBI / Airtel (non-Jio) via prefilled *99#. You only check the name the bank " +
                "shows and enter your PIN in the bank screen. No other calling app opens; " +
                "that PIN screen is Android/bank-owned and cannot live inside PayMesh. " +
                "Fallback: if prefill fails, plain *99# / 123PAY from the waiting screen.",
            style = MaterialTheme.typography.bodySmall, color = Quiet,
        )

        // Quick bank keys
        Text("Quick bank keys", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            QuickKey(Icons.Outlined.Dialpad, "*99#") { Dialer.dialUssd(context, settings.ussdCode) }
            QuickKey(Icons.Outlined.Call, "123PAY") { withCallPermission { Dialer.dialIvr(context, settings.ivrNumber) } }
            QuickKey(Icons.Outlined.AccountBalance, "Balance") { withCallPermission { Dialer.dialUssd(context, "*99*3#") } }
            QuickKey(Icons.Outlined.ReceiptLong, "Statement") { withCallPermission { Dialer.dialUssd(context, "*99*6*1#") } }
        }
        Text("Balance and statement open the bank menu directly. PIN only in the bank menu.",
            style = MaterialTheme.typography.bodySmall, color = Quiet)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun QuickKey(icon: androidx.compose.ui.graphics.vector.ImageVector, name: String, click: () -> Unit) {
    Column(
        Modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = click).padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(54.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription = name, tint = Peach) }
        Text(name, style = MaterialTheme.typography.labelMedium)
    }
}
