# Desktxtbox

简体中文 | [English](README_EN.md)

一款极简、无广告、采用 **Google Material 3（动态取色）** 设计的安卓桌面文字小组件制作器。

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

## 效果预览

<table>
  <tr>
    <td align="center">桌面效果</td>
    <td align="center">组件列表</td>
    <td align="center">样式编辑</td>
  </tr>
  <tr>
    <td align="center"><img src="pic/17dfb4b77725d0fa7bab3735d99ed4d4.jpg" width="230" alt="桌面效果" /></td>
    <td align="center"><img src="pic/20766a30beef3ee628bc787a908bb4f9.jpg" width="230" alt="组件列表" /></td>
    <td align="center"><img src="pic/efa71d3d25dead207c70008fa4237038.jpg" width="230" alt="样式编辑" /></td>
  </tr>
</table>

## 主要功能

- **单页极简**：进入即组件列表，点击 `+` 新建，点击卡片或桌面组件直达编辑；右上角 `?` 内置翻页引导与权限跳转，`A` 支持 **简体中文 / 繁體中文 / English / 日本語** 实时切换。
- **真实字体**：自动扫描本机真实可用系统字体（优先中文），支持导入本地 `.ttf` / `.otf` 字体。
- **自由定制**：文本、字号（`10–72sp`）、九向居中对齐、粗/斜/下划线/删除线、文字色与自定义取色、底色高亮、背景填充、圆角/直角、透明度、内边距，新建默认全透明无填充。
- **透明预览**：纯透明棋盘格实时预览，支持图标一键切换明暗透明底。
- **原生桌面交互**：支持软件内一键发送到桌面（默认 `2×4`），支持原生自由拖拽缩放。

## 开发环境

| 项目 | 版本 |
| :--- | :--- |
| IDE | Android Studio Rabbit 3 `2026.2.3 Patch 1` |
| JDK / Java 目标 | OpenJDK `25.0.4.1` (JBR) / Java `17` |
| Gradle / AGP | Gradle `9.6.0` / AGP `9.5.3` |
| Kotlin & Compose 插件 | `2.3.21` |
| SDK / Build Tools | Compile & Target API `37`（Min API `26`）/ `36.0.0`, `37.0.0` |
| 实机测试 | realme `RMX5090`（Android 17） |

## 主要依赖与包版本

- **应用信息**：`com.textwidget.maker` · `v1.1.0` (`versionCode = 2`)
- `androidx.compose:compose-bom`: `2025.05.00`（含 `material3`、`material-icons-extended`）
- `androidx.activity:activity-compose`: `1.10.1`
- `androidx.core:core-ktx`: `1.16.0`
- `androidx.lifecycle:lifecycle-runtime-ktx`: `2.9.0`
- `com.google.android.material:material`: `1.12.0`

## 安装与构建

- **直接安装**：前往 [Releases](https://github.com/epcellic/Desktxtbox/releases) 下载最新 `.apk` 安装包。
- **源码构建**：

```bash
git clone https://github.com/epcellic/Desktxtbox.git
cd Desktxtbox
.\gradlew.bat assembleDebug
```

## 协议

[MIT License](LICENSE)
