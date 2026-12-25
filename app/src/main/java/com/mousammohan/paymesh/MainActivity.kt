package com.mousammohan.paymesh

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mousammohan.paymesh.ui.PayMeshApp

class MainActivity : ComponentActivity() {
    private var openIntentId by mutableStateOf<String?>(null)
    private var shared by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15/16 mandatory edge-to-edge with exact #050403 dark system bars.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF050403.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF050403.toInt())
        )
        super.onCreate(savedInstanceState)
        receive(intent)
        setContent { PayMeshApp(openIntentId, shared, { openIntentId = null }) { shared = null } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receive(intent)
    }

    private fun receive(input: Intent) {
        // A share is untrusted text. Never open shared URIs or start a transaction.
        if (input.action == Intent.ACTION_SEND && input.type == "text/plain") {
            shared = runCatching {
                input.getCharSequenceExtra(Intent.EXTRA_TEXT)?.takeIf { it.length in 1..4096 }
                    ?.toString()?.trim()
            }.getOrNull().orEmpty()
            setIntent(Intent(this, MainActivity::class.java))
        } else {
            openIntentId = runCatching { input.getStringExtra(EXTRA_INTENT_ID) }.getOrNull()
            if (openIntentId != null) setIntent(Intent(this, MainActivity::class.java))
        }
    }

    companion object { const val EXTRA_INTENT_ID = "paymesh_intent_id" }
}
