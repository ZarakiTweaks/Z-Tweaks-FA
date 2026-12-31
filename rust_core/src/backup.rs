//! Backup metadata generation and validation.

use crate::models::json_escape;

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct BackupMetadata {
    pub package_name: String,
    pub version_name: String,
    pub version_code: i64,
    pub timestamp_ms: i64,
    pub total_bytes: u64,
    pub split_count: usize,
    pub readable_verified: bool,
    pub includes_private_data: bool,
}

pub fn build_backup_metadata_json(
    package_name: &str,
    version_name: &str,
    version_code: i64,
    timestamp_ms: i64,
    total_bytes: u64,
    split_count: usize,
    readable_verified: bool,
) -> Result<String, &'static str> {
    if package_name.trim().is_empty() {
        return Err("Package name cannot be empty");
    }
    if total_bytes == 0 && readable_verified {
        return Err("Verified backup must have non-zero size");
    }
    let meta = BackupMetadata {
        package_name: package_name.trim().to_string(),
        version_name: version_name.trim().to_string(),
        version_code,
        timestamp_ms,
        total_bytes,
        split_count,
        readable_verified,
        includes_private_data: false,
    };
    Ok(format!(
        "{{\"packageName\":\"{}\",\"versionName\":\"{}\",\"versionCode\":{},\"timestampMs\":{},\"totalBytes\":{},\"splitCount\":{},\"readableVerified\":{},\"includesPrivateData\":{},\"scopeNote\":\"APK package files and split APKs only; private app data cannot be preserved without root full-data backup.\"}}",
        json_escape(&meta.package_name),
        json_escape(&meta.version_name),
        meta.version_code,
        meta.timestamp_ms,
        meta.total_bytes,
        meta.split_count,
        meta.readable_verified,
        meta.includes_private_data
    ))
}

pub fn validate_backup_for_removal(backup_exists: bool, readable_verified: bool, total_bytes: u64) -> bool {
    backup_exists && readable_verified && total_bytes > 0
}
