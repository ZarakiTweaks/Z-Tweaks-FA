# Z-Tweaks FA v4.5.1 — Architecture, Reference Findings & Usage Guide

## 1. Reference APK Analysis (Original Code Only)

No proprietary assets, branding, or decompiled code were copied from the reference APKs. Original APKs were left untouched.

| Reference APK | Package / Engine | Observed Features | Limitations & Our Implementation |
|---|---|---|---|
| `Blurone.apk` | `com.nexdev.blurone` (RenderScript `libblur.so`) | Blurred/tinted Home & Lock wallpaper generator with optional dock overlay, live preview, reset, save/apply. | Uses deprecated RenderScript. We implemented **Wallpaper Dock** using pure-Kotlin fast box-blur + Canvas glass overlay + `WallpaperManager` (`FLAG_SYSTEM` / `FLAG_LOCK`). |
| `androidApp-release.apk` (Canta) | `io.github.samolego.canta` (Compose Multiplatform + Shizuku) | Installed app list with icons/package IDs, safety classifications (`Recommended`, `Caution`, etc.), multi-select, search/filter, confirm-before-uninstall, reinstall flows. | Does not include a Background Freezer or App Dock customizer. We upgraded **Custom App Debloater** with preselection of `debloated_apps_list.txt`, APK + split APK backup verification, restore tab, and conservative Rust safety rules. |
| **Background Freezer** | Not present in either reference APK | — | Built as a standalone module (`com.flagship.animations.freezer`) observing `ACTION_SCREEN_OFF` / `ACTION_SCREEN_ON` with configurable delay, unlock cancellation, and real exit-code verification. |
| **App Dock Customization** | Not present in either reference APK | — | Built inside **Settings → Themes → App Dock Customization** with shared `DockConfig` model powering both live preview and `LiquidFloatingDock`. |

## 2. Rust Native Core (`rust_core/`)

- **Library**: `libztweaks_core.so` (`app/src/main/jniLibs/arm64-v8a/libztweaks_core.so`, 16 KB page-aligned for Android 15/16).
- **Modules**:
  - `src/lib.rs` — Panic-safe JNI boundary (`catch_unwind` on every entry point, structured JSON responses)
  - `src/models.rs` — Shared domain models and JSON escaping
  - `src/debloater.rs` — Conservative package protection & recommendation rules
  - `src/backup.rs` — Backup metadata builder & removal gate validation
  - `src/restore.rs` — Restore state transitions (`RESTORED`, `MISSING_BACKUP`, `VERSION_CONFLICT`, `FAILED`)
  - `src/freezer.rs` — Background Freezer state machine (never reports `FROZEN` unless command succeeded)
  - `src/theme.rs` — `ThemeMode` (`SYSTEM`, `LIGHT`, `DARK`) resolution
  - `src/dock.rs` — `DockAppearance` bounds clamping & serialization
  - `src/settings.rs` — Unified version (`4.5.1`, code `451`) and validation helpers
- **Kotlin Bridge**: `com.flagship.animations.core.NativeCore` loads `ztweaks_core` safely with Kotlin fallbacks for JVM/non-arm64 environments.

### Building `rust_core` Manually
```powershell
$ndkBin = "$env:LOCALAPPDATA\Android\Sdk\ndk\27.2.12479018\toolchains\llvm\prebuilt\windows-x86_64\bin"
$env:CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER = "$ndkBin\aarch64-linux-android26-clang.cmd"
$env:CC_aarch64_linux_android = "$ndkBin\aarch64-linux-android26-clang.cmd"
$env:AR_aarch64_linux_android = "$ndkBin\llvm-ar.exe"
$env:RUSTFLAGS = "-C link-arg=-Wl,-z,max-page-size=16384"
cd rust_core
cargo build --release --target aarch64-linux-android
Copy-Item target\aarch64-linux-android\release\libztweaks_core.so ..\app\src\main\jniLibs\arm64-v8a\libztweaks_core.so -Force
```

## 3. Backup & Restore Usage (Custom App Debloater)

1. Open **Optimize → Custom App Debloater**.
2. Apps from the existing Z-Tweaks FA preset (`debloated_apps_list.txt`) are automatically preselected.
3. Use search and filters (`All`, `Recommended`, `User`, `System`, `Selected`, `Protected`). Protected system packages are disabled.
4. Tap **Backup & Remove** → confirm in the dialog. Base APK and accessible split APKs are copied to `Android/data/com.z.tweaks/files/debloat_backups/<pkg>_<versionCode>/` with `metadata.json`. Removal is skipped if backup verification fails.
5. **Important scope note**: APK backups preserve installable package files only; private app data cannot be preserved without root full-data backup.
6. Switch to the **Backups** tab to restore individual apps or run **Restore All Backups**.

## 4. Verification Status & Known Limitations

- **Rust `cargo check --lib` & `cargo build --release --target aarch64-linux-android`**: Passed with 0 warnings.
- **Host `cargo test --lib`**: Blocked on this Windows machine because MSVC `link.exe` (Visual Studio C++ Build Tools) is not installed. Run `cargo test --lib` on a machine with MSVC/GCC/Clang host linker to execute the included 6 unit tests.
- **Android ABIs**: Built native `.so` for `arm64-v8a` (only installed Rust Android target). Other ABIs safely fall back to Kotlin logic in `NativeCore`.
- **Android builds**: Debug and Release APKs built with Gradle and signed with `signing/ztweaks.keystore` when present.
- **Device runtime tests**: Cannot be executed without a connected Android device/emulator; Light/Dark themes, Wallpaper Dock, Background Freezer screen-lock timer, and Debloater backup/restore should be smoke-tested on device.
