# TB710 运行时旋转 Hook — 源码交接说明

本源码对应用户已在 TB710FU OriginOS 7 真机实测可用的实验插件。它独立于原作者签名的 AIO APK，通过已有的 `Settings.Global.tb710_force_landscape_pkgs` 设置键配合工作。

## 集成要点

- 源码：`src/io/github/liaojiazhou/tb710rotation/RotationHook.java`
- Xposed 旧版入口：`xposed_init`
- 包信息：`AndroidManifest.xml`、`res/values/strings.xml`
- 独立构建时使用兼容 Xposed API 82 的仅编译接口和 Android API 23+ 编译桩。仅编译用的 Xposed 桩不会进入运行时 DEX；LSPosed 会提供这些接口。
- 若直接集成进 AIO 源码，保留 AIO 原有的 `ForceLandAndRotationHook`，把本类作为额外 `xposed_init` 入口加入。继续用 AIO 的强制横屏名单选应用。本插件以高优先级后执行，把选中应用的方向查询结果覆盖为跟随用户/传感器（`SCREEN_ORIENTATION_FULL_USER`），并去掉 AIO 固定横屏的配置结果。
- 若上游改变方向行为，应给这个附加功能留开关或保护；保留 AIO 的相机、游戏、多窗口排除。每次 AIO/系统更新后重新测试。

## 用户真机实测

用户报告独立插件在 TB710FU 上应用保持打开即可双向横竖切换。这是用户真机实测，不是自动化测试。页面配置重建可能正常发生；是否保留页面状态/播放进度由应用决定。

## 原作者仓库情况

原作者公开仓库目前只有 `README.md`、`changelog.md`、`update.json`（没有模块源码或 Gradle 工程）。本源码可提供给原作者，但在原作者公开实际工程或接受外部补丁前，无法对那个只有发布信息的仓库提源码级 PR。
