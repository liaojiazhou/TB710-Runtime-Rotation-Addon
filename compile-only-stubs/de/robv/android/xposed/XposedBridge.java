package de.robv.android.xposed;
import java.lang.reflect.Member;
import java.util.Set;
public final class XposedBridge {
    public static Set<Member> hookAllMethods(Class<?> clazz, String methodName, XC_MethodHook callback) { return null; }
    public static void log(String message) {}
    public static void log(Throwable error) {}
}
