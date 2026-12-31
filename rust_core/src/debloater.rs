//! Debloater recommendation, safety classification, and selection helpers.

use crate::models::{json_escape, AppClassification, SafetyLevel};

/// Critical Android, OxygenOS/ColorOS, emergency, telephony, auth, and system-core packages
/// that must never be removed or frozen automatically.
const PROTECTED_EXACT: &[&str] = &[
    "android",
    "com.android.systemui",
    "com.android.settings",
    "com.android.phone",
    "com.android.server.telecom",
    "com.android.emergency",
    "com.android.keychain",
    "com.android.shell",
    "com.android.packageinstaller",
    "com.google.android.packageinstaller",
    "com.android.permissioncontroller",
    "com.google.android.permissioncontroller",
    "com.android.providers.settings",
    "com.android.providers.contacts",
    "com.android.providers.telephony",
    "com.android.providers.media",
    "com.android.providers.media.module",
    "com.android.externalstorage",
    "com.android.documentsui",
    "com.android.inputdevices",
    "com.android.certinstaller",
    "com.android.bluetooth",
    "com.android.nfc",
    "com.android.wifi.resources",
    "com.android.networkstack",
    "com.google.android.gms",
    "com.google.android.gsf",
    "com.google.android.webview",
    "com.android.webview",
    "com.android.launcher3",
    "com.android.launcher",
    "com.oplus.launcher",
    "com.oppo.launcher",
    "com.oneplus.launcher",
    "com.android.deskclock",
    "com.oneplus.deskclock",
    "com.coloros.alarmclock",
    "com.z.tweaks",
    "com.flagship.animations",
    "moe.shizuku.privileged.api",
];

const PROTECTED_PREFIXES: &[&str] = &[
    "com.android.providers.",
    "com.android.internal.",
    "com.google.android.ext.",
    "com.google.android.modulemetadata",
    "android.overlay.",
    "com.oplus.safecenter",
    "com.oplus.securitypermission",
    "com.coloros.safecenter",
    "com.oneplus.security",
];

const RECOMMENDED_DEBLOAT: &[&str] = &[
    "com.facebook.appmanager",
    "com.facebook.services",
    "com.facebook.system",
    "com.heytap.pictorial",
    "com.heytap.market",
    "com.oplus.crashbox",
    "com.oplus.logkit",
    "com.oplus.onetrace",
    "com.oplus.postmanservice",
    "com.oplus.qualityprotect",
    "com.oplus.obrain",
    "com.oplus.stdsp",
    "com.oplus.lfeh",
    "com.oplus.bttestmode",
    "com.oplus.engineermode",
    "com.oplus.engineernetwork",
    "com.coloros.operationManual",
    "com.coloros.childrenspace",
    "com.android.traceur",
    "com.android.egg",
    "com.android.dreams.basic",
    "com.android.providers.partnerbookmarks",
    "com.google.android.feedback",
    "com.google.android.onetimeinitializer",
    "com.google.android.gms.location.history",
    "com.qualcomm.qti.devicestatisticsservice",
];

pub fn is_protected_package(pkg: &str) -> bool {
    let p = pkg.trim();
    if p.is_empty() {
        return true;
    }
    if PROTECTED_EXACT.iter().any(|&exact| exact == p) {
        return true;
    }
    if PROTECTED_PREFIXES.iter().any(|&pref| p.starts_with(pref)) {
        return true;
    }
    // Conservative checks for emergency/biometric/accessibility core naming
    let lower = p.to_ascii_lowercase();
    lower.contains("biometric")
        || lower.contains("faceunlock")
        || lower.contains("fingerprint")
        || lower.contains("cellbroadcast")
        || lower.contains("telephony")
}

pub fn is_recommended_debloat(pkg: &str) -> bool {
    let p = pkg.trim();
    RECOMMENDED_DEBLOAT.iter().any(|&r| r == p)
}

pub fn classify_package(pkg: &str, is_system_app: bool, in_existing_list: bool) -> AppClassification {
    let p = pkg.trim().to_string();
    if is_protected_package(&p) {
        return AppClassification {
            package_name: p,
            safety: SafetyLevel::Protected,
            removable: false,
            freezer_allowed: false,
            reason: "Essential system, security, launcher, alarm, or self-protection component.".to_string(),
        };
    }

    if in_existing_list || is_recommended_debloat(&p) {
        return AppClassification {
            package_name: p,
            safety: SafetyLevel::Recommended,
            removable: true,
            freezer_allowed: true,
            reason: if in_existing_list {
                "Preselected by the Z-Tweaks FA safe debloat preset.".to_string()
            } else {
                "Telemetry, stub, or optional bloatware package safe to remove with backup.".to_string()
            },
        };
    }

    if is_system_app {
        return AppClassification {
            package_name: p,
            safety: SafetyLevel::Caution,
            removable: true,
            freezer_allowed: true,
            reason: "System package — verify purpose before removing or freezing.".to_string(),
        };
    }

    AppClassification {
        package_name: p,
        safety: SafetyLevel::Optional,
        removable: true,
        freezer_allowed: true,
        reason: "User-installed app — eligible for removal with APK backup or freezing.".to_string(),
    }
}

pub fn classification_to_json(c: &AppClassification) -> String {
    format!(
        "{{\"packageName\":\"{}\",\"safety\":\"{}\",\"removable\":{},\"freezerAllowed\":{},\"reason\":\"{}\"}}",
        json_escape(&c.package_name),
        c.safety.as_str(),
        c.removable,
        c.freezer_allowed,
        json_escape(&c.reason)
    )
}
