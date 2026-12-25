package com.mousammohan.paymesh

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Last-resort screen if anything crashes. Plain Android views only:
 * no Compose, no DataStore, no custom font loading, so it opens even
 * when the main UI cannot. Styled in exact PayMesh #050403 / #F7944A.
 */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val error = intent.getStringExtra(EXTRA_ERROR).orEmpty()
        val density = resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        val bg = Color.rgb(0x05, 0x04, 0x03)
        val amber = Color.rgb(0xF7, 0x94, 0x4A)
        val cream = Color.rgb(0xFC, 0xDC, 0xC3)
        val muted = Color.rgb(0xB5, 0xA9, 0x9F)
        val onAmber = Color.rgb(0x14, 0x0C, 0x06)

        val title = TextView(this).apply {
            text = "PayMesh hit a problem"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cream)
        }
        val body = TextView(this).apply {
            text = "Your money and payment records are safe in your bank. " +
                "Do not pay again without checking your bank first.\n\n" +
                "Tap Copy error and send it to the developer, then reopen PayMesh."
            textSize = 15f
            setTextColor(muted)
        }
        val detail = TextView(this).apply {
            text = error
            textSize = 11.5f
            typeface = Typeface.MONOSPACE
            setTextColor(muted)
            setTextIsSelectable(true)
        }
        val copy = Button(this).apply {
            text = "COPY ERROR"
            typeface = Typeface.DEFAULT_BOLD
            setBackgroundColor(amber)
            setTextColor(onAmber)
            setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("PayMesh error", error))
                Toast.makeText(this@CrashActivity, "Copied", Toast.LENGTH_SHORT).show()
            }
        }
        val reopen = Button(this).apply {
            text = "REOPEN PAYMESH"
            typeface = Typeface.DEFAULT_BOLD
            setBackgroundColor(Color.rgb(0x19, 0x13, 0x0F))
            setTextColor(cream)
            setOnClickListener {
                startActivity(Intent(this@CrashActivity, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                })
                finish()
            }
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(36), dp(24), dp(28))
            setBackgroundColor(bg)
            addView(title)
            addView(body, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(12) })
            addView(copy, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)).apply { topMargin = dp(20) })
            addView(reopen, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)).apply { topMargin = dp(10) })
            addView(detail, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(20) })
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            addView(column)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                setOnApplyWindowInsetsListener { view, insets ->
                    val bars = insets.getInsets(android.view.WindowInsets.Type.systemBars())
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                    insets
                }
            }
        }
        setContentView(scroll)
    }

    companion object {
        const val EXTRA_ERROR = "paymesh_error"
    }
}
