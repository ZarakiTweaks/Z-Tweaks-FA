# Z-Tweaks FA v4.0.0 — Release Notes

## What's New in v4.0.0

### UI / UX Overhaul (Mochy-Music Inspired)
- **OLED Frosted Glass Aesthetic**: Redesigned around a pure OLED black (`#000000`) canvas with elevated dark glass surfaces, top radial ambient glow, and crisp hairline borders.
- **Reworked Floating Dock (`LiquidFloatingDock`)**: Added a `33.dp` frosted glass blur layer (`RenderEffect` on Android 12+ with translucent fallback) and a high-contrast specular sheen.
- **Scroll-Driven Stacked Card Animations (`StackedAnimatedOption`)**: Option cards in **Tweaks** and **Optimize** compress, scale (`0.80f → 1.0f`), and tuck smoothly as you scroll up or down.

### Home Dashboard Tab (Replaces Player & TransitionPlayer)
- **Replaced Player Tab**: Removed the Player / Animation Physics Lab section and TransitionPlayer setup pipeline from the UI, replacing it with a dedicated **Home** tab (`Icons.Default.Home`).
- **Live Device Telemetry (10s Auto-Refresh)**:
  - **Device Overview**: Model, Android / OS version, API level, and active execution backend badge.
  - **Storage Used**: Used / total GB with progress bar and free space readout.
  - **RAM Free Space**: Available / total GB with progress bar and percentage.
  - **Tweaks Applied**: Live count of active presets and UI modifications.
  - **Device Temperature**: Live battery/thermal sensor reading (°C) with thermal status badge.
  - Automatically refreshes every **10 seconds** (plus manual tap-to-refresh).

### Root (`su`) Support & Settings Root Tab
- **Direct Root Execution (`RootBridge` + `ConnectionMode.ROOT`)**:
  - **Auto-Connect on Startup**: Automatically detects and connects via Root (`su`) on launch when superuser access is granted by KernelSU, Magisk, or APatch—no manual connection step required.
  - Execute system tweaks, shell commands, and `persist.sys.oplus.anim_level` directly via `su` without needing TransitionPlayer.
  - Automatic value snapshotting for one-tap stock restore.
- **Dedicated Root Tab in Settings**:
  - Shows `su` binary detection and path, UID 0 grant status, root manager hint, SELinux state, and one-tap **Connect Using Root (su)** / **Re-check Status**.

### Version
- Bumped `versionCode` to `400` and `versionName` to `"4.0.0"`.
