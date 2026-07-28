# ========================
# 通用保留规则
# ========================
-keepattributes Signature, Exceptions, *Annotation*, RuntimeVisibleAnnotations, AnnotationDefault, InnerClasses, EnclosingMethod, Deprecated

# ========================
# Hilt / Dagger
# ========================
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel
-keepclassmembers class * { @dagger.hilt.android.lifecycle.HiltViewModel <init>(...); }
-keep class javax.inject.** { *; }
-keep class * implements javax.inject.Provider

# ========================
# Retrofit & OkHttp
# ========================
-keepattributes Signature, Exceptions
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-keepclasseswithmembers interface * { @retrofit2.http.* <methods>; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# ========================
# kotlinx.serialization
# ========================
-keep class kotlinx.serialization.** { *; }
-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class **.Models$* { *; }
-keepclassmembers class com.zjyingshi.app.data.model.** { *; }
-keepclassmembers class com.zjyingshi.app.data.network.** { *; }

# ========================
# Room
# ========================
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * { @androidx.room.* <fields>; }
-keepclassmembers class * { @androidx.room.Dao <methods>; }

# ========================
# DataStore
# ========================
-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**

# ========================
# Coil 图片加载
# ========================
-keep class coil.** { *; }
-dontwarn coil.**

# ========================
# Media3 ExoPlayer
# ========================
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# ========================
# Compose
# ========================
-dontwarn androidx.compose.**

# ========================
# 应用自有模型类（确保反射和序列化正常）
# ========================
-keep class com.zjyingshi.app.data.model.** { *; }
-keep class com.zjyingshi.app.data.network.** { *; }
-keep class com.zjyingshi.app.data.database.entity.** { *; }
-keep class com.zjyingshi.app.data.datastore.** { *; }
