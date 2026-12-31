//! Independent Background Freezer state machine.

use crate::debloater::is_protected_package;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum FreezerStatus {
    Disabled,
    Waiting,
    Frozen,
    Restored,
    Unavailable,
}

impl FreezerStatus {
    pub fn as_str(&self) -> &'static str {
        match self {
            FreezerStatus::Disabled => "DISABLED",
            FreezerStatus::Waiting => "WAITING",
            FreezerStatus::Frozen => "FROZEN",
            FreezerStatus::Restored => "RESTORED",
            FreezerStatus::Unavailable => "UNAVAILABLE",
        }
    }
}

pub fn clamp_delay_seconds(seconds: i32) -> i32 {
    seconds.clamp(10, 600)
}

/// Computes the next status for a single package strictly based on real system state.
/// Never returns `Frozen` unless `command_succeeded` is true.
pub fn compute_freezer_status(
    pkg: &str,
    master_enabled: bool,
    selected: bool,
    backend_available: bool,
    is_locked: bool,
    delay_elapsed: bool,
    command_succeeded: bool,
    was_frozen: bool,
) -> FreezerStatus {
    if !backend_available || is_protected_package(pkg) {
        return FreezerStatus::Unavailable;
    }
    if !master_enabled || !selected {
        return if was_frozen && command_succeeded {
            FreezerStatus::Restored
        } else {
            FreezerStatus::Disabled
        };
    }
    if !is_locked {
        return if was_frozen {
            FreezerStatus::Restored
        } else {
            FreezerStatus::Disabled
        };
    }
    if !delay_elapsed {
        return FreezerStatus::Waiting;
    }
    if command_succeeded {
        FreezerStatus::Frozen
    } else {
        FreezerStatus::Unavailable
    }
}
