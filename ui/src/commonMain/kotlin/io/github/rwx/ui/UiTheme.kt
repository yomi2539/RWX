package io.github.rwx.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.github.rwx.i18n.I18n
import io.github.rwx.mod.api.RgbaColor
import io.github.rwx.mod.api.UiColorSchemeDefinition
import io.github.rwx.mod.api.UiPalette
import io.github.rwx.ui.mod.UiRegistry
import io.github.rwx.ui.generated.resources.NotoSansCJKsc_Regular
import io.github.rwx.ui.generated.resources.Res
import io.github.rwx.ui.generated.resources.ZenDots_Regular
import org.jetbrains.compose.resources.Font

const val DEFAULT_OVERLAY_OPACITY = 0.7f

fun normalizeOverlayOpacity(value: Float): Float =
    if (value.isFinite()) value.coerceIn(0f, 1f) else DEFAULT_OVERLAY_OPACITY

@JvmInline
value class ColorSchemeId(val value: String)

data class Palette(
    val panelOverlay: Color,
    val panelOverlayDark: Color,
    val panelOverlayLight: Color,
    val panelHud: Color,
    val surfaceBase: Color,
    val surfaceRaised: Color,
    val surfaceSunken: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,
    val primary: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val secondary: Color,
    val danger: Color,
    val borderSubtle: Color,
)

data class Scheme(
    val id: ColorSchemeId,
    val displayName: String,
    val palette: Palette,
)

object ColorSchemeRegistry {
    val defaultSchemeId: ColorSchemeId = ColorSchemeId("rw")

