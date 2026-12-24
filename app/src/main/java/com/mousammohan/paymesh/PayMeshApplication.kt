package com.mousammohan.paymesh

import android.app.Application
import android.content.Intent
import android.os.Process
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.system.exitProcess

class PayMeshApplication : Application(), androidx.camera.core.CameraXConfig.Provider {
    override fun getCameraXConfig(): androidx.camera.core.CameraXConfig =
        androidx.camera.camera2.Camera2Config.defaultConfig()


    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(AppForegroundTracker)
        // Never show the system "closed because this app has a bug"
        // dialog: open a plain error screen the user can copy and send.
        // Installed first thing so startup crashes are covered too.
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                val trace = StringWriter().also { error.printStackTrace(PrintWriter(it)) }
                    .toString().take(6000)
                startActivity(Intent(this, CrashActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    putExtra(CrashActivity.EXTRA_ERROR,
                        "PayMesh ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n" +
                            "${error.javaClass.name}: ${error.message}\n\n$trace")
                })
            } catch (_: Throwable) {
                previous?.uncaughtException(thread, error)
            }
            Process.killProcess(Process.myPid())
            exitProcess(10)
        }
    }
}

object AppForegroundTracker : Application.ActivityLifecycleCallbacks {
    private var started = 0
    val isInForeground get() = started > 0
    override fun onActivityStarted(activity: android.app.Activity) { started++ }
    override fun onActivityStopped(activity: android.app.Activity) { started-- }
    override fun onActivityCreated(activity: android.app.Activity, state: android.os.Bundle?) = Unit
    override fun onActivityDestroyed(activity: android.app.Activity) = Unit
    override fun onActivityPaused(activity: android.app.Activity) = Unit
    override fun onActivityResumed(activity: android.app.Activity) = Unit
    override fun onActivitySaveInstanceState(activity: android.app.Activity, state: android.os.Bundle) = Unit
}
