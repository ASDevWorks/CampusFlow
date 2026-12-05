package com.campusmate.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campusmate.app.R

data class CmColors(
    val bg: Color, val surface: Color, val primary: Color, val primaryDark: Color,
    val ink: Color, val muted: Color, val faint: Color,
    val border: Color, val fieldBorder: Color,
    val chipBg: Color, val chipGray: Color, val chipGrayText: Color,
    val green: Color, val greenBg: Color,
    val red: Color, val redBg: Color,
    val amber: Color, val amberBg: Color,
    val pink: Color, val pinkBg: Color,
    val gradA: Color, val gradB: Color,
    val fab: Color, val ringTrack: Color,
    val barLight: Color, val targetLine: Color,
    val scrim: Color
)

val LightCm = CmColors(
    bg = Color(0xFFF6F4FF), surface = Color(0xFFFFFFFF),
    primary = Color(0xFF6D4AFF), primaryDark = Color(0xFF5B3FE9),
    ink = Color(0xFF1E1B4A), muted = Color(0xFF595573), faint = Color(0xFF827EA2),
    border = Color(0xFFE4E1F2), fieldBorder = Color(0xFFC9C5DE),
    chipBg = Color(0xFFECE9FB), chipGray = Color(0xFFECEBF3), chipGrayText = Color(0xFF7A7892),
    green = Color(0xFF12805D), greenBg = Color(0xFFDDF2E5),
    red = Color(0xFFD92D1F), redBg = Color(0xFFFBDDE0),
    amber = Color(0xFFB26A1B), amberBg = Color(0xFFFCEBD4),
    pink = Color(0xFFE0568B), pinkBg = Color(0xFFFBE3EF),
    gradA = Color(0xFFEFE7FE), gradB = Color(0xFFFDE7F3),
    fab = Color(0xFF1E1B4A), ringTrack = Color(0xFFE9E6F5),
    barLight = Color(0xFFCFC1FE), targetLine = Color(0xFFE35D6A),
    scrim = Color(0x6614121F)
)

val DarkCm = CmColors(
    bg = Color(0xFF14121F), surface = Color(0xFF1E1B2E),
    primary = Color(0xFF8B76FF), primaryDark = Color(0xFFA794FF),
    ink = Color(0xFFECEAF6), muted = Color(0xFFA6A1C0), faint = Color(0xFF7E799A),
    border = Color(0xFF322E48), fieldBorder = Color(0xFF4A4566),
    chipBg = Color(0xFF2A2640), chipGray = Color(0xFF2A2740), chipGrayText = Color(0xFF9B97B5),
    green = Color(0xFF2FBF8F), greenBg = Color(0xFF123B2E),
    red = Color(0xFFFF6B5E), redBg = Color(0xFF4A1F1C),
    amber = Color(0xFFF0B25C), amberBg = Color(0xFF453014),
    pink = Color(0xFFF07BAC), pinkBg = Color(0xFF442033),
    gradA = Color(0xFF241F3A), gradB = Color(0xFF3A2438),
    fab = Color(0xFF8B76FF), ringTrack = Color(0xFF2A2640),
    barLight = Color(0xFF4A4370), targetLine = Color(0xFFFF7A88),
    scrim = Color(0xB3000000)
)

val LocalCm = staticCompositionLocalOf { LightCm }
val cm: CmColors @Composable get() = LocalCm.current

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

object CmType {
    val h1 = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp)
    val h2 = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp)
    val h3 = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp)
    val title = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp)
    val body = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp)
    val bodyMed = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp)
    val label = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp)
    val small = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp)
    val chip = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp)
    val tiny = TextStyle(fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 10.sp, lineHeight = 13.sp, letterSpacing = 0.8.sp)
}

val CardShape = RoundedCornerShape(20.dp)
val FieldShape = RoundedCornerShape(12.dp)
val PillShape = RoundedCornerShape(50)

@Composable
fun CampusMateTheme(dark: Boolean, content: @Composable () -> Unit) {
    val c = if (dark) DarkCm else LightCm
    val scheme = if (dark) darkColorScheme(
        primary = c.primary, onPrimary = Color.White, background = c.bg,
        surface = c.surface, onSurface = c.ink, onBackground = c.ink,
        outline = c.fieldBorder, surfaceVariant = c.chipBg, onSurfaceVariant = c.muted
    ) else lightColorScheme(
        primary = c.primary, onPrimary = Color.White, background = c.bg,
        surface = c.surface, onSurface = c.ink, onBackground = c.ink,
        outline = c.fieldBorder, surfaceVariant = c.chipBg, onSurfaceVariant = c.muted
    )
    CompositionLocalProvider(LocalCm provides c) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography(bodyMedium = CmType.body, titleMedium = CmType.title, labelMedium = CmType.label),
            content = content
        )
    }
}