# 项目笔记

四个项目的硬事实 只写我核过的 拿不准的宁可空着

这些数字会变 每次上手先用工具看现状 再信这里的

## 台北车站 BL12

- 形态 纯手机维护的 WebGL 3D 漫游网页 加 游戏里那台仿 iOS 手机
- 手机按 iPhone 16 Pro 算 逻辑屏 393×852 起播弹跳 灵动岛三态 主屏 音乐封面 都做过
- 收起再打开要留住关之前那画面 不清空
- 建筑先不做 她说的
- 广告 官方风格 高清无水印 长方形 不要人物 优先游戏外部场景 点了在游戏内 Safari 打开苹果官网
- 改完固定四步 同步三处 源工程 加 live_export/site 加 APK 的 assets/www 然后部署轮询到 finished 然后重打 APK 然后回复里直接给新 APK 短链
- 验收习惯 先按 393×852 一比一预览 再动手

## 蛋仔 NPK 解包站 与 WebGL 3D 预览器

2026-12-29 v85 口径

- 挂载 work/npk 71 个软链 指向下载目录 共 12G 帧表全部扫过
- 材质索引 46071/48338 覆盖 骨架 2150 个全解析 v3 借层级 676/1184
- 动画 20045 条 ac10 15927 全可解 其中 760 条是未压缩块 靠 _blk 兜底读原始帧
- ac11 3740 走浏览器自带 acl.wasm 另有 378 条原生不支持的 fmt0 264 fmt3 114
- 索引 anim_index.json 1.36MB 带骨架名 帧率 时长 格式 服务端 /api/animindex 与 /api/animfind
- 语音 3 个 skin_voice 包 971/828/830 个 Wwise bank 共 43368 条内嵌媒体 加普通 wav 1338 条
- 特效缺 6375 条贴图 是 71 个包里根本没 effect 专属包 不是我漏解
- 渲染红线 按原版贴图 UV 朝向 不猜脸 不额外贴脸 脸片按自身切平面斜贴
- 贴图面板只列当前模型自己的贴图 允许染色 分区不许混别的配置或动画
- 结构 每个 App 独立目录 图标名字顺序角标页面样式各管各的 外层一张总注册表
- 构建 改 work/解包.py 与 front_v52.html 再跑 patch_launcher.py 不直接改解包_v52.py 构建输出别接 head 会写出半截文件

## XYSky / Sky 私服

- 环境 安卓 vivo 无 root Termux 加 proot Debian apt 源 mirrors.aliyun.com 两个 DNS 223.5.5.5 与 114.114.114 Debian 里 node v20.19.2
- 服务 账号服务 8080 UDP 0.0.0.0:19133 proot 一退内部 node 就死 要 nohup 常驻
- 客户端 地址在三个 dex 和 arm64 的 .so 模板里 改完分包同钥重签 装回去会有风险提示 她自己点过
- 交互 一次只给一条命令 等 `~ $` 出来再给下一条 她发截图我给能粘的 Termux 命令 不说碰不到手机

## 屏幕水印

- 仓库 github.com/efrf-3373/watermark-overlay 公开 源码可编译 不含 keystore 首次 build 用 keytool 现生成
- 包名 com.screen.watermark minSdk 26 targetSdk 34 纯 Java 无 Gradle
- 构建 aapt2 compile link 到 javac --release 11 到 d8 到 zip 塞 dex 到 zipalign 到 apksigner
- 水印 角度 −28° 加粗 白 32% 填充 黑 28% 描边 行距固定 96dp 字距固定 48dp 字号 10 到 32 默认 16
- 1.3.1 起多条文字各设字号 存在 PREF_SIZES 逗号分隔 整体滑块一拖全同步
- 1.3.3 起界面字号收小 标题 28 行文字 15 分组 12 横屏内容限宽 460dp 居中 预览高按屏幕算
- 图片加水印 存 Pictures/屏幕水印 或直接分享 长边超 2400 先缩
- 录屏加水印 走 MediaProjection 录制时自动开悬浮水印层 存 Movies/屏幕水印
- iOS 那边 苹果没有全局悬浮权限 全局铺满做不了 只剩越狱插件和近似版 她说苹果不写了
