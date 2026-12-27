<div align="center">

<img src="docs/rest.gif" width="214" alt="橘子把两只前爪放平，趴着眨眼">

# 橘子桌宠 · OrangePet

一只会趴在屏幕边上陪你的小橘猫。

**Android 8.0+** · 离线运行 · 默认静音

[下载安装包](https://github.com/zzddhhxx/OrangePet/releases/latest) · [更新记录](CHANGELOG.md) · [素材授权](ASSETS.md)

</div>

## 把橘子带到桌面

从 Releases 下载 Orange-3.0.1.apk，安装后打开「陪伴」，允许「显示在其他应用上层」，返回应用点「召唤到桌面」。在「陪伴」点「收起」即可停止悬浮服务。

| 手势 | 默认反应 |
| --- | --- |
| 单击 | 摸头，回应随情绪变化 |
| 双击 | 后空翻 |
| 三连击 | 玩逗猫棒，可在设置中更换 |
| 长按 | 打开互动菜单 |
| 慢拖 | 自由放置，靠边探头或倒挂 |
| 快速拖甩 | 弹力球 |

可以陪它玩七种小游戏，喂食、洗澡、换装，或打开自由模式关闭养成数值。学习时可用 25 分钟专注计时。默认预留屏幕底部 39% 给键盘，输入法较高时可在设置中调整。

## 权限与兼容性

悬浮权限用于显示角色，前台服务用于持续运行。无需联网、通讯录、相机或麦克风。ColorOS 如果清理后台服务，可在应用耗电管理中允许后台活动。部分系统无法准确提供键盘高度或全屏状态。

[原版模拟测试记录](docs/original-tests.txt) 来自 3.0.1 签名版，未在 OPPO 真机验证。Actions 构建使用独立的调试包名，不能覆盖正式版。

## 开发

用 Android Studio Ladybug 或更新版本打开仓库根目录。安装 Android SDK 35，使用 JDK 17 和仓库自带的 Gradle 8.9。

```sh
bash tests/run.sh
bash gradlew :app:assembleDebug
```

调试包在 app/build/outputs/apk/debug/。每次推送和拉取请求都将触发测试及调试构建。正式签名密钥不随源码分发。

原创代码采用 [MIT](LICENSE)，角色与动画另见[素材使用说明](ASSETS.md)。
