# Z-Tweaks FA v4.0.0 — Release Notes

## Highlights
- **Mochy-Music Inspired UI**: Redesigned around an OLED black canvas (`#000000`), top radial ambient glow, frosted glass cards, blurred floating dock (`RenderEffect` blur on Android 12+), and stacked card spring animations across **Tweaks** and **Optimize**.
- **Home Tab (Replaces Player Tab)**:
  - Removed the Player section and TransitionPlayer setup pipeline.
  - Replaced the Player dock tab with **Home** (`Icons.Default.Home`).
  - Added live telemetry cards for **Storage Used**, **RAM Free Space**, **Tweaks Applied**, and **Device Temperature**.
- **Root (`su`) Support**:
  - Added `ConnectionMode.ROOT` and `RootBridge` for direct `su` command execution (including `persist.sys.oplus.anim_level`) and file staging.
  - Added a dedicated **Root** tab inside **Settings** displaying `su` binary detection, UID 0 grant status, root manager (Magisk / KernelSU / APatch), SELinux state, and one-tap Root connection.
- **Version Bump**: Updated `versionCode` to `400` and `versionName` to `"4.0.0"`.
