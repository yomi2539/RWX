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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
    val defaultSchemeId: ColorSchemeId = ColorSchemeId("rwx")

    private val materialDarkDefaults = MaterialSeed()

    val schemes: List<Scheme> = listOf(
        scheme(
            id = "rwx",
            displayName = "RWX",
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
            id = "material-purple",
            displayName = "Material Purple",
            scheme = materialDarkDefaults.copy(
                background = Color(0xFF302838),
                surfaceContainer = Color(0xFF443C4C),
            ),
        ),
        scheme(
            id = "material-default",
            displayName = "Material Default",
            scheme = materialDarkDefaults.copy(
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
            id = "amber-blue",
            displayName = "Amber Blue",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFFFFB300),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFFC87200),
                secondary = Color(0xFF82B1FF),
                secondaryContainer = Color(0xFF3770CF),
                tertiary = Color(0xFF448AFF),
                tertiaryContainer = Color(0xFF0B429C),
                inversePrimary = Color(0xFF6A510A),
                background = Color(0xFF302C28),
                surfaceContainer = Color(0xFF44403C),
            ),
        ),
        scheme(
            id = "aqua-blue",
            displayName = "Aqua Blue",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFF5DB3D5),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFF297EA0),
                secondary = Color(0xFFA1E9DF),
                secondaryContainer = Color(0xFF005049),
                tertiary = Color(0xFFA0E5E5),
                tertiaryContainer = Color(0xFF004F50),
                inversePrimary = Color(0xFF2F515F),
                background = Color(0xFF283238),
                surfaceContainer = Color(0xFF3C464C),
            ),
        ),
        scheme(
            id = "bahama-and-trinidad",
            displayName = "Bahama And Trinidad",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFF4585B5),
                onPrimary = Color.White,
                primaryContainer = Color(0xFF095D9E),
                secondary = Color(0xFFE57C4A),
                secondaryContainer = Color(0xFFDD520F),
                tertiary = Color(0xFF9CD5F9),
                tertiaryContainer = Color(0xFF3A7292),
                inversePrimary = Color(0xFF253F52),
                background = Color(0xFF283038),
                surfaceContainer = Color(0xFF3C444C),
            ),
        ),
        scheme(
            id = "gold-sunset",
            displayName = "Gold Sunset",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFFEDA85E),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFFB86914),
                secondary = Color(0xFFD28F60),
                secondaryContainer = Color(0xFFB5642C),
                tertiary = Color(0xFFDDAB88),
                tertiaryContainer = Color(0xFFBF7D4E),
                inversePrimary = Color(0xFF684D2F),
                background = Color(0xFF383028),
                surfaceContainer = Color(0xFF4C443C),
            ),
        ),
        scheme(
            id = "flutter-dash",
            displayName = "Flutter Dash",
            scheme = materialDarkDefaults.copy(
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
            id = "hippie-blue",
            displayName = "Hippie Blue",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFF669DB3),
                onPrimary = Color.White,
                primaryContainer = Color(0xFF078282),
                secondary = Color(0xFFFC6E75),
                secondaryContainer = Color(0xFF92001A),
                tertiary = Color(0xFFF75F67),
                tertiaryContainer = Color(0xFF580810),
                inversePrimary = Color(0xFF324851),
                background = Color(0xFF283238),
                surfaceContainer = Color(0xFF3C464C),
            ),
        ),
        scheme(
            id = "pink-sakura",
            displayName = "Pink Sakura",
            scheme = materialDarkDefaults.copy(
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
            id = "blumine",
            displayName = "Blumine",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFF82BACE),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFF04666F),
                secondary = Color(0xFFFFD682),
                secondaryContainer = Color(0xFF9E7910),
                tertiary = Color(0xFF243E4D),
                tertiaryContainer = Color(0xFF426173),
                inversePrimary = Color(0xFF3E545C),
                background = Color(0xFF283238),
                surfaceContainer = Color(0xFF3C464C),
            ),
        ),
        scheme(
            id = "green-money",
            displayName = "Green Money",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFF7AB893),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFF224430),
                secondary = Color(0xFFD5D6A8),
                secondaryContainer = Color(0xFF515402),
                tertiary = Color(0xFFBBBE74),
                tertiaryContainer = Color(0xFF404204),
                inversePrimary = Color(0xFF3A5344),
                background = Color(0xFF28322C),
                surfaceContainer = Color(0xFF3C4640),
            ),
        ),
        scheme(
            id = "rosewood",
            displayName = "Rosewood",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFF9C5A69),
                onPrimary = Color.White,
                primaryContainer = Color(0xFF5F111E),
                secondary = Color(0xFFEDCE9B),
                secondaryContainer = Color(0xFF805E23),
                tertiary = Color(0xFFF5DFB9),
                tertiaryContainer = Color(0xFF8E6E3C),
                inversePrimary = Color(0xFF482E34),
                background = Color(0xFF382C30),
                surfaceContainer = Color(0xFF4C4044),
            ),
        ),
        scheme(
            id = "verdun-lime",
            displayName = "Verdun Lime",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFFBCD063),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFF3F4C00),
                secondary = Color(0xFFFFE17B),
                secondaryContainer = Color(0xFF3B2F00),
                tertiary = Color(0xFF78D3EC),
                tertiaryContainer = Color(0xFF224E43),
                inversePrimary = Color(0xFF555D31),
                background = Color(0xFF303228),
                surfaceContainer = Color(0xFF44463C),
            ),
        ),
        scheme(
            id = "grey-law",
            displayName = "Grey Law",
            scheme = materialDarkDefaults.copy(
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
            id = "red-tornado",
            displayName = "Red Tornado",
            scheme = materialDarkDefaults.copy(
                primary = Color(0xFFEF9A9A),
                onPrimary = Color.Black,
                primaryContainer = Color(0xFFB71C1C),
                secondary = Color(0xFFF8BBD0),
                secondaryContainer = Color(0xFFAD1457),
                tertiary = Color(0xFFFCE4EC),
                tertiaryContainer = Color(0xFFC2185B),
                inversePrimary = Color(0xFF694747),
                background = Color(0xFF382C2C),
                surfaceContainer = Color(0xFF4C4040),
            ),
        ),
    )

    fun schemeFor(id: ColorSchemeId): Scheme {
        return schemes.firstOrNull { it.id == id } ?: schemes.first()
    }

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
        danger = Color(0xFFFF6B6B),
        borderSubtle = surfaceContainer,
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
fun UiTheme(colorSchemeId: ColorSchemeId, content: @Composable () -> Unit) =
    UiTheme(colorSchemeId, DEFAULT_OVERLAY_OPACITY, content)

@Composable
fun UiTheme(
    colorSchemeId: ColorSchemeId,
    overlayOpacity: Float,
    content: @Composable () -> Unit,
) {
    val opacity = normalizeOverlayOpacity(overlayOpacity)
    val scheme = ColorSchemeRegistry.schemeFor(colorSchemeId).withOverlayOpacity(opacity)
    val palette = scheme.palette
    CompositionLocalProvider(
        LocalColorScheme provides scheme,
        LocalOverlayOpacity provides opacity,
    ) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = palette.primary,
                onPrimary = palette.onPrimary,
                primaryContainer = palette.primaryContainer,
                onPrimaryContainer = palette.textPrimary,
                secondary = palette.secondary,
                surface = palette.surfaceBase,
                onSurface = palette.textPrimary,
                onSurfaceVariant = palette.textSecondary,
                background = palette.panelOverlay,
                onBackground = palette.textPrimary,
                outline = palette.borderSubtle,
                error = palette.danger,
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