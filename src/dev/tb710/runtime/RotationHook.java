package dev.tb710.runtime;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.provider.Settings;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.util.Locale;

/** Uncompiled experiment. Not a validated or installable module. */
public final class RotationHook implements IXposedHookLoadPackage {
    private static final String KEY = "tb710_force_landscape_pkgs";
    private static volatile Context context;

    @Override public void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (!"android".equals(p.packageName) || !"android".equals(p.processName)) return;
        Class<?> ams = XposedHelpers.findClassIfExists(
                "com.android.server.am.ActivityManagerService", p.classLoader);
        Class<?> ar = XposedHelpers.findClassIfExists(
                "com.android.server.wm.ActivityRecord", p.classLoader);
        if (ams == null || ar == null) {
            XposedBridge.log("TB710Runtime: required classes absent; inactive");
            return;
        }
        XposedBridge.hookAllMethods(ams, "systemReady", new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam param) {
                try {
                    context = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
                } catch (Throwable e) { XposedBridge.log(e); }
            }
        });
        // Xposed executes higher-priority BEFORE callbacks first and their
        // AFTER callbacks last. Use a higher priority to override the AIO's
        // default-priority orientation result.
        XC_MethodHook userOrientation = new XC_MethodHook(10000) {
            @Override protected void afterHookedMethod(MethodHookParam param) {
                if (eligible(param.thisObject)) {
                    param.setResult(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
                }
            }
        };
        XposedBridge.hookAllMethods(ar, "getOrientation", userOrientation);
        XposedBridge.hookAllMethods(ar, "getRequestedOrientation", userOrientation);
        XposedBridge.hookAllMethods(ar, "getRequestedConfigurationOrientation",
                new XC_MethodHook(10000) {
            @Override protected void afterHookedMethod(MethodHookParam param) {
                if (eligible(param.thisObject)) {
                    // SENSOR/USER directions don't impose a fixed configuration
                    // orientation. Let the display configuration supply it.
                    param.setResult(0);
                }
            }
        });
        XposedBridge.log("TB710Runtime: experimental orientation callbacks registered");
    }

    private static boolean eligible(Object record) {
        Context c = context;
        if (c == null || record == null) return false;
        try {
            ActivityInfo info = (ActivityInfo) XposedHelpers.getObjectField(record, "info");
            if (info == null || info.packageName == null) return false;
            // Do not alter split screen, PiP, camera/scanner pages, or system UI.
            if (Boolean.TRUE.equals(XposedHelpers.callMethod(record, "inMultiWindowMode"))) return false;
            String pkg = info.packageName;
            if (pkg.equals("android") || pkg.startsWith("com.android.")
                    || pkg.startsWith("com.vivo.") || pkg.startsWith("com.tb710.")) return false;
            String name = info.name == null ? "" : info.name.toLowerCase(Locale.ROOT);
            if (name.contains("camera") || name.contains("capture")
                    || name.contains("scanner") || name.contains("qrcode")) return false;
            String selected = Settings.Global.getString(c.getContentResolver(), KEY);
            if (selected == null) return false;
            for (String item : selected.split(",")) {
                if (pkg.equals(item.trim())) return true;
            }
        } catch (Throwable ignored) {
            // Unknown vendor framework: keep its original behavior.
        }
        return false;
    }
}
