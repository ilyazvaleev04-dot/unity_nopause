package com.example.nounitypause;

import android.app.Activity;
import java.lang.reflect.Method;
import java.util.Set;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class MainHook implements IXposedHookLoadPackage {

    // Add package names here; rebuild via GitHub Actions after changes
    private static final String[] TARGETS = {
        "com.plarium.raidlegends",
        "com.android.chrome"
    };

    @Override
    public void handleLoadPackage(final LoadPackageParam lpp) {
        boolean match = false;
        for (String pkg : TARGETS) {
            if (pkg.equals(lpp.packageName)) { match = true; break; }
        }
        if (!match) return;

        XposedBridge.log("NoUnityPause: loaded in " + lpp.packageName);
        int hooked = 0;

        // Layer 1: all pause-like methods of UnityPlayer
        try {
            Class<?> up = XposedHelpers.findClass(
                    "com.unity3d.player.UnityPlayer", lpp.classLoader);
            for (Method m : up.getDeclaredMethods()) {
                String n = m.getName();
                if (n.equals("pause") || n.equals("onPause")
                        || n.equals("nativePause")
                        || n.equals("applicationOnPause")) {
                    XposedBridge.hookMethod(m, XC_MethodReplacement.DO_NOTHING);
                    XposedBridge.log("NoUnityPause: hooked UnityPlayer." + n);
                    hooked++;
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NoUnityPause: UnityPlayer not found: " + t);
        }

        // Layer 2: activity never tells the engine it went invisible
        try {
            Set<XC_MethodHook.Unhook> paused = XposedBridge.hookAllMethods(
                    Activity.class, "performPause",
                    XC_MethodReplacement.DO_NOTHING);
            hooked += paused.size();
            XposedBridge.log("NoUnityPause: hooked Activity.performPause (" + paused.size() + ")");
        } catch (Throwable t) {
            XposedBridge.log("NoUnityPause: performPause fail: " + t);
        }
        try {
            Set<XC_MethodHook.Unhook> stopped = XposedBridge.hookAllMethods(
                    Activity.class, "performStop",
                    XC_MethodReplacement.DO_NOTHING);
            hooked += stopped.size();
            XposedBridge.log("NoUnityPause: hooked Activity.performStop (" + stopped.size() + ")");
        } catch (Throwable t) {
            XposedBridge.log("NoUnityPause: performStop fail: " + t);
        }

        XposedBridge.log("NoUnityPause: total hooks = " + hooked);
    }
}
