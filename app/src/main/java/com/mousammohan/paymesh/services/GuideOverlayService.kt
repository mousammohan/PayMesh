package com.mousammohan.paymesh.services

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.telecom.TelecomManager
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Small always-on-top guide shown while the bank USSD/IVR session runs in
 * the dialler, so the amount, payee and steps stay in view. It cannot read
 * the dialler or the PIN; it only displays what PayMesh already knows.
 */
class GuideOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var root: View? = null
    private val timer = Handler(Looper.getMainLooper())
    private var previousVolume: Int = -1

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val title = intent?.getStringExtra(EXTRA_TITLE).orEmpty()
        val body = intent?.getStringExtra(EXTRA_BODY).orEmpty()
        val intentId = intent?.getStringExtra(EXTRA_INTENT_ID).orEmpty()
        val lowerVolume = intent?.getBooleanExtra(EXTRA_LOWER_VOLUME, false) == true
        restoreVolume()
        timer.removeCallbacksAndMessages(null)
        show(title, body, intentId)
        if (root == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        timer.postDelayed({ stopSelf(startId) }, 180_000)
        if (lowerVolume) lowerCallVolume()
        return START_NOT_STICKY
    }

    private fun show(title: String, body: String, intentId: String) {
        removeView()
        val wm = getSystemService(WindowManager::class.java) ?: return
        windowManager = wm
        val density = resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setBackgroundColor(Color.argb(248, 23, 22, 19))
        }
        container.addView(TextView(this).apply {
            text = title; setTextColor(Color.rgb(245, 184, 140)); textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        val details = TextView(this).apply {
            visibility = View.GONE
            text = body; setTextColor(Color.rgb(247, 244, 239)); textSize = 13f
            setPadding(0, dp(6), 0, dp(10))
        }
        container.addView(details)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(Button(this).apply {
            text = "Steps"
            setOnClickListener {
                val expand = details.visibility == View.GONE
                details.visibility = if (expand) View.VISIBLE else View.GONE
                text = if (expand) "Fold" else "Steps"
            }
        })
        row.addView(Button(this).apply {
            visibility = if (checkSelfPermission(android.Manifest.permission.ANSWER_PHONE_CALLS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED) View.VISIBLE else View.GONE
            text = "End call"
            setOnClickListener {
                // Bank settlement can still follow a disconnected call.
                endCall()
                stopSelf()
            }
        })
        row.addView(Button(this).apply {
            text = "Hide"
            setOnClickListener { stopSelf() }
        })
        container.addView(row)

        val type = if (Build.VERSION.SDK_INT >= 26) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_SECURE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP
            y = dp(24)
        }
        runCatching { wm.addView(container, params); root = container }
    }

    private fun endCall() {
        if (checkSelfPermission(android.Manifest.permission.ANSWER_PHONE_CALLS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED) return
        runCatching {
            getSystemService(TelecomManager::class.java)?.endCall()
        }
    }

    private fun lowerCallVolume() {
        runCatching {
            val audio = getSystemService(AudioManager::class.java) ?: return
            previousVolume = audio.getStreamVolume(AudioManager.STREAM_VOICE_CALL)
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)
            audio.setStreamVolume(AudioManager.STREAM_VOICE_CALL, minOf(previousVolume, (max / 3).coerceAtLeast(1)), 0)
        }
    }

    private fun restoreVolume() {
        if (previousVolume < 0) return
        runCatching {
            getSystemService(AudioManager::class.java)
                ?.setStreamVolume(AudioManager.STREAM_VOICE_CALL, previousVolume, 0)
        }
        previousVolume = -1
    }

    private fun removeView() {
        root?.let { view -> runCatching { windowManager?.removeView(view) } }
        root = null
    }

    override fun onDestroy() {
        timer.removeCallbacksAndMessages(null)
        restoreVolume()
        removeView()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_BODY = "body"
        private const val EXTRA_INTENT_ID = "intentId"
        private const val EXTRA_LOWER_VOLUME = "lowerVolume"

        fun canDraw(context: Context): Boolean = Settings.canDrawOverlays(context)

        fun start(context: Context, title: String, body: String, intentId: String, lowerVolume: Boolean) {
            if (!canDraw(context)) return
            val intent = Intent(context, GuideOverlayService::class.java).apply {
                putExtra(EXTRA_TITLE, title); putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_INTENT_ID, intentId); putExtra(EXTRA_LOWER_VOLUME, lowerVolume)
            }
            runCatching { context.startService(intent) }
        }

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, GuideOverlayService::class.java)) }
        }
    }
}
