package world.xsupreme.pov.theme

import androidx.compose.ui.graphics.Color

enum class TextCaseMode {
    UPPER, LOWER, NONE
}

enum class CardStickerKind {
    HEART,
    PIXEL_HEART,
    SPARKLE,
    STAR,
    BOLT,
    SMILEY,
    SPIDER,
    DINO,
    PAW,
    SAKURA,
    SKULL,
    GHOST,
    CROWN,
    CODE,
    WARN,
    XMARK,
    BASEBALL,
    PLANET,
    CUBE,
    COFFEE,
    SWIRL,
    VAPOR_SUN,
    CRESCENT,
    SNOWFLAKE,
    MUSIC_NOTE,
    CLOUD,
    CACTUS,
    ALIEN,
    ENVELOPE,
    BARCODE,
    CIRCLE_OUTLINE,
    SUN_DISC
}

enum class StickerSide {
    LEFT, RIGHT
}

enum class CardPatternKind {
    NOISE,
    SKY_CLOUDS,
    GRADIENT_CLEAN,
    NEON_GRID,
    RULED_PAPER,
    POLKA_DOTS,
    STARFIELD,
    CHECKERBOARD,
    DIAG_STRIPES,
    SOFT_CLOUDS,
    RADIAL_GLOW,
    HALFTONE,
    CRT_SCANLINES,
    RIPPLES,
    CONIC_WHEEL,
    SPIDERWEB_CENTER_TOP,
    SPIDERWEB_CORNER_RIGHT,
    SPIDERWEB_CENTER,
    SUNBURST,
    MATRIX_RAIN,
    SPLIT_DIAG,
    JAPAN_SUN,
    COSMOS_MOON,
    GRASS_DIRT_BLOCK,
    COFFEE_FOAM,
    QUAD_BLOBS,
    HORIZ_RIBS,
    VINYL_GROOVES,
    BRICK_WALL,
    STAINED_GLASS,
    TRI_BOKEH,
    TERRACE_HILLS,
    MARBLE_VEINS
}

data class CardStyle(
    val id: String,
    val slug: String,
    val baseColors: List<Color>,
    val accentColor: Color = Color.Transparent,
    val secondaryAccent: Color = Color.Transparent,
    val pattern: CardPatternKind = CardPatternKind.GRADIENT_CLEAN,
    val textColor: Color,
    val fontKind: CardFontKind,
    val sticker: CardStickerKind? = null,
    val stickerColor: Color = Color.White,
    val stickerFillColor: Color? = null,
    val stickerSide: StickerSide = StickerSide.RIGHT,
    val stickerTopFraction: Float = 0.16f,
    val textCase: TextCaseMode = TextCaseMode.LOWER,
    val ambientColor: Color,
    val fontSizeSp: Float = 30f,
    val isBlocky: Boolean = false,
    val isGlowText: Boolean = false
)

