# TB710 Runtime Rotation Add-on — Experimental APK

This is an independent LSPosed add-on prototype for TB710FU OriginOS 7. It is not the old KernelSU polling/force-stop module.

## How the coexistence design works

- Keep the original `TB710FU OriginOS 7` AIO module enabled.
- In the AIO dashboard's **强制横屏** list, keep the target app selected (for example 网易云音乐). The AIO continues to provide its fullscreen/resizable workaround.
- Enable this add-on in LSPosed and set its scope to **android** (system_server).
- This add-on hooks `ActivityRecord.getOrientation`, `getRequestedOrientation`, and `getRequestedConfigurationOrientation` at higher callback priority. For apps in the AIO list it requests `SCREEN_ORIENTATION_FULL_USER` and removes the AIO's fixed landscape configuration hint, leaving rotation to Android's user/sensor orientation policy.
- It does not poll, force-stop, or relaunch apps. A normal Activity configuration recreation may still occur while the process remains alive; app state/audio preservation is application-dependent.

## Safety and test procedure

This is not tested on the device. Hooks run in system_server and a bad vendor-framework assumption can crash system_server or cause a boot loop. Do not install unless you know how to disable/remove LSPosed modules through KernelSU recovery/safe mode. Keep the existing AIO module unchanged. The prior `TB710FU Smart App Rotation` KernelSU polling module (v0.2.1) must be uninstalled/disabled first; do not run it together with this add-on.

After enabling LSPosed scope, reboot once so system_server loads the hook. Test one non-critical app first with auto-rotate enabled. Start in landscape and rotate portrait without manually leaving the app, then rotate back. If system_server restarts, the app stays frozen, or the UI fails to rotate, disable this add-on in LSPosed and reboot; do not repeatedly retry.

## Build validation

Built against Android API 23 stubs and the Xposed API signatures used by the existing AIO module. APK alignment, package metadata, DEX class presence, exclusion of compile-only stubs, and v1/v2/v3 APK signatures were checked. This does not prove Xposed callback ordering on this exact LSPosed/Vector build or prove runtime rotation works. A source/API stub was used at compile time; actual Xposed classes are supplied by LSPosed at runtime.
