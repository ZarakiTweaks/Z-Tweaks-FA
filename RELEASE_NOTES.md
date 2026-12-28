# Z-Tweaks FA v4.3.0 — Release Notes

## What's New in v4.3.0
- **Unified Tweaks Tab & Dedicated Sub-Screens**:
  - Redesigned the **Tweaks** tab into 5 clean, consistent entry cards with custom icon badges, live status summaries, and smooth `AnimatedContent` transitions into dedicated settings screens:
    - **Live Alerts**: Custom animated native Android Vector Drawable (`ic_live_alerts.xml`), **Live Alert** switch (`seedling_bubble_switch`), and **Live Alert App Support** switch (`livealert_disable_seedling` for `com.application.zomato`) with confirmation dialogs, readback verification, and inline feedback.
    - **Always-On Display (AOD)**: Dedicated screen for master AOD, full-screen layout, and all-day panoramic mode.
    - **Animations**: Dedicated screen for `persist.sys.oplus.anim_level` tier selection (Flagship / Midrange / Low end).
    - **Blurs & SystemUI Effects**: Dedicated screen for glass blur, live blur, contour glow, live alert blur, and SystemUI restart.
    - **Shelf (-1 Screen)**: Dedicated screen for switching between OnePlus Shelf, Disabled, and Google Discover.
  - Works seamlessly through the existing **Root / Shizuku / Wireless ADB / USB OTG** shell architecture.
- **Version Bump**: `versionCode = 430`, `versionName = "4.3.0"`.
