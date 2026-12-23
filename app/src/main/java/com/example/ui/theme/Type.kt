package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * ROSEVERSE ULTRA-CUTE BUBBLE TYPOGRAPHY SYSTEM (Bigger & Easier to Read!)
 * - Display (DynaPuff): Bouncy bubbly rounded font for main headings, greetings, spotlight & big numbers.
 * - UI & Cards (Sniglet): Super-cute chunky bubble font for student names, buttons, achievements & nav labels.
 * - Celebration Accent (Bubblegum Sans): Adorable party-bubble font for Roj Rockstar, Birthday Cards & Games Arcade.
 * - Body & Reading (Comfortaa): Dreamy soft rounded easy-to-read body text for descriptions, notes & reports.
 * - Noto Sans Devanagari: Clean Hindi / Devanagari script polish.
 */

val FredokaFontFamily = FontFamily(
    Font(R.font.dynapuff, FontWeight.Normal),
    Font(R.font.dynapuff, FontWeight.Medium),
    Font(R.font.dynapuff, FontWeight.SemiBold),
    Font(R.font.dynapuff, FontWeight.Bold),
    Font(R.font.dynapuff, FontWeight.ExtraBold)
)

val BalooFontFamily = FontFamily(
    Font(R.font.sniglet, FontWeight.Normal),
    Font(R.font.sniglet, FontWeight.Medium),
    Font(R.font.sniglet, FontWeight.SemiBold),
    Font(R.font.sniglet, FontWeight.Bold),
    Font(R.font.sniglet, FontWeight.ExtraBold)
)

val BubblegumFontFamily = FontFamily(
    Font(R.font.bubblegum_sans, FontWeight.Normal),
    Font(R.font.bubblegum_sans, FontWeight.Medium),
    Font(R.font.bubblegum_sans, FontWeight.SemiBold),
    Font(R.font.bubblegum_sans, FontWeight.Bold)
)

val QuicksandFontFamily = FontFamily(
    Font(R.font.comfortaa, FontWeight.Normal),
    Font(R.font.comfortaa, FontWeight.Medium),
    Font(R.font.comfortaa, FontWeight.SemiBold),
    Font(R.font.comfortaa, FontWeight.Bold)
)

val DevanagariFontFamily = FontFamily(
    Font(R.font.noto_sans_devanagari, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari, FontWeight.Bold)
)

val PlayfairFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold)
)

/** Returns true when a string contains Hindi / Devanagari characters (U+0900..U+097F). */
fun String.hasDevanagari(): Boolean = any { it in '\u0900'..'\u097F' }

/** Picks the polished Devanagari font automatically when rendering Hindi text. */
fun TextStyle.withHindiSupport(text: String): TextStyle =
    if (text.hasDevanagari()) copy(fontFamily = DevanagariFontFamily) else this

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.3).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.2).sp
    ),
    displaySmall = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.1).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 23.sp,
        lineHeight = 29.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = BalooFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BalooFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = BalooFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.5.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.1.sp
    ),
    bodySmall = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.15.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BalooFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BalooFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = BalooFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.15.sp
    )
)
