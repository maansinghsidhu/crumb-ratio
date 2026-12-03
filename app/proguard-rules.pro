# R8 / ProGuard keep rules for CrumbRatio (io.appfactory.crumbratio)
# Keep only attributes required by runtime reflection/serialization (avoid wildcard *Annotation*).
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

-dontwarn kotlin.annotations.jvm.**
-dontwarn kotlinx.coroutines.debug.**
-dontwarn kotlinx.serialization.**

# Room Database: keep subclass names + no-arg constructor for Room.getGeneratedImplementation Class.forName(*_Impl)
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}

# Glance AppWidget & BroadcastReceivers (consumer rules + aapt_rules.txt handle entry points; keep <init> only)
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    <init>();
}
-keep class io.appfactory.crumbratio.platform.BakeNotificationActionReceiver {
    <init>();
}

# Firebase Auth, Firestore, AI Logic / Play flavor (no-op in FOSS flavor)
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**
-dontwarn com.google.android.play.**
