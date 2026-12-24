# Desktxtbox

> **Desktxtbox** — A minimal, ad-free Material 3 text widget maker for Android.  
> 一款极简、无广告、采用 **Google Material 3（Material You 动态取色）** 设计的安卓桌面文字小组件制作器。

![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## 📸 Screenshots / 效果预览

<table>
  <tr>
    <td align="center"><b>桌面实际效果 / Home Screen</b></td>
    <td align="center"><b>组件列表 / Widget List</b></td>
    <td align="center"><b>样式编辑 / Live Editor</b></td>
  </tr>
  <tr>
    <td align="center"><img src="pic/17dfb4b77725d0fa7bab3735d99ed4d4.jpg" width="240" alt="Home Screen Widgets" /></td>
    <td align="center"><img src="pic/20766a30beef3ee628bc787a908bb4f9.jpg" width="240" alt="Widget List Page" /></td>
    <td align="center"><img src="pic/efa71d3d25dead207c70008fa4237038.jpg" width="240" alt="Widget Editor Page" /></td>
  </tr>
</table>

---

## ✨ Features / 核心特性

- **极简单页设计 / Minimal Single-Page UI**  
  打开即组件列表，无广告、无多余二级菜单；点击右下角 `+` 自由命名并新建组件，点击列表卡片或桌面上的任意组件即可直接进入配置页面。
- **真实系统字体扫描 + 本地字体导入 / Real System & Custom Fonts**  
  自动扫描设备真实可用的系统字体文件（优先展示支持中文的字体，不存在的不显示），每个字体选项自带真机字形预览，同时支持导入本地 `.ttf` / `.otf` 字体文件。
- **完整样式自由定制 / Rich Styling Controls**  
  支持多行文本、字号（`10sp–72sp`）、九向原生居中对齐、加粗/斜体/下划线/删除线、文字颜色（内置色板 + RGB/Hex 自定义取色器）、底色高亮与独立透明度、卡片背景填充与独立透明度、圆角/直角（`0dp–48dp`）、整体透明度与内边距。新建默认全透明无填充、无高亮。
- **透明底实时预览 / Transparent WYSIWYG Preview**  
  编辑器顶部提供纯透明棋盘格预览，支持右上角图标一键切换浅色/暗色透明底，所见即所得。
- **原生桌面集成 / Native Home Screen Integration**  
  支持软件内一键自动发送组件到桌面（默认 `2×4` 尺寸），支持安卓原生自由拖拽缩放位置与大小，修改保存后桌面实时同步更新。
- **交互式新手引导 / Interactive Onboarding**  
  主页右上角 `?` 内置翻页式简短教程，支持一键跳转系统应用权限页以开启桌面快捷方式及后台同步权限。

---

## 🛠️ Development Environment / 开发环境

| Item / 项目 | Version / 版本 |
| :--- | :--- |
| **IDE** | Android Studio Rabbit 3 `2026.2.3 Patch 1` |
| **JDK (Runtime)** | OpenJDK `25.0.4.1` (Android Studio JBR) |
| **Java Compatibility** | Java `17` (`sourceCompatibility` / `targetCompatibility`) |
| **Gradle Wrapper** | `9.6.0` |
| **Android Gradle Plugin (AGP)** | `9.5.3` |
| **Kotlin & Compose Compiler Plugin** | `2.3.21` (`org.jetbrains.kotlin.plugin.compose`) |
| **Compile SDK / Target SDK** | API `37` (Android 17) |
| **Min SDK** | API `26` (Android 8.0+) |
| **Build Tools** | `36.0.0` / `37.0.0` |
| **Test Device / 实机验证环境** | realme `RMX5090` (Android 17 / API 37) |

---

## 📦 Package & Dependency Versions / 包与依赖版本

| Dependency / 依赖包 | Version / 版本 | Purpose / 用途 |
| :--- | :--- | :--- |
| `androidx.compose:compose-bom` | `2025.05.00` | Jetpack Compose BOM |
| `androidx.compose.material3:material3` | BOM Managed | Google Material 3 & Dynamic Color UI |
| `androidx.compose.material:material-icons-extended` | BOM Managed | Material Rounded Icons |
| `androidx.activity:activity-compose` | `1.10.1` | Edge-to-Edge Compose Activity |
| `androidx.core:core-ktx` | `1.16.0` | AndroidX Kotlin Extensions |
| `androidx.lifecycle:lifecycle-runtime-ktx` | `2.9.0` | Lifecycle Runtime |
| `com.google.android.material:material` | `1.12.0` | Base Material 3 DayNight Theme |

**App Info / 应用包信息**：
- `applicationId`: `com.textwidget.maker`
- `versionName`: `1.0.0` (`versionCode`: `1`)

---

## 🚀 Build & Download / 构建与下载

### Direct Download / 直接安装
前往本仓库右侧 **[Releases](https://github.com/epcellic/Desktxtbox/releases)** 页面下载最新版 `.apk` 文件直接安装即可（支持 Android 8.0 及以上）。

### Build from Source / 从源码编译

```bash
git clone https://github.com/epcellic/Desktxtbox.git
cd Desktxtbox

# Windows PowerShell
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

若已连接开启 USB 调试的安卓设备，可直接安装调试包：

```bash
.\gradlew.bat installDebug
```

---

## 📄 License

Licensed under the [MIT License](LICENSE).
