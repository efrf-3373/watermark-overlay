# 屏幕水印 Screen Watermark

Android 全屏平铺水印工具。在屏幕上叠加一层斜向平铺文字 触摸穿透 不影响其他应用操作。

界面用 Java 代码构建 iOS 分组卡片布局 不使用 XML 布局 也不需要 Gradle。

- 包名 `com.screen.watermark`
- 版本 1.3.3（versionCode 8）
- minSdk 26 / targetSdk 34 / compileSdk 34
- 纯 Java 无第三方依赖

## 功能

- 水印文字最多 4 条 每条 30 字 多条同时铺满屏幕并交错分行
- 每条右侧 × 删除 底部「添加一条」新增
- 字号 10–32 滑块调节 默认 16 多条时每条可单独设字号
- 行距固定 96dp 字距固定 48dp 不随字号变化
- 输入即生效 无保存按钮 改文字或改字号立即刷新
- 前台服务常驻 通知栏卡片可关闭水印
- 设置页预览与全屏水印共用同一段绘制代码
- 竖屏横屏都适配 横屏时内容宽度限制 460dp 居中 预览块高度按屏幕高度自适应
- 图片加水印：选一张图 叠上当前水印后存进相册或直接分享
- 录屏加水印：开始录屏时水印自动铺在屏幕上 录出来的视频自带水印

## 水印参数

| 项 | 值 |
|---|---|
| 角度 | −28° |
| 字重 | 加粗 |
| 填充 | 白色 32%（`argb 82,255,255,255`） |
| 描边 | 黑色 28%（`argb 72,0,0,0`）宽 `max(1, density)` |
| 行距 / 字距 | 96dp / 48dp 固定 |
| 字号范围 | 10–32 默认 16 |

悬浮窗带 `FLAG_NOT_TOUCHABLE` 与 `FLAG_NOT_FOCUSABLE` 触摸事件全部穿透。

## 权限

| 权限 | 用途 |
|---|---|
| `SYSTEM_ALERT_WINDOW` | 绘制全屏悬浮水印 |
| `FOREGROUND_SERVICE` | 前台服务维持水印 |
| `FOREGROUND_SERVICE_SPECIAL_USE` | 前台服务类型声明 |
| `POST_NOTIFICATIONS` | 通知栏开关卡片 |
| `FOREGROUND_SERVICE_MEDIA_PROJECTION` | 录屏前台服务 |
| `WRITE_EXTERNAL_STORAGE` | Android 9 及以下存图片与视频（`maxSdkVersion=28`） |

没有 INTERNET 权限 也没有存储 通讯录 定位 无障碍 设备管理器权限。

## 目录结构

```
app/src/main/
├── AndroidManifest.xml
├── java/com/screen/watermark/
│   ├── MainActivity.java     主界面 分组卡片布局 多条文字输入
│   ├── WatermarkService.java 前台服务与全屏悬浮窗
│   ├── WatermarkCanvas.java  水印绘制 预览与全屏共用
│   ├── WatermarkPreview.java 设置页预览块
│   ├── ImageWatermarkActivity.java 图片加水印 选图 存相册 分享
│   ├── ScreenRecordService.java    录屏 水印随画面一起录进去
│   ├── IosSwitch.java        iOS 风格开关 自绘 51×31dp
│   ├── IosSlider.java        iOS 风格滑块 4dp 轨道 28dp 滑块 44dp 触摸区
│   └── IosUi.java            颜色 圆角 字号 卡片等设计参数
└── res/
    ├── drawable/ic_launcher_foreground.xml  矢量图标前景
    ├── mipmap-anydpi-v26/ic_launcher.xml    自适应图标
    └── values/strings.xml  ic_launcher_background.xml
build.sh                        aapt2 → javac → d8 → zipalign → apksigner
preview/make_preview.py         界面预览生成脚本 Playwright
LICENSE
```

主色 圆角 字号改 `IosUi.java`。水印角度 透明度 间距 字号范围改 `WatermarkCanvas.java`。

## 构建

需要 JDK 11 以上 Android SDK build-tools（aapt2 d8 zipalign apksigner）与 platform-34 的 `android.jar`。

```bash
export JAVA_HOME=~/android-sdk/jdk-17
export PATH=$JAVA_HOME/bin:$PATH
ANDROID_SDK_ROOT=~/android-sdk ./build.sh
```

默认路径 `$HOME/android-sdk/build-tools/34.0.0` 与 `$HOME/android-sdk/platforms/android-34/android.jar` 也可用 `BUILD_TOOLS` `ANDROID_JAR` 覆盖。

产物 `屏幕水印-<版本>.apk` 已 zipalign 并用 v2 + v3 签名。

## 签名

仓库不含签名证书。首次运行 `build.sh` 会用 keytool 生成 `keystore/screen-watermark.jks` 口令 `screenwm` 别名 `screen-watermark`。
自定义证书改 `build.sh` 末尾的 `KEYSTORE` `--ks-key-alias` `--ks-pass`。
升级安装需用同一证书 否则系统视为另一应用。自签名证书安装时可能提示来源未知 属于签名可信度判定。

## 预览

```bash
python3 preview/make_preview.py
```

依赖 Playwright 与 Chromium 脚本内 `executable_path` 指向本机浏览器。输出 393×852@3x 界面图到 `preview/`。

## 协议

MIT 见 [LICENSE](LICENSE)。
