# Z-Tweaks FA v4.5.1 — Rust Core, Light/Dark Themes, Custom Debloater & Background Freezer

## What's New in v4.5.1
- Complete Light, Dark & System Default Theme Support:
  - Every screen, card, dialog, status bar, and navigation dock adapts seamlessly across Light, Dark, and System default modes.
  - Added startup theme-window background matching (values/themes.xml and values-night/themes.xml) to prevent startup flashes.
  - Quick Dark Mode toggle and mode chips in Settings -> Themes, alongside all 5 accent palettes.
- App Dock Customization (Settings -> Themes):
  - Live responsive preview with independent Light/Dark sample backdrop switcher.
  - Customize Blur intensity, Dock transparency, Corner radius, Border opacity/thickness, and Edge / Contour Glow (Auto, White, Violet, Cyan, Emerald, Crimson, Amber) with Apply, Cancel, and Reset.
- Custom App Debloater + APK Backup & Restore (Optimize):
  - Full installed app visibility (QUERY_ALL_PACKAGES) with real icons, names, package IDs, search, and filters (All, Recommended, User, System, Selected, Protected).
  - Automatically preselects eligible apps from the Z-Tweaks FA safe preset while locking protected Android/system components.
  - Creates and verifies base + split APK backups before removal, persists removed app records across restarts, and supports individual & batch restore.
- Standalone Background Freezer Module (Optimize):
  - Independent freezer with master toggle, configurable post-lock delay (10s–300s), unlock cancellation, exclusion/protection rules, manual unfreeze, and per-app status & reason explanations.
- Rust Native Core (libztweaks_core.so):
  - Panic-safe JNI library (arm64-v8a, 16 KB page-aligned) for package classification, backup/restore validation, freezer state transitions, and dock/theme validation.
- Redesigned ZT Launcher Icon & Polished Update Notes:
  - New geometric ZT adaptive launcher icon + monochrome themed icon + updated in-app logo mark.
  - Scrollable, cleanly formatted Update Available dialog that strips raw Markdown syntax.
