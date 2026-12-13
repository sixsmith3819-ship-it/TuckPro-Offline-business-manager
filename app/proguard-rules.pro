# ProGuard rules for TuckPro

# Hilt
-keepclasseswithmembernames class * {
    @dagger.* <methods>;
}
-keepclasseswithmembernames class * {
    @dagger.* <fields>;
}
-keep class * implements dagger.ObjectGraph
-dontwarn com.google.errorprone.annotations.**

# Room
-keep class androidx.room.Room { *; }
-keepclasseswithmembernames,includedescriptorclasses class androidx.room.** {
    native <methods>;
}

# Coroutines
-keepclasseswithmembernames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepclasseswithmembernames class kotlinx.coroutines.scheduling.DefaultScheduler {}

# Kotlin
-keep class kotlin.** { *; }
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**
-dontwarn kotlinx.**

# Jetpack Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Retrofit
-keep class retrofit2.** { *; }

# OkHttp
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**

# Keep model classes
-keep class com.tuckpro.domain.model.** { *; }
-keep class com.tuckpro.data.local.database.entities.** { *; }

# Keep enum values and valueOf methods
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
