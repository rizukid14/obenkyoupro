# ==============================================================================
# Obenkyou Pro - Production ProGuard / R8 Optimization Rules
# ==============================================================================

# ---- Android Framework & General ----
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-dontwarn android.annotation.**

# ---- App Specific Models & Entities ----
-keep class com.obenkyou.pro.data.entity.** { *; }
-keep class com.obenkyou.pro.data.dao.** { *; }
-keep class com.obenkyou.pro.domain.engine.** { *; }
-keep class com.obenkyou.pro.domain.model.** { *; }
-keep class com.obenkyou.pro.data.SessionState { *; }

# ---- Room SQLite Database ----
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <methods>;
}

# ---- Google Gson ----
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keepclassmembers class com.google.gson.** { *; }

# ---- Square OkHttp3 & Okio ----
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-keep class okio.** { *; }

# ---- Kotlin Coroutines ----
-dontwarn kotlinx.coroutines.**
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ---- Android WebView & Javascript ----
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class android.webkit.WebView {
    public *;
}

# ---- Jetpack Compose & Material 3 ----
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# ---- Google Generative AI SDK ----
-dontwarn com.google.ai.client.generativeai.**
-keep class com.google.ai.client.generativeai.** { *; }
-keep interface com.google.ai.client.generativeai.** { *; }
