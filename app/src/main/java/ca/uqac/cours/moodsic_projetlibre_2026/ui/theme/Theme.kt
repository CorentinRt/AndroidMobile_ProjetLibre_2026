package ca.uqac.cours.moodsic_projetlibre_2026.ui.theme

import android.R.id.primary
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(

    // Main Colors (Btns and Interactables)
    primary = HotRose,
    onPrimary = TextWhite,

    // Secondary Colors
    secondary = WinePlum,
    onSecondary = TextWhite,

    // Tertiary Colors
    tertiary = VintageGrape,
    onTertiary = TextWhite,

    // Backgrounds
    background = PrussianBlue,
    onBackground = TextWhite,

    // Surfaces (Menus and Fields)
    surface = SpaceIndigo,
    onSurface = TextWhite,

    // Secondary Surfaces
    surfaceVariant = VintageGrape,
    onSurfaceVariant = TextGrey,

    // Borders
    outline = WinePlum,

    // Colors Containers
    primaryContainer = WinePlum,
    onPrimaryContainer = TextWhite,

    secondaryContainer = VintageGrape,
    onSecondaryContainer = TextWhite,

    tertiaryContainer = SpaceIndigo,
    onTertiaryContainer = TextWhite
)

private val LightColorScheme = lightColorScheme(

    // Main Colors
    primary = LightHotRose,
    onPrimary = TextWhite,

    // Secondary Colors
    secondary = LightWinePlum,
    onSecondary = TextWhite,

    // Tertiary Colors
    tertiary = LightVintageGrape,
    onTertiary = LightText,

    // Backgrounds
    background = LightPrussianBlue,
    onBackground = LightText,

    // Surfaces
    surface = LightSpaceIndigo,
    onSurface = LightText,

    // Secondary Surfaces
    surfaceVariant = LightVintageGrape,
    onSurfaceVariant = LightTextGrey,

    // Borders
    outline = LightOutline,

    // Containers
    primaryContainer = Color(0xFFF2D5E3),
    onPrimaryContainer = Color(0xFF571333),

    secondaryContainer = Color(0xFFE5D6DC),
    onSecondaryContainer = Color(0xFF432A35),

    tertiaryContainer = Color(0xFFE1D8E5),
    onTertiaryContainer = Color(0xFF392D40)
)

@Composable
fun Moodsic_ProjetLibre_2026Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}