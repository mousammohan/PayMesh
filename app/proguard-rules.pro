# PayMesh release rules. Libraries ship their own consumer rules.

# Manifest-referenced entry points must survive shrinking.
-keep class com.mousammohan.paymesh.MainActivity { *; }
-keep class com.mousammohan.paymesh.CrashActivity { *; }
-keep class com.mousammohan.paymesh.PayMeshApplication { *; }
-keep class com.mousammohan.paymesh.services.GuideOverlayService { *; }
-keep class com.mousammohan.paymesh.receivers.SmsReceiver { *; }
-keep class com.mousammohan.paymesh.BuildConfig { *; }
