# TB710 Runtime Rotation Add-on — Source

Source for the LSPosed add-on reported working on TB710FU OriginOS 7. This repository source is offered so the original AIO author can review and integrate it; the author's public repository currently contains only release metadata, not source code.

## What it does

For package names listed in the existing AIO setting `Settings.Global.tb710_force_landscape_pkgs`, this add-on overrides the AIO's system_server orientation results to `SCREEN_ORIENTATION_FULL_USER` and removes its fixed landscape configuration hint. The original AIO's Force-Landscape picker therefore remains the app selector, while Android's user/sensor orientation policy can change portrait/landscape without the add-on force-stopping or relaunching the app.

## Files

- `src/dev/tb710/runtime/RotationHook.java` — implementation
- `xposed_init` — legacy LSPosed entry point
- `AndroidManifest.xml` and `res/values/strings.xml` — module metadata/display name
- `README-PR.md` — upstream integration and compatibility notes
- `README-TEST.md` — device setup, test steps and system_server recovery warning
- `compile-only-stubs/` — minimal Xposed signatures used only for local compilation; **do not package these classes in the APK**. LSPosed supplies real Xposed classes at runtime.

## Integration notes

Keep the original `ForceLandAndRotationHook` and AIO package selector. Add this entry point and preserve a higher-priority callback so it runs after the AIO's default-priority `afterHookedMethod` callbacks. Keep camera, game, split-screen and other existing safety exclusions. Re-test against each new AIO/System release; this code depends on the current `ActivityRecord` method names and `tb710_force_landscape_pkgs` setting key.

The user reports successful live horizontal↔portrait switching on their device with the built add-on. This is not an automated regression test for other apps/devices/builds. Activity configuration recreation may still happen normally, so app page state and media continuity depend on that app.
