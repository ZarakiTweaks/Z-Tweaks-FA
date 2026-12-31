<div align="center">

# Z-Tweaks FA

**Next-Gen OxygenOS / ColorOS System Optimizer, Rust Core, Custom Debloater, Background Freezer & Live Telemetry**

[![Latest Release](https://img.shields.io/github/v/release/ZarakiTweaks/Z-Tweaks-FA?style=flat-square&color=8B5CF6)](https://github.com/ZarakiTweaks/Z-Tweaks-FA/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/ZarakiTweaks/Z-Tweaks-FA/total?style=flat-square&color=38BDF8)](https://github.com/ZarakiTweaks/Z-Tweaks-FA/releases)
[![Android](https://img.shields.io/badge/Android-8.0%2B-34D399?style=flat-square&logo=android&logoColor=white)](https://github.com/ZarakiTweaks/Z-Tweaks-FA/releases/latest)
[![Rust Core](https://img.shields.io/badge/Rust%20JNI%20Core-arm64--v8a-F97316?style=flat-square&logo=rust&logoColor=white)](#rust-native-core)
[![Backends](https://img.shields.io/badge/Root%20%7C%20Shizuku%20%7C%20Wireless-111318?style=flat-square)](#privileged-access-backends)

</div>

Z-Tweaks FA is a Jetpack Compose + Rust JNI system utility for **OnePlus / OxygenOS / ColorOS** devices. It delivers full **Light & Dark** themes, **App Dock Customization**, a **Custom App Debloater** with verified APK/split-APK backup & restore, a standalone **Background Freezer**, flagship animations, real-time system blur controls, Live Alerts management, live device telemetry, and reversible optimization profiles over **Root (`su`)**, **Shizuku**, or **Wireless Debugging**.

---

## 📱 Screenshots

### Light Mode (v4.5.1)
<p align="center">
  <table>
    <tr>
      <td align="center"><b>Home</b></td>
      <td align="center"><b>Tweaks</b></td>
      <td align="center"><b>Optimize</b></td>
      <td align="center"><b>Settings</b></td>
      <td align="center"><b>Background Freezer</b></td>
    </tr>
    <tr>
      <td><img src="screenshots/home-light.jpg" alt="Z-Tweaks FA Home Light" width="175" /></td>
      <td><img src="screenshots/tweaks-light.jpg" alt="Z-Tweaks FA Tweaks Light" width="175" /></td>
      <td><img src="screenshots/optimize-light.jpg" alt="Z-Tweaks FA Optimize Light" width="175" /></td>
      <td><img src="screenshots/settings-light.jpg" alt="Z-Tweaks FA Settings Light" width="175" /></td>
      <td><img src="screenshots/freezer-light.jpg" alt="Z-Tweaks FA Freezer Light" width="175" /></td>
    </tr>
  </table>
</p>

### Dark Mode
<p align="center">
  <table>
    <tr>
      <td align="center"><b>Home</b></td>
      <td align="center"><b>Tweaks</b></td>
      <td align="center"><b>Optimize</b></td>
      <td align="center"><b>Settings</b></td>
    </tr>
    <tr>
      <td><img src="screenshots/home.jpg" alt="Z-Tweaks FA Home Dark" width="200" /></td>
      <td><img src="screenshots/tweaks.jpg" alt="Z-Tweaks FA Tweaks Dark" width="200" /></td>
      <td><img src="screenshots/optimize.jpg" alt="Z-Tweaks FA Optimize Dark" width="200" /></td>
      <td><img src="screenshots/settings.jpg" alt="Z-Tweaks FA Settings Dark" width="200" /></td>
    </tr>
  </table>
</p>

---

## ✨ What's New in v4.5.1

- **Complete Light, Dark & System Default Theme Support**: Every screen, card, dialog, status bar, and navigation dock adapts seamlessly across **Light**, **Dark**, and **System default** modes with startup flash prevention and 5 color palettes.
- **App Dock Customization (under Themes)**: Live responsive preview (Light/Dark sample switcher) with **Blur intensity**, **Dock transparency**, **Corner radius**, **Border opacity/thickness**, and **Edge / Contour Glow** (including **White**, **Auto**, and custom colors) with **Apply / Cancel / Reset**.
- **Custom App Debloater + APK Backup & Restore (under Optimize)**: Full package visibility (`QUERY_ALL_PACKAGES`), automatic preselection from the Z-Tweaks preset, safety badges (`RECOMMENDED`, `OPTIONAL`, `CAUTION`, `PROTECTED`), verified base + split-APK backups before removal, persistent removal records, and individual/batch restore.
- **Standalone Background Freezer Module (under Optimize)**: Screen-lock delay timer (`10s–300s`), automatic unlock cancellation, protected-app enforcement, per-app status & reason explanations (`Disabled`, `Waiting`, `Frozen`, `Restored`, `Unavailable`), and manual unfreeze.
- **Rust Native Core (`libztweaks_core.so`)**: Panic-safe JNI library (`arm64-v8a`, 16 KB page-aligned) powering package safety rules, backup/restore validation, freezer state machine, and dock/theme sanitization.
- **Redesigned ZT Launcher Icon & Polished Update Notes**: Crisp geometric **ZT** adaptive icon + monochrome themed icon, and a scrollable, cleanly formatted **Update Available** dialog.

### Previously in v4.3.2

- **Complete Optimize Tab Upgrade**: Redesigned option tiles with custom multicolour vector icons, real **ON/OFF** toggles with per-profile backup & restore, key-ownership conflict tracking, **Qualcomm SoC detection** for **Processor Optimizer**, compact **Select Compilation Profile** dialog (**Everything** / **Speed Profile** / **Speed**), and a unified **Debloater** toggle that snapshots and restores exact original package states.
- **Live System Telemetry Refresh**: Tap anywhere on the redesigned **Live System Telemetry** card for an animated instant refresh of storage, RAM, and thermal readings with live status feedback.
- **Home Device Controls**: Symmetrical **Restart System UI** and **Reboot Device** cards with confirmation dialogs directly on **Home**.
- **Simplified Wireless Setup**: Streamlined **Wireless** connection card in **Settings** with **Dev Options** and notification-panel pairing.

### Previously in v4.3.1

- **Fixed System Back Navigation**: Proper `BackHandler` unwinding closes dialogs/sheets first, returns from **Settings** sub-tabs (**Themes** / **Root**) to **Settings**, from **Tweaks** sub-pages (**Live Alerts**, **AOD**, **Animations**, **Blurs**, **Shelf**) to **Tweaks**, and from any secondary tab back to **Home** before exiting.

### Previously in v4.3.0

- **Live Alerts Option & Dedicated Settings Screen**:
  - New **Live Alerts** entry card inside **Tweaks** featuring a custom animated native Android Vector Drawable (`ic_live_alerts.xml`).
  - Dedicated settings screen with **Back** & **Refresh** controls, confirmation dialogs before every write, inline success/error feedback, and two independent switches:
    - **Live Alert**: Toggles the `Settings.Global.seedling_bubble_switch` system flag (`1` / `0`) with exit-code and readback verification.
    - **Live Alert App Support**: Manages `com.application.zomato` in `Settings.Global.livealert_disable_seedling` (removes it on **ON** and deletes the key only when empty; appends it on **OFF** without duplicates; always preserves unrelated package names).
- **Unified Tweaks Tab Sub-Screens**:
  - Converted **Always-On Display (AOD)**, **Animations**, **Blurs & SystemUI Effects**, and **Shelf (-1 Screen)** into clean entry cards matching **Live Alerts**, each opening its own dedicated sub-screen with smooth `AnimatedContent` transitions.

---

## 🚀 Full Feature List

### 🏠 Home Dashboard
- **Device Overview Card**: Live device model, OS / Android version, API level, dynamic app version (`BuildConfig.VERSION_NAME`), and active execution backend badge.
- **Auto-Refreshing Telemetry (every 10s)**:
  - **Storage Used** (used / total GB with progress bar — tap to open **Other Storage** inspector)
  - **RAM Free Space** (available / total GB with progress bar)
  - **Tweaks Applied** (live count of active presets and UI tweaks)
  - **Device Temperature** (live battery/thermal sensor °C with status badge)
- **Other Storage Inspector**:
  - Direct shell-based scan via your active Root / Shizuku / ADB backend into 4 categories:
    - **Gallery Thumbnails** (`com.oneplus.gallery` & `com.coloros.gallery3d` `blob_cache` — marked *Safe to delete*)
    - **APK Installers (> 5 MB)** outside `/storage/emulated/0/Android`
    - **Large Files (> 20 MB)** outside `/storage/emulated/0/Android`
    - **Android Data / Media / OBB** directories (`du -sk` ≥ 1 MB)
  - Select individual paths, review confirmation dialog, delete with `rm -rf -- '<path>'`, and auto-refresh Home telemetry.

### 🎨 Tweaks Tab (Dedicated Sub-Screens)
- **Live Alerts**: Independent **Live Alert** and **Live Alert App Support** switches with readback verification and confirmation dialogs.
- **Always-On Display (AOD)**: Master AOD toggle, Full-screen vs. Partial mode, and All-day panoramic support.
- **Animations (`anim_level`)**: Switch `persist.sys.oplus.anim_level` between **Level 1 · Flagship**, **Level 2 · Midrange**, and **Level 3 · Low end** (works directly over Root / `su` with stock backup).
- **Blurs & SystemUI Effects**: Control center glass blur (`debug.systemui.gaussblur_level`), live blur (`system_material_blur_enable` + `animationBlurrySwitch`), contour glow (`system_material_stroke_enable`), live alert blur (`debug.systemui.anim_level`), and one-tap **Restart SystemUI**.
- **Shelf (-1 Screen)**: Switch between **OnePlus Shelf**, **Off (Disable Discover)**, and **Google Discover**.

### ⚡ Optimize Tab (Reversible Profiles)
- **Optimal Tweak** (`Balanced.sh` — 1,496 commands)
- **Processor Optimizer** (`Qualcom_only.sh` — 11 commands, with Qualcomm SoC detection)
- **Battery** (`Lite_ps.sh` — 85 commands)
- **Graphics** (`Vulkan.sh` — 13 commands)
- **Compile All System & User Apps** (`Compile.sh` — ART `everything` / `speed-profile` / `speed` + `bg-dexopt-job`)
- **Safe Debloater** (`Debloater.sh` — unified toggle that snapshots and restores exact original package states for 72 packages)
- One-tap **Restore Stock** and **Reboot Device** controls.

### ⚙️ Settings & UI
- **Dedicated Root Tab**: Live `su` binary detection & path, UID 0 grant status, manager detection (KernelSU / Magisk / APatch), SELinux state, and automatic Root connection on startup when granted.
- **Themes Sub-Tab**: ZT Violet Glass, OxygenOS Crimson, Cyber Cyan, Emerald Stealth, and AMOLED Pure Black.
- **Shizuku & Wireless Connections**: One-tap **Shizuku Bridge**, streamlined **Wireless** setup with **Dev Options** & notification-panel pairing, and built-in **ADB/Root Shell Terminal**.
- **GitHub Update Checker**: Automatic release check on startup when online, dismissible **Update Available** popup dialog, and manual **Check for Updates** card.
- **Try ZBoard**: Quick link to [zboard-gboard-patches](https://github.com/ZarakiTweaks/zboard-gboard-patches).
- **Live Glass Floating Dock**: Real-time `GraphicsLayer` + `RenderEffect` backdrop blur (Android 12+), damped drag-to-switch capsule lens, interactive radial touch glow, and haptic feedback.
- **OLED Canvas & Motion**: Pure `#000000` canvas, top ambient glow, solid elevated cards, and GPU-only scroll-driven stacked card animations.

---

## 🔐 Privileged Access Backends

1. **Root (`su`)** — Auto-connects on launch when granted by **KernelSU**, **Magisk**, or **APatch**.
2. **Shizuku** — Elevated ADB bridge without root.
3. **Wireless Debugging** — Pair via the Notification Panel and connect seamlessly over Wi-Fi.

---

## 📥 Installation

1. Download the latest APK from [Releases](https://github.com/ZarakiTweaks/Z-Tweaks-FA/releases/latest).
2. Install on Android 8.0+ (API 26+, Target SDK 35).
3. Grant **Root**, connect **Shizuku**, or pair via **Wireless Debugging** in **Settings**.

> **Note:** Availability of certain OxygenOS / ColorOS flags (such as Live Alerts, AOD, or blur properties) depends on your firmware build.

---

## 🛠️ Building Locally

1. Clone this repository and open it in Android Studio (JDK 17, Android SDK 35).
2. Run `./gradlew assembleDebug` or `./gradlew assembleRelease`.
3. To sign updates matching your installed build, place your keystore at `signing/ztweaks.keystore` (excluded from Git).
