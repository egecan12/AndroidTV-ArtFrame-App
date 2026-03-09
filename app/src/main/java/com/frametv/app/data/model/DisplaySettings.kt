package com.frametv.app.data.model

import androidx.compose.ui.graphics.Color

data class DisplaySettings(
    val matColor: MatColor = MatColor.WARM_WHITE,
    val matThickness: MatThickness = MatThickness.MEDIUM,
    val backgroundColor: BackgroundColor = BackgroundColor.GALLERY_WARM,
    val shadowEnabled: Boolean = true,
    val slideshowIntervalSeconds: Int = 60,
    val transitionDurationMs: Int = 2000,
    val burnInProtectionEnabled: Boolean = true,
    val burnInShiftPixels: Int = 8,
    val burnInIntervalSeconds: Int = 120,
    val scalingMode: ScalingMode = ScalingMode.FIT_INSIDE_MAT,
    val clockOverlayEnabled: Boolean = false,
    val artworkInfoOverlayEnabled: Boolean = true,
    val slideshowEnabled: Boolean = true
)

enum class MatColor(val displayName: String, val color: Color) {
    PURE_WHITE("Pure White", Color(0xFFFFFFFF)),
    WARM_WHITE("Warm White", Color(0xFFFAF8F5)),
    CREAM("Cream", Color(0xFFF5F0E8)),
    LIGHT_GRAY("Light Gray", Color(0xFFE8E6E3)),
    OFF_WHITE("Off-White", Color(0xFFF0EDE8)),
    LINEN("Linen", Color(0xFFFDF5E6));
}

enum class MatThickness(val displayName: String, val fractionOfScreen: Float) {
    THIN("Thin", 0.04f),
    MEDIUM("Medium", 0.07f),
    THICK("Thick", 0.10f),
    EXTRA_THICK("Extra Thick", 0.14f);
}

enum class BackgroundColor(val displayName: String, val color: Color) {
    GALLERY_WARM("Gallery Warm", Color(0xFFF5F0EB)),
    GALLERY_COOL("Gallery Cool", Color(0xFFECECEC)),
    PURE_WHITE("Pure White", Color(0xFFFFFFFF)),
    CHARCOAL("Charcoal", Color(0xFF2C2C2C)),
    DEEP_BLACK("Deep Black", Color(0xFF0A0A0A)),
    MUSEUM_GRAY("Museum Gray", Color(0xFFD5D0CB));
}

enum class ScalingMode(val displayName: String) {
    FIT_INSIDE_MAT("Fit Inside Mat"),
    FILL_MAT_AREA("Fill Mat Area"),
    CENTERED_EXACT("Centered Exact");
}
