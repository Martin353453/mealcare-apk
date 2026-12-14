# 「用餐关怀」安卓 APK 打包指南

压缩包内已包含最新版的 `www/index.html`、Capacitor 配置文件以及**零配置云端自动编译工作流**。你可以任选下面最顺手的一种方式生成 `.apk` 并安装到安卓手机：

---

## 方式一：GitHub 云端一键生成 APK（推荐，电脑不用装任何软件）

1. 在 [GitHub](https://github.com/new) 新建一个仓库（公开或私有都可以）。
2. 把本压缩包解压后的所有文件（包含隐藏目录 `.github`）上传推送到仓库。
3. 打开仓库顶部的 **Actions** 页面 → 选中左侧 **「自动打包安卓 APK」** → 点击 **Run workflow**（或推送后自动触发）。
4. 等待约 2～3 分钟编译完成，在页面最下方 **Artifacts** 处点击 **`mealcare-android-apk`** 即可下载 `app-debug.apk`，传到安卓手机直接安装。

---

## 方式二：HBuilderX 可视化云打包（国内免翻墙、最快上手）

1. 下载并打开免费版 **HBuilderX**。
2. 菜单栏点击 **文件 → 新建 → 项目 → 5+App（空模板）**。
3. 把本压缩包 `www/` 里的 `index.html` 覆盖到项目根目录。
4. 点击顶部菜单 **发行 → 原生App-云打包 → 勾选 Android（使用公共测试证书）→ 打包**，几分钟后直接得到 `.apk` 下载链接。

---

## 方式三：本地电脑编译（需已安装 Node.js 18+ 与 Android Studio）

在解压后的文件夹打开终端依次执行：

```bash
npm install
npx cap add android
npx cap sync android
cd android && ./gradlew assembleDebug
```

生成的 APK 位于：`android/app/build/outputs/apk/debug/app-debug.apk`。
