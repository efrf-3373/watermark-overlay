# 屏幕水印

从「xhm go」二改而来：**只保留“全屏水印”这一件事**，界面换成 iOS 分组卡片样式，音乐播放功能整块删除。

- 包名：`com.screen.watermark`（不再带 xhm）
- 名称：屏幕水印
- 版本：1.2.0（versionCode 3）
- minSdk 26 / targetSdk 34
- APK：`屏幕水印-1.2.0.apk`（v2+v3 签名，已 zipalign）

## 功能

1. 在主界面输入水印文字（最多 30 字），**边输入边保存**，不需要点保存按钮。
2. 「字号」滑块 10–32 可调，默认 16；字号只改字本身大小，行距 96dp / 字距 48dp 固定不变，拖动即时生效。
3. 「水印文字」可添加多条（最多 4 条、每条 30 字），多条同时铺满屏幕并交错分行；右侧 × 删除，底部「添加一条」新增。
3. 「显示水印」开关一开，全屏铺满斜向平铺水印。
4. 预览卡里的水印和真机全屏水印**用的是同一段绘制代码**，看到的就是实际效果。
5. 通知栏有常驻卡片，带「关闭水印」按钮；App 里也能关。
6. 悬浮球按你的要求**先不做显示**（代码里没有悬浮球，后期要加直接补即可）。

## 水印参数（与原版一致，没改）

- 角度 −28°、加粗
- 字号 10–32 可调，默认 16dp
- 白色 32% 填充 + 黑色 28% 描边（暗背景显白字，亮背景靠黑描边保持可读）
- 纵向每 6×字号 一行、横向间隔 3×字号（字号 16 时等于原来的 96dp 行距、48dp 间隔）
- 全屏窗口带 `FLAG_NOT_TOUCHABLE | FLAG_NOT_FOCUSABLE`，**触摸完全穿透**，不影响其他应用点击和输入法

## 权限（就 4 个）

| 权限 | 用途 |
|---|---|
| SYSTEM_ALERT_WINDOW | 画全屏水印 |
| FOREGROUND_SERVICE / FOREGROUND_SERVICE_SPECIAL_USE | 前台服务保持水印常驻 |
| POST_NOTIFICATIONS | 通知栏开关 |

**没有 INTERNET**，所以它不可能上传任何东西；也没有存储、通讯录、定位、无障碍、设备管理器权限。

## 目录结构

```
屏幕水印/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/screen/watermark/
│   │   ├── MainActivity.java      # 主界面（iOS 分组卡片布局）
│   │   ├── WatermarkService.java  # 前台服务 + 全屏水印窗口
│   │   ├── WatermarkCanvas.java   # 水印绘制（预览与全屏共用）
│   │   ├── WatermarkPreview.java  # 设置页预览块
│   │   ├── IosSwitch.java         # iOS 风格开关（自绘，51×31dp）
│   │   ├── IosSlider.java         # iOS 风格滑块（4dp 轨道 + 28dp 滑块）
│   │   └── IosUi.java             # 颜色/圆角/字号/卡片等设计参数
│   └── res/values/strings.xml、mipmap-*/ic_launcher.png
├── build.sh                       # 一键打包（不用 Gradle）
├── keystore/screen-watermark.jks  # 签名证书，口令 screenwm
├── preview/                       # 393×852 界面预览图与生成脚本
└── 屏幕水印-1.0.0.apk
```

想换主色、圆角、字号：只改 `IosUi.java` 里的常量。
想改水印的透明度、角度、间距或字号范围：只改 `WatermarkCanvas.java`。

## 编译

需要 JDK 11+、build-tools（aapt2/d8/zipalign/apksigner）、platform-34 的 `android.jar`。

```bash
export JAVA_HOME=~/android-sdk/jdk-17
export PATH=$JAVA_HOME/bin:$PATH
ANDROID_SDK_ROOT=~/android-sdk ./build.sh
```

默认会找 `$HOME/android-sdk/build-tools/34.0.0` 和 `$HOME/android-sdk/platforms/android-34/android.jar`，也可以用 `BUILD_TOOLS`、`ANDROID_JAR` 单独指定。

## 二次打包注意

- 升级必须用**同一个** `keystore/screen-watermark.jks` 签名，否则会变成新应用（需要卸载旧的）。
- 证书是自签名（CN=Screen Watermark），安装时系统可能提示“来源未知”，这是签名不可信判定，不代表有毒。
