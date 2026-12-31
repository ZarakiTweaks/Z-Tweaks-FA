//! Shared domain models for Z-Tweaks FA.

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum SafetyLevel {
    Recommended,
    Optional,
    Caution,
    Protected,
}

impl SafetyLevel {
    pub fn as_str(&self) -> &'static str {
        match self {
            SafetyLevel::Recommended => "RECOMMENDED",
            SafetyLevel::Optional => "OPTIONAL",
            SafetyLevel::Caution => "CAUTION",
            SafetyLevel::Protected => "PROTECTED",
        }
    }
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct AppClassification {
    pub package_name: String,
    pub safety: SafetyLevel,
    pub removable: bool,
    pub freezer_allowed: bool,
    pub reason: String,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum RestoreState {
    NotStarted,
    Verifying,
    Restoring,
    Restored,
    MissingBackup,
    VersionConflict,
    Failed,
}

impl RestoreState {
    pub fn as_str(&self) -> &'static str {
        match self {
            RestoreState::NotStarted => "NOT_STARTED",
            RestoreState::Verifying => "VERIFYING",
            RestoreState::Restoring => "RESTORING",
            RestoreState::Restored => "RESTORED",
            RestoreState::MissingBackup => "MISSING_BACKUP",
            RestoreState::VersionConflict => "VERSION_CONFLICT",
            RestoreState::Failed => "FAILED",
        }
    }
}

pub fn json_escape(input: &str) -> String {
    let mut out = String::with_capacity(input.len() + 8);
    for ch in input.chars() {
        match ch {
            '"' => out.push_str("\\\""),
            '\\' => out.push_str("\\\\"),
            '\n' => out.push_str("\\n"),
            '\r' => out.push_str("\\r"),
            '\t' => out.push_str("\\t"),
            c if (c as u32) < 0x20 => out.push_str(&format!("\\u{:04x}", c as u32)),
            c => out.push(c),
        }
    }
    out
}

pub fn ok_json(data_json: &str) -> String {
    format!("{{\"ok\":true,\"data\":{}}}", data_json)
}

pub fn err_json(msg: &str) -> String {
    format!("{{\"ok\":false,\"error\":\"{}\"}}", json_escape(msg))
}
