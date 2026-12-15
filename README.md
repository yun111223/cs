# 云汐云科技 · 空白骨架工程

包名 `com.yun.xi` · 应用名「云汐云科技」· 版本 1.00 (100) · scheme `yunxi://`
纯 Java + 原生 View，**不带 Compose / miuix**，编出来的 APK 只有 100~200 KB。

---

## 方式一：GitHub Actions 云编译（推荐，手机就能操作）

1. 手机浏览器打开 github.com，注册/登录，右上角 `+` → **New repository**
   - Repository name 随便，比如 `yunxi`
   - 选 **Private** 或 Public 都行
   - 不要勾 README/gitignore（保持空仓库）
   - 创建

2. 把本文件夹 `YunXiProject` 里的**全部内容**（不是文件夹本身，是里面的文件）上传到仓库根目录
   - 网页上：仓库页 → `Add file` → `Upload files` → 选中所有文件/文件夹拖进去 → `Commit changes`
   - ⚠️ `.github/workflows/build.yml` 必须传到 `.github/workflows/` 目录下（网页上传会保留目录结构）
   - ⚠️ 如果仓库是 Private，Actions 也能用（每月 2000 分钟免费）

3. 上传完成后自动开始编译：仓库页 → **Actions** 标签 → 看 `Build APK` 任务
   - 绿勾后点进去 → 页面底部 **Artifacts** → 下载 `app-debug.zip`
   - 解压得到 `app-debug.apk`，安装即可

4. 以后改了代码，再上传/提交一次，就会自动重新编译

---

## 方式二：AndroidIDE（如果它能用）

1. AndroidIDE → 打开工程 → 选择本 `YunXiProject` 文件夹
2. 等 Gradle sync（首次要下载 AGP，需要网络/VPN）
3. 右上角 Build → 产物在 `app/build/outputs/apk/debug/app-debug.apk`

> 注：AndroidIDE v2.7.1 官方只支持到 Android 14，且它自己的 apt 源签名已过期，
> 在 Android 15/16 上装 JDK/SDK 常常失败。失败就用方式一。

---

## 方式三：电脑 Android Studio（最稳）

`File → Open` 选本文件夹，等 sync 完，`Run` 或 `Build → Build APK(s)`。

---

## 目录说明

```
YunXiProject/
├── settings.gradle.kts          工程名 + 模块声明
├── build.gradle.kts             AGP 版本（8.5.2）
├── gradle.properties            Gradle 参数
├── .github/workflows/build.yml  云编译配置
└── app/
    ├── build.gradle.kts         包名/版本/SDK 版本都在这里改
    └── src/main/
        ├── AndroidManifest.xml  LAUNCHER + yunxi:// scheme
        ├── java/com/yun/xi/MainActivity.java    ← 你的代码入口（现在是空白页）
        └── res/
            ├── values/strings.xml               app 名字
            └── mipmap-*/ic_launcher*.png        图标
```

## 常用修改点

| 想改什么 | 改哪里 |
|---|---|
| 应用名 | `res/values/strings.xml` 的 `app_name` |
| 版本号 | `app/build.gradle.kts` 的 `versionCode` / `versionName` |
| 包名 | `app/build.gradle.kts` 的 `applicationId` + `namespace`（同时改 `MainActivity.java` 的 package 和目录名） |
| 图标 | 替换 `res/mipmap-*/ic_launcher.png` 和 `ic_launcher_round.png` |
| scheme | `AndroidManifest.xml` 里的 `<data android:scheme="yunxi" />` |
| 界面 | `MainActivity.java` 的 `setContentView(...)` |

## 关于图标

现在 `mipmap-mdpi` 和 `mipmap-xxxhdpi` 里放的是同一张图（182×182）。
标准做法是放 5 个密度：mdpi 48 / hdpi 72 / xhdpi 96 / xxhdpi 144 / xxxhdpi 192，
需要的话按这个尺寸各导一张，分别放进对应目录即可。


---

## QQ 互联 · 自定义分享卡片（已接入）

- **AppID**：`102818789`（写在 `QqShare.APP_ID`）
- **AppKey 不要写进 App**（只放服务端；客户端分享只需要 AppID）
- 界面：4 个输入框（标题 / 摘要 / 链接 / 图片 URL）+ 3 个按钮
  - **分享到 QQ（卡片）** → 走 QQ 互联官方网页分享组件（不需要 SDK，直接出卡片预览）
  - **分享到 QQ（SDK 方式）** → 需要把 QQ 互联官方 Android SDK 的 `open_sdk*.jar` 放到 `app/libs/`；没放会自动退回网页分享
  - **分享到 QQ 空间**
- Manifest 已加：
  - `tencent102818789` scheme 的 `com.tencent.tauth.AuthActivity`
  - `com.tencent.connect.common.AssistActivity`
  - `<queries>` 三个 QQ 包名（Android 11+ 必须）
  - `ACCESS_NETWORK_STATE` / `ACCESS_WIFI_STATE` 权限
