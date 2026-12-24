# Z-Tweaks FA

Unlock flagship animations, 120Hz physics, system blur, and performance tweaks on OnePlus / OxygenOS / ColorOS devices — now with **Root (`su`)**, **Shizuku**, **Wireless ADB**, and **USB OTG** support.

## What's New in v4.0.0
- **Mochy-Music Inspired OLED Glass UI**: Pure OLED black (`#000000`) canvas with top radial ambient glow, frosted glass cards with crisp hairline borders, tight-tracked headings, and a floating glass dock.
- **New Home Dashboard Tab**: Replaced the Player / TransitionPlayer setup tab with a dedicated **Home** tab displaying:
  - **Device Overview** (model, OS/API level, active execution backend)
  - **Storage Used** (used / total GB with progress bar and free space)
  - **RAM Free Space** (available / total GB with progress bar)
  - **Tweaks Applied** (active presets + UI mods count)
  - **Device Temperature** (live battery/thermal °C with status badge)
- **Root (`su`) Support & Settings Root Tab**:
  - Execute system tweaks and optimization presets directly via `su` (Magisk / KernelSU / APatch).
  - Dedicated **Root** sub-tab in **Settings** showing live `su` binary path, UID 0 grant status, root manager hint, SELinux state, and one-tap Root connection.

## Execution Backends
1. **Root (`su`)** — Direct superuser shell execution (Settings → Root)
2. **Shizuku** — Elevated ADB bridge without root
3. **Wireless Debugging** — Built-in TLS 1.3 + SPAKE2+ pairing & mDNS auto-discovery
4. **USB OTG / TCP 5555** — Direct wired or local TCP ADB

## Requirements
- Android 8.0 (API 26) or higher (Target SDK 35)
- Root (`su`), Shizuku, or Wireless/USB Debugging enabled

## Building Locally
1. Open the project in Android Studio or run `./gradlew assembleRelease`.
2. To sign with your own release/update keystore, place it at `signing/ztweaks.keystore` (excluded from git).
