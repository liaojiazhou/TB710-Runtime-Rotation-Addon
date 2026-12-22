# TB710 运行时旋转插件 — 源码说明

这是已在 TB710FU OriginOS 7 真机实测可用的 LSPosed 独立插件源码。提供本仓库是为了方便原 AIO 作者审查并集成；原作者公开仓库目前只有发布说明与更新信息，没有源码。

## 干嘛用的

对于原 AIO 设置键 `Settings.Global.tb710_force_landscape_pkgs` 中列出的包名，本插件把 AIO 在系统服务进程（`system_server`）中的方向结果覆盖为跟随用户/传感器（`SCREEN_ORIENTATION_FULL_USER`），并去掉固定横屏的配置提示。这样原 AIO 的「强制横屏」继续负责选应用，安卓自身的用户/传感器方向策略则可以在不杀进程、不重开应用的情况下横竖切换。

## 文件说明

- `src/io/github/liaojiazhou/tb710rotation/RotationHook.java` — 实现代码
- `xposed_init` — 旧版 LSPosed 入口
- `AndroidManifest.xml`、`res/values/strings.xml` — 模块信息与显示名称
- `README-PR.md` — 给原作者的集成与兼容说明
- `README-TEST.md` — 设备设置、测试步骤与系统服务恢复警告
- `compile-only-stubs/` — 仅本地编译用的最小 Xposed 签名桩；**严禁打进 APK**，运行时由 LSPosed 提供真实类。

## 集成要点

保留原 AIO 的 `ForceLandAndRotationHook` 和选应用功能，新增本入口，并保持更高优先级的回调，使其排在 AIO 默认优先级回调之后执行。保留相机、游戏、分屏等原有安全排除。每次 AIO/系统更新后都要重新测试；本代码依赖当前的 `ActivityRecord` 方法名和 `tb710_force_landscape_pkgs` 设置键。

用户已报告真机上应用不退出即可横竖双向切换。这不等于对其他应用/设备/版本做过自动化回归测试。页面配置重建仍可能正常发生，页面状态与播放连续性取决于应用本身。
