package world.xsupreme.pov.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import world.xsupreme.pov.R

val PixelFont = FontFamily(
    Font(R.font.pixelify_sans, FontWeight.Normal),
    Font(R.font.pixelify_sans, FontWeight.Medium),
    Font(R.font.pixelify_sans, FontWeight.Bold)
)

val LogoFont = FontFamily(
    Font(R.font.lilita_one, FontWeight.Normal),
    Font(R.font.lilita_one, FontWeight.Bold)
)

val BodyFont = FontFamily(
    Font(R.font.inter_variable, FontWeight.Normal),
    Font(R.font.inter_variable, FontWeight.Medium),
    Font(R.font.inter_variable, FontWeight.SemiBold),
    Font(R.font.inter_variable, FontWeight.Bold)
)

val DisplayFont = FontFamily(
    Font(R.font.gasoek_one, FontWeight.Normal)
)

val PressStartFont = FontFamily(
    Font(R.font.press_start_2p, FontWeight.Normal)
)

val PermanentMarkerFont = FontFamily(
    Font(R.font.permanent_marker, FontWeight.Normal)
)

val BungeeFont = FontFamily(
    Font(R.font.bungee, FontWeight.Normal)
)

val PlayfairFont = FontFamily(
    Font(R.font.playfair_display, FontWeight.Bold, FontStyle.Italic)
)

val CaveatFont = FontFamily(
    Font(R.font.caveat_bold, FontWeight.Bold)
)

enum class CardFontKind(val fontRes: Int, val composeFont: FontFamily) {
    PIXELIFY(R.font.pixelify_sans, PixelFont),
    LILITA(R.font.lilita_one, LogoFont),
    PRESS_START(R.font.press_start_2p, PressStartFont),
    MARKER(R.font.permanent_marker, PermanentMarkerFont),
    BUNGEE(R.font.bungee, BungeeFont),
    PLAYFAIR(R.font.playfair_display, PlayfairFont),
    CAVEAT(R.font.caveat_bold, CaveatFont),
    MONOSPACE(0, FontFamily.Monospace)
}

data class ReplyFontOption(
    val label: String,
    val fontKind: CardFontKind?,
    val fontFamily: FontFamily
)

val ReplyFontOptions = listOf(
    ReplyFontOption("Clean", null, BodyFont),
    ReplyFontOption("Pixel", CardFontKind.PIXELIFY, PixelFont),
    ReplyFontOption("Marker", CardFontKind.MARKER, PermanentMarkerFont),
    ReplyFontOption("Lilita", CardFontKind.LILITA, LogoFont),
    ReplyFontOption("Bungee", CardFontKind.BUNGEE, BungeeFont),
    ReplyFontOption("Playfair", CardFontKind.PLAYFAIR, PlayfairFont),
    ReplyFontOption("Caveat", CardFontKind.CAVEAT, CaveatFont),
    ReplyFontOption("Mono", CardFontKind.MONOSPACE, FontFamily.Monospace),
    ReplyFontOption("Retro", CardFontKind.PRESS_START, PressStartFont)
)

val PovTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = LogoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 84.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = PixelFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PixelFont,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PixelFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp
    )
)
