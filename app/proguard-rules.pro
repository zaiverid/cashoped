# Cashoped ProGuard / R8 Obfuscation & Security Rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Strip all verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int d(...);
    public static int w(...);
}

# Gson & Retrofit models
-keep class com.cashoped.model.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# SQLCipher
-keep class net.zetetic.** { *; }
-keep class net.sqlcipher.** { *; }

# RootBeer
-keep class com.scottyab.rootbeer.** { *; }

# Play Integrity
-keep class com.google.android.play.core.integrity.** { *; }
