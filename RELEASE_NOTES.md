# Z-Tweaks FA v4.2.0 — Release Notes

## What's New in v4.2.0
- **Interactive Other Storage Inspector (`OtherStorageDialog`)**:
  - Tapping the **Storage Used** card on the **Home** tab now opens the **Other Storage** dialog.
  - Pick any folder via Android's system folder picker (`OpenDocumentTree`) with progress updates and cancellation support.
  - Files are grouped into **Installers**, **Archives**, **Large files** (≥100 MiB), and **Other files** (each file appears in one group).
  - Select individual files (nothing preselected) and delete after reviewing a confirmation dialog showing count and filenames. Reports succeeded/failed deletions and refreshes Home telemetry afterwards.
  - Unknown file sizes are clearly shown as unknown and excluded from known-byte totals.
- **Improved Acrylic Floating Dock (`LiquidFloatingDock`)**:
  - Updated to an acrylic-style surface with translucent gradient colors, top specular highlight, gradient border, cached subtle grain texture, and a highlighted selected pill while retaining pager selection and tab semantics.
- **Version Bump**: `versionCode = 420`, `versionName = "4.2.0"`.
