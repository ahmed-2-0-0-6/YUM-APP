package com.yum.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/*
 * NOTE ON FONTS
 * -------------
 * YUM's brand fonts are "Cormorant Garamond" (headings) and "Inter" (body).
 * Drop the actual .ttf files into app/src/main/res/font/ named exactly:
 *   cormorant_garamond_regular.ttf / _medium / _semibold / _bold
 *   inter_regular.ttf / _medium / _semibold
 * (free download: fonts.google.com/specimen/Cormorant+Garamond and /Inter)
 * Until those files are added, this falls back to FontFamily.Serif / FontFamily.SansSerif,
 * which are close enough to ship and preview with, but swap them in for a pixel-exact match.
 */

private fun serifFallback(): FontFamily = FontFamily.Serif
private fun sansFallback(): FontFamily = FontFamily.SansSerif

val YumSerif: FontFamily = serifFallback()
val YumSans: FontFamily = sansFallback()

// Signature move: heavy tracking on uppercase micro-copy — do not skip it (§3)
val EyebrowStyle = TextStyle(
    fontFamily = YumSans,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    letterSpacing = 0.4.em,
)

val NavLinkStyle = TextStyle(
    fontFamily = YumSans,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    letterSpacing = 0.02.em,
)

val SectionLabelStyle = TextStyle(
    fontFamily = YumSans,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    letterSpacing = 0.05.em,
)

val AddToCartStripStyle = TextStyle(
    fontFamily = YumSans,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    letterSpacing = 0.1.em,
)

val YumTypography = Typography(
    displayLarge = TextStyle( // H1 hero
        fontFamily = YumSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 40.sp,
        lineHeight = 46.sp,
    ),
    headlineMedium = TextStyle( // H2 section ("Shop by Category", "All Products")
        fontFamily = YumSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 36.sp,
    ),
    titleLarge = TextStyle( // Category overlay / product page title
        fontFamily = YumSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
    ),
    bodyMedium = TextStyle( // body copy
        fontFamily = YumSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = YumMutedForeground,
    ),
    labelLarge = TextStyle( // buttons
        fontFamily = YumSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.02.em,
    ),
    titleMedium = TextStyle( // sale price
        fontFamily = YumSans,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = YumAccent,
    ),
)
