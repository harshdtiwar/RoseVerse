package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class RoseVerseExtraColors(
    val mint: Color,
    val mintContainer: Color,
    val sky: Color,
    val skyContainer: Color,
    val peach: Color,
    val peachContainer: Color,
    val gold: Color,
    val goldDeep: Color,
    val goldContainer: Color,
    val lavender: Color,
    val lavenderDeep: Color,
    val lavenderContainer: Color,
    val roseDeep: Color,
    val rosePetal: Color,
    val cardBorder: Color,
    val isDark: Boolean
)

private val LightExtraColors = RoseVerseExtraColors(
    mint = MintAccent,
    mintContainer = MintSoft,
    sky = SkyAccent,
    skyContainer = SkySoft,
    peach = PeachAccent,
    peachContainer = PeachSoft,
    gold = GoldStar,
    goldDeep = GoldStarDeep,
    goldContainer = GoldSoft,
    lavender = LavenderPrimary,
    lavenderDeep = LavenderDark,
    lavenderContainer = LavenderSoft,
    roseDeep = RosePrimaryDark,
    rosePetal = RosePetal,
    cardBorder = OutlineLight,
    isDark = false
)

private val DarkExtraColors = RoseVerseExtraColors(
    mint = DarkMintAccent,
    mintContainer = Color(0xFF2C4D46),
    sky = DarkSkyAccent,
    skyContainer = Color(0xFF333F69),
    peach = DarkPeachAccent,
    peachContainer = Color(0xFF5A3732),
    gold = DarkGoldBright,
    goldDeep = Color(0xFFFFC947),
    goldContainer = Color(0xFF554020),
    lavender = DarkLavenderPrimary,
    lavenderDeep = Color(0xFFBDA3FF),
    lavenderContainer = DarkLavenderContainer,
    roseDeep = Color(0xFFC23D78),
    rosePetal = Color(0xFFFFA5C7),
    cardBorder = DarkUniverseBorder,
    isDark = true
)

val LocalRoseVerseColors = staticCompositionLocalOf { DarkExtraColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkRosePrimary,
    onPrimary = Color.White,
    primaryContainer = DarkRoseContainer,
    onPrimaryContainer = Color(0xFFFFE5F0),
    secondary = DarkLavenderPrimary,
    onSecondary = Color(0xFF1F1245),
    secondaryContainer = DarkLavenderContainer,
    onSecondaryContainer = Color(0xFFF2ECFF),
    tertiary = DarkMintAccent,
    onTertiary = Color(0xFF0A2E20),
    tertiaryContainer = Color(0xFF183D34),
    onTertiaryContainer = Color(0xFFD6FFEF),
    background = DarkUniverseBg,
    onBackground = DarkTextPrimary,
    surface = DarkUniverseSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkUniverseSurfaceHigh,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkUniverseBorder,
    outlineVariant = Color(0xFF3E325E),
    error = Color(0xFFFF6B8A),
    onError = Color.White,
    errorContainer = Color(0xFF56192A),
    onErrorContainer = Color(0xFFFFE3E8)
)

val RoseVerseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/**
 * RoseVerse is permanently locked to Dark Mode so the cosmic twilight aesthetic,
 * luminous outlines, VFX cutscenes, and bright light text/symbols stay consistently crisp.
 */
@Composable
fun RoseVerseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalRoseVerseColors provides DarkExtraColors) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            typography = AppTypography,
            shapes = RoseVerseShapes,
            content = content
        )
    }
}

object RoseVerseTokens {
    val extra: RoseVerseExtraColors
        @Composable get() = LocalRoseVerseColors.current
}
