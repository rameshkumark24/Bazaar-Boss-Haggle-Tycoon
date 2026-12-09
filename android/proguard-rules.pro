# R8's rules for the release build (TRD §1.3, Ship; EDGE-CASES SV-1). R8 only acts on release builds, so
# only the release build proves them: play it, kill it, resume it (LLD §7.3).
#
# Our own code needs no rules: the save and the content pack are read and written with explicit keys, never
# by reflection (TRD §4.5), and nothing is loaded by name. These are libGDX's, after its project template.

# scene2d makes its actions by reflection (Actions -> Pools -> ReflectionPool), out of R8's sight.
-keep public class com.badlogic.gdx.scenes.scene2d.** { *; }
-keep public class com.badlogic.gdx.graphics.g2d.BitmapFont { *; }
-keep public class com.badlogic.gdx.graphics.Color { *; }

# Any other libGDX class a pool makes by reflection keeps its no-argument constructor. R8's full mode drops
# a constructor that only reflection calls, even when the class itself stays.
-keepclassmembers class com.badlogic.gdx.** {
    public <init>();
}

# The Android backend refers to a class this game never uses.
-dontwarn com.badlogic.gdx.backends.android.AndroidFragmentApplication

# Crash reports keep their line numbers; the mapping file travels inside the bundle for Play's vitals.
-keepattributes LineNumberTable,SourceFile
-renamesourcefileattribute SourceFile
