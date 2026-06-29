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

# install on a connected device / emulator and launch
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.florix.launcher/.MainActivity
```

## 🔏 Release build & signing

Florix is signed with a local release keystore. The signing credentials are read from
`keystore.properties` at the repo root (gitignored, never committed), and the keystore
itself lives in `keystore/` (also gitignored).

> ⚠️ The default key/password below are for **personal device testing only**, not for
> Play Store publishing. For a real release, regenerate with a strong password and back
> up the `.jks` safely — losing it means you can never update the installed app.

**1. (Already done in this repo) Generate the keystore** — recreate it like this if needed:

```bash
keytool -genkeypair -v \
  -keystore keystore/florix-release.jks \
  -alias florix -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass florix123 -keypass florix123 \
  -dname "CN=Florix, OU=Dev, O=Florix, C=DE"
```

**2. `keystore.properties`** (repo root) tells Gradle where the key is:

```properties
storeFile=keystore/florix-release.jks
storePassword=florix123
keyAlias=florix
keyPassword=florix123
```

**3. Build the signed release APK:**

```bash
./gradlew :app:assembleRelease
# output: app/build/outputs/apk/release/app-release.apk
```

**4. Verify the signature (optional):**

```bash
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --print-certs \
  app/build/outputs/apk/release/app-release.apk
# expect: "Verifies" + Signer #1 certificate DN: CN=Florix ...
```

## 📱 Install on a physical device

Enable **Developer options → USB debugging** on the phone, connect it over USB, accept
the debugging prompt, then:

```bash
adb devices                                              # confirm the phone is listed
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell am start -n com.florix.launcher/.MainActivity  # or open "Florix" from the app list
```

If you previously installed the **debug** build, uninstall it first — debug and release
are signed with different keys and Android refuses to replace one with the other:

```bash
adb uninstall com.florix.launcher
```

You can also just copy `app-release.apk` to the phone and tap it (allow "install from
unknown sources" for your file manager).

To make Florix the device desktop, set it as the default **Home app**:
Android **Settings → Apps → Default apps → Home app → Florix**.

## 🧪 Command cheat-sheet

| Task | Command |
|------|---------|
| Build debug APK | `./gradlew :app:assembleDebug` |
| Build signed release APK | `./gradlew :app:assembleRelease` |
| Clean build | `./gradlew clean` |
| List connected devices | `adb devices` |
| Install (replace) | `adb install -r <path-to-apk>` |
| Uninstall | `adb uninstall com.florix.launcher` |
| Launch | `adb shell am start -n com.florix.launcher/.MainActivity` |
| View logs | `adb logcat --pid=$(adb shell pidof com.florix.launcher)` |
| Verify APK signature | `"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --print-certs <apk>` |
| Screenshot device | `adb exec-out screencap -p > shot.png` |

**Emulator preview tip:** the desktop is sized for a large monitor. Run the emulator in
**landscape** and lower the density so dp ≈ px for a true desktop-scale view:

```bash
adb shell wm density 160     # desktop-scale preview
adb shell wm density reset   # restore
```

APK output paths:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release: `app/build/outputs/apk/release/app-release.apk`
