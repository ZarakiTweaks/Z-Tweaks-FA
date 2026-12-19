# Project Rules (AGENTS.md)

- **Standalone ADB Only:** Never add Shizuku, root (`su`), or external helper apps. Keep all Wireless Debugging (TLS 1.3 + SPAKE2+), USB-C OTG, TCP `5555`, and binary `sync:` file-push logic inside `com.flagship.animations.adb.AdbClientManager` intact.
- **3-File TransitionPlayer Bundle:** Keep `TransitionPlayerSetup.kt` and the 3 bundled assets in `app/src/main/assets/transition_player/` (`TransitionPlayer.apk`, `tp.sh`, `tp-start.sh`).
- **100% Fidelity & Reversibility:** Never invent or guess Android system properties or settings keys. Only use exact commands verified from `_windows_ref/`, and snapshot original values to `SharedPreferences` before every `settings put` / `setprop` write so one-tap stock restore works reliably.
