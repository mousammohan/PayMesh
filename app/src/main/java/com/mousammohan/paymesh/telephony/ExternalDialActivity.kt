package com.mousammohan.paymesh.telephony

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mousammohan.paymesh.ui.components.PayMeshBackground
import com.mousammohan.paymesh.ui.theme.*

class ExternalDialActivity : ComponentActivity() {
    private var number by mutableStateOf("")
    private var dial by mutableStateOf(false)
    private var pad by mutableStateOf(false)
    private var message by mutableStateOf("")
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        message = if (it) "Tap Call to continue." else "Phone permission is required."
    }
    private fun readRequest(request: Intent) {
        dial = request.action == Intent.ACTION_DIAL && !InAppCallController.state.value.live
        pad = !dial && request.getBooleanExtra("pad", false)
        number = if (dial && request.data?.scheme == "tel")
            request.data?.schemeSpecificPart?.takeIf { it.matches(Regex("[+]?[0-9*#]{1,40}")) }.orEmpty()
        else ""
        message = ""
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readRequest(intent)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF050403.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF050403.toInt())
        )
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        readRequest(intent)
        setContent {
            val state by InAppCallController.state.collectAsStateWithLifecycle()
            LaunchedEffect(state.id, state.phase) {
                setShowWhenLocked(state.live)
                setTurnScreenOn(state.phase == VoicePhase.RINGING)
                if (state.live) {
                    number = ""
                    dial = false
                } else if (!dial) finish()
            }
            PayMeshTheme {
                PayMeshBackground {
                    if (state.live) CallControls(state, pad)
                    else if (dial) Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()
                        .verticalScroll(rememberScrollState()).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
                        Text("Phone", style = MaterialTheme.typography.headlineMedium)
                        OutlinedTextField(number, { if (it.matches(Regex("[+]?[0-9*#]{0,40}"))) number = it },
                            label = { Text("Number") }, singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone))
                        Keypad(true) { if (number.length < 40) number += it }
                        if (message.isNotBlank()) Text(message)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { number = number.dropLast(1) }) { Text("Delete") }
                            Button(enabled = number.any(Char::isDigit), onClick = {
                                if (InAppCallController.state.value.live) return@Button
                                if (checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED)
                                    permission.launch(Manifest.permission.CALL_PHONE)
                                else if (Dialer.manual(this@ExternalDialActivity, number)) {
                                    number = ""
                                    if (!DialerRoleHelper.isInAppDialerReady(this@ExternalDialActivity)) finish()
                                    else message = "Opening call…"
                                }
                                else message = "Unable to place call."
                            }) { Text("Call") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Keypad(enabled: Boolean, onTap: (Char) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf("123", "456", "789", "*0#").forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key ->
                    FilledTonalButton(onClick = { onTap(key) }, enabled = enabled,
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = CardSurfaceElevated,
                            contentColor = AmberPeach)) { Text(key.toString(), style = MaterialTheme.typography.titleLarge) }
                }
            }
        }
    }
}

@Composable
fun CallControls(state: CallUiState, initiallyOpen: Boolean = false, waiting: (() -> Unit)? = null) {
    val controller = InAppCallController
    val assist by PaymentCallAssist.state.collectAsStateWithLifecycle()
    val assisted = assist.id == state.id && !state.incoming && state.phase == VoicePhase.ACTIVE
    var open by remember(state.id, initiallyOpen) { mutableStateOf(initiallyOpen) }
    LaunchedEffect(assisted, assist.filling) {
        if (assisted && !assist.filling) open = true
    }
    val ringing = state.phase == VoicePhase.RINGING
    Column(Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
        Text(when (state.phase) {
            VoicePhase.RINGING -> "Incoming call"
            VoicePhase.HELD -> "On hold"
            VoicePhase.ACTIVE -> "Call in progress"
            VoicePhase.DIALING -> "Connecting"
            else -> "Call ended"
        }, color = AmberPeach, style = MaterialTheme.typography.titleMedium)
        Text(state.number, style = MaterialTheme.typography.headlineMedium)
        if (state.accountLabels.isNotEmpty()) {
            Text("Choose a calling line")
            state.accountLabels.forEachIndexed { index, label ->
                OutlinedButton(onClick = { controller.chooseLine(state, index) }) { Text(label) }
            }
        }
        if (state.autoAnswered) Text(AUTO_NOTICE, color = AmberPeach)
        if (state.incoming) Text(CALLER_WARNING, color = TextSecondary)
        if (assisted) {
            Text(assist.status, color = AmberPeach)
            if (assist.filling) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (assist.canSkip) AssistChip(onClick = { PaymentCallAssist.skip(state.id) }, label = { Text("Send Next") })
                    AssistChip(onClick = { PaymentCallAssist.stop() }, label = { Text("Stop Auto-Fill") })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(enabled = !state.toneBusy && (!assist.filling || assist.canSkip),
                    onClick = { PaymentCallAssist.run(state.id, null, menuOnly = true) },
                    label = { Text("Send 1") })
                AssistChip(enabled = !state.toneBusy && (!assist.filling || assist.canSkip),
                    onClick = { PaymentCallAssist.run(state.id, true) }, label = { Text("Send Mobile") })
                AssistChip(enabled = !state.toneBusy && (!assist.filling || assist.canSkip),
                    onClick = { PaymentCallAssist.run(state.id, false) }, label = { Text("Send Amount") })
            }
            if (!assist.filling) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(enabled = !state.toneBusy,
                    onClick = { PaymentCallAssist.run(state.id, null) }, label = { Text("Auto-Fill") })
                AssistChip(onClick = { PaymentCallAssist.stop() }, label = { Text("Stop") })
            }
        }
        if (ringing) Button(onClick = { controller.act(state.id, "answer") },
            modifier = Modifier.fillMaxWidth()) { Text("Continue to answer") }
        if (state.phase == VoicePhase.HELD) Button(onClick = { controller.act(state.id, "resume") }) { Text("Resume") }
        if (state.phase == VoicePhase.ACTIVE) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = state.muted, onClick = { controller.mute(state.id) }, label = { Text("Mute") })
                FilterChip(selected = state.speaker, onClick = { controller.speaker(state.id) }, label = { Text("Speaker") })
            }
            OutlinedButton(onClick = { open = !open }) { Text(if (open) "Hide keypad" else "Keypad") }
        }
        Button(onClick = { controller.act(state.id, if (ringing) "decline" else "end") },
            modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = ErrorCoral)) {
            Text(if (ringing) "Decline" else "End call")
        }
        if (state.phase == VoicePhase.ACTIVE && open) Keypad(!state.toneBusy && !assist.filling) { controller.tap(state.id, it) }
        if (waiting != null && state.phase == VoicePhase.ACTIVE)
            TextButton(onClick = waiting) { Text("Wait for bank SMS · Keep call active") }
    }
}
