package com.abby.app.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.abby.app.R

/** Editorial display serif — headlines only. Single weight; never bold it. */
val InstrumentSerif = FontFamily(
    Font(R.font.instrument_serif_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
)

private fun inter(weight: Int) = Font(
    R.font.inter_variable,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/** Interface sans (variable font). */
val Inter = FontFamily(inter(400), inter(500), inter(600), inter(700))

/**
 * Abby's type scale. Serif for voice (what Abby *says*), sans for interface
 * (what you *do*). All sizes in sp so they follow the system font scale.
 */
@Immutable
data class AbbyTypography(
    /** "Hello there," / "Hi, I'm Abby." */
    val display: TextStyle = TextStyle(fontFamily = InstrumentSerif, fontSize = 52.sp, lineHeight = 56.sp, letterSpacing = (-1).sp),
    /** Brand wordmark, screen titles. */
    val headline: TextStyle = TextStyle(fontFamily = InstrumentSerif, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.6).sp),
    /** Secondary serif line under a display headline. */
    val subhead: TextStyle = TextStyle(fontFamily = InstrumentSerif, fontSize = 27.sp, lineHeight = 33.sp, letterSpacing = (-0.3).sp),
    /** Card titles, list headers. */
    val title: TextStyle = TextStyle(fontFamily = InstrumentSerif, fontSize = 22.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp),
    val bodyLarge: TextStyle = TextStyle(fontFamily = Inter, fontSize = 17.sp, lineHeight = 24.sp, letterSpacing = (-0.2).sp),
    val body: TextStyle = TextStyle(fontFamily = Inter, fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = (-0.1).sp),
    val bodySmall: TextStyle = TextStyle(fontFamily = Inter, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = (-0.05).sp),
    val label: TextStyle = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp, letterSpacing = (-0.2).sp),
    val labelSmall: TextStyle = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
)
