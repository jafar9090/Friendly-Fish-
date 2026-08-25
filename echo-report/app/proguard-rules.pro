-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keep,includedescriptorclasses class com.dedaa.echoreport.**$$serializer { *; }
-keepclassmembers class com.dedaa.echoreport.** {
    *** Companion;
}
-keepclasseswithmembers class com.dedaa.echoreport.** {
    kotlinx.serialization.KSerializer serializer(...);
}
