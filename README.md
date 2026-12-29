# NT ISLAND

NT ISLAND 是一款面向 Android 的动态灵动岛应用，通过悬浮胶囊呈现充电、媒体播放、通知和蓝牙音频设备状态。

## 功能

- 充电状态、电量进度、功率和预计充满时间
- 音乐与媒体会话展示
- 通知展示和按应用筛选
- 蓝牙耳机与音响设备识别
- 悬浮胶囊大小、展开和收起行为设置
- 重启恢复与辅助功能服务重连
- Android 14 及以上版本

## 构建

需要 JDK 17、Android SDK Platform 35 和 Android Build Tools 35.0.0。项目附带 Gradle Wrapper。

Windows

    .\gradlew.bat assembleDebug

macOS 或 Linux

    ./gradlew assembleDebug

Debug APK 输出在 app/build/outputs/apk/debug/app-debug.apk。此仓库不包含签名私钥和发布签名。发布构建应使用自己的密钥，并通过本机安全配置注入签名参数。

## 安装与权限

安装后在系统设置中开启 NT ISLAND 的悬浮窗、通知读取和辅助功能权限。部分厂商系统还需要允许后台运行或将电池优化设为不受限制。

如需应用内控制系统通知横幅，需要通过 ADB 授予 Android 的安全设置权限

    adb shell pm grant io.local.island android.permission.WRITE_SECURE_SETTINGS

此权限由 Android 系统保护，授予前请确认你信任此应用。NT ISLAND 不需要 Root。

## 许可

NT ISLAND 的项目代码采用 MIT License。第三方依赖和资源仍按各自许可证使用。