# Z-Tweaks FA v4.3.0 — Release Notes

## What's New in v4.3.0
- **Live Alerts Option & Dedicated Settings Screen (`LiveAlertsScreen`)**:
  - Added a single **Live Alerts** card inside the **Tweaks** tab with a custom animated native Android Vector Drawable (`ic_live_alerts.xml`) featuring a floating notification capsule and live activity indicator.
  - Opens a dedicated **Live Alerts** screen with smooth `AnimatedContent` transitions, **Back** & **Refresh** controls, confirmation dialogs before every write, and inline success/error feedback.
  - **Live Alert** switch: Reads/writes `Settings.Global.seedling_bubble_switch` (`1` / `0`) with exit-code and readback verification.
  - **Live Alert App Support** switch: Manages `com.application.zomato` in `Settings.Global.livealert_disable_seedling` — removing it on **ON** (deleting the setting only when empty), adding `com.application.zomato;` on **OFF** without duplicates, and always preserving unrelated package names.
  - Works seamlessly through the existing **Root / Shizuku / Wireless ADB / USB OTG** shell architecture and synchronizes actual system values when opened.
- **Version Bump**: `versionCode = 430`, `versionName = "4.3.0"`.
