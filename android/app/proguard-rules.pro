# ==============================================================================
# Production ProGuard Configuration Rules
# ==============================================================================

# ------------------------------------------------------------------------------
# Flutter Production Rules
# ------------------------------------------------------------------------------
# Keep Flutter engine and embedding classes
-keep class io.flutter.app.** { *; }
-keep class io.flutter.plugin.** { *; }
-keep class io.flutter.util.** { *; }
-keep class io.flutter.view.** { *; }
-keep class io.flutter.embedding.** { *; }
-keep class io.flutter.plugins.** { *; }
-dontwarn io.flutter.**

# ------------------------------------------------------------------------------
# Firebase Rules
# ------------------------------------------------------------------------------
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Firebase serializer helper structures
-keepclassmembers class * {
    @com.google.firebase.database.PropertyName <fields>;
    @com.google.firebase.database.PropertyName <methods>;
}

# ------------------------------------------------------------------------------
# Google Maps & Play Services Rules
# ------------------------------------------------------------------------------
-keep class com.google.android.gms.maps.** { *; }
-keep class com.google.android.gms.common.** { *; }
-dontwarn com.google.android.gms.**
-keep class com.google.android.libraries.maps.** { *; }
-dontwarn com.google.android.libraries.maps.**

# ------------------------------------------------------------------------------
# Network Libraries (OkHttp, Retrofit, Okio)
# ------------------------------------------------------------------------------
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
-dontwarn okio.**
-keep class okio.** { *; }

-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# ------------------------------------------------------------------------------
# Serialization Tools (Moshi, Kotlin Serialization, Gson)
# ------------------------------------------------------------------------------
# Keep Moshi adaptation mechanisms
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonQualifier class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.FromJson *;
    @com.squareup.moshi.ToJson *;
}
-keep class *JsonAdapter { *; }
-keep class *$$JsonAdapter { *; }

# Gson Rules (just in case)
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ------------------------------------------------------------------------------
# Room Database Rules
# ------------------------------------------------------------------------------
-dontwarn androidx.room.**
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.Dao
-keep class * extends androidx.room.Entity
-keep class *$$Entity { *; }
-keep class *$$Database { *; }

# ------------------------------------------------------------------------------
# Jetpack Compose & Kotlin Coroutines Rules
# ------------------------------------------------------------------------------
-keepclassmembers class * extends androidx.compose.ui.node.Owner { *; }
-keep class androidx.compose.foundation.lazy.** { *; }

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keep class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }

# ------------------------------------------------------------------------------
# App-Specific Model and Localization Classes
# ------------------------------------------------------------------------------
-keep class com.example.data.model.** { *; }
-keep class com.example.data.Localization** { *; }

# ------------------------------------------------------------------------------
# Debugging & Error Logs Preservation
# ------------------------------------------------------------------------------
# Preserve line numbers and source file names for production crash reporting (e.g. Firebase Crashlytics)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
