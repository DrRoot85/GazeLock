# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /sdk/tools/proguard/proguard-android.txt

# Keep compression enabled
-keepattributes *Annotation*
-dontwarn sun.**
-keep class **$.R$*.class { *; }
-keep class androidx.compose.** { *; }
-keep class androidx.navigation.** { *; }

# Keep ML Kit classes
-keep class com.google.mlkit.** { *; }

# Keep Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-dontwarn retrofit2.**

# Keep Kotlinx Serialization
-keep class kotlinx.serialization.** { *; }
