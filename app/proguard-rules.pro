# Filament 3D Engine
-keep class com.google.android.filament.** { *; }
-keep class com.google.android.filament.gltfio.** { *; }
-keep class com.google.android.filament.math.** { *; }
-keep class com.google.android.filament.utils.** { *; }
-dontwarn com.google.android.filament.**

# Room
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Database class *
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# Kotlin Coroutines
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# Koin
-keep class org.koin.** { *; }
-dontwarn org.koin.**

# ML Kit
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Serialization
-keep class kotlinx.serialization.** { *; }

# Keep model classes
-keep class com.keyguide.app.** { *; }
-keep class com.keyguide.app.keyboard3d.** { *; }
-keep class com.keyguide.app.training.** { *; }
-keep class com.keyguide.app.data.** { *; }
-keep class com.keyguide.app.sound.** { *; }
-keep class com.keyguide.app.ui.** { *; }

# Keep native libraries
-keep class * {
    native <methods>;
}