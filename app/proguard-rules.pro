# Keep ML Kit + Room generated classes
-keep class com.google.mlkit.** { *; }
-keep class androidx.room.** { *; }
-keepclassmembers class * { @androidx.room.* <methods>; }
