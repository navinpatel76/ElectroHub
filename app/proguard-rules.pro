# ElectroHub ProGuard Rules
# Catalog app — no payment/ad SDKs to configure

# ─────────────────────────────────────────────────────────────────────────────
# General
# ─────────────────────────────────────────────────────────────────────────────

-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations

# Preserve line numbers for Crashlytics stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ─────────────────────────────────────────────────────────────────────────────
# Hilt / Dagger
# ─────────────────────────────────────────────────────────────────────────────

-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
-dontwarn dagger.hilt.internal.**

-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

-keepclasseswithmembers class * {
    @dagger.hilt.android.AndroidEntryPoint <methods>;
}

-keepclasseswithmembers class * {
    @dagger.hilt.* <methods>;
}

-keep @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel

-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
    @javax.inject.Inject <fields>;
    @javax.inject.Inject <methods>;
}

-keep @dagger.Module class *
-keep @dagger.hilt.InstallIn class *
-keep @javax.inject.Singleton class *

# ─────────────────────────────────────────────────────────────────────────────
# Room
# ─────────────────────────────────────────────────────────────────────────────

-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *
-keep @androidx.room.Database class *
-keep @androidx.room.TypeConverter class *

-keepclassmembers class * {
    @androidx.room.* <methods>;
}

-dontwarn androidx.room.paging.**

# ─────────────────────────────────────────────────────────────────────────────
# Firebase — Firestore models, Remote Config
# ─────────────────────────────────────────────────────────────────────────────

-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Firestore: keep @PropertyName-annotated fields for document mapping
-keepclassmembers class com.navin.electrohub.** {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}

# Firestore DTOs and domain models
-keep class com.navin.electrohub.data.remote.model.** { *; }
-keep class com.navin.electrohub.domain.model.** { *; }
-keepclassmembers class com.navin.electrohub.data.remote.model.** {
    <init>(...);
}

# Keep enums (used in Firestore mapping)
-keepclassmembers enum com.navin.electrohub.domain.model.** {
    <fields>;
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Kotlin data classes used as Firestore documents
-keep @kotlinx.serialization.Serializable class com.navin.electrohub.** { *; }

-keepclassmembers class com.navin.electrohub.** {
    *** copy(...);
    *** component*();
}

# Remote Config defaults
-keepclassmembers class * {
    @com.google.firebase.remoteconfig.FirebaseRemoteConfig <methods>;
}

# ─────────────────────────────────────────────────────────────────────────────
# Kotlin Serialization
# ─────────────────────────────────────────────────────────────────────────────

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keepclasseswithmembers class **$$serializer {
    *** INSTANCE;
}

-if @kotlinx.serialization.Serializable class com.navin.electrohub.**
-keepclassmembers class com.navin.electrohub.** {
    *** Companion;
}
-keepclasseswithmembers class com.navin.electrohub.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.navin.electrohub.**$$serializer { *; }
-keepclassmembers class com.navin.electrohub.** {
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer();
}

# ─────────────────────────────────────────────────────────────────────────────
# Coil
# ─────────────────────────────────────────────────────────────────────────────

-keep class coil.** { *; }
-keep class coil3.** { *; }
-keep interface coil3.** { *; }
-dontwarn coil3.**

-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# ─────────────────────────────────────────────────────────────────────────────
# Coroutines
# ─────────────────────────────────────────────────────────────────────────────

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ─────────────────────────────────────────────────────────────────────────────
# Compose (release stability)
# ─────────────────────────────────────────────────────────────────────────────

-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# ─────────────────────────────────────────────────────────────────────────────
# Accompanist (SwipeRefresh)
# ─────────────────────────────────────────────────────────────────────────────

-keep class com.google.accompanist.** { *; }
-dontwarn com.google.accompanist.**
