//! Restore state transitions and outcome validation.

use crate::models::{json_escape, RestoreState};

pub fn evaluate_restore_outcome(
    backup_exists: bool,
    installed_version_code: i64,
    backup_version_code: i64,
    install_succeeded: bool,
) -> (RestoreState, &'static str) {
    if !backup_exists {
        return (RestoreState::MissingBackup, "No readable backup archive found.");
    }
    if installed_version_code > backup_version_code && installed_version_code > 0 && !install_succeeded {
        return (
            RestoreState::VersionConflict,
            "Newer version already installed; Android blocks downgrades.",
        );
    }
    if install_succeeded {
        (RestoreState::Restored, "Package restored successfully.")
    } else {
        (RestoreState::Failed, "Platform rejected package restoration.")
    }
}

pub fn restore_outcome_to_json(pkg: &str, state: RestoreState, message: &str) -> String {
    format!(
        "{{\"packageName\":\"{}\",\"state\":\"{}\",\"message\":\"{}\"}}",
        json_escape(pkg),
        state.as_str(),
        json_escape(message)
    )
}
