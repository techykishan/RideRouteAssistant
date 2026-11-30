# Keep Material3 classes
-keep class androidx.compose.material3.** { *; }

# Keep Compose classes
-keep class androidx.compose.** { *; }

# Keep Navigation Compose
-keep class androidx.navigation.compose.** { *; }

# Keep Room classes
-keep class androidx.room.** { *; }

# Keep DataStore classes
-keep class androidx.datastore.** { *; }

# Keep serialization classes
-keep class kotlinx.serialization.** { *; }

# Keep data classes
-keepclassmembers class com.personalrideassistant.** {
    *** get*();
    void set*(***);
}
