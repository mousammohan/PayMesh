package com.mousammohan.paymesh

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mousammohan.paymesh.ui.PayMeshApp

class MainActivity : ComponentActivity() {
    private var openIntentId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openIntentId = intent?.getStringExtra(EXTRA_INTENT_ID)
        setContent { PayMeshApp(openIntentId) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openIntentId = intent.getStringExtra(EXTRA_INTENT_ID)
    }

    companion object { const val EXTRA_INTENT_ID = "paymesh_intent_id" }
}
