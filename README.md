# BiliKTV 点歌台 (Android TV)

友情链接：[LINUX DO](https://linux.do)

专为电视 / 电视盒子大屏横屏设计的哔哩哔哩（B站）收藏夹 KTV 点歌播放应用，同时支持手机与平板的响应式适配。

## 核心功能

### 1. 账号登录与持久化
- **B站扫码登录**：手机端哔哩哔哩 App 扫码授权，登录态本地持久化，免重复扫码。
- **手机号验证码登录**：登录页可切换「扫码登录 / 手机号登录」，屏上数字键盘配合遥控器方向键输入 11 位手机号与 6 位短信验证码，验证通过自动登录，登录态与扫码登录一致持久化。
  - 说明：B站短信下发接口可能要求极验人机验证（滑块），此时会明确提示改用扫码登录。

### 2. 曲库与智能选歌
- **收藏夹 / 订阅合集选取**：支持读取个人创建的收藏夹及收藏/订阅的合集，批量分页加载曲库。
- **经典 KTV 点歌界面**：
  - 全横屏 TV 遥控器方向键导航焦点适配
  - **拼音首字母点歌**：屏幕 A-Z / 0-9 键盘，支持繁简体中文拼音首字母检索（如 `ZJL`、`QT`、`CYX`）
  - **多维点歌**：支持**歌星 / UP主分类**、**随机点歌**、**当前全连播**
  - **多P合集智能分P识别**：若分P包含 `on vocal` / `off vocal` / `和声伴奏`，自动仅保留 `on vocal` 分P
- **已点歌单管理**：支持`立即唱`、`顶置插播`、`移除`、`清空`以及`顺序连播 / 列表循环 / 单曲循环`。

### 3. 全屏 KTV MV 播放器
- 基于 **Media3 ExoPlayer**，支持 WBI 签名高清 DASH 音视频流与清晰度切换。
- 顶部`正在演唱 / 下一首`提示条、右侧滑出式已点歌单抽屉、遥控器快进 / 快退 10 秒。

### 4. 响应式布局适配
按 Material 3 断点自适应（[AdaptiveUi.kt](app/src/main/java/com/biliktv/ui/theme/AdaptiveUi.kt)）：
- **COMPACT (`<600dp`)**：手机竖屏，登录页上下堆叠可滚动，KTV 大厅图标式侧栏 + 2 列歌单
- **MEDIUM (`600~839dp`)**：手机横屏 / 小平板，紧凑双栏，登录卡片超高自动滚动
- **EXPANDED (`≥840dp` / TV 设备)**：大屏双栏布局，TV / 盒子恒定走大屏版式

## 技术栈与环境要求

- **最低支持系统**：Android 6.0（`minSdk = 23`）
- **目标 / 编译 SDK**：Android 14（`compileSdk = 34` / `targetSdk = 34`）
- **开发语言与框架**：Kotlin + Jetpack Compose（Java 17）
- **媒体播放**：AndroidX Media3 ExoPlayer

## 构建与自动发布

### 本地构建
```bash
# 运行单元测试
./gradlew test

# 编译 Debug APK
./gradlew assembleDebug

# 编译 Release APK
./gradlew assembleRelease
```

### 自动发布工作流
每次向 `main` 或 `master` 分支推送提交时，[release.yml](.github/workflows/release.yml) 会自动运行单元测试、编译签名版 Release APK，并发布对应版本的 GitHub Release。
