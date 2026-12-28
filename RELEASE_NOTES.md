# Z-Tweaks FA v4.3.0 — Live Alerts & Unified Tweaks UI

## What's New in v4.3.0
- **Live Alerts Option & Dedicated Settings Screen (`LiveAlertsScreen`)**:
  - Added a single **Live Alerts** entry card inside **Tweaks** with a custom animated native Android Vector Drawable (`ic_live_alerts.xml`) depicting a floating notification capsule and live activity indicator.
  - Opens a dedicated settings screen with **Back** & **Refresh** controls, confirmation dialogs before every write, inline success/error feedback, and two independent switches:
    - **Live Alert**: Reads/writes `Settings.Global.seedling_bubble_switch` (`1` / `0`) with exit-code and readback verification.
    - **Live Alert App Support**: Manages `com.application.zomato` in `Settings.Global.livealert_disable_seedling` — removes it on **ON** (deleting the key only when empty), appends `com.application.zomato;` on **OFF** without duplicates, and always preserves unrelated package names.
- **Unified Tweaks Tab Sub-Screens (`TweakSubScreens`)**:
  - Converted **Always-On Display (AOD)**, **Animations (`anim_level`)**, **Blurs & SystemUI Effects**, and **Shelf (-1 Screen)** into clean entry cards matching **Live Alerts**, each opening its own dedicated sub-screen with smooth `AnimatedContent` transitions.

## Core Features Included
- **Home Dashboard**: Live device overview & 10-second auto-refreshing telemetry (Storage Used, RAM Free, Tweaks Applied, Device Temperature).
- **Other Storage Inspector**: Direct shell-based scan & safe deletion across Gallery `blob_cache`, APKs (>5 MB), large files (>20 MB), and `Android/{data,media,obb}`.
- **Optimize Tab**: Balanced, Qualcomm Only, Lite Power Saving, Vulkan Renderer, Material UI Blur & Stroke, ART Compile (`Compile.sh`), Safe Debloater (72 packages), Restore Debloated Apps, Restore Stock & Reboot.
- **Privileged Backends**: Root (`su` auto-connect for KernelSU/Magisk/APatch) + dedicated **Root** tab in Settings, Shizuku, Wireless Debugging (TLS 1.3 + SPAKE2+ & mDNS), and USB OTG / TCP `5555`.
- **UI & Extras**: Live `GraphicsLayer` + `RenderEffect` blurred floating dock, scroll-driven stacked card animations, 5 themes, built-in shell terminal, GitHub update checker, and **Try ZBoard** link.

## Downloads
- **APK**: `Z-Tweaks-FA-v4.3.0.apk` (`versionCode = 430`, Android 8.0+ / Target SDK 35)
