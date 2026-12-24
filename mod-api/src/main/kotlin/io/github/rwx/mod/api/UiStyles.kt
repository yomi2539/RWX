package io.github.rwx.mod.api

interface UiStyleDefinition {
    val id: String
    val name: LocalizedText
    val description: LocalizedText get() = LocalizedText.literal(id)
}

data class UiPalette(
    val panelOverlay: RgbaColor,
    val panelOverlayDark: RgbaColor,
    val panelOverlayLight: RgbaColor,
    val panelHud: RgbaColor,
    val surfaceBase: RgbaColor,
    val surfaceRaised: RgbaColor,
    val surfaceSunken: RgbaColor,
    val textPrimary: RgbaColor,
    val textSecondary: RgbaColor,
    val textDisabled: RgbaColor,
    val primary: RgbaColor,
    val primaryContainer: RgbaColor,
    val onPrimary: RgbaColor,
    val secondary: RgbaColor,
    val danger: RgbaColor,
    val borderSubtle: RgbaColor,
)

data class UiColorSchemeDefinition(
    val id: String,
    val name: LocalizedText,
    val palette: UiPalette,
)
