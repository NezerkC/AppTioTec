# Reglas estándar de ProGuard / R8 para AppTioTec (TíoTec Preventivo).
# Mantener modelos de dominio y DTOs remotos ante futura habilitación de isMinifyEnabled = true.

# Modelos del dominio
-keep class cl.duoc.tiotec.model.** { *; }

# DTOs y contratos Retrofit / Gson
-keep class cl.duoc.tiotec.data.remote.** { *; }

# Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**

# Gson
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
