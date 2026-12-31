//! Z-Tweaks FA v4.5.1 Rust Core Library
//!
//! Provides panic-safe JNI bindings for shared domain logic:
//! - App classification & debloater safety rules
//! - Backup metadata & validation
//! - Restore outcome evaluation
//! - Background Freezer state machine
//! - Theme mode & App Dock appearance validation

pub mod backup;
pub mod debloater;
pub mod dock;
pub mod freezer;
pub mod models;
pub mod restore;
pub mod settings;
pub mod theme;

#[cfg(target_os = "android")]
mod jni_bridge {
    use std::ffi::{c_char, c_void, CStr, CString};
    use std::panic::catch_unwind;
    use std::ptr;

    use crate::backup::{build_backup_metadata_json, validate_backup_for_removal};
    use crate::debloater::{classification_to_json, classify_package, is_protected_package};
    use crate::freezer::compute_freezer_status;
    use crate::models::{err_json, ok_json};
    use crate::restore::{evaluate_restore_outcome, restore_outcome_to_json};
    use crate::settings::{sanitize_dock_json, validate_freezer_delay, validate_theme_mode, APP_VERSION_NAME};

    pub type JNIEnv = *mut *const JNINativeInterface;
    pub type JClass = *mut c_void;
    pub type JString = *mut c_void;
    pub type JBoolean = u8;
    pub type JInt = i32;
    pub type JLong = i64;
    pub type JFloat = f32;

    #[repr(C)]
    pub struct JNINativeInterface {
        _reserved: [*const c_void; 167],
        new_string_utf: unsafe extern "C" fn(env: JNIEnv, bytes: *const c_char) -> JString,
        _reserved2: [*const c_void; 1],
        get_string_utf_chars: unsafe extern "C" fn(env: JNIEnv, s: JString, is_copy: *mut JBoolean) -> *const c_char,
        release_string_utf_chars: unsafe extern "C" fn(env: JNIEnv, s: JString, utf: *const c_char),
    }

    unsafe fn read_jstring(env: JNIEnv, js: JString) -> String {
        if env.is_null() || js.is_null() {
            return String::new();
        }
        let funcs = *env;
        let ptr = ((*funcs).get_string_utf_chars)(env, js, ptr::null_mut());
        if ptr.is_null() {
            return String::new();
        }
        let s = CStr::from_ptr(ptr).to_string_lossy().into_owned();
        ((*funcs).release_string_utf_chars)(env, js, ptr);
        s
    }

