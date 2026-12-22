# TB710 runtime rotation Hook — source handoff

This source corresponds to the experimental add-on that the user reports working on TB710FU OriginOS 7. It is independent of the author's signed AIO APK and cooperates through the existing `Settings.Global.tb710_force_landscape_pkgs` setting.

## Integration points

- Source: `src/dev/tb710/runtime/RotationHook.java`
- Xposed legacy entry: `xposed_init`
- Package metadata: `AndroidManifest.xml`, `res/values/strings.xml`
- In the current standalone build, use an Xposed API 82-compatible compile-only API and Android API 23+ compile stubs. The compile-only Xposed stubs are intentionally not included in the runtime DEX; LSPosed provides those APIs.
- For direct integration into AIO source, retain AIO's existing `ForceLandAndRotationHook` and add this class as an additional `xposed_init` entry. Keep the AIO force-landscape list as the app selector. The add-on runs later at high callback priority and overrides selected apps' orientation query results with `SCREEN_ORIENTATION_FULL_USER`, plus removes AIO's fixed landscape configuration result.
- The additive feature should have an opt-out or guard if upstream changes its orientation behavior; retain the AIO camera, game and multiwindow exclusions. Re-test on each AIO/System update.

## User observed test

The user reported that the independent add-on supports switching both ways while the app stays open on their TB710FU. This is a user-reported device test, not an automated test. Normal Activity configuration recreation can occur; apps decide whether to preserve page state/playback.

## Upstream repository finding

The public repository discovered for the author currently contains only `README.md`, `changelog.md`, and `update.json` (no module source or Gradle project). The source here can be offered to the author, but a source-level PR cannot be made against that metadata-only repository unless the author publishes the actual project or accepts an externally prepared patch.
