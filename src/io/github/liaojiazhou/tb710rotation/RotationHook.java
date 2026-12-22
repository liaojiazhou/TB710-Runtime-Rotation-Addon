package io.github.liaojiazhou.tb710rotation;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.provider.Settings;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import java.util.Locale;

/** TB710 运行时旋转插件：选中应用运行时跟随设备方向横竖切换。 */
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
            XposedBridge.log("TB710运行时旋转: 所需框架类不存在, 不启用");
            return;
        }
        XposedBridge.hookAllMethods(ams, "systemReady", new XC_MethodHook() {
            @Override protected void afterHookedMethod(MethodHookParam param) {
                try {
                    context = (Context) XposedHelpers.getObjectField(param.thisObject, "mContext");
                } catch (Throwable e) { XposedBridge.log(e); }
            }
        });
        // Xposed 高优先级回调的 before 先执行、after 后执行。
        // 用高优先级覆盖 AIO 默认优先级的方向结果。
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
                    // 跟随传感器/用户方向不固定配置方向，
                    // 交给显示配置决定。
                    param.setResult(0);
                }
            }
        });
        XposedBridge.log("TB710运行时旋转: 方向回调已注册");
    }

    private static boolean eligible(Object record) {
        Context c = context;
        if (c == null || record == null) return false;
        try {
            ActivityInfo info = (ActivityInfo) XposedHelpers.getObjectField(record, "info");
            if (info == null || info.packageName == null) return false;
            // 分屏、画中画、相机/扫码页面、系统界面不改方向。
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
            // 厂商框架对不上时保持原行为。
        }
        return false;
    }
}
