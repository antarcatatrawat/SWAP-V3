# R8 / ProGuard rules for Match Masters Advisor

# Keep stack trace line numbers & clean source file attribute
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve enum values() / valueOf() for Kotlin reflection & runtime lookup
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Android Service & Activity manifest entrypoints
-keep public class com.example.MainActivity
-keep public class com.example.capture.LiveCaptureService

# ML Kit Text Recognition (bundled Latin offline model & GMS internal bridges)
-keep class com.google.mlkit.vision.text.** { *; }
-keep interface com.google.mlkit.vision.text.** { *; }
-keep class com.google.mlkit.vision.common.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_text_common.** { *; }
-dontwarn com.google.mlkit.vision.**
-dontwarn com.google.android.gms.tasks.**
-dontwarn com.google.android.libraries.vision.**

# Kotlin Coroutines / ServiceLoader edge cases under R8 full mode
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn java.lang.instrument.**
-dontwarn sun.misc.Unsafe
