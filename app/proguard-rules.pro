# OpalLive Bootstrap R8 rules

# Keep @Serializable navigation route contracts and generated serializers
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.opallive.core.navigation.** { *; }
-keepclassmembers class com.opallive.core.navigation.** { *; }

# Keep @Keep / Hilt / ViewModel classes
-keep class dagger.hilt.** { *; }
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Keep AndroidX Tracing and Kotlin stdlib helpers used by AndroidJUnitRunner in R8 smoke instrumentation
-keep class androidx.tracing.Trace { *; }
-keep class kotlin.LazyKt { *; }
-keep class kotlin.jvm.internal.Lambda { <init>(int); }
