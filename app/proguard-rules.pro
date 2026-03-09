# FrameTV ProGuard rules
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.dagger.* <methods>;
}
