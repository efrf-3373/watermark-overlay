# 屏幕水印 · Screen Watermark

一个 Android 全屏平铺水印 App，界面按 iOS 分组卡片风格做，纯 Java 程序化布局，**不依赖 Gradle**，一条脚本直接出 APK。

水印窗口带 `FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE`，铺在屏幕最上层但触摸完全穿透，不影响其他应用的点击和输入法。

## 来源说明

本项目从第三方改包 `xhm go 1.1.0` 二次修改而来：只保留「全屏水印」这一件事，其余（音乐播放模块）整块删除，界面重写为 iOS 分组卡片样式。

- 包名：`com.screen.watermark`（原名里的 `xhm` 已全部去掉）
- 应用名：屏幕水印
- 版本：1.2.1（versionCode 4）
- minSdk 26 / targetSdk 34
- 编译 SDK：34

## 功能

1. 水印文字支持多条（最多 4 条、每条 30 字），多条同时铺满屏幕并交错分行；每条右侧 × 删除，底部「添加一条」新增。
2. 边输入边生效，没有保存按钮；改文字、改字号都会立刻刷新预览和屏幕上正在显示的水印。
3. 「字号」滑块 10–32 可调，默认 16。字号只改字本身大小，**行距 96dp / 字距 48dp 固定不变**。
4. 预览卡与全屏水印共用同一段绘制代码（`WatermarkCanvas`），看到的就是实际效果。
5. 前台服务常驻，通知栏卡片带「关闭水印」按钮；App 内开关也能关。
6. 一个开关控制显示/隐藏，状态行实时显示「显示中 / 未开启」。

## 水印参数

- 角度 −28°、加粗
- 字号 10–32，默认 16dp
- 白色 32% 填充（`argb 82,255,255,255`）+ 黑色 28% 描边（`argb 72,0,0,0`），描边宽 `max(1, density)`
- 纵向固定 96dp 一行、横向固定 48dp 间隔，不随字号缩放
- 平铺靠 `WatermarkCanvas` 按屏幕尺寸循环绘制，横竖屏都铺满

## 权限（4 个，没有 INTERNET）

| 权限 | 用途 |
|---|---|
| SYSTEM_ALERT_WINDOW | 画全屏悬浮水印 |
| FOREGROUND_SERVICE / FOREGROUND_SERVICE_SPECIAL_USE | 前台服务保持水印常驻 |
| POST_NOTIFICATIONS | 通知栏开关卡片 |

没有网络、存储、通讯录、定位、无障碍、设备管理器权限，**不具备联网能力**。

## 目录结构

```
app/src/main/
├── AndroidManifest.xml
├── java/com/screen/watermark/
│   ├── MainActivity.java      # 主界面（iOS 分组卡片布局、多条文字输入）
│   ├── WatermarkService.java  # 前台服务 + 全屏水印窗口
│   ├── WatermarkCanvas.java   # 水印绘制（预览与全屏共用）
│   ├── WatermarkPreview.java  # 设置页预览块
│   ├── IosSwitch.java         # iOS 风格开关（自绘 51×31dp）
│   ├── IosSlider.java         # iOS 风格滑块（4dp 轨道 + 28dp 滑块 + 44dp 触摸区）
│   └── IosUi.java             # 颜色/圆角/字号/卡片等设计参数
└── res/
    ├── drawable/ic_launcher_foreground.xml    # 矢量图标前景（白色「水」）
    ├── mipmap-anydpi-v26/ic_launcher.xml      # 自适应图标
    └── values/strings.xml、ic_launcher_background.xml
build.sh                       # 一键打包：aapt2 → javac → d8 → zipalign → apksigner
preview/make_preview.py        # 393×852 界面预览生成脚本（Playwright）
LICENSE
```

想换主色、圆角、字号：改 `IosUi.java` 里的常量。
想改水印角度、透明度、间距或字号范围：改 `WatermarkCanvas.java`。

## 编译

需要 JDK 11+、Android SDK build-tools（含 aapt2 / d8 / zipalign / apksigner）、platform-34 的 `android.jar`。

```bash
export JAVA_HOME=~/android-sdk/jdk-17
export PATH=$JAVA_HOME/bin:$PATH
ANDROID_SDK_ROOT=~/android-sdk ./build.sh
```

默认找 `$HOME/android-sdk/build-tools/34.0.0` 与 `$HOME/android-sdk/platforms/android-34/android.jar`，也可以用 `BUILD_TOOLS`、`ANDROID_JAR` 单独指定。

产物：`屏幕水印-<版本>.apk`，已 zipalign 并用 v2+v3 签名。

## 签名

仓库**不包含**签名证书。首次运行 `build.sh` 会自动用 `keytool` 生成 `keystore/screen-watermark.jks`（口令 `screenwm`，别名 `screen-watermark`）。

自定义证书的话，改 `build.sh` 末尾的 `KEYSTORE` / `--ks-key-alias` / `--ks-pass` 即可。

升级安装必须用同一个证书签名，否则系统会当成另一个应用，需要先卸载旧版。自签名证书安装时可能提示「来源未知」，那是签名可信度判定，不代表有毒。

## 预览图

```bash
python3 preview/make_preview.py
```

需要 Playwright + Chromium（脚本里 `executable_path="/usr/local/bin/chromium"`，按自己环境改）。输出 393×852@3x 的界面图到 `preview/`。

## 协议

MIT，见 [LICENSE](LICENSE)。
