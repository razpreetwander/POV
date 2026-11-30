# Keep kotlinx.serialization classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class world.xsupreme.pov.model.**$$serializer { *; }
-keepclassmembers class world.xsupreme.pov.model.** {
    *** Companion;
}
-keepclasseswithmembers class world.xsupreme.pov.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
