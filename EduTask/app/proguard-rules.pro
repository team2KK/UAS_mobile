# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep Room entities
-keep class com.edutask.app.data.model.** { *; }
-keep class com.edutask.app.data.database.** { *; }

# Keep WorkManager worker classes
-keep class com.edutask.app.notification.** { *; }

# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
