# Reglas para cuando se active la minificacion (isMinifyEnabled = true).
# Retrofit + Gson: conservar los DTO de la API externa y sus anotaciones.
-keepattributes Signature, *Annotation*
-keep class com.example.myapplication.data.remote.** { *; }
-keep class com.example.myapplication.data.models.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
