# Z-Tweaks FA v4.3.2 — Optimize Tab Upgrade & Home Controls

## What's New in v4.3.2
- **Redesigned Optimize Option Tiles & Custom Multicolour Icons**:
  - Added 8 custom native Android Vector Drawables (`ic_opt_optimal`, `ic_opt_processor`, `ic_opt_battery`, `ic_opt_graphics`, `ic_opt_compile`, `ic_opt_debloater`, `ic_ctrl_systemui`, `ic_ctrl_reboot`) with distinctive accent colours.
  - Renamed profiles:
    - *Balanced Profile* → **Optimal Tweak** (`Balanced.sh`, Cyan)
    - *Qualcomm Only Profile* → **Processor Optimizer** (`Qualcom_only.sh`, Violet)
    - *Lite Power Saving Profile* → **Battery** (`Lite_ps.sh`, Green)
    - *Vulkan Renderer Profile* → **Graphics** (`Vulkan.sh`, Blue)
  - Removed **OxygenOS Material UI Blur & Stroke** from Optimize.
  - Removed **Restore Stock** & **Reboot Device** buttons from the top Optimize header.
- **Real ON/OFF Profile Toggles, Backup, Restore & Conflict Management (`OptimizationEngine.kt`)**:
  - Per-profile persistent backup (`ztweaks_profile_backups`) recording exact original values and whether each key existed before modification.
  - Disabling a profile restores original values (deletes keys that did not originally exist) without affecting shared keys still owned by another active profile (`ztweaks_key_owners`).
  - Conflict detection dialog warns before enabling profiles with overlapping keys.
  - Automatic rollback on script execution failure.
- **Qualcomm Chipset Detection**:
  - Detects actual SoC via `Build.SOC_MANUFACTURER`/`Build.SOC_MODEL` and shell `getprop` (`ro.soc.manufacturer`, `ro.soc.model`, `ro.hardware`, `ro.board.platform`, `ro.product.board`).
  - Automatically disables **Processor Optimizer** and blocks execution on non-Qualcomm devices.
- **Compile All System & User Apps — Profile Selection Popup**:
  - Compact **Select Compilation Profile** dialog with **Everything**, **Speed Profile**, and **Speed** options, individual icons, **Start** & **Cancel** buttons, and live streaming progress.
- **Unified Debloater Toggle (ON = Debloat, OFF = Restore)**:
  - Replaced both *Safe Debloater Profile* and *Restore Debloated Apps* cards with a single **Debloater** toggle (Orange).
  - Snapshots original per-package state (`ENABLED` / `DISABLED` / `ABSENT`) before modifying, protects critical system packages, and on OFF restores **only** packages that were originally enabled (`pm enable` / `cmd package install-existing`).
- **Home Tab Device Controls**:
  - Added **Restart System UI** (Purple) and **Reboot Device** (Red) cards with confirmation dialogs matching the existing Home design.
- **Version Bump**: `versionCode = 432`, `versionName = "4.3.2"`.