    val materialSchemes: List<Scheme> = listOf(
        scheme(
            id = "rw",
            displayName = "RW",
            scheme = MaterialSeed(
                surface = Color(0xFF1B1212),
                surfaceContainer = Color(0xFF444444),
                onSurface = Color.White,
                primaryContainer = Color(0xFF97BC62),
                secondary = Color(0xFF5FBE5F),
                secondaryContainer = Color(0xFF97BC62),
                primary = Color(0xFF97BC62),
                onPrimary = Color.Black,
                background = Color(0xFF353935),
                inversePrimary = Color(0xFF2C5F2D),
                surfaceTint = Color.White,
            ),
        ),
        scheme(
            id = "material-default",
            displayName = "Material Default",
            scheme = MaterialSeed(
                primary = Color(0xFFBB86FC),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFF6200EE),
                secondary = Color(0xFF03DAC6),
                secondaryContainer = Color(0xFF005047),
                tertiary = Color(0xFF03DAC6),
                tertiaryContainer = Color(0xFF003E3E),
                inversePrimary = Color(0xFF543F6A),
                background = Color(0xFF302838),
                surfaceContainer = Color(0xFF443C4C),
            ),
        ),
        scheme(
            id = "flutter-dash",
            displayName = "Flutter Dash",
            scheme = MaterialSeed(
                primary = Color(0xFFB4E6FF),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFF1E8FDB),
                secondary = Color(0xFF99CCF9),
                secondaryContainer = Color(0xFF202B6D),
                tertiary = Color(0xFFBAA99D),
                tertiaryContainer = Color(0xFF514239),
                inversePrimary = Color(0xFF52666A),
                background = Color(0xFF283238),
                surfaceContainer = Color(0xFF3C464C),
            ),
        ),
        scheme(
            id = "pink-sakura",
            displayName = "Pink Sakura",
            scheme = MaterialSeed(
                primary = Color(0xFFEEC4D8),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFFCE5B78),
                secondary = Color(0xFFF5D6C6),
                secondaryContainer = Color(0xFFEBA689),
                tertiary = Color(0xFFF7E0D4),
                tertiaryContainer = Color(0xFFEEBDA8),
                inversePrimary = Color(0xFF695860),
                background = Color(0xFF383034),
                surfaceContainer = Color(0xFF4C4448),
            ),
        ),
        scheme(
            id = "grey-law",
            displayName = "Grey Law",
            scheme = MaterialSeed(
                primary = Color(0xFF90A4AE),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFF37474F),
                secondary = Color(0xFF815AA3),
                secondaryContainer = Color(0xFF421F62),
                tertiary = Color(0xFF373D5C),
                tertiaryContainer = Color(0xFF1D2449),
                inversePrimary = Color(0xFF434B4F),
                background = Color(0xFF303234),
                surfaceContainer = Color(0xFF444648),
            ),
        ),
        scheme(
            id = "phosphor",
            displayName = "Phosphor",
            scheme = MaterialSeed(
                primary = Color(0xFF39C59A),
                onPrimary = Color(0xFF0B1110),
                primaryContainer = Color(0xFF39C59A).copy(alpha = 65f / 255f),
                secondary = Color(0xFF84A198),
                background = Color(0xFF0B1110),
                surface = Color(0xFF121C1A),
                surfaceContainer = Color(0xFF192724),
                onSurface = Color(0xFFDCEBE6),
                danger = Color(0xFFD9534F),
                borderSubtle = Color(0xFF2A423C),
            ),
        ),
        scheme(
            id = "amber",
            displayName = "Amber",
            scheme = MaterialSeed(
                primary = Color(0xFFD89638),
                onPrimary = Color(0xFF12100C),
                primaryContainer = Color(0xFFD89638).copy(alpha = 65f / 255f),
                secondary = Color(0xFFA3947C),
                background = Color(0xFF12100C),
                surface = Color(0xFF1B1712),
                surfaceContainer = Color(0xFF262018),
                onSurface = Color(0xFFEFE6D5),
                danger = Color(0xFFD9534F),
                borderSubtle = Color(0xFF463A29),
            ),
        ),
        scheme(
            id = "glacier",
            displayName = "Glacier",
            scheme = MaterialSeed(
                primary = Color(0xFF4DA6E0),
                onPrimary = Color(0xFF0C1117),
                primaryContainer = Color(0xFF4DA6E0).copy(alpha = 65f / 255f),
                secondary = Color(0xFF8BA1B5),
                background = Color(0xFF0C1117),
                surface = Color(0xFF131B24),
                surfaceContainer = Color(0xFF1B2633),
                onSurface = Color(0xFFE1ECF5),
                danger = Color(0xFFD9534F),
                borderSubtle = Color(0xFF2E4157),
            ),
        ),
    )

    val schemes: List<Scheme>
        get() = materialSchemes + UiRegistry.registeredColorSchemes().map { it.toScheme() }

    fun schemeFor(id: ColorSchemeId): Scheme = schemes.firstOrNull { it.id == id }
        ?: materialSchemes.firstOrNull { it.id == defaultSchemeId }
        ?: materialSchemes.first()

    private data class MaterialSeed(
        val primary: Color = Color(0xFFD0BCFF),
        val onPrimary: Color = Color(0xFF381E72),
        val primaryContainer: Color = Color(0xFF4F378B),
        val secondary: Color = Color(0xFFCCC2DC),
        val secondaryContainer: Color = Color(0xFF4A4458),
        val tertiary: Color = Color(0xFFE6E0E9),
        val tertiaryContainer: Color = Color(0xFF3B383E),
        val inversePrimary: Color = Color(0xFFD0BCFF),
        val background: Color = Color(0xFF141218),
        val surface: Color = Color(0xFF141218),
        val surfaceContainer: Color = Color(0xFF211F26),
        val onSurface: Color = Color(0xFFE6E0E9),
        val surfaceTint: Color = primary,
        val danger: Color = Color(0xFFFF6B6B),
        val borderSubtle: Color = surfaceContainer,
    )

    private fun scheme(
        id: String,
        displayName: String,
        scheme: MaterialSeed,
    ) = Scheme(
        id = ColorSchemeId(id),
        displayName = displayName,
        palette = scheme.toPalette(),
    )

    private fun MaterialSeed.toPalette(): Palette = Palette(
        panelOverlay = background.copy(alpha = 0.82f),
        panelOverlayDark = background.copy(alpha = 0.9f),
        panelOverlayLight = background.copy(alpha = 0.72f),
        panelHud = background.copy(alpha = 0.82f),
        surfaceBase = surface,
        surfaceRaised = surfaceContainer,
        surfaceSunken = lerp(surface, Color.Black, 0.35f),
        textPrimary = onSurface,
        textSecondary = onSurface.copy(alpha = 0.78f),
        textDisabled = onSurface.copy(alpha = 0.42f),
        primary = primary,
        primaryContainer = primaryContainer,
        onPrimary = onPrimary,
        secondary = secondary,
        danger = danger,
        borderSubtle = borderSubtle,
    )
}

fun Scheme.withOverlayOpacity(overlayOpacity: Float): Scheme {
    val map = palette
    val opacity = normalizeOverlayOpacity(overlayOpacity)
    fun Color.faded() = copy(alpha = alpha * opacity)
    return Scheme(
        id, displayName, map.copy(
            panelOverlay = map.panelOverlay.faded(),
            panelOverlayDark = map.panelOverlayDark.faded(),
            panelOverlayLight = map.panelOverlayLight.faded(),
            panelHud = map.panelHud.faded(),
            surfaceBase = map.surfaceBase.faded(),
            surfaceRaised = map.surfaceRaised.faded(),
            surfaceSunken = map.surfaceSunken.faded(),
            primaryContainer = map.primaryContainer.faded(),
        )
    )
}

@Composable
private fun bodyFontFamily(): FontFamily =
    FontFamily(Font(Res.font.NotoSansCJKsc_Regular, FontWeight.Normal))

@Composable
private fun displayFontFamily(): FontFamily =
    FontFamily(Font(Res.font.ZenDots_Regular, FontWeight.Normal))

