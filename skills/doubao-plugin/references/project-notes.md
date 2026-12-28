# 项目笔记

四个项目的硬事实 细节不写进长期记忆 放这里

## 台北车站 BL12

- 形态 纯手机端维护的 WebGL 3D 漫游网页 加 游戏内仿 iOS 手机界面
- 手机界面口径 iPhone 16 Pro 逻辑屏 393×852 按真机 pt 换算 起播弹跳 灵动岛三态 主屏 音乐封面
- 收起再打开要留住关闭前那画面 不清空 建筑先不做
- 广告位 官方风格 高清无水印 长条长方形 无人物的游戏外部场景 点击在游戏内手机 Safari 打开苹果官网
- 改完固定四步 同步三处 源工程 加 live_export/site 加 APK 的 assets/www 然后部署并轮询 finished 然后重打 APK 最后回复里直接给新 APK 短链
- 验收习惯 先用 393×852 逻辑屏 1:1 预览 再动手

## 蛋仔 NPK 解包站 与 WebGL 3D 预览器

- 全库 9311 条动画 6786 条 ac10 即 ACL format v4 可解 2426 条 ac11 交浏览器 wasm
- 已修 前端骨架配对后缀比较 RAWANIMA 包装 has_scale=0 骨级阈值回到 1.0m 顶点级回退已关闭
- 渲染红线 按原版贴图 UV 朝向 不自行猜脸 不额外贴脸 脸片按自身切平面斜贴 不能竖直正视铺平
- 贴图面板只列当前模型贴图 允许染色 模型分区不得混入别的配置或动画
- 结构 每个 App 独立目录 图标 名字 顺序 角标 页面 样式各自独立 外层总注册表统一管理
- 挂载与统计 2026-12-29 work/npk 71 个软链指向下载目录 共 12G 全部扫过帧表 材质索引覆盖 46071/48338 网格 其中 38324 有贴图实文件 角色本体仅 176 条缺文件 特效与公用贴图七千余条缺包 骨架 2150 个 0 解析失败
- 常用命令 `GMPBASE=$PWD/npk python3 tools/build_skelidx.py` 重建骨架索引 全库统计读 `work/scan_anim.json` ac10 对照解码器 `work/acl_dump/acl_dump`

## XYSky / Sky 私服

- 环境 安卓 vivo 无 root Termux 加 proot Debian apt 源 mirrors.aliyun.com resolv 223.5.5.5 与 114.114.114 Debian 内 node v20.19.2
- 服务 账号服务 8080 UDP 0.0.0.0:19133 proot 退出会带走内部 node 要 nohup 常驻
- 客户端 改 APK 内三个 dex 加 arm64 .so 的地址模板 全分包同钥重签 统一回单个 .apks
- 交互 一次只给一条命令 等她回到 `~ $` 再给下一条 她发目录截图就给能粘的 Termux 命令 不说碰不到手机

## 屏幕水印

- 仓库 github.com/efrf-3373/watermark-overlay 公开 MIT 不含 keystore 首次 build 自动用 keytool 生成
- 包名 com.screen.watermark minSdk 26 targetSdk 34 纯 Java 无 Gradle 构建走 aapt2 到 javac 到 d8 到 zipalign 到 apksigner
- 水印参数 角度 −28° 加粗 白色 32% 填充 黑色 28% 描边 行距固定 96dp 字距固定 48dp 字号 10 到 32 默认 16
- 1.3.1 起多条文字各自设字号 PREF_SIZES 逗号分隔 整体字号滑块一拖全同步
- 1.3.3 起界面字号整体调小 标题 28 行文字 15 分组 12 横屏内容限宽 460dp 居中 预览高度按屏幕高度算
- 图片加水印 存 Pictures/屏幕水印 或直接分享 长边超 2400 先缩
- 录屏加水印 MediaProjection 录制时自动开悬浮水印层 存 Movies/屏幕水印
- iOS 侧 苹果没有全局悬浮能力 全局铺满做不了 只能越狱插件或近似版 她已经决定不写