val AllCardStyles: List<CardStyle> = listOf(
    // 0: Minecraft Grass Block (.mc blocky!)
    CardStyle(
        id = "MC_GRASS", slug = "PIX",
        baseColors = listOf(Color(0xFF8A5A35), Color(0xFF7A4C2B)),
        accentColor = Color(0xFF5FB83F),
        secondaryAccent = Color(0xFF3C7A2A),
        pattern = CardPatternKind.GRASS_DIRT_BLOCK,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.PRESS_START,
        sticker = CardStickerKind.CUBE,
        stickerColor = Color(0xFF6BC24A),
        stickerFillColor = Color(0xFF8A5A35),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF5FB83F),
        fontSizeSp = 21f,
        isBlocky = true
    ),
    // 1: Classic Pixel Lavender Paper
    CardStyle(
        id = "PUB", slug = "PUB",
        baseColors = listOf(Color(0xFFE4E6F6), Color(0xFFE4E6F6)),
        pattern = CardPatternKind.NOISE,
        textColor = Color(0xFF2A2CB0),
        fontKind = CardFontKind.PIXELIFY,
        sticker = CardStickerKind.HEART,
        stickerColor = Color(0xFF222222),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.17f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF8D91E0)
    ),
    // 2: Yellow Clouds + Pixel Heart
    CardStyle(
        id = "PIX", slug = "PIX",
        baseColors = listOf(Color(0xFFFFF67A), Color(0xFFFFF67A)),
        accentColor = Color(0xFFC9F3FF),
        pattern = CardPatternKind.SKY_CLOUDS,
        textColor = Color(0xFF111111),
        fontKind = CardFontKind.PIXELIFY,
        sticker = CardStickerKind.PIXEL_HEART,
        stickerColor = Color(0xFFFF6AA2),
        stickerFillColor = Color(0xFFFF6AA2),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.19f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFE8D95A)
    ),
    // 3: Hot Sunset
    CardStyle(
        id = "CRUSH", slug = "CRUSH",
        baseColors = listOf(Color(0xFFFF0F7B), Color(0xFFF89B29)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SPARKLE,
        stickerColor = Color(0xFFFFFFFF),
        stickerFillColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFFF3D6E)
    ),
    // 4: Synthwave Neon Grid
    CardStyle(
        id = "SYNTH", slug = "PUB",
        baseColors = listOf(Color(0xFF2A0A55), Color(0xFF0D0626)),
        accentColor = Color(0x307DF9FF),
        pattern = CardPatternKind.NEON_GRID,
        textColor = Color(0xFF7DF9FF),
        fontKind = CardFontKind.PRESS_START,
        sticker = CardStickerKind.BOLT,
        stickerColor = Color(0xFFFF4FD8),
        stickerFillColor = Color(0xFFFF4FD8),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF7B2CFF),
        fontSizeSp = 21f
    ),
    // 5: Ruled Notebook
    CardStyle(
        id = "NOTE", slug = "PUB",
        baseColors = listOf(Color(0xFFFFF8C9), Color(0xFFFFF8C9)),
        accentColor = Color(0x472850C8),
        pattern = CardPatternKind.RULED_PAPER,
        textColor = Color(0xFFD6246E),
        fontKind = CardFontKind.MARKER,
        sticker = CardStickerKind.STAR,
        stickerColor = Color(0xFFD6246E),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFE9D77A)
    ),
    // 6: Bubblegum Polka Dots
    CardStyle(
        id = "POLKA", slug = "CRUSH",
        baseColors = listOf(Color(0xFFFFDBE9), Color(0xFFFFDBE9)),
        accentColor = Color(0xFFFF8FBA),
        pattern = CardPatternKind.POLKA_DOTS,
        textColor = Color(0xFFB0124F),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.SMILEY,
        stickerColor = Color(0xFFB0124F),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF8FBA),
        fontSizeSp = 25f
    ),
    // 7: Midnight Starfield
    CardStyle(
        id = "CONF", slug = "CONF",
        baseColors = listOf(Color(0xFF1A1450), Color(0xFF06051A)),
        accentColor = Color(0xB3FFFFFF),
        pattern = CardPatternKind.STARFIELD,
        textColor = Color(0xFFEAF2FF),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.SPARKLE,
        stickerColor = Color(0xFFEAF2FF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.17f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFF4B3FD0)
    ),
    // 8: Mint Checkerboard
    CardStyle(
        id = "MINT", slug = "PUB",
        baseColors = listOf(Color(0xFFE9FFF5), Color(0xFFE9FFF5)),
        accentColor = Color(0xFFB8F2D8),
        pattern = CardPatternKind.CHECKERBOARD,
        textColor = Color(0xFF0A6B4F),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SMILEY,
        stickerColor = Color(0xFF0A6B4F),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF6FE0B4)
    ),
    // 9: Chalkboard Handwritten
    CardStyle(
        id = "CHALK", slug = "PUB",
        baseColors = listOf(Color(0xFF26282B), Color(0xFF0B0C0D)),
        pattern = CardPatternKind.NOISE,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.CAVEAT,
        sticker = CardStickerKind.BOLT,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF3A3F46),
        fontSizeSp = 38f
    ),
    // 10: Pastel Hologram
    CardStyle(
        id = "HOLO", slug = "PUB",
        baseColors = listOf(Color(0xFFF9C6FF), Color(0xFFC6E7FF), Color(0xFFD8FFD9), Color(0xFFFFF0C2), Color(0xFFFFC6E0)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFFE0189E),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.PIXEL_HEART,
        stickerColor = Color(0xFFFF3D8B),
        stickerFillColor = Color(0xFFFF3D8B),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFC6A8FF)
    ),
    // 11: Coral Diagonal Stripes
    CardStyle(
        id = "CORAL", slug = "ROAST",
        baseColors = listOf(Color(0xFFFF8A5C), Color(0xFFFF8A5C)),
        accentColor = Color(0xFFFFA67F),
        pattern = CardPatternKind.DIAG_STRIPES,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.STAR,
        stickerColor = Color(0xFFFFFFFF),
        stickerFillColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF8A5C),
        fontSizeSp = 25f
    ),
    // 12: Royal Blueprint Grid
    CardStyle(
        id = "BLUEPRINT", slug = "PUB",
        baseColors = listOf(Color(0xFF1B4FD8), Color(0xFF1B4FD8)),
        accentColor = Color(0x33FFFFFF),
        pattern = CardPatternKind.NEON_GRID,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.PIXELIFY,
        sticker = CardStickerKind.PIXEL_HEART,
        stickerColor = Color(0xFFFFD23F),
        stickerFillColor = Color(0xFFFFD23F),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.17f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF1B4FD8)
    ),
    // 13: Dreamy Pastel Blobs
    CardStyle(
        id = "DREAM", slug = "CRUSH",
        baseColors = listOf(Color(0xFFFFF6FB), Color(0xFFFFF6FB)),
        accentColor = Color(0xFFFFD1E8),
        secondaryAccent = Color(0xFFCFE3FF),
        pattern = CardPatternKind.SOFT_CLOUDS,
        textColor = Color(0xFF6A3BB0),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.HEART,
        stickerColor = Color(0xFFFF5FA2),
        stickerFillColor = Color(0xFFFF9CC6),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFFFFB3D9)
    ),
    // 14: Cyber Clash Glow
    CardStyle(
        id = "CYBER", slug = "ROAST",
        baseColors = listOf(Color(0xFF2B0A3D), Color(0xFF2B0A3D)),
        accentColor = Color(0xAAFFD23F),
        secondaryAccent = Color(0xAAFF2E63),
        pattern = CardPatternKind.RADIAL_GLOW,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.BOLT,
        stickerColor = Color(0xFFFFD23F),
        stickerFillColor = Color(0xFFFFD23F),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF2E63),
        fontSizeSp = 25f
    ),
    // 15: Northern Aurora
    CardStyle(
        id = "AURORA", slug = "CONF",
        baseColors = listOf(Color(0xFF0F2027), Color(0xFF2C5364), Color(0xFF2BD2A6), Color(0xFF9B5CFF)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SPARKLE,
        stickerColor = Color(0xFFFFFFFF),
        stickerFillColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF2BD2A6)
    ),
    // 16: Pop Art Halftone
    CardStyle(
        id = "POP", slug = "ROAST",
        baseColors = listOf(Color(0xFFFFE45E), Color(0xFFFFE45E)),
        accentColor = Color(0x59FF3C5A),
        pattern = CardPatternKind.HALFTONE,
        textColor = Color(0xFF111111),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.STAR,
        stickerColor = Color(0xFFE0213F),
        stickerFillColor = Color(0xFFFF4D6A),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFFE45E),
        fontSizeSp = 25f
    ),
    // 17: Retro CRT Terminal
    CardStyle(
        id = "CRT", slug = "PIX",
        baseColors = listOf(Color(0xFF04120A), Color(0xFF04120A)),
        accentColor = Color(0x1800FF78),
        pattern = CardPatternKind.CRT_SCANLINES,
        textColor = Color(0xFF3DFF8A),
        fontKind = CardFontKind.PRESS_START,
        sticker = CardStickerKind.SMILEY,
        stickerColor = Color(0xFF3DFF8A),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF0A8F4A),
        fontSizeSp = 21f
    ),
    // 18: Vintage Cream Editorial
    CardStyle(
        id = "VINTAGE", slug = "CONF",
        baseColors = listOf(Color(0xFFEFE8D6), Color(0xFFEFE8D6)),
        pattern = CardPatternKind.NOISE,
        textColor = Color(0xFF111111),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.STAR,
        stickerColor = Color(0xFF111111),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFFD8CDAE)
    ),
    // 19: Ocean Ripple Rings
    CardStyle(
        id = "RIPPLE", slug = "PUB",
        baseColors = listOf(Color(0xFF1B9CF2), Color(0xFF1B9CF2)),
        accentColor = Color(0xFF0F7AD1),
        pattern = CardPatternKind.RIPPLES,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SMILEY,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF1B9CF2)
    ),
    // 20: Neon Velvet Pink
    CardStyle(
        id = "VELVET", slug = "CRUSH",
        baseColors = listOf(Color(0xFF12001F), Color(0xFF12001F)),
        accentColor = Color(0xA6FF2FB3),
        pattern = CardPatternKind.RADIAL_GLOW,
        textColor = Color(0xFFFFD1F1),
        fontKind = CardFontKind.PIXELIFY,
        sticker = CardStickerKind.HEART,
        stickerColor = Color(0xFFFF2FB3),
        stickerFillColor = Color(0xFFFF2FB3),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF2FB3)
    ),
    // 21: Deep Forest Editorial
    CardStyle(
        id = "FOREST", slug = "CONF",
        baseColors = listOf(Color(0xFF1F3B2C), Color(0xFF0B1A12)),
        pattern = CardPatternKind.NOISE,
        textColor = Color(0xFFD9F7C4),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.SPARKLE,
        stickerColor = Color(0xFFD9F7C4),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.17f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFF2F6B48)
    ),
    // 22: Metallic Gold Foil
    CardStyle(
        id = "GOLD", slug = "PUB",
        baseColors = listOf(Color(0xFFF6E27A), Color(0xFFD9A21B), Color(0xFFFFF0A8), Color(0xFFC58A0A)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFF3A2400),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.STAR,
        stickerColor = Color(0xFF3A2400),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFFD9A21B)
    ),
    // 23: Crimson Checker Grid
    CardStyle(
        id = "CRIMSON", slug = "ROAST",
        baseColors = listOf(Color(0xFFD92B3A), Color(0xFFD92B3A)),
        accentColor = Color(0x33000000),
        pattern = CardPatternKind.NEON_GRID,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.BOLT,
        stickerColor = Color(0xFFFFFFFF),
        stickerFillColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFD92B3A),
        fontSizeSp = 25f
    ),
    // 24: School Graph Paper
    CardStyle(
        id = "GRAPH", slug = "PUB",
        baseColors = listOf(Color(0xFFF7FBFF), Color(0xFFF7FBFF)),
        accentColor = Color(0x403C5AC8),
        pattern = CardPatternKind.NEON_GRID,
        textColor = Color(0xFF1A3FB0),
        fontKind = CardFontKind.MARKER,
        sticker = CardStickerKind.HEART,
        stickerColor = Color(0xFF1A3FB0),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF9DB6FF)
    ),
    // 25: Twilight Moon + Stars
    CardStyle(
        id = "MOON", slug = "CONF",
        baseColors = listOf(Color(0xFF10002B), Color(0xFF3C096C)),
        accentColor = Color(0xFFFFB3F5),
        secondaryAccent = Color(0xCCFFFFFF),
        pattern = CardPatternKind.COSMOS_MOON,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.PIXELIFY,
        sticker = CardStickerKind.SPARKLE,
        stickerColor = Color(0xFFFFB3F5),
        stickerFillColor = Color(0xFFFFB3F5),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF7B2CBF)
    ),
    // 26: Peach Sorbet Glow
    CardStyle(
        id = "PEACH", slug = "CRUSH",
        baseColors = listOf(Color(0xFFFECFEF), Color(0xFFFECFEF)),
        accentColor = Color(0xFFFFE3B3),
        secondaryAccent = Color(0xFFFF9A9E),
        pattern = CardPatternKind.SOFT_CLOUDS,
        textColor = Color(0xFF7A1F4A),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SMILEY,
        stickerColor = Color(0xFF7A1F4A),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFFF9A9E)
    ),
    // 27: Pure Stark White
    CardStyle(
        id = "STARK", slug = "PUB",
        baseColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFF000000),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.BOLT,
        stickerColor = Color(0xFF000000),
        stickerFillColor = Color(0xFF000000),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFFFFFF),
        fontSizeSp = 25f
    ),
    // 28: Cyan / Red Split
    CardStyle(
        id = "SPLIT", slug = "PUB",
        baseColors = listOf(Color(0xFF12C2E9), Color(0xFFF64F59)),
        pattern = CardPatternKind.SPLIT_DIAG,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.STAR,
        stickerColor = Color(0xFFFFFFFF),
        stickerFillColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFF64F59)
    ),
    // 29: Rainbow Conic Swirl
    CardStyle(
        id = "PRISM", slug = "PUB",
        baseColors = listOf(Color(0xFFFF9A9E), Color(0xFFFAD0C4), Color(0xFFA1C4FD), Color(0xFFC2FFD8)),
        pattern = CardPatternKind.CONIC_WHEEL,
        textColor = Color(0xFF2A1A5E),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SPARKLE,
        stickerColor = Color(0xFF2A1A5E),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFA1C4FD)
    ),
    // 30: Spider-Man Red/Blue Web
    CardStyle(
        id = "SPIDEY", slug = "PUB",
        baseColors = listOf(Color(0xFFE01B2F), Color(0xFF8F0F1F), Color(0xFF1A2A78)),
        accentColor = Color(0x66000000),
        pattern = CardPatternKind.SPIDERWEB_CENTER_TOP,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.SPIDER,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.0f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFE01B2F),
        fontSizeSp = 25f
    ),
    // 31: Spider-Noir Crimson Web
    CardStyle(
        id = "NOIR_WEB", slug = "CONF",
        baseColors = listOf(Color(0xFF05060F), Color(0xFF05060F)),
        accentColor = Color(0x80FF283C),
        pattern = CardPatternKind.SPIDERWEB_CORNER_RIGHT,
        textColor = Color(0xFFFF3045),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.SPIDER,
        stickerColor = Color(0xFFFF3045),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.0f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF8A0F1C),
        fontSizeSp = 25f
    ),
    // 32: Spider-Verse Split Web
    CardStyle(
        id = "VERSE_WEB", slug = "PUB",
        baseColors = listOf(Color(0xFFE01B2F), Color(0xFF1A3CC8)),
        accentColor = Color(0x47000000),
        pattern = CardPatternKind.SPIDERWEB_CENTER,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.SPIDER,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.0f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF1A3CC8),
        fontSizeSp = 25f
    ),
    // 33: Sakura Radial Burst
    CardStyle(
        id = "SAKURA", slug = "CRUSH",
        baseColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFD6EA)),
        accentColor = Color(0x24000000),
        pattern = CardPatternKind.SUNBURST,
        textColor = Color(0xFFE0227A),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.SAKURA,
        stickerColor = Color(0xFFFF7EB6),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF7EB6),
        fontSizeSp = 25f
    ),
    // 34: Cotton Candy Sky
    CardStyle(
        id = "COTTON", slug = "PUB",
        baseColors = listOf(Color(0xFFA5D8FF), Color(0xFFFFD6F5)),
        accentColor = Color(0xFFFFFFFF),
        pattern = CardPatternKind.SKY_CLOUDS,
        textColor = Color(0xFF5A4BD1),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SPARKLE,
        stickerColor = Color(0xFFFFFFFF),
        stickerFillColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFA5D8FF)
    ),
    // 35: Golden Sunburst Rays
    CardStyle(
        id = "SUNBURST", slug = "ROAST",
        baseColors = listOf(Color(0xFFFFB300), Color(0xFFFFB300)),
        accentColor = Color(0xFFFF6A00),
        pattern = CardPatternKind.SUNBURST,
        textColor = Color(0xFF2A0A00),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.BOLT,
        stickerColor = Color(0xFFFFFFFF),
        stickerFillColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF6A00),
        fontSizeSp = 25f
    ),
    // 36: Matrix Code Rain
    CardStyle(
        id = "MATRIX", slug = "PIX",
        baseColors = listOf(Color(0xFF000000), Color(0xFF001A08)),
        accentColor = Color(0x1E00FF64),
        pattern = CardPatternKind.MATRIX_RAIN,
        textColor = Color(0xFF00FF6A),
        fontKind = CardFontKind.PRESS_START,
        sticker = CardStickerKind.CODE,
        stickerColor = Color(0xFF00FF6A),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF00A844),
        fontSizeSp = 21f
    ),
    // 37: Red Alert Warning
    CardStyle(
        id = "ALERT", slug = "ROAST",
        baseColors = listOf(Color(0xFF0A0204), Color(0xFF0A0204)),
        accentColor = Color(0x66FF2828),
        pattern = CardPatternKind.CRT_SCANLINES,
        textColor = Color(0xFFFF3B3B),
        fontKind = CardFontKind.PRESS_START,
        sticker = CardStickerKind.WARN,
        stickerColor = Color(0xFFFF3B3B),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFB00020),
        fontSizeSp = 21f
    ),
    // 38: Cyber Navy Code
    CardStyle(
        id = "DEV", slug = "PIX",
        baseColors = listOf(Color(0xFF0A0F2C), Color(0xFF0A0F2C)),
        accentColor = Color(0xFF101A4A),
        pattern = CardPatternKind.CRT_SCANLINES,
        textColor = Color(0xFF00F0FF),
        fontKind = CardFontKind.PIXELIFY,
        sticker = CardStickerKind.CODE,
        stickerColor = Color(0xFFFF2FB3),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF2A3AD0)
    ),
    // 39: Toxic King Crown
    CardStyle(
        id = "KING", slug = "ROAST",
        baseColors = listOf(Color(0xFF1A0B2E), Color(0xFF05020A)),
        accentColor = Color(0x5978FF3C),
        pattern = CardPatternKind.RADIAL_GLOW,
        textColor = Color(0xFFB6FF4A),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.CROWN,
        stickerColor = Color(0xFFB6FF4A),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF4B8A10),
        fontSizeSp = 25f
    ),
    // 40: Gothic Skull Grunge
    CardStyle(
        id = "SKULL_DARK", slug = "ROAST",
        baseColors = listOf(Color(0xFF1B1B1B), Color(0xFF000000)),
        pattern = CardPatternKind.NOISE,
        textColor = Color(0xFFFF2B2B),
        fontKind = CardFontKind.MARKER,
        sticker = CardStickerKind.SKULL,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF5A0000)
    ),
    // 41: Acid Slime Skulls
    CardStyle(
        id = "ACID", slug = "ROAST",
        baseColors = listOf(Color(0xFF0F1A0A), Color(0xFF0F1A0A)),
        accentColor = Color(0x8096FF00),
        pattern = CardPatternKind.HALFTONE,
        textColor = Color(0xFFA6FF00),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.SKULL,
        stickerColor = Color(0xFFA6FF00),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF5A9A00),
        fontSizeSp = 25f
    ),
    // 42: Jungle Dino
    CardStyle(
        id = "JUNGLE", slug = "PUB",
        baseColors = listOf(Color(0xFF2E7D32), Color(0xFF14532D)),
        accentColor = Color(0x665FB85A),
        pattern = CardPatternKind.RADIAL_GLOW,
        textColor = Color(0xFFF7FFD6),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.DINO,
        stickerColor = Color(0xFFF7FFD6),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.12f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF2E7D32),
        fontSizeSp = 25f
    ),
    // 43: Safari Paw Print
    CardStyle(
        id = "SAFARI", slug = "PUB",
        baseColors = listOf(Color(0xFFE8D5A6), Color(0xFFC9AD72)),
        pattern = CardPatternKind.NOISE,
        textColor = Color(0xFF4A3512),
        fontKind = CardFontKind.MARKER,
        sticker = CardStickerKind.PAW,
        stickerColor = Color(0xFF4A3512),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFC9AD72)
    ),
    // 44: Lava Volcano Dino
    CardStyle(
        id = "VOLCANO", slug = "ROAST",
        baseColors = listOf(Color(0xFF2B0F0A), Color(0xFF7A1C0A), Color(0xFFFF6A00)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFFFFE6C2),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.DINO,
        stickerColor = Color(0xFFFFE6C2),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.12f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF6A00),
        fontSizeSp = 25f
    ),
    // 45: Frog Meadow Dots
    CardStyle(
        id = "FROG", slug = "PUB",
        baseColors = listOf(Color(0xFFD7F5D2), Color(0xFFD7F5D2)),
        accentColor = Color(0xFF2E9E57),
        pattern = CardPatternKind.POLKA_DOTS,
        textColor = Color(0xFF1D5C35),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.PAW,
        stickerColor = Color(0xFF1D5C35),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF7BD88F)
    ),
    // 46: Tokyo Rising Sun
    CardStyle(
        id = "TOKYO", slug = "PUB",
        baseColors = listOf(Color(0xFFF3EAD8), Color(0xFFF3EAD8)),
        accentColor = Color(0xFFD92B3A),
        pattern = CardPatternKind.JAPAN_SUN,
        textColor = Color(0xFF111111),
        fontKind = CardFontKind.MARKER,
        sticker = CardStickerKind.SAKURA,
        stickerColor = Color(0xFFD92B3A),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.68f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFD92B3A)
    ),
    // 47: Pirate Treasure Map
    CardStyle(
        id = "TREASURE", slug = "CONF",
        baseColors = listOf(Color(0xFFEAD9A8), Color(0xFFD2B97C)),
        pattern = CardPatternKind.NOISE,
        textColor = Color(0xFF5A2D0C),
        fontKind = CardFontKind.MARKER,
        sticker = CardStickerKind.XMARK,
        stickerColor = Color(0xFFC0281A),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFD2B97C)
    ),
    // 48: Cyber Arcade Grid
    CardStyle(
        id = "ARCADE", slug = "PIX",
        baseColors = listOf(Color(0xFF0B1B2B), Color(0xFF0B1B2B)),
        accentColor = Color(0x3300C8FF),
        pattern = CardPatternKind.NEON_GRID,
        textColor = Color(0xFFFFB703),
        fontKind = CardFontKind.PRESS_START,
        sticker = CardStickerKind.BOLT,
        stickerColor = Color(0xFF00C8FF),
        stickerFillColor = Color(0xFF00C8FF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF0B5A8A),
        fontSizeSp = 21f
    ),
    // 49: Turbo Racing Stripes
    CardStyle(
        id = "RACING", slug = "ROAST",
        baseColors = listOf(Color(0xFF111111), Color(0xFF111111)),
        accentColor = Color(0xFFE10600),
        pattern = CardPatternKind.DIAG_STRIPES,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.BOLT,
        stickerColor = Color(0xFFFFD400),
        stickerFillColor = Color(0xFFFFD400),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFE10600),
        fontSizeSp = 25f
    ),
    // 50: Spooky Halloween Ghost
    CardStyle(
        id = "SPOOKY", slug = "CONF",
        baseColors = listOf(Color(0xFF140A1F), Color(0xFF140A1F)),
        accentColor = Color(0xAAFF7A00),
        pattern = CardPatternKind.RADIAL_GLOW,
        textColor = Color(0xFFFFB347),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.GHOST,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF7A00),
        fontSizeSp = 25f
    ),
    // 51: Turf Baseball Field
    CardStyle(
        id = "BASEBALL", slug = "PUB",
        baseColors = listOf(Color(0xFF2E8B3D), Color(0xFF2E8B3D)),
        accentColor = Color(0xFF34A047),
        pattern = CardPatternKind.MATRIX_RAIN,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.BASEBALL,
        stickerColor = Color(0xFFD62828),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF2E8B3D),
        fontSizeSp = 25f
    ),
    // 52: Cosmic Orbit Planet
    CardStyle(
        id = "COSMOS", slug = "CONF",
        baseColors = listOf(Color(0xFF0B1030), Color(0xFF0B1030)),
        accentColor = Color(0xFFFFB86B),
        secondaryAccent = Color(0xCCFFFFFF),
        pattern = CardPatternKind.COSMOS_MOON,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.PIXELIFY,
        sticker = CardStickerKind.PLANET,
        stickerColor = Color(0xFFFFB86B),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF2A3A9A)
    ),
    // 53: Espresso Coffee Mug
    CardStyle(
        id = "COFFEE", slug = "CONF",
        baseColors = listOf(Color(0xFF7A4A2B), Color(0xFF3D2314)),
        accentColor = Color(0xFFF3D9B1),
        pattern = CardPatternKind.COFFEE_FOAM,
        textColor = Color(0xFFFFE9C7),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.COFFEE,
        stickerColor = Color(0xFFFFE9C7),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFF7A4A2B)
    ),
    // 54: Quad Color Pop Splashes
    CardStyle(
        id = "SPLASH", slug = "PUB",
        baseColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
        pattern = CardPatternKind.QUAD_BLOBS,
        textColor = Color(0xFF111111),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.SPARKLE,
        stickerColor = Color(0xFFFF2E93),
        stickerFillColor = Color(0xFFFF2E93),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.12f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFFF2E93),
        fontSizeSp = 25f
    ),
    // 55: Golden Honey Polka
    CardStyle(
        id = "HONEY", slug = "PUB",
        baseColors = listOf(Color(0xFFFDE68A), Color(0xFFFDE68A)),
        accentColor = Color(0xFFB45309),
        pattern = CardPatternKind.HALFTONE,
        textColor = Color(0xFF7C2D12),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.SWIRL,
        stickerColor = Color(0xFF7C2D12),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.15f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFFF4C95D)
    ),
    // 56: Vaporwave Retro Sun
    CardStyle(
        id = "VAPOR", slug = "CONF",
        baseColors = listOf(Color(0xFFFF71CE), Color(0xFFB967FF), Color(0xFF01CDFE)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.PIXELIFY,
        sticker = CardStickerKind.VAPOR_SUN,
        stickerColor = Color(0xFFFFFB96),
        stickerFillColor = Color(0xFFB967FF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFB967FF)
    ),
    // 57: Noir Ribbed Crescent
    CardStyle(
        id = "NOIR_MOON", slug = "CONF",
        baseColors = listOf(Color(0xFF0D0D0D), Color(0xFF0D0D0D)),
        accentColor = Color(0x14FFFFFF),
        pattern = CardPatternKind.HORIZ_RIBS,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.CRESCENT,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFF444444)
    ),
    // 58: Frost Snowflake
    CardStyle(
        id = "FROST", slug = "PUB",
        baseColors = listOf(Color(0xFFCDEEFF), Color(0xFF7FC8FF)),
        accentColor = Color(0x99FFFFFF),
        pattern = CardPatternKind.RADIAL_GLOW,
        textColor = Color(0xFF0B3A66),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SNOWFLAKE,
        stickerColor = Color(0xFF0B3A66),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF7FC8FF)
    ),
    // 59: Vinyl Record Music
    CardStyle(
        id = "VINYL", slug = "CONF",
        baseColors = listOf(Color(0xFF000000), Color(0xFF000000)),
        accentColor = Color(0xFF1E1E1E),
        pattern = CardPatternKind.VINYL_GROOVES,
        textColor = Color(0xFFFF4D6D),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.MUSIC_NOTE,
        stickerColor = Color(0xFFFF4D6D),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF6A1B2B)
    ),
    // 60: Indigo Arcade Checker
    CardStyle(
        id = "INDIGO_CHK", slug = "PIX",
        baseColors = listOf(Color(0xFF2D2D8F), Color(0xFF2D2D8F)),
        accentColor = Color(0xFF3A3AB5),
        pattern = CardPatternKind.CHECKERBOARD,
        textColor = Color(0xFFFFE600),
        fontKind = CardFontKind.PRESS_START,
        sticker = CardStickerKind.PIXEL_HEART,
        stickerColor = Color(0xFFFF3D6E),
        stickerFillColor = Color(0xFFFF3D6E),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF3A3AB5),
        fontSizeSp = 21f
    ),
    // 61: Terracotta Brick Wall
    CardStyle(
        id = "BRICK", slug = "ROAST",
        baseColors = listOf(Color(0xFFB4492F), Color(0xFFB4492F)),
        accentColor = Color(0x55000000),
        pattern = CardPatternKind.BRICK_WALL,
        textColor = Color(0xFFFFE14D),
        fontKind = CardFontKind.MARKER,
        sticker = CardStickerKind.STAR,
        stickerColor = Color(0xFFFFE14D),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFB4492F)
    ),
    // 62: Bubblegum Fluffy Clouds
    CardStyle(
        id = "PINK_CLOUD", slug = "CRUSH",
        baseColors = listOf(Color(0xFFFF9ED2), Color(0xFFFF9ED2)),
        accentColor = Color(0xFFFFFFFF),
        pattern = CardPatternKind.SKY_CLOUDS,
        textColor = Color(0xFF7A1250),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.CLOUD,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFFF9ED2)
    ),
    // 63: Desert Sunset Cactus
    CardStyle(
        id = "DESERT", slug = "PUB",
        baseColors = listOf(Color(0xFFF9A03F), Color(0xFFD1495B), Color(0xFF3D1C3A)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.CACTUS,
        stickerColor = Color(0xFF2E1530),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.12f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFD1495B),
        fontSizeSp = 25f
    ),
    // 64: Alien Invader Purple
    CardStyle(
        id = "ALIEN", slug = "PIX",
        baseColors = listOf(Color(0xFF2A0F5A), Color(0xFF2A0F5A)),
        accentColor = Color(0x88B8FF5A),
        pattern = CardPatternKind.HALFTONE,
        textColor = Color(0xFFB8FF5A),
        fontKind = CardFontKind.BUNGEE,
        sticker = CardStickerKind.ALIEN,
        stickerColor = Color(0xFFB8FF5A),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.13f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF5A2DA0),
        fontSizeSp = 25f
    ),
    // 65: Blush Love Letter
    CardStyle(
        id = "LETTER", slug = "CRUSH",
        baseColors = listOf(Color(0xFFFFE0E6), Color(0xFFFFC2D1)),
        pattern = CardPatternKind.GRADIENT_CLEAN,
        textColor = Color(0xFFC9184A),
        fontKind = CardFontKind.CAVEAT,
        sticker = CardStickerKind.ENVELOPE,
        stickerColor = Color(0xFFC9184A),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFFFB3C6),
        fontSizeSp = 38f
    ),
    // 66: Olive Sage Chalkboard
    CardStyle(
        id = "SAGE", slug = "CONF",
        baseColors = listOf(Color(0xFF2F4F3F), Color(0xFF233B2F)),
        pattern = CardPatternKind.NOISE,
        textColor = Color(0xFFF5F5DC),
        fontKind = CardFontKind.CAVEAT,
        sticker = CardStickerKind.STAR,
        stickerColor = Color(0xFFF5F5DC),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF3C6A52),
        fontSizeSp = 38f
    ),
    // 67: Stained Glass Mosaic
    CardStyle(
        id = "STAINED", slug = "PUB",
        baseColors = listOf(Color(0xFFE63946), Color(0xFFF4A261), Color(0xFF2A9D8F), Color(0xFF457B9D), Color(0xFF9B5DE5)),
        accentColor = Color(0x8C000000),
        pattern = CardPatternKind.STAINED_GLASS,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.BUNGEE,
        sticker = null,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFF9B5DE5),
        fontSizeSp = 25f
    ),
    // 68: Typewriter Receipt Barcode
    CardStyle(
        id = "RECEIPT", slug = "PUB",
        baseColors = listOf(Color(0xFFFFFEF7), Color(0xFFFFFEF7)),
        accentColor = Color(0x14000000),
        pattern = CardPatternKind.RULED_PAPER,
        textColor = Color(0xFF222222),
        fontKind = CardFontKind.MONOSPACE,
        sticker = CardStickerKind.BARCODE,
        stickerColor = Color(0xFF222222),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.UPPER,
        ambientColor = Color(0xFFE8E4D0),
        fontSizeSp = 23f
    ),
    // 69: Tri-Color Bokeh Night
    CardStyle(
        id = "BOKEH", slug = "CONF",
        baseColors = listOf(Color(0xFF0E0E1A), Color(0xFF0E0E1A)),
        pattern = CardPatternKind.TRI_BOKEH,
        textColor = Color(0xFFFFFFFF),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.CIRCLE_OUTLINE,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.16f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF4DA3FF)
    ),
    // 70: Neon Glow Brick Blocky (.mc + .gl!)
    CardStyle(
        id = "NEON_GLOW", slug = "ROAST",
        baseColors = listOf(Color(0xFF0A0A12), Color(0xFF0A0A12)),
        accentColor = Color(0x0DFFFFFF),
        pattern = CardPatternKind.BRICK_WALL,
        textColor = Color(0xFFFF4DF0),
        fontKind = CardFontKind.MARKER,
        sticker = null,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFF7A1A72),
        isBlocky = true,
        isGlowText = true
    ),
    // 71: Layered Sunset Hills
    CardStyle(
        id = "HILLS", slug = "PUB",
        baseColors = listOf(Color(0xFFE9C46A), Color(0xFFF4A261)),
        accentColor = Color(0xFF264653),
        secondaryAccent = Color(0xFF2A9D8F),
        pattern = CardPatternKind.TERRACE_HILLS,
        textColor = Color(0xFF264653),
        fontKind = CardFontKind.LILITA,
        sticker = CardStickerKind.SUN_DISC,
        stickerColor = Color(0xFFFFFFFF),
        stickerSide = StickerSide.LEFT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.LOWER,
        ambientColor = Color(0xFFF4A261)
    ),
    // 72: Luxury Marble Crown
    CardStyle(
        id = "MARBLE", slug = "PUB",
        baseColors = listOf(Color(0xFFE8E8EC), Color(0xFFE8E8EC)),
        accentColor = Color(0x10000000),
        pattern = CardPatternKind.MARBLE_VEINS,
        textColor = Color(0xFF222222),
        fontKind = CardFontKind.PLAYFAIR,
        sticker = CardStickerKind.CROWN,
        stickerColor = Color(0xFFC9A227),
        stickerSide = StickerSide.RIGHT, stickerTopFraction = 0.14f,
        textCase = TextCaseMode.NONE,
        ambientColor = Color(0xFFCFCFD6)
    )
)

fun CardStyle.formatPrompt(raw: String): String = when (textCase) {
    TextCaseMode.UPPER -> raw.uppercase()
    TextCaseMode.LOWER -> raw.lowercase()
    TextCaseMode.NONE -> raw
}
