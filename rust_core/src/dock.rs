//! App Dock appearance configuration model and validation.

#[derive(Debug, Clone, PartialEq)]
pub struct DockAppearance {
    pub blur_radius_dp: f32,
    pub transparency: f32,
    pub edge_glow_enabled: bool,
    pub edge_glow_intensity: f32,
    pub edge_glow_width_dp: f32,
    pub corner_radius_dp: f32,
    pub border_opacity: f32,
    pub border_thickness_dp: f32,
}

impl Default for DockAppearance {
    fn default() -> Self {
        Self {
            blur_radius_dp: 22.0,
            transparency: 0.58,
            edge_glow_enabled: true,
            edge_glow_intensity: 0.45,
            edge_glow_width_dp: 1.5,
            corner_radius_dp: 32.0,
            border_opacity: 0.36,
            border_thickness_dp: 1.0,
        }
    }
}

impl DockAppearance {
    pub fn sanitized(mut self) -> Self {
        if !self.blur_radius_dp.is_finite() {
            self.blur_radius_dp = 22.0;
        }
        if !self.transparency.is_finite() {
            self.transparency = 0.58;
        }
        if !self.edge_glow_intensity.is_finite() {
            self.edge_glow_intensity = 0.45;
        }
        if !self.edge_glow_width_dp.is_finite() {
            self.edge_glow_width_dp = 1.5;
        }
        if !self.corner_radius_dp.is_finite() {
            self.corner_radius_dp = 32.0;
        }
        if !self.border_opacity.is_finite() {
            self.border_opacity = 0.36;
        }
        if !self.border_thickness_dp.is_finite() {
            self.border_thickness_dp = 1.0;
        }

        self.blur_radius_dp = self.blur_radius_dp.clamp(0.0, 40.0);
        self.transparency = self.transparency.clamp(0.0, 0.95);
        self.edge_glow_intensity = self.edge_glow_intensity.clamp(0.0, 1.0);
        self.edge_glow_width_dp = self.edge_glow_width_dp.clamp(0.5, 6.0);
        self.corner_radius_dp = self.corner_radius_dp.clamp(12.0, 36.0);
        self.border_opacity = self.border_opacity.clamp(0.0, 1.0);
        self.border_thickness_dp = self.border_thickness_dp.clamp(0.0, 3.0);
        self
    }

    pub fn to_json(&self) -> String {
        format!(
            "{{\"blurRadiusDp\":{:.2},\"transparency\":{:.3},\"edgeGlowEnabled\":{},\"edgeGlowIntensity\":{:.3},\"edgeGlowWidthDp\":{:.2},\"cornerRadiusDp\":{:.2},\"borderOpacity\":{:.3},\"borderThicknessDp\":{:.2}}}",
            self.blur_radius_dp,
            self.transparency,
            self.edge_glow_enabled,
            self.edge_glow_intensity,
            self.edge_glow_width_dp,
            self.corner_radius_dp,
            self.border_opacity,
            self.border_thickness_dp
        )
    }
}
