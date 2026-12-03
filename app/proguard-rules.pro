# R8 / ProGuard keep rules for CrumbRatio (io.appfactory.crumbratio)
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, AnnotationDefault
-dontwarn kotlin.annotations.jvm.**
-dontwarn kotlinx.coroutines.debug.**
-dontwarn kotlinx.serialization.**

# kotlinx.serialization models & generated serializers
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.appfactory.crumbratio.domain.model.** { *; }
-keep,includedescriptorclasses class io.appfactory.crumbratio.domain.backup.** { *; }
-keep,includedescriptorclasses class io.appfactory.crumbratio.**.**$$serializer { *; }
-keepclassmembers class io.appfactory.crumbratio.**.** {
    *** Companion;
}
-keepclasseswithmembers class io.appfactory.crumbratio.**.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

# Room Database, Entities & DAOs
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep class io.appfactory.crumbratio.data.local.** { *; }

# Jetpack Glance AppWidget & BroadcastReceivers
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class io.appfactory.crumbratio.platform.ActiveBakeGlanceWidget { *; }
-keep class io.appfactory.crumbratio.platform.ActiveBakeGlanceWidgetReceiver { *; }
-keep class io.appfactory.crumbratio.platform.BakeNotificationActionReceiver { *; }

# Pure-Kotlin domain engines
-keep class io.appfactory.crumbratio.domain.engine.** { *; }

# Firebase Auth, Firestore, AI Logic / Play flavor (no-op in FOSS flavor)
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**
-dontwarn com.google.android.play.**
