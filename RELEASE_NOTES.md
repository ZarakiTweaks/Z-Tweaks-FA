# Z-Tweaks FA v4.2.1 — Release Notes

## What's New in v4.2.1
- **TrueColorOS-Style Live Liquid Glass Dock (`LiquidFloatingDock`)**:
  - Real-time backdrop capture using Compose `GraphicsLayer` + `RenderEffect.createBlurEffect` (Android 12+ / API 31+) so scrolling cards and colors refract/blur live behind the dock.
  - Damped drag-to-switch capsule lens (`DampedDragAnimation`-style): tap or drag horizontally across tabs with spring stretch, subtle lift, radial touch glow (`InteractiveHighlight`), directional specular rim, and `TextHandleMove` haptics.
  - High-contrast translucent fallback on Android < 12.
- **Shell-Based Other Storage Inspector (`OtherStorageDialog`)**:
  - Replaced the `OpenDocumentTree` folder picker with direct shell scanning and deletion via `AdbClientManager.execShell` (works automatically with **Root / Shizuku / Wireless ADB / USB OTG**).
  - Auto-scans on open into 4 grouped categories:
    - **Gallery Thumbnails**: `/storage/emulated/0/Android/data/com.oneplus.gallery/files/blob_cache` and `/storage/emulated/0/Android/data/com.coloros.gallery3d/files/blob_cache` (marked *Safe to delete*)
    - **APK Installers (> 5 MB)** outside `/storage/emulated/0/Android`
    - **Large Files (> 20 MB)** outside `/storage/emulated/0/Android`
    - **Android Data / Media / OBB**: package directories sized via `du -sk` (≥ 1 MB)
  - Deletes only individually selected paths using `rm -rf -- '<path>'` after confirmation, reports deleted/failed counts, and refreshes Home telemetry.
- **Version Bump**: `versionCode = 421`, `versionName = "4.2.1"`.
