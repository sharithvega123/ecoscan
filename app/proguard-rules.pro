# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep line number information for debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep all data classes and models
-keep class com.ideatech.ecoscan.data.** { *; }

# Keep all API services
-keep class com.ideatech.ecoscan.api.** { *; }

# Keep all ViewModels
-keep class com.ideatech.ecoscan.viewmodel.** { *; }

# Keep all repositories
-keep class com.ideatech.ecoscan.repository.** { *; }

# Keep JSON serialization classes
-keep class com.google.gson.** { *; }
-keep class org.json.** { *; }

# Keep Retrofit classes (even though we're not using them, they might be referenced)
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }

# Keep Hilt/Dagger classes
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }

# Keep coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Android classes that might be obfuscated
-keep class android.util.Log { *; }
-keep class android.util.LogPrinter { *; }

# Keep all public methods in our packages
-keepclassmembers class com.ideatech.ecoscan.** {
    public *;
}

# Keep enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Parcelable classes
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Keep Serializable classes
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}