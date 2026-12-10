# Play Max v7.0.0 - ProGuard / R8 Rules
-keepattributes Signature,InnerClasses,EnclosingMethod,Exceptions
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault

# Retrofit Interfaces & API Services (Kotlin suspend / Continuation)
-keep,includedescriptorclasses interface com.studio.gpcpro.iptv.api.** { *; }
-keep,includedescriptorclasses class com.studio.gpcpro.iptv.api.** { *; }
-keep class kotlin.Metadata { *; }
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

# Modelos de API & Dados (Gson / TypeToken / SerializedName)
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.studio.gpcpro.iptv.model.** { *; }
-keep class com.studio.gpcpro.iptv.data.** { *; }
-keep class com.studio.gpcpro.iptv.ui.vod.model.** { *; }
-keep class com.studio.gpcpro.telemetry.** { *; }
-keep class com.ricardtech.** { *; }

# JNI / Native libs (libricard_core.so / libstudiolib.so)
-keepclasseswithmembernames class * {
    native <methods>;
}

# Retrofit / OkHttp / Okio / Gson
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
