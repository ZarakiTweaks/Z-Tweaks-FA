# Z-Tweaks FA v4.2.2 — Release Notes

## What's New in v4.2.2
- **Fixed Live Dock Blur on Tweaks & Optimize (`MainScreen`, `LiquidFloatingDock`)**:
  - Hoisted per-tab `ScrollState`s and wired draw-phase invalidation keys so the live `RenderEffect` backdrop blur updates smoothly on every vertical scroll and horizontal pager frame across all tabs.
  - Guarded backdrop rendering until bounds are non-zero and dock coordinates are measured.
- **Dock Gesture & Stability Fixes**:
  - Fixed stale `selectedTab` capture inside `pointerInput` after pager swipes.
  - Wrapped gesture loops in `try / finally` so cancelled gestures never leave the dock stuck pressed/dragging.
  - Removed competing `animateTo` during tab switches for smoother pager-synced capsule movement.
  - Added delta thresholds in `StackedAnimatedOption` to reduce unnecessary scroll-time state churn.
- **Try ZBoard in Settings**:
  - Added a **Try ZBoard** card above **App Updates** in **Settings** linking to https://github.com/ZarakiTweaks/zboard-gboard-patches.
- **Cleanup & Version Bump**:
  - Fallback version check in `MainViewModel` now uses `BuildConfig.VERSION_NAME`.
  - Updated `versionCode = 422`, `versionName = "4.2.2"`.
