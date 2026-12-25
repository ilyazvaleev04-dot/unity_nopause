package com.example.nounitypause;

import java.lang.reflect.Method;
import de.robv.android.xposed.IXposedHookLoadPackage;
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
                if (n.equals("pause") || n.equals("nativePause")
                        || n.equals("applicationOnPause")) {
                    XposedBridge.hookMethod(m, XC_MethodReplacement.returnNull());
                    XposedBridge.log("NoUnityPause: hooked UnityPlayer." + n);
                    hooked++;
                }
            }
        } catch (Throwable t) {
            XposedBridge.log("NoUnityPause: UnityPlayer not found: " + t);
        }

        // Layer 2: activity never tells the engine it went invisible
        try {
            XposedHelpers.findAndHookMethod("android.app.Activity",
                    lpp.classLoader, "performPause",
                    XC_MethodReplacement.returnNull());
            XposedBridge.log("NoUnityPause: hooked Activity.performPause");
            hooked++;
        } catch (Throwable t) {
            XposedBridge.log("NoUnityPause: performPause fail: " + t);
        }
        try {
            XposedHelpers.findAndHookMethod("android.app.Activity",
                    lpp.classLoader, "performStop",
                    XC_MethodReplacement.returnNull());
            XposedBridge.log("NoUnityPause: hooked Activity.performStop");
            hooked++;
        } catch (Throwable t) {
            XposedBridge.log("NoUnityPause: performStop fail: " + t);
        }

        XposedBridge.log("NoUnityPause: total hooks = " + hooked);
    }
}
