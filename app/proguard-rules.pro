# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# Supabase - Keep all Supabase classes
-keep class io.github.jan.supabase.** { *; }
-keep class io.github.jan.tennert.supabase.** { *; }
-dontwarn io.github.jan.supabase.**
-dontwarn io.github.jan.tennert.supabase.**

# Ktor - Keep Ktor client classes
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-keepclassmembers class io.ktor.** { *; }

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class * implements kotlinx.serialization.KSerializer { *; }
-keepclassmembers class * implements kotlinx.serialization.KSerializer {
    <methods>;
}

# Keep JSON serialization classes
-keep class kotlinx.serialization.json.** { *; }
-keep class kotlinx.serialization.** { *; }

# Keep data classes used with Supabase
-keep class com.salva.salvatask.data.** { *; }
-keep class com.salva.salvatask.data.repository.** { *; }
-keep class com.salva.salvatask.core.model.** { *; }

# Keep Tarefa and its serializer
-keep class com.salva.salvatask.core.model.Tarefa { *; }
-keep class com.salva.salvatask.core.model.Tarefa$Prioridade { *; }
-keepclassmembers class com.salva.salvatask.core.model.Tarefa$* {
    *;
}