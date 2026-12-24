package com.mousammohan.paymesh.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.sms.*
import kotlinx.coroutines.launch
import java.io.IOException

@Composable
internal fun ReviewDialog(text: String, rows: List<PaymentIntent>, repo: PayMeshRepository,
                          initialId: String?, close: () -> Unit, matched: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var sender by remember(text) { mutableStateOf(MessageReview.senderHint(text)) }
    var selected by remember(text) { mutableStateOf(initialId) }
    var error by remember(text) { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val now = System.currentTimeMillis()
    val pending = rows.filter { MessageReview.eligible(it, now) }
    val row = pending.find { it.id == selected }
    val result = remember(text) { ConfirmationParser.parse(text) as? ConfirmationResult.Success }
    val issue = when {
        text.isBlank() -> "Share a plain text bank message of up to 4,096 characters."
        result == null -> "No completed outgoing debit found. Ignore OTPs, requests, reversals and incoming credits."
        pending.isEmpty() -> "No payment awaiting confirmation within the time limit."
        row == null -> "Choose the matching payment."
        else -> MessageReview.problem(sender, text, row, now)
    }
    AlertDialog(
        properties = DialogProperties(securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn),
        onDismissRequest = { if (!busy) close() },
        title = { Text("Review bank message") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Shared or pasted text can be forged. Check the original sender, recipient and statement. Never share a PIN or OTP.",
                    color = MaterialTheme.colorScheme.error)
                Text("Amount   ${result?.amount?.display() ?: "Missing"}")
                Text("RRN / reference   ${result?.bankReference ?: "Missing"}")
                result?.payeeName?.let { Text("Message recipient   $it") }
                OutlinedTextField(sender, { sender = it.take(24); error = null },
                    label = { Text("Original bank sender ID") }, singleLine = true)
                pending.forEach { item ->
                    FilterChip(selected == item.id, { selected = item.id; error = null },
                        label = { Text("${item.amount.display()} to ${item.payee} · ${item.reference}") })
                }
                (error ?: issue)?.let { Text(it) }
            }
        },
        confirmButton = {
            TextButton(enabled = issue == null && !busy, onClick = {
                val id = row?.id ?: return@TextButton
                busy = true
                scope.launch {
                    try {
                        if (SmsIngestion.match(repo, id, sender, text) != null) matched(id)
                        else error = "Reference already used or payment no longer eligible."
                    } catch (_: IOException) {
                        error = "Storage unavailable. No match saved."
                    } finally { busy = false }
                }
            }) { Text(if (busy) "Verifying message…" else "Save unverified match") }
        },
        dismissButton = { TextButton(enabled = !busy, onClick = close) { Text("Cancel") } },
    )
}
