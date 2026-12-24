package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mousammohan.paymesh.domain.CallPreview
import com.mousammohan.paymesh.ui.components.PayMeshLogoMark
import com.mousammohan.paymesh.ui.theme.AmberPeach
import kotlinx.coroutines.delay

@Composable
fun CallPreviewDialog(number: String, rupees: Long, close: () -> Unit) {
    var step by remember { mutableStateOf(CallPreview.CONNECT) }
    val current = step
    val finished = current == CallPreview.RESULT
    LaunchedEffect(current) {
        if (!finished && current.action == null) {
            delay(1500L)
            step = current.advance(false)
        }
    }
    Dialog(onDismissRequest = close) {
        Surface(shape = MaterialTheme.shapes.extraLarge) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("OFFLINE DEMO", style = MaterialTheme.typography.labelLarge, color = AmberPeach)
                PayMeshLogoMark(size = 48.dp)
                Text(current.title, style = MaterialTheme.typography.headlineSmall)
                if (current != CallPreview.CONNECT) {
                    Text("₹$rupees", style = MaterialTheme.typography.displaySmall)
                    Text("+91 $number", style = MaterialTheme.typography.titleMedium)
                }
                Text("No call or payment is made. Never enter a real PIN here.")
                if (finished) {
                    Text("Simulated success · No money moved or history saved.")
                } else if (current.action == null) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                } else {
                    Button(onClick = { step = current.advance(true) }) { Text(current.action) }
                }
                TextButton(onClick = close) { Text(if (finished) "Done" else "Exit demo") }
            }
        }
    }
}
