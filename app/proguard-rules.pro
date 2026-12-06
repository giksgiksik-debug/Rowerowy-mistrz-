# Keep AndroidSVG reflection/parser internals intact under R8
-keep class com.caverock.androidsvg.** { *; }
-dontwarn com.caverock.androidsvg.**
