package com.mousammohan.paymesh

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Last-resort screen if anything crashes. Plain Android views only:
 * no Compose, no DataStore, no fonts, so it can open even when the
 * main UI cannot. Shows the error so it can be copied and sent to
 * the developer instead of the system "app has a bug" dialog.
 */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val error = intent.getStringExtra(EXTRA_ERROR).orEmpty()
        val density = resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        val title = TextView(this).apply {
            text = "PayMesh hit a problem"
            textSize = 24f
            setTextColor(Color.rgb(0x13, 0x11, 0x11))
        }
        val body = TextView(this).apply {
            text = "Your money and payment records are safe in your bank. " +
                "Do not pay again without checking your bank first.\n\n" +
                "Tap Copy error and send it to the developer, then reopen PayMesh."
            textSize = 16f
            setTextColor(Color.rgb(0x3D, 0x3D, 0x3C))
        }
        val detail = TextView(this).apply {
            text = error
            textSize = 12f
            setTextColor(Color.rgb(0x63, 0x62, 0x62))
            setTextIsSelectable(true)
        }
        val copy = Button(this).apply {
            text = "Copy error"
            setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("PayMesh error", error))
                Toast.makeText(this@CrashActivity, "Copied", Toast.LENGTH_SHORT).show()
            }
        }
        val reopen = Button(this).apply {
            text = "Reopen PayMesh"
            setOnClickListener {
                startActivity(Intent(this@CrashActivity, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                })
                finish()
            }
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
            setBackgroundColor(Color.rgb(0xF4, 0xF4, 0xF4))
            addView(title)
            addView(body, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(12) })
            addView(copy, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56)).apply { topMargin = dp(20) })
            addView(reopen, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56)).apply { topMargin = dp(10) })
            addView(detail, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(20) })
        }
        setContentView(ScrollView(this).apply { addView(column) })
    }

    companion object {
        const val EXTRA_ERROR = "paymesh_error"
    }
}
