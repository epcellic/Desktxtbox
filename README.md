# Desktxtbox

English | [简体中文](README_CN.md)

A minimal, ad-free Android home screen text widget maker built with **Jetpack Compose & Material 3 (Material You)**.

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

## Screenshots

<table>
  <tr>
    <td align="center">Home Screen</td>
    <td align="center">Widget List</td>
    <td align="center">Live Editor</td>
  </tr>
  <tr>
    <td align="center"><img src="pic/17dfb4b77725d0fa7bab3735d99ed4d4.jpg" width="230" alt="Home Screen" /></td>
    <td align="center"><img src="pic/20766a30beef3ee628bc787a908bb4f9.jpg" width="230" alt="Widget List" /></td>
    <td align="center"><img src="pic/efa71d3d25dead207c70008fa4237038.jpg" width="230" alt="Live Editor" /></td>
  </tr>
</table>

## Features

- **Minimal Single-Page UI**: Opens straight to your widget list; tap `+` to create, tap any card or home-screen widget to edit; tap `?` for an interactive guide with a permission shortcut, and tap `A` to switch between **简体中文 / 繁體中文 / English / 日本語**.
- **Real System & Custom Fonts**: Automatically scans readable system fonts on the device and supports importing local `.ttf` / `.otf` files.
- **Full Styling Control**: Text, size (`10–72sp`), 9-way alignment, bold/italic/underline/strikethrough, color & custom RGB/Hex picker, highlight, card fill, square-to-rounded corners, opacity, and padding (transparent by default).
- **Transparent Live Preview**: Pure checkerboard preview with a single light/dark toggle icon.
- **Native Home Screen Integration**: One-tap pin to home screen (default `2×4`) with native free drag-to-resize support.

## Development Environment

| Item | Version |
| :--- | :--- |
| IDE | Android Studio Rabbit 3 `2026.2.3 Patch 1` |
| JDK / Java Target | OpenJDK `25.0.4.1` (JBR) / Java `17` |
| Gradle / AGP | Gradle `9.6.0` / AGP `9.5.3` |
| Kotlin & Compose Plugin | `2.3.21` |
| SDK / Build Tools | Compile & Target API `37` (Min API `26`) / `36.0.0`, `37.0.0` |
| Test Device | realme `RMX5090` (Android 17) |

## Package & Dependencies

- **Package**: `com.textwidget.maker` · `v1.1.0` (`versionCode = 2`)
- `androidx.compose:compose-bom`: `2025.05.00` (`material3`, `material-icons-extended`)
- `androidx.activity:activity-compose`: `1.10.1`
- `androidx.core:core-ktx`: `1.16.0`
- `androidx.lifecycle:lifecycle-runtime-ktx`: `2.9.0`
- `com.google.android.material:material`: `1.12.0`

## Download & Build

- **Download**: Get the latest `.apk` from [Releases](https://github.com/epcellic/Desktxtbox/releases).
- **Build from Source**:

```bash
git clone https://github.com/epcellic/Desktxtbox.git
cd Desktxtbox
./gradlew assembleDebug
```

## License

[MIT License](LICENSE)
