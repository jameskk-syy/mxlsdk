# Add project specific consumer ProGuard rules here.
# For more details, see
# http://developer.android.com/guide/developing/tools/proguard.html

# Keep Room generated code
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.Entity
-keep class * extends androidx.room.Dao

# Keep Retrofit models
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep OpenTelemetry
-keep class io.opentelemetry.** { *; }
