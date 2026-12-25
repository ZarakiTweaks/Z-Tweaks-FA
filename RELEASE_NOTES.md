# Z-Tweaks FA v4.1.2 — Release Notes

## What's New in v4.1.2
- **Rebuilt Liquid Glass Floating Dock (`LiquidFloatingDock`)**:
  - `64.dp` floating pill with `16.dp` static backdrop blur (Android 12+ `RenderEffect`, translucent `#0D0F14` fallback below), directional `1.dp` vertical specular rim, inner top sheen overlay, and `18.dp` black drop shadow.
  - Single sliding `CircleShape` liquid lens indicator driven by `animateDpAsState` (`dampingRatio = 0.82f`, `stiffness = MediumLow`).
  - `graphicsLayer` press/selection scaling (`0.90f` pressed, `1.03f` selected, `0.97f` inactive) and `TextHandleMove` haptic feedback on tab switch.
- **90–120 Hz GPU-Only Stacked & Cascading Animations (`StackedAnimatedOption`)**:
  - `premiumCascadeEntry` caps stagger at the first 6 items (`index * 32L`) with `18.dp` vertical travel, `0.965f → 1f` scale, and `190ms` opacity fade.
  - Added `stackedCardDepth` for progressive deck depth, `zIndex`, and border contrast.
- **Surface & BuildConfig Polish**:
  - Updated `HomeTabContent` cards to solid elevated OLED dark surfaces (`#111318`) with `1.dp` hairline borders.
  - Enabled `buildConfig = true` in `app/build.gradle.kts` and imported `BuildConfig.VERSION_NAME` in `HomeTabContent` and `MorphingHeader`.
- **Version Bump**: `versionCode = 412`, `versionName = "4.1.2"`.
