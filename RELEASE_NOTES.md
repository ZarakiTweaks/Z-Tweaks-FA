# Z-Tweaks FA v4.3.1 — Navigation Fix

## What's New in v4.3.1
- **Fixed System Back Navigation (`BackHandler` in `MainScreen.kt`)**:
  - Pressing Back or using the Back gesture no longer closes the app prematurely from sub-pages or secondary tabs.
  - Proper navigation unwind order:
    1. Closes open sheets/dialogs (**Terminal**, **Other Storage**, **Update Available**)
    2. **Settings** sub-tabs (**Themes** / **Root** → **Settings**)
    3. **Tweaks** sub-pages (**Live Alerts**, **AOD**, **Animations**, **Blurs**, **Shelf** → **Tweaks**)
    4. Any secondary dock tab (**Tweaks** / **Optimize** / **Settings** → **Home**)
    5. Exits only when already on **Home** with nothing open.
- **Version Bump**: `versionCode = 431`, `versionName = "4.3.1"`.

## Includes All v4.3.0 Features
- **Live Alerts** dedicated settings screen with custom animated vector icon (`ic_live_alerts.xml`), **Live Alert** (`seedling_bubble_switch`), and **Live Alert App Support** (`livealert_disable_seedling` for `com.application.zomato`).
- **Unified Tweaks Tab Sub-Screens** for **AOD**, **Animations**, **Blurs & SystemUI Effects**, and **Shelf (-1 Screen)**.
- **Home Dashboard** (10s auto-refresh telemetry), **Other Storage Inspector**, **Optimize Profiles**, **Root (`su`) auto-connect**, **Shizuku / Wireless ADB / USB OTG**, **GitHub Update Checker**, and **Live Glass Floating Dock**.
