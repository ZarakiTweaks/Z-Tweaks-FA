# Z-Tweaks FA v4.1.3 — Release Notes

## What's New in v4.1.3
- **Acrylic Floating Dock (`LiquidFloatingDock`)**:
  - Replaced the liquid glass dock with a matte **Acrylic** material: `28.dp` static Gaussian blur (`RenderEffect` on Android 12+, `0.88f` translucent `#14161D` fallback below), luminosity tint layer, and a tileable monochrome grain noise texture overlay.
  - Matte acrylic active tab pill indicator with `animateDpAsState` spring sliding, `graphicsLayer` press/selection scaling, and `TextHandleMove` haptic feedback.
- **Restored Scroll-Driven Stacked Card Animation (`StackedAnimatedOption`)**:
  - Restored live `onGloballyPositioned` scroll-position tracking combined with staggered entrance animations so option cards in **Tweaks** and **Optimize** compress, scale (`0.80f → 1.0f`), tuck, and fade smoothly like a physical deck as you scroll.
- **Version Bump**: `versionCode = 413`, `versionName = "4.1.3"`.
