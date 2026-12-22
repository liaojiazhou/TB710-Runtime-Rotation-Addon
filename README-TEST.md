# TB710 运行时旋转插件 — 实验版 APK

这是 TB710FU OriginOS 7 上的独立 LSPosed 插件原型，不是旧的 KernelSU 轮询/强杀模块。

## 共存设计

- 保持原 `TB710FU OriginOS 7` AIO 模块启用。
- 在 AIO 面板的**强制横屏**名单里保持目标应用选中（例如网易云音乐）。AIO 继续提供全屏/可调整大小等处理。
- 在 LSPosed 启用本插件，作用域勾选 **系统框架（android，系统服务进程）**。
- 本插件以更高回调优先级 Hook `ActivityRecord.getOrientation`、`getRequestedOrientation`、`getRequestedConfigurationOrientation`。对 AIO 名单中的应用请求跟随用户/传感器（`SCREEN_ORIENTATION_FULL_USER`），并去掉 AIO 固定横屏的配置提示，旋转交给安卓用户/传感器方向策略。
- 不轮询、不强杀、不重开应用。进程存活期间页面配置重建仍可能正常发生；应用状态/音频是否保留取决于应用。

## 安全与测试步骤

这是系统服务进程级 Hook，厂商框架假设错误可能导致系统服务崩溃或开机循环。不懂如何通过 KernelSU 恢复/安全模式禁用 LSPosed 模块的不要安装。保持原 AIO 模块不变。旧的 `TB710FU Smart App Rotation` KernelSU 轮询模块（v0.2.1）必须先卸载/禁用；不要与本插件同时运行。

启用 LSPosed 作用域后重启一次，让系统服务加载 Hook。打开自动旋转，先用一个不重要的应用测试：横屏进入后不离开应用转成竖屏，再转回来。若系统服务重启、应用卡住或界面不旋转，在 LSPosed 禁用本插件并重启；不要反复重试。

## 构建验证

基于 Android API 23 桩和原 AIO 模块使用的 Xposed API 签名构建。已检查 APK 对齐、包信息、DEX 类存在、仅编译桩未打包、v1/v2/v3 签名。这不能证明当前 LSPosed/Vector 版本的回调顺序，也不能代替运行时旋转实测；编译时用的是源码/API 桩，真实 Xposed 类由 LSPosed 在运行时提供。
