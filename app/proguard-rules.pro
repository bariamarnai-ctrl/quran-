# Project-specific ProGuard / R8 rules for AL-QURAN DIGITAL
# Keep these ready for future minified release builds (`isMinifyEnabled = true`).

# Preserve line numbers for readable crash reports without exposing local paths
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room Database entities and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**

# Keep Kotlin Coroutines & WorkManager workers invoked via reflection
-keep class com.example.utilities.notifications.PrayerRefreshWorker { *; }
-keep class * extends androidx.work.Worker { *; }
-keep class * extends androidx.work.CoroutineWorker { *; }
-keepclassmembers class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Keep DataStore protobuf internals if enabled
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Keep official branding metadata
-keep class com.example.core.AppBranding { *; }

# Keep org.json usage safe
-keepclassmembers class org.json.** { *; }
