# ── Debugging info (retain for crash reports) ─────────────────────────────
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── Kotlin ────────────────────────────────────────────────────────────────
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

# ── Jetpack Compose ───────────────────────────────────────────────────────
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# ── Google Maps SDK ───────────────────────────────────────────────────────
-keep class com.google.android.gms.maps.** { *; }
-keep interface com.google.android.gms.maps.** { *; }
-dontwarn com.google.android.gms.**

# ── Play Services (Location + Maps) ──────────────────────────────────────
-keep class com.google.android.gms.location.** { *; }
-dontwarn com.google.android.gms.location.**

# ── osmdroid ──────────────────────────────────────────────────────────────
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**

# ── App classes (ViewModel, Receivers, Services) ─────────────────────────
-keep class com.usayeedautomotives.carlauncher.** { *; }

# ── MediaSession / NotificationListener ──────────────────────────────────
-keep class android.media.session.** { *; }
-keep class android.service.notification.** { *; }