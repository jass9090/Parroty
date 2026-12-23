package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand Core
val ParrotViolet = Color(0xFF6A35FF)
val ParrotVioletDark = Color(0xFF4A1EDB)
val ParrotVioletDeep = Color(0xFF2B1378)
val ParrotVioletSoft = Color(0xFFECE6FF)
val ParrotGold = Color(0xFFFFD026)
val ParrotGoldDark = Color(0xFFE09F00)
val ParrotEmerald = Color(0xFF1EC83A)
val ParrotEmeraldDark = Color(0xFF129929)
val ParrotEmeraldSoft = Color(0xFFE3FBE7)

// Category Tile & Semantic Accents
val TileBlueTop = Color(0xFF4EB2FF)
val TileBlueBottom = Color(0xFF176EE6)
val TileBlueRim = Color(0xFF0E4EB0)

val TilePurpleTop = Color(0xFFAF7CFF)
val TilePurpleBottom = Color(0xFF7738EA)
val TilePurpleRim = Color(0xFF531FB8)

val TileOrangeTop = Color(0xFFFFB247)
val TileOrangeBottom = Color(0xFFF37216)
val TileOrangeRim = Color(0xFFC24F05)

val TilePinkTop = Color(0xFFFF6EB4)
val TilePinkBottom = Color(0xFFE22D7B)
val TilePinkRim = Color(0xFFB01759)

val TileGreenTop = Color(0xFF5CE05E)
val TileGreenBottom = Color(0xFF1CA532)
val TileGreenRim = Color(0xFF117521)

val TileCyanTop = Color(0xFF3FD3F2)
val TileCyanBottom = Color(0xFF0D8EC7)
val TileCyanRim = Color(0xFF086591)

// Wood & Garden Accents
val GardenWoodTop = Color(0xFFB56E33)
val GardenWoodBottom = Color(0xFF7D451B)
val GardenWoodBorder = Color(0xFF522A0E)
val GardenGoldText = Color(0xFFFFF3C4)

// Surfaces & Text
val LightBackground = Color(0xFFF2EEFF)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE9E3FC)
val LightOnSurface = Color(0xFF1C1243)
val LightOnSurfaceVariant = Color(0xFF5A517A)
val LightOutline = Color(0xFFD2C8F2)

val DarkBackground = Color(0xFF141026)
val DarkSurface = Color(0xFF201A3B)
val DarkSurfaceVariant = Color(0xFF2C2450)
val DarkOnSurface = Color(0xFFF6F3FF)
val DarkOnSurfaceVariant = Color(0xFFC5BCE6)
val DarkOutline = Color(0xFF473D75)

// Status Colors
val StreakFlame = Color(0xFFFF6D1F)
val HeartRed = Color(0xFFFF3B6B)
val GemCyan = Color(0xFF19C3F7)
val ErrorRed = Color(0xFFD92D4B)
val ErrorRedSoft = Color(0xFFFFE5EA)
val WarningAmber = Color(0xFFF59E0B)
val WarningAmberSoft = Color(0xFFFFF4D6)
val OfflineTeal = Color(0xFF0E8F7B)
val OfflineTealSoft = Color(0xFFDDF7F2)
val LiveAiIndigo = Color(0xFF5B2EFF)
val LiveAiSoft = Color(0xFFEDE7FF)

data class TilePalette(
    val top: Color,
    val bottom: Color,
    val rim: Color
)

object ParrotTilePalettes {
    val Vocabulary = TilePalette(TileBlueTop, TileBlueBottom, TileBlueRim)
    val Grammar = TilePalette(TilePurpleTop, TilePurpleBottom, TilePurpleRim)
    val Listening = TilePalette(TileOrangeTop, TileOrangeBottom, TileOrangeRim)
    val Speaking = TilePalette(TilePinkTop, TilePinkBottom, TilePinkRim)
    val Stories = TilePalette(TileGreenTop, TileGreenBottom, TileGreenRim)
    val Mission = TilePalette(TileCyanTop, TileCyanBottom, TileCyanRim)
    val Gold = TilePalette(Color(0xFFFFDB4D), Color(0xFFF0A202), Color(0xFFB87600))
    val Emerald = TilePalette(Color(0xFF4ADE59), Color(0xFF14A82E), Color(0xFF0B781E))
}
