# Retrofit
-keep class retrofit2.** { *; }
-keepattributes Signature

# Gson
-keep class com.google.gson.** { *; }
-keepattributes EnclosingMethod

# OkHttp
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**

# Kotlin
-keep class kotlin.** { *; }
-keepattributes *Annotation*

# Models
-keep class com.mikrotik.controller.data.model.** { *; }