@Composable
private fun typography(): Typography {
    val body = bodyFontFamily()
    val display = displayFontFamily()
    return Typography(
    displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = Fonts.displayTitle),
    displayMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = Fonts.headingLarge),
    displaySmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = Fonts.headingMedium),
    headlineLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.headingLarge),
    headlineMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.headingMedium),
    headlineSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.headingSmall),
    titleLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.headingSmall),
    titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.bodyLarge),
    titleSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.bodyMedium),
    bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.bodyLarge),
    bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.bodyMedium),
    bodySmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.bodySmall),
    labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.bodySmall),
    labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.hud),
    labelSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = Fonts.caption),
    )
}

val LocalColorScheme = staticCompositionLocalOf {
    ColorSchemeRegistry.schemeFor(ColorSchemeRegistry.defaultSchemeId).withOverlayOpacity(1f)
}

val LocalOverlayOpacity = staticCompositionLocalOf { DEFAULT_OVERLAY_OPACITY }



@Composable
fun UiTheme(scheme: Scheme, overlayOpacity: Float, content: @Composable () -> Unit) {
    val opacity = normalizeOverlayOpacity(overlayOpacity)
    val renderedScheme = scheme.withOverlayOpacity(opacity)
    val palette = renderedScheme.palette
    CompositionLocalProvider(
        LocalColorScheme provides renderedScheme,
        LocalOverlayOpacity provides opacity,
    ) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = palette.primary,
                onPrimary = palette.onPrimary,
                primaryContainer = palette.primaryContainer,
                onPrimaryContainer = palette.textPrimary,
                inversePrimary = palette.primary,
                secondary = palette.secondary,
                onSecondary = palette.onPrimary,
                secondaryContainer = palette.primaryContainer,
                onSecondaryContainer = palette.textPrimary,
                tertiary = palette.primary,
                onTertiary = palette.onPrimary,
                tertiaryContainer = palette.primaryContainer,
                onTertiaryContainer = palette.textPrimary,
                background = palette.panelOverlay,
                onBackground = palette.textPrimary,
                surface = palette.surfaceBase,
                onSurface = palette.textPrimary,
                surfaceVariant = palette.surfaceRaised,
                onSurfaceVariant = palette.textSecondary,
                surfaceTint = palette.primary,
                inverseSurface = palette.textPrimary,
                inverseOnSurface = palette.surfaceBase,
                error = palette.danger,
                onError = palette.textPrimary,
                errorContainer = palette.danger.copy(alpha = 0.24f),
                onErrorContainer = palette.danger,
                outline = palette.borderSubtle,
                outlineVariant = palette.borderSubtle,
                scrim = Color.Black,
                surfaceBright = palette.surfaceRaised,
                surfaceContainer = palette.surfaceRaised,
                surfaceContainerHigh = palette.surfaceRaised,
                surfaceContainerHighest = palette.surfaceRaised,
                surfaceContainerLow = palette.surfaceBase,
                surfaceContainerLowest = palette.surfaceSunken,
                surfaceDim = palette.surfaceSunken,
            ),
            typography = typography(),
            content = {
                CompositionLocalProvider(
                    LocalContentColor provides palette.textPrimary,
                ) {
                    content()
                }
            },
        )
    }
}
//api Color helper
fun UiColorSchemeDefinition.toScheme(): Scheme = Scheme(
    ColorSchemeId(id), name.resolve(I18n.currentLocale.toLanguageTag()), palette.toPalette(),
)

fun Palette.toUiPalette(): UiPalette = UiPalette(
    panelOverlay.toRgbaColor(), panelOverlayDark.toRgbaColor(), panelOverlayLight.toRgbaColor(), panelHud.toRgbaColor(),
    surfaceBase.toRgbaColor(), surfaceRaised.toRgbaColor(), surfaceSunken.toRgbaColor(), textPrimary.toRgbaColor(),
    textSecondary.toRgbaColor(), textDisabled.toRgbaColor(), primary.toRgbaColor(), primaryContainer.toRgbaColor(),
    onPrimary.toRgbaColor(), secondary.toRgbaColor(), danger.toRgbaColor(), borderSubtle.toRgbaColor(),
)

private fun UiPalette.toPalette() = Palette(
    panelOverlay.toComposeColor(), panelOverlayDark.toComposeColor(), panelOverlayLight.toComposeColor(), panelHud.toComposeColor(),
    surfaceBase.toComposeColor(), surfaceRaised.toComposeColor(), surfaceSunken.toComposeColor(), textPrimary.toComposeColor(),
    textSecondary.toComposeColor(), textDisabled.toComposeColor(), primary.toComposeColor(), primaryContainer.toComposeColor(),
    onPrimary.toComposeColor(), secondary.toComposeColor(), danger.toComposeColor(), borderSubtle.toComposeColor(),
)

fun RgbaColor.toComposeColor(): Color = Color(toArgb())
fun Color.toRgbaColor(): RgbaColor = RgbaColor.fromArgb(toArgb())
