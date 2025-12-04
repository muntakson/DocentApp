# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep MQTT classes
-keep class org.eclipse.paho.** { *; }

# Keep OkHttp classes
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

# Keep Gson classes
-keep class com.google.gson.** { *; }

# Keep data classes
-keep class com.reeman.docent.data.** { *; }
