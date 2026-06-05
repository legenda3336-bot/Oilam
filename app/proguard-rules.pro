# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Jetpack Compose Rules
-keepclassmembers class * extends androidx.compose.ui.node.Owner { *; }
-keep class androidx.compose.foundation.lazy.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keep class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }

# Retrofit
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
-dontwarn okio.**

# Moshi
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonQualifier class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.FromJson *;
    @com.squareup.moshi.ToJson *;
}
# Keep generated JsonAdapters
-keep class *JsonAdapter { *; }
-keep class *$$JsonAdapter { *; }

# Room
-dontwarn androidx.room.**
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.Dao
-keep class * extends androidx.room.Entity
-keep class *$$Entity { *; }
-keep class *$$Database { *; }

# Keep data models used in serialization or database
-keep class com.example.data.model.** { *; }
-keep class com.example.data.Localization** { *; }

# Preserve line numbers and source file names for production crash reporting
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

