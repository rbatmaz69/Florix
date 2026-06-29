# Florix

Florix is a modern Android desktop environment that transforms your phone into a full productivity workspace when connected to external displays.

Designed for USB-C display output and desktop-style interaction, Florix brings a clean, responsive, and Material Design–inspired interface optimized for keyboard and mouse usage.

## ✨ Key Features

* 🖥️ Desktop-style UI for Android devices
* 🪟 Window-based multitasking experience
* 🖱️ Fully optimized for mouse and keyboard input
* 📱 Seamless external display support (USB-C / wireless)
* 🎨 Modern Material Design inspired interface system
* ⚡ Lightweight and performance-focused
* 🔧 Built for extensibility and future desktop workflows

## 🌿 Vision

Florix explores the idea of Android as a true desktop platform — not by replacing the mobile experience, but by expanding it into a powerful secondary environment for productivity, creativity, and work.

Connect your device, activate Florix, and turn your phone into a workspace.

## 🏗️ Project

Florix is a native Android app built with **Kotlin + Jetpack Compose (Material 3)**.
The entire desktop shell — connection flow, wallpaper, draggable/resizable/snappable
windows, taskbar, app drawer, quick settings, task view, context menu, and the
Files / Photos / Browser / Settings surfaces — is a self-contained Compose canvas.

When an external display is connected over USB-C, the desktop is rendered on it via
Android's `Presentation` API (`DesktopPresentation`) and the phone shows a companion
touchpad surface. With no monitor attached, the desktop runs directly on the phone
screen, which also makes it fully testable in the emulator.

### Layout
- `MainActivity` — hosts the desktop, watches `DisplayManager` for external displays.
- `LauncherViewModel` — single source of truth (windows, toggles, settings, theme).
- `ui/DesktopRoot` — wallpaper, work area, taskbar and overlays.
- `ui/desktop/*` — desktop icons, window frames, taskbar.
- `ui/overlays/*` — connection screen, start menu, quick settings, task view, context menu.
- `ui/apps/*` — the per-app window surfaces.
- `ui/theme/*` — color schemes (light/dark × 4 accents), Material Symbols icon font, tiles.

## 🚀 Building & Running

Requires the Android SDK (API 35) and JDK 17+ (Android Studio's bundled JBR works;
`gradle.properties` points `org.gradle.java.home` at it — adjust if your path differs).

```bash
# build the debug APK
./gradlew :app:assembleDebug

# install on a connected device / emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.florix.launcher/.MainActivity
```

**Tip for the emulator:** the desktop is sized for a large screen. Use a landscape
window and lower the density so dp ≈ px (`adb shell wm density 160`) to preview it at
monitor scale. Reset with `adb shell wm density reset`.

To use Florix as the actual home launcher, set it as the default Home app in
Android Settings → Apps → Default apps → Home app.
