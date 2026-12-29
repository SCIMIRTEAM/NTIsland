<h1 align="center">NT ISLAND</h1>
<p align="center">Android 点阵灵动岛 · Android 14 及以上 · 无需 Root · <a href="LICENSE">MIT</a></p>

![充电时显示绿色点阵与电量环，播放音乐时切换为红色频谱与音符](docs/images/preview.png)

接上电源，前置摄像头旁亮起一圈电量指示。播放音乐，点阵随节奏起伏。轻点胶囊，歌名沿屏幕顶端横向展开。想看封面和播放控件，再点一下歌名。

## 四种日常场景

| 场景 | 胶囊里有什么 | 可以怎么用 |
| --- | --- | --- |
| 音乐播放 | 实时频谱、曲目信息和播放控件 | 展开音乐卡片后，轻点封面回到播放器 |
| 消息通知 | 来自所选应用的消息预览 | 在「消息通知」里只选常用聊天应用，减少打扰 |
| 充电 | 随电量变色的进度环 | 开启「充电增强」查看更多信息，功率和预计充满时间取决于设备提供的数据 |
| 蓝牙音频 | 已连接设备的类型图标 | 选中已配对设备，分别指定耳机或音响图标 |

## 调成适合你屏幕的样子

<p align="center">
  <img src="docs/images/home.png" width="42%" alt="NT ISLAND 首页，显示充电预览、运行状态和功能入口">
  &nbsp;&nbsp;
  <img src="docs/images/appearance.png" width="42%" alt="外观设置中的音乐预览、尺寸滑块和频谱配色">
</p>

**先对齐摄像头。** 打开「外观」，调整垂直偏移，让胶囊中心与前摄对齐。再调高度和宽度，给两侧的状态栏图标留出空间。切换充电和音乐预览，检查两种状态下的效果。

**再调整收起时机。** 在「交互与显示」里设置展开停留时间，以及点按胶囊外部后的收起延迟。想立刻收起时，直接在胶囊上向上滑动。

## 首次使用

1. 安装 APK，打开 NT ISLAND，按应用提示开启悬浮窗和无障碍服务。
2. 需要消息预览或媒体识别时，开启通知使用权。该权限允许应用读取通知内容，展示筛选只控制哪些消息在岛上展开。
3. 按需允许附近设备访问和录音权限，分别用于蓝牙设备识别和实时频谱。
4. 如果锁屏后胶囊经常消失，在系统设置里允许自启动，并将电池用量设为「不受限制」。不同系统的选项名称可能不同。

<details>
<summary><strong>可选设置 · 避免系统横幅和灵动岛重复提醒</strong></summary>

如果希望直接在 NT ISLAND 内切换系统横幅，请先在手机上启用 USB 调试，连接已获授权的电脑，再运行一次以下命令。

~~~sh
adb shell pm grant io.local.island android.permission.WRITE_SECURE_SETTINGS
~~~

**关闭系统横幅会影响所有应用**，包括未在岛上展示的应用。停用或卸载 NT ISLAND 前，请先在应用内恢复系统横幅。仅撤销授权不会恢复原设置。

这项权限还允许修改其他受保护的系统设置。请只向你信任的构建授权。恢复横幅后，可用以下命令撤销权限。

~~~sh
adb shell pm revoke io.local.island android.permission.WRITE_SECURE_SETTINGS
~~~

</details>

## 从源码构建

准备 JDK 17、Android SDK Platform 35 和 Build Tools 35.0.0。在仓库根目录运行随项目提供的 Gradle Wrapper。

**Windows PowerShell**

~~~powershell
.\gradlew.bat assembleDebug
~~~

**macOS / Linux**

~~~sh
sh ./gradlew assembleDebug
~~~

生成的调试包位于 `app/build/outputs/apk/debug/app-debug.apk`。连接已开启 USB 调试的设备后，可直接安装。

~~~sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
~~~

仓库不包含发布签名私钥。发布构建请使用自己的密钥，在本地配置签名。

## 许可

项目代码采用 [MIT License](LICENSE)。第三方依赖和资源遵循各自的许可证。
