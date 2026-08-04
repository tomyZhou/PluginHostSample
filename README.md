# PluginHostSample

最小示例：宿主 app(:app) 在进程内动态加载插件 APK(:plugin)，并把插件返回的 View 显示出来。插件示例使用一个带文本的 SurfaceView 作为占位，你可以把它替换为真实 Cocos 的初始化流程（在插件中调用 JNI 初始化，并返回 Cocos 的 GLSurfaceView/SurfaceView）。

## 目录
- :app 主工程（宿主）
- :plugin 插件工程（会输出 plugin-debug.apk）

## 快速构建与运行
1. 在项目根（含 settings.gradle）中执行：
   - Windows: `gradlew :plugin:assembleDebug`
   - macOS/Linux: `./gradlew :plugin:assembleDebug`
2. 安装宿主：
   - `./gradlew :app:installDebug`
3. 将插件 APK 推到设备（或从电脑在设备上可选取该 APK）：
   - `adb push plugin/build/outputs/apk/debug/plugin-debug.apk /sdcard/Download/plugin-debug.apk`
4. 在设备上打开宿主应用，点击按钮选择刚才的 plugin-debug.apk 文件。
   - 宿主会把选中的 APK 复制到私有目录并启动 ProxyActivity 动态加载插件。
   - 你应看到蓝色背景和 "Plugin (Cocos) Loaded" 文本。

## 把真实 Cocos 集成到插件
- 在 plugin 模块的 `PluginEntry.onCreate(...)` 中完成 Cocos 所需的初始化：
  - 在宿主加载后调用 `PluginManager.loadAllNativeLibs(...)`，确保插件的 native 库已通过 System.load 加载。
  - 使用 `pluginContext.getAssets()` / `pluginContext.getResources()` 初始化 Cocos 引擎（asset manager 必须来自 plugin 的 AssetManager）。
  - 返回 Cocos 的 GLView（例如 `Cocos2dxGLSurfaceView`）。
- 注意 native 库的 ABI：确保插件 APK 包含目标设备的 lib/<abi>/*.so，宿主会按设备 ABI 解压并加载对应 .so。

## 已知限制
- 本示例为最小可运行样例，不处理插件在 manifest 中声明的 ContentProvider/Service/Receiver 的自动注册。
- 签名、权限、SharedUserId、Application 类模拟等在真实项目中可能需要额外处理。
- 推荐在生产中使用成熟框架（VirtualAPK / RePlugin）来处理组件注册、Resources 合并和更复杂的兼容性问题。

## 想要我代劳？
- 我可以把这些文件直接提交到你提供的现有 GitHub 仓库（请提供 `owner/repo` 并确认你允许写入）。
- 我也可以生成一个 zip 包并提供下载链接（请确认你想要 GitHub 仓库或 zip）。

欢迎告诉我下一步你想要我做什么：
- 把仓库推到 GitHub（请提供目标 repo）
- 生成 zip 下载包（我会把内容打包成可下载链接）
- 或把 PluginEntry 中的占位替换为某个指定版本的 Cocos 初始化示例（告诉我 Cocos 版本）