    unsafe fn make_jstring(env: JNIEnv, text: &str) -> JString {
        if env.is_null() {
            return ptr::null_mut();
        }
        let funcs = *env;
        let cstr = CString::new(text).unwrap_or_else(|_| CString::new("{\"ok\":false,\"error\":\"utf8\"}").unwrap());
        ((*funcs).new_string_utf)(env, cstr.as_ptr())
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeVersion(
        env: JNIEnv,
        _class: JClass,
    ) -> JString {
        let out = catch_unwind(|| APP_VERSION_NAME.to_string()).unwrap_or_else(|_| "unknown".to_string());
        unsafe { make_jstring(env, &out) }
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeClassifyPackage(
        env: JNIEnv,
        _class: JClass,
        pkg: JString,
        is_system: JBoolean,
        in_preset: JBoolean,
    ) -> JString {
        let out = catch_unwind(|| {
            let p = unsafe { read_jstring(env, pkg) };
            let c = classify_package(&p, is_system != 0, in_preset != 0);
            ok_json(&classification_to_json(&c))
        })
        .unwrap_or_else(|_| err_json("panic in nativeClassifyPackage"));
        unsafe { make_jstring(env, &out) }
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeIsProtected(
        env: JNIEnv,
        _class: JClass,
        pkg: JString,
    ) -> JBoolean {
        catch_unwind(|| {
            let p = unsafe { read_jstring(env, pkg) };
            if is_protected_package(&p) { 1u8 } else { 0u8 }
        })
        .unwrap_or(1u8) // Fail safe: treat as protected on panic
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeBuildBackupMetadata(
        env: JNIEnv,
        _class: JClass,
        pkg: JString,
        ver_name: JString,
        ver_code: JLong,
        timestamp_ms: JLong,
        total_bytes: JLong,
        split_count: JInt,
        readable_verified: JBoolean,
    ) -> JString {
        let out = catch_unwind(|| {
            let p = unsafe { read_jstring(env, pkg) };
            let vn = unsafe { read_jstring(env, ver_name) };
            let bytes = total_bytes.max(0) as u64;
            let splits = split_count.max(0) as usize;
            match build_backup_metadata_json(&p, &vn, ver_code, timestamp_ms, bytes, splits, readable_verified != 0) {
                Ok(data) => ok_json(&data),
                Err(e) => err_json(e),
            }
        })
        .unwrap_or_else(|_| err_json("panic in nativeBuildBackupMetadata"));
        unsafe { make_jstring(env, &out) }
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeCanRemoveAfterBackup(
        _env: JNIEnv,
        _class: JClass,
        backup_exists: JBoolean,
        readable_verified: JBoolean,
        total_bytes: JLong,
    ) -> JBoolean {
        catch_unwind(|| {
            let ok = validate_backup_for_removal(backup_exists != 0, readable_verified != 0, total_bytes.max(0) as u64);
            if ok { 1u8 } else { 0u8 }
        })
        .unwrap_or(0u8)
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeEvaluateRestore(
        env: JNIEnv,
        _class: JClass,
        pkg: JString,
        backup_exists: JBoolean,
        installed_ver: JLong,
        backup_ver: JLong,
        install_ok: JBoolean,
    ) -> JString {
        let out = catch_unwind(|| {
            let p = unsafe { read_jstring(env, pkg) };
            let (st, msg) = evaluate_restore_outcome(backup_exists != 0, installed_ver, backup_ver, install_ok != 0);
            ok_json(&restore_outcome_to_json(&p, st, msg))
        })
        .unwrap_or_else(|_| err_json("panic in nativeEvaluateRestore"));
        unsafe { make_jstring(env, &out) }
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeComputeFreezerStatus(
        env: JNIEnv,
        _class: JClass,
        pkg: JString,
        master_enabled: JBoolean,
        selected: JBoolean,
        backend_available: JBoolean,
        is_locked: JBoolean,
        delay_elapsed: JBoolean,
        command_succeeded: JBoolean,
        was_frozen: JBoolean,
    ) -> JString {
        let out = catch_unwind(|| {
            let p = unsafe { read_jstring(env, pkg) };
            let st = compute_freezer_status(
                &p,
                master_enabled != 0,
                selected != 0,
                backend_available != 0,
                is_locked != 0,
                delay_elapsed != 0,
                command_succeeded != 0,
                was_frozen != 0,
            );
            st.as_str().to_string()
        })
        .unwrap_or_else(|_| "UNAVAILABLE".to_string());
        unsafe { make_jstring(env, &out) }
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeValidateThemeMode(
        env: JNIEnv,
        _class: JClass,
        raw: JString,
    ) -> JString {
        let out = catch_unwind(|| {
            let r = unsafe { read_jstring(env, raw) };
            validate_theme_mode(&r).to_string()
        })
        .unwrap_or_else(|_| "SYSTEM".to_string());
        unsafe { make_jstring(env, &out) }
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeValidateFreezerDelay(
        _env: JNIEnv,
        _class: JClass,
        seconds: JInt,
    ) -> JInt {
        catch_unwind(|| validate_freezer_delay(seconds)).unwrap_or(60)
    }

    #[no_mangle]
    pub extern "C" fn Java_com_flagship_animations_core_NativeCore_nativeSanitizeDockConfig(
        env: JNIEnv,
        _class: JClass,
        blur_radius_dp: JFloat,
        transparency: JFloat,
        edge_glow_enabled: JBoolean,
        edge_glow_intensity: JFloat,
        edge_glow_width_dp: JFloat,
        corner_radius_dp: JFloat,
        border_opacity: JFloat,
        border_thickness_dp: JFloat,
    ) -> JString {
        let out = catch_unwind(|| {
            ok_json(&sanitize_dock_json(
                blur_radius_dp,
                transparency,
                edge_glow_enabled != 0,
                edge_glow_intensity,
                edge_glow_width_dp,
                corner_radius_dp,
                border_opacity,
                border_thickness_dp,
            ))
        })
        .unwrap_or_else(|_| err_json("panic in nativeSanitizeDockConfig"));
        unsafe { make_jstring(env, &out) }
    }
}

#[cfg(test)]
mod tests {
    use super::backup::*;
    use super::debloater::*;
    use super::dock::DockAppearance;
    use super::freezer::*;
    use super::models::{RestoreState, SafetyLevel};
    use super::restore::*;
    use super::settings::*;
    use super::theme::ThemeMode;

    #[test]
    fn test_protected_packages() {
        assert!(is_protected_package("android"));
        assert!(is_protected_package("com.android.systemui"));
        assert!(is_protected_package("com.z.tweaks"));
        assert!(is_protected_package("com.android.providers.telephony"));
        assert!(is_protected_package("com.example.biometric.auth"));
        assert!(!is_protected_package("com.facebook.services"));
    }

    #[test]
    fn test_classify_package_rules() {
        let sys_core = classify_package("com.android.settings", true, false);
        assert_eq!(sys_core.safety, SafetyLevel::Protected);
        assert!(!sys_core.removable);
        assert!(!sys_core.freezer_allowed);

        let rec = classify_package("com.facebook.appmanager", true, false);
        assert_eq!(rec.safety, SafetyLevel::Recommended);
        assert!(rec.removable);

        let preset = classify_package("com.some.vendor.app", true, true);
        assert_eq!(preset.safety, SafetyLevel::Recommended);

        let user = classify_package("com.example.notes", false, false);
        assert_eq!(user.safety, SafetyLevel::Optional);
        assert!(user.removable);
    }

    #[test]
    fn test_backup_validation_blocks_unverified() {
        assert!(!validate_backup_for_removal(false, false, 0));
        assert!(!validate_backup_for_removal(true, false, 1024));
        assert!(!validate_backup_for_removal(true, true, 0));
        assert!(validate_backup_for_removal(true, true, 4096));

        assert!(build_backup_metadata_json("", "1.0", 1, 100, 10, 0, true).is_err());
        let ok = build_backup_metadata_json("com.example.app", "2.1", 21, 123456, 2048, 2, true).unwrap();
        assert!(ok.contains("\"splitCount\":2"));
        assert!(ok.contains("\"includesPrivateData\":false"));
    }

    #[test]
    fn test_restore_evaluation() {
        let (s1, _) = evaluate_restore_outcome(false, 0, 10, false);
        assert_eq!(s1, RestoreState::MissingBackup);

        let (s2, _) = evaluate_restore_outcome(true, 20, 10, false);
        assert_eq!(s2, RestoreState::VersionConflict);

        let (s3, _) = evaluate_restore_outcome(true, 0, 10, true);
        assert_eq!(s3, RestoreState::Restored);
    }

    #[test]
    fn test_freezer_state_machine() {
        assert_eq!(
            compute_freezer_status("com.android.systemui", true, true, true, true, true, true, false),
            FreezerStatus::Unavailable
        );
        assert_eq!(
            compute_freezer_status("com.example.app", true, true, true, true, false, false, false),
            FreezerStatus::Waiting
        );
        assert_eq!(
            compute_freezer_status("com.example.app", true, true, true, true, true, true, false),
            FreezerStatus::Frozen
        );
        // Never falsely report Frozen when command fails
        assert_eq!(
            compute_freezer_status("com.example.app", true, true, true, true, true, false, false),
            FreezerStatus::Unavailable
        );
        assert_eq!(
            compute_freezer_status("com.example.app", true, true, true, false, false, true, true),
            FreezerStatus::Restored
        );
        assert_eq!(clamp_delay_seconds(1), 10);
        assert_eq!(clamp_delay_seconds(9999), 600);
    }

    #[test]
    fn test_theme_and_dock_sanitization() {
        assert_eq!(ThemeMode::parse("light"), ThemeMode::Light);
        assert_eq!(ThemeMode::parse("DARK"), ThemeMode::Dark);
        assert_eq!(ThemeMode::parse("auto"), ThemeMode::System);
        assert!(ThemeMode::System.is_dark(true));
        assert!(!ThemeMode::Light.is_dark(true));

        let d = DockAppearance {
            blur_radius_dp: 999.0,
            transparency: -1.0,
            edge_glow_enabled: true,
            edge_glow_intensity: f32::NAN,
            edge_glow_width_dp: 0.01,
            corner_radius_dp: 100.0,
            border_opacity: 2.0,
            border_thickness_dp: -5.0,
        }
        .sanitized();
        assert_eq!(d.blur_radius_dp, 40.0);
        assert_eq!(d.transparency, 0.0);
        assert_eq!(d.edge_glow_intensity, 0.45);
        assert_eq!(d.edge_glow_width_dp, 0.5);
        assert_eq!(d.corner_radius_dp, 36.0);
        assert_eq!(d.border_opacity, 1.0);
        assert_eq!(d.border_thickness_dp, 0.0);
        assert_eq!(APP_VERSION_NAME, "4.5.1");
    }
}
