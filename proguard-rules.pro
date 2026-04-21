# mxl-sdk/proguard-rules.pro

-keep public class com.safaricom.mxl.sdk.MXLMonitor { *; }
-keep public class com.safaricom.mxl.sdk.model.config.MXLCredentials { *; }
-keep public enum  com.safaricom.mxl.sdk.viewmodel.LogLevel { *; }

-keep class com.safaricom.mxl.sdk.model.** { *; }
-keepclassmembers class com.safaricom.mxl.sdk.model.** { *; }

-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

-keepattributes Signature
-keepattributes Exceptions
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

-dontwarn okhttp3.**
-dontwarn okio.**

-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }

-dontwarn io.opentelemetry.**
-keep class io.opentelemetry.** { *; }

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**

-keep class com.google.firebase.messaging.** { *; }
