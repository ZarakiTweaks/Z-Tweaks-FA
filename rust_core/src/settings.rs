//! Unified settings validation helpers.

use crate::dock::DockAppearance;
use crate::freezer::clamp_delay_seconds;
use crate::theme::ThemeMode;

pub const APP_VERSION_NAME: &str = "4.5.1";
pub const APP_VERSION_CODE: i32 = 451;

pub fn validate_theme_mode(raw: &str) -> &'static str {
    ThemeMode::parse(raw).as_str()
}

pub fn validate_freezer_delay(seconds: i32) -> i32 {
    clamp_delay_seconds(seconds)
}

pub fn sanitize_dock_json(
    blur_radius_dp: f32,
    transparency: f32,
    edge_glow_enabled: bool,
    edge_glow_intensity: f32,
    edge_glow_width_dp: f32,
    corner_radius_dp: f32,
    border_opacity: f32,
    border_thickness_dp: f32,
) -> String {
    DockAppearance {
        blur_radius_dp,
        transparency,
        edge_glow_enabled,
        edge_glow_intensity,
        edge_glow_width_dp,
        corner_radius_dp,
        border_opacity,
        border_thickness_dp,
    }
    .sanitized()
    .to_json()
}
