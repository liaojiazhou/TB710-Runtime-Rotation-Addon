# TB710 运行时旋转插件

联想小新平板 Pro GT（TB710FU）OriginOS 7 上，配合原 AIO 模块「强制横屏」使用的 LSPosed 独立插件。包名 `io.github.liaojiazhou.tb710rotation`（v0.1.2 起由旧包名 `dev.tb710.runtime.rotation` 变更，以满足 LSPosed 模块仓库包名归属要求；旧版用户需卸载旧版、安装新版后在 LSPosed 重新启用并勾选系统框架作用域），已在 TB710FU 真机实测：被选中的 App 运行时可随设备方向横竖实时切换，不用杀进程重开。

## 适配条件（必须同时满足）

| 条件 | 要求 |
|---|---|
| 设备 | 联想小新平板 Pro GT，型号 **TB710FU**（其他设备未适配、未测试） |
| 系统 | **OriginOS 7 移植包**（基于 Android 17），真机实测版本；原厂 ZUXOS / ColorOS / 其他系统未测试，不要直接套用 |
| 前置模块 | 原作者 AIO 模块 `TB710FU OriginOS7 AllInOne v3.0.4`（`com.tb710.aiofix`），且已在 AIO 里用「强制横屏」选好 App |
| 框架 | 已 Root + **LSPosed**（KernelSU + ZygiskNext/LSPosed 组合实测），作用域勾选系统框架 `android` |
| 设置 | 系统自动旋转打开（`accelerometer_rotation=1`） |
| 传感器 | 设备方向/加速度传感器正常（TB710FU 自带 Bosch 传感器） |

不满足以上任一条件时本插件不会生效或可能异常：没装 AIO 就没有选中名单（设置键为空）；AIO/系统升级后若设置键、框架方法名变化，需重新核对再启用。

## 用途

原 AIO 的强制横屏会把选中 App 固定为横屏。本插件不替代 AIO：AIO 继续当选 App 的选择器（全屏等处理保留），本插件只把方向结果改回跟随用户/传感器，让选中 App 在运行中也能横竖切换。

## 原理

- 读取 AIO 已有的设置键 `Settings.Global.tb710_force_landscape_pkgs` 判断选中包名。
- 在 `system_server`（`android` 进程）以优先级 10000 hook `ActivityRecord` 三个方法，排在 AIO 默认优先级回调之后覆盖结果：
  - `getOrientation` / `getRequestedOrientation` → 返回 `SCREEN_ORIENTATION_FULL_USER`（13）
  - `getRequestedConfigurationOrientation` → 返回 `0`（未定义，不固定配置方向）
- 不杀进程、不重启 App；方向由 Android 的 用户/传感器策略决定。Activity 配置重建仍可能正常发生，页面状态/媒体连续性取决于 App 本身。
- 安全排除：分屏/PiP、系统包（`android`、`com.android.*`、`com.vivo.*`、`com.tb710.*`）、相机/扫码页面不改方向。框架类或字段对不上时保持原行为。

## 使用

1. 先装好原作者 AIO 模块并在其中选好要强制横屏的 App。
2. 安装本插件 APK，在 LSPosed 中启用，作用域勾选 **系统框架（android）**。
3. 重启后生效。自动旋转需打开。

## 风险

这是 `system_server` 级 hook：代码或框架版本不匹配可能导致 system_server 崩溃/开机循环。不要自动推送安装到设备；每次 AIO/系统更新后需重新核对设置键、hook 方法名与排除规则再启用。真机实测成功不等于全 App/全版本回归覆盖。

不要与旧 KernelSU 轮询模块同时运行。

## 构建说明

- 源码：`src/io/github/liaojiazhou/tb710rotation/RotationHook.java`
- 入口：`xposed_init`（旧版 LSPosed 入口）
- 元数据：`AndroidManifest.xml`、`res/values/strings.xml`
- `compile-only-stubs/` 只是本地编译用的 Xposed 签名桩，**严禁打进 APK**，运行时由 LSPosed 提供真实类。
- 用 Android SDK 的 `javac`/`d8`/`aapt2` 或等价 Gradle 工程编译打包签名即可；本仓库为源码维护用，不含原作者 AIO 的 APK/ZIP。

## 基于原作者

本插件基于原作者 **NandaNg314** 的 AIO 模块开发，离不开他的工作：

- 原作者仓库：[NandaNg314/TB710FU-OOS7-AllInOne](https://github.com/NandaNg314/TB710FU-OOS7-AllInOne)（公开仓库目前只有发布说明与更新信息，无源码）
- 依赖的原模块：`TB710FU OriginOS7 AllInOne v3.0.4`，包名 `com.tb710.aiofix`，其中的「强制横屏」选 App 功能与设置键 `tb710_force_landscape_pkgs` 均为原作者实现
- 本插件是独立的 LSPosed 插件（包名 `io.github.liaojiazhou.tb710rotation`），不是原作者 AIO 的源码，也没有修改/重签原作者 APK；原 AIO 继续负责选 App 与全屏处理，本插件只补运行时横竖切换
- 感谢原作者为 TB710FU OriginOS 7 移植与适配所做的工作。如原作者后续开源或愿意合并，本插件的 Hook 思路可直接并入 AIO

## 相关文档

- `README-SOURCE.md` — 源码说明与集成要点
- `README-PR.md` — 给原作者的集成/兼容说明（原作者公开仓库目前只有发布元数据、无源码）
- `README-TEST.md` — 真机测试步骤与恢复警告
