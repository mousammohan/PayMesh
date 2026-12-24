# PayMesh release rules. Libraries ship their own consumer rules.

# Manifest-referenced entry points must survive shrinking.
-keep class com.mousammohan.paymesh.MainActivity { *; }
-keep class com.mousammohan.paymesh.CrashActivity { *; }
-keep class com.mousammohan.paymesh.PayMeshApplication { *; }
-keep class com.mousammohan.paymesh.BuildConfig { *; }
-keep class com.mousammohan.paymesh.telephony.PayMeshInCallService { *; }
-keep class com.mousammohan.paymesh.telephony.ExternalDialActivity { *; }
-keep class com.mousammohan.paymesh.telephony.CallNotificationActionReceiver { *; }
-keep class com.mousammohan.paymesh.BankMessageReceiver { *; }
