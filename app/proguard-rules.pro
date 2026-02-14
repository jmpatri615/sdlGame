# Keep data classes for Room
-keep class com.kitcheninventory.data.local.entity.** { *; }
-keep class com.kitcheninventory.domain.model.** { *; }

# Keep Gson serialization
-keepattributes Signature
-keepattributes *Annotation*
