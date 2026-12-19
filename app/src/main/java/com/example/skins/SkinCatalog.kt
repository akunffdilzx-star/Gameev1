package com.example.skins

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.rank.RankTier
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxBlue
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.MidnightViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class SkinRarity(val label: String, val color: Color) {
    COMMON("Umum", Color(0xFF94A3B8)),
    RARE("Langka", Color(0xFF38BDF8)),
    EPIC("Epik", Color(0xFFA855F7)),
    LEGENDARY("Legendaris", Color(0xFFF59E0B)),
    MYTHIC("Mitos", Color(0xFFEC4899))
}

enum class SkinUnlockType {
    FREE,
    COINS,
    RANK
}

enum class SkinPattern {
    NONE,
    STARS,
    PETALS,
    GRID,
    WAVES,
    DIAMONDS,
    EMBERS,
    LIGHTNING,
    CRYSTALS,
    CONFETTI,
    MATRIX,
    AURORA,
    HEXAGONS,
    HEARTS,
    MOON_CRESCENTS,
    BUBBLES,
    CIRCUIT,
    SUNBURST,
    CLOUDS,
    CHECKER
}

data class FluxSkin(
    val id: String,
    val name: String,
    val shortBadge: String,
    val description: String,
    val rarity: SkinRarity,
    val unlockType: SkinUnlockType,
    val coinPrice: Int = 0,
    val requiredRankTier: RankTier? = null,
    val pattern: SkinPattern = SkinPattern.NONE,
    val bgTop: Color,
    val bgMid: Color,
    val bgBot: Color,
    val orbTop: Color,
    val orbMid: Color,
    val orbPink: Color,
    val orbBot: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentHighlight: Color,
    val tableOuterStart: Color,
    val tableOuterEnd: Color,
    val tableFeltTop: Color,
    val tableFeltBottom: Color,
    val tableRail: Color,
    val chessLight: Color,
    val chessDark: Color,
    val chessFrameStart: Color,
    val chessFrameEnd: Color,
    val patternColor: Color,
    val isDefault: Boolean = false
) {
    val borderGradient: List<Color>
        get() = listOf(accentPrimary, accentSecondary, accentHighlight)
}

object SkinCatalog {
    const val DEFAULT_SKIN_ID = ""

    val CLASSIC = FluxSkin(
        id = DEFAULT_SKIN_ID,
        name = "Klasik Kosmik",
        shortBadge = "Klasik",
        description = "Tampilan Liquid Glass malam biru-ungu standar Flux Party.",
        rarity = SkinRarity.COMMON,
        unlockType = SkinUnlockType.FREE,
        pattern = SkinPattern.NONE,
        bgTop = MidnightBase,
        bgMid = MidnightIndigo,
        bgBot = MidnightViolet,
        orbTop = FluxBlue,
        orbMid = FluxPurple,
        orbPink = FluxPink,
        orbBot = FluxCyan,
        accentPrimary = FluxCyan,
        accentSecondary = FluxPurple,
        accentHighlight = FluxPink,
        tableOuterStart = Color(0xFF0A2A2F),
        tableOuterEnd = Color(0xFF081A2B),
        tableFeltTop = Color(0xFF0F3D3E),
        tableFeltBottom = Color(0xFF0A2433),
        tableRail = Color(0xFF52311A),
        chessLight = Color(0xFFF0D9B5),
        chessDark = Color(0xFFB58863),
        chessFrameStart = Color(0xFF704825),
        chessFrameEnd = Color(0xFF422710),
        patternColor = Color.White,
        isDefault = true
    )

    val all: List<FluxSkin> = listOf(
        // === GRATIS (6 SKIN SIAP PAKAI) ===
        CLASSIC,
        FluxSkin(
            id = "skin_neon_cyber",
            name = "Neon Cyber",
            shortBadge = "Cyber",
            description = "Grid futuristik biru elektrik dan magenta menyala.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            pattern = SkinPattern.GRID,
            bgTop = Color(0xFF040717),
            bgMid = Color(0xFF0B1437),
            bgBot = Color(0xFF1A0933),
            orbTop = Color(0xFF00F5FF),
            orbMid = Color(0xFF7C3AED),
            orbPink = Color(0xFFFF00A8),
            orbBot = Color(0xFF00D4FF),
            accentPrimary = Color(0xFF00F5FF),
            accentSecondary = Color(0xFFFF00A8),
            accentHighlight = Color(0xFF7C3AED),
            tableOuterStart = Color(0xFF091B3A),
            tableOuterEnd = Color(0xFF18082B),
            tableFeltTop = Color(0xFF0B2545),
            tableFeltBottom = Color(0xFF1C0F38),
            tableRail = Color(0xFF00A8B5),
            chessLight = Color(0xFFBCEFFF),
            chessDark = Color(0xFF284B8A),
            chessFrameStart = Color(0xFF0D2F59),
            chessFrameEnd = Color(0xFF1E0B38),
            patternColor = Color(0xFF00F5FF)
        ),
        FluxSkin(
            id = "skin_sakura",
            name = "Sakura Senja",
            shortBadge = "Sakura",
            description = "Kelopak sakura lembut berpadu senja ungu-pink.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            pattern = SkinPattern.PETALS,
            bgTop = Color(0xFF1A0B1C),
            bgMid = Color(0xFF2E1233),
            bgBot = Color(0xFF3F1D38),
            orbTop = Color(0xFFFF8FAB),
            orbMid = Color(0xFFFB6F92),
            orbPink = Color(0xFFFFB3C6),
            orbBot = Color(0xFFA855F7),
            accentPrimary = Color(0xFFFF8FAB),
            accentSecondary = Color(0xFFFFC2D1),
            accentHighlight = Color(0xFFC084FC),
            tableOuterStart = Color(0xFF3B152C),
            tableOuterEnd = Color(0xFF230E26),
            tableFeltTop = Color(0xFF4F1D3A),
            tableFeltBottom = Color(0xFF29112A),
            tableRail = Color(0xFF83325A),
            chessLight = Color(0xFFFFE5EC),
            chessDark = Color(0xFFB56588),
            chessFrameStart = Color(0xFF6B2D4C),
            chessFrameEnd = Color(0xFF381629),
            patternColor = Color(0xFFFFC2D1)
        ),
        FluxSkin(
            id = "skin_zamrud",
            name = "Zamrud Royal",
            shortBadge = "Zamrud",
            description = "Meja hijau zamrud mewah dengan ukiran emas berlian.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            pattern = SkinPattern.DIAMONDS,
            bgTop = Color(0xFF041712),
            bgMid = Color(0xFF092E23),
            bgBot = Color(0xFF0A241E),
            orbTop = Color(0xFF10B981),
            orbMid = Color(0xFF059669),
            orbPink = Color(0xFFF59E0B),
            orbBot = Color(0xFF34D399),
            accentPrimary = Color(0xFF34D399),
            accentSecondary = Color(0xFFFBBF24),
            accentHighlight = Color(0xFF10B981),
            tableOuterStart = Color(0xFF063B2C),
            tableOuterEnd = Color(0xFF042119),
            tableFeltTop = Color(0xFF0E5E43),
            tableFeltBottom = Color(0xFF073626),
            tableRail = Color(0xFF8A6B2F),
            chessLight = Color(0xFFE6F5EC),
            chessDark = Color(0xFF2A7A5B),
            chessFrameStart = Color(0xFF5D461C),
            chessFrameEnd = Color(0xFF1C2E24),
            patternColor = Color(0xFFFCD34D)
        ),
        FluxSkin(
            id = "skin_sunset_bali",
            name = "Sunset Bali",
            shortBadge = "Sunset",
            description = "Ombak senja jingga keemasan dan langit ungu tropis.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            pattern = SkinPattern.WAVES,
            bgTop = Color(0xFF1D0E26),
            bgMid = Color(0xFF3C1631),
            bgBot = Color(0xFF24102F),
            orbTop = Color(0xFFFF7B54),
            orbMid = Color(0xFFFFB26B),
            orbPink = Color(0xFFEC4899),
            orbBot = Color(0xFF9333EA),
            accentPrimary = Color(0xFFFF9F43),
            accentSecondary = Color(0xFFFF5F6D),
            accentHighlight = Color(0xFFFFD166),
            tableOuterStart = Color(0xFF421A2A),
            tableOuterEnd = Color(0xFF241026),
            tableFeltTop = Color(0xFF5B2531),
            tableFeltBottom = Color(0xFF2C152B),
            tableRail = Color(0xFF9A4C2C),
            chessLight = Color(0xFFFFEAD2),
            chessDark = Color(0xFFC46D5E),
            chessFrameStart = Color(0xFF7B3B28),
            chessFrameEnd = Color(0xFF3D1924),
            patternColor = Color(0xFFFFD166)
        ),
        FluxSkin(
            id = "skin_salju_nordik",
            name = "Salju Nordik",
            shortBadge = "Salju",
            description = "Nuansa es biru muda yang sejuk dengan kristal salju.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            pattern = SkinPattern.CRYSTALS,
            bgTop = Color(0xFF071324),
            bgMid = Color(0xFF0F2644),
            bgBot = Color(0xFF143554),
            orbTop = Color(0xFF7DD3FC),
            orbMid = Color(0xFF38BDF8),
            orbPink = Color(0xFFE0F2FE),
            orbBot = Color(0xFF22D3EE),
            accentPrimary = Color(0xFF7DD3FC),
            accentSecondary = Color(0xFFE0F2FE),
            accentHighlight = Color(0xFF38BDF8),
            tableOuterStart = Color(0xFF102C4A),
            tableOuterEnd = Color(0xFF0A1D33),
            tableFeltTop = Color(0xFF1B446B),
            tableFeltBottom = Color(0xFF0F2B47),
            tableRail = Color(0xFF4D7B9B),
            chessLight = Color(0xFFF0F9FF),
            chessDark = Color(0xFF5A8FB8),
            chessFrameStart = Color(0xFF335B7D),
            chessFrameEnd = Color(0xFF17314A),
            patternColor = Color(0xFFE0F2FE)
        ),

        // === TOKO KOIN (13 SKIN) ===
        FluxSkin(
            id = "skin_matcha_zen",
            name = "Matcha Zen",
            shortBadge = "Matcha",
            description = "Hijau teh matcha tenang dengan alur ombak lembut.",
            rarity = SkinRarity.COMMON,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 150,
            pattern = SkinPattern.WAVES,
            bgTop = Color(0xFF0E1A12),
            bgMid = Color(0xFF192E1E),
            bgBot = Color(0xFF132419),
            orbTop = Color(0xFF86EFAC),
            orbMid = Color(0xFF4ADE80),
            orbPink = Color(0xFFD9F99D),
            orbBot = Color(0xFF22C55E),
            accentPrimary = Color(0xFF86EFAC),
            accentSecondary = Color(0xFFD9F99D),
            accentHighlight = Color(0xFF4ADE80),
            tableOuterStart = Color(0xFF1F3824),
            tableOuterEnd = Color(0xFF122416),
            tableFeltTop = Color(0xFF2D5233),
            tableFeltBottom = Color(0xFF19331E),
            tableRail = Color(0xFF6B7F4E),
            chessLight = Color(0xFFECFCCB),
            chessDark = Color(0xFF65A30D),
            chessFrameStart = Color(0xFF4D5E33),
            chessFrameEnd = Color(0xFF253018),
            patternColor = Color(0xFFD9F99D)
        ),
        FluxSkin(
            id = "skin_lava_magma",
            name = "Lava Magma",
            shortBadge = "Lava",
            description = "Bara api vulkanik membara di atas obsidian gelap.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 350,
            pattern = SkinPattern.EMBERS,
            bgTop = Color(0xFF180607),
            bgMid = Color(0xFF2E0D0A),
            bgBot = Color(0xFF1A0708),
            orbTop = Color(0xFFFF4D00),
            orbMid = Color(0xFFDC2626),
            orbPink = Color(0xFFF59E0B),
            orbBot = Color(0xFFEA580C),
            accentPrimary = Color(0xFFFF5722),
            accentSecondary = Color(0xFFF59E0B),
            accentHighlight = Color(0xFFEF4444),
            tableOuterStart = Color(0xFF3B0E0C),
            tableOuterEnd = Color(0xFF1C0607),
            tableFeltTop = Color(0xFF541610),
            tableFeltBottom = Color(0xFF24090A),
            tableRail = Color(0xFF9A2A1A),
            chessLight = Color(0xFFFFE4D6),
            chessDark = Color(0xFF991B1B),
            chessFrameStart = Color(0xFF7F1D1D),
            chessFrameEnd = Color(0xFF2B0808),
            patternColor = Color(0xFFFBBF24)
        ),
        FluxSkin(
            id = "skin_samudra_atlantis",
            name = "Atlantis",
            shortBadge = "Atlantis",
            description = "Laut dalam biru pirus bercahaya bak kota tenggelam.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 400,
            pattern = SkinPattern.WAVES,
            bgTop = Color(0xFF03141F),
            bgMid = Color(0xFF062C3D),
            bgBot = Color(0xFF052236),
            orbTop = Color(0xFF06B6D4),
            orbMid = Color(0xFF0EA5E9),
            orbPink = Color(0xFF2DD4BF),
            orbBot = Color(0xFF14B8A6),
            accentPrimary = Color(0xFF2DD4BF),
            accentSecondary = Color(0xFF38BDF8),
            accentHighlight = Color(0xFF99F6E4),
            tableOuterStart = Color(0xFF053847),
            tableOuterEnd = Color(0xFF031F29),
            tableFeltTop = Color(0xFF0B5566),
            tableFeltBottom = Color(0xFF062F3B),
            tableRail = Color(0xFF1E7E8C),
            chessLight = Color(0xFFCCFBF1),
            chessDark = Color(0xFF0F766E),
            chessFrameStart = Color(0xFF115E59),
            chessFrameEnd = Color(0xFF082F35),
            patternColor = Color(0xFF5EEAD4)
        ),
        FluxSkin(
            id = "skin_vaporwave_84",
            name = "Vaporwave '84",
            shortBadge = "Retro",
            description = "Estetika synthwave retro ungu, pink neon, dan grid 80an.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 450,
            pattern = SkinPattern.GRID,
            bgTop = Color(0xFF13042B),
            bgMid = Color(0xFF2B0A4C),
            bgBot = Color(0xFF170B3B),
            orbTop = Color(0xFFFF6AD5),
            orbMid = Color(0xFFC774E8),
            orbPink = Color(0xFFAD8CFF),
            orbBot = Color(0xFF8795E8),
            accentPrimary = Color(0xFFFF6AD5),
            accentSecondary = Color(0xFF00F0FF),
            accentHighlight = Color(0xFFC774E8),
            tableOuterStart = Color(0xFF2E0B52),
            tableOuterEnd = Color(0xFF170630),
            tableFeltTop = Color(0xFF42126E),
            tableFeltBottom = Color(0xFF1F0A42),
            tableRail = Color(0xFFB33791),
            chessLight = Color(0xFFFCE7F3),
            chessDark = Color(0xFF86198F),
            chessFrameStart = Color(0xFF6B21A8),
            chessFrameEnd = Color(0xFF2E1065),
            patternColor = Color(0xFFFF6AD5)
        ),
        FluxSkin(
            id = "skin_pasir_firaun",
            name = "Pasir Firaun",
            shortBadge = "Firaun",
            description = "Gurun emas hangat dengan motif geometris berlian kuno.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 450,
            pattern = SkinPattern.DIAMONDS,
            bgTop = Color(0xFF1C1308),
            bgMid = Color(0xFF33220E),
            bgBot = Color(0xFF24160A),
            orbTop = Color(0xFFF59E0B),
            orbMid = Color(0xFFD97706),
            orbPink = Color(0xFFFB923C),
            orbBot = Color(0xFFB45309),
            accentPrimary = Color(0xFFFBBF24),
            accentSecondary = Color(0xFFFB923C),
            accentHighlight = Color(0xFFFDE68A),
            tableOuterStart = Color(0xFF42290E),
            tableOuterEnd = Color(0xFF261607),
            tableFeltTop = Color(0xFF5C3A16),
            tableFeltBottom = Color(0xFF331F0B),
            tableRail = Color(0xFF9E6E24),
            chessLight = Color(0xFFFEF3C7),
            chessDark = Color(0xFFB45309),
            chessFrameStart = Color(0xFF78350F),
            chessFrameEnd = Color(0xFF3B1A06),
            patternColor = Color(0xFFFDE68A)
        ),
        FluxSkin(
            id = "skin_hutan_peri",
            name = "Hutan Peri",
            shortBadge = "Peri",
            description = "Hutan malam bercahaya dengan kunang-kunang mint & lime.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 500,
            pattern = SkinPattern.STARS,
            bgTop = Color(0xFF061614),
            bgMid = Color(0xFF0C2B27),
            bgBot = Color(0xFF0B241E),
            orbTop = Color(0xFF2DD4BF),
            orbMid = Color(0xFFA3E635),
            orbPink = Color(0xFF34D399),
            orbBot = Color(0xFF10B981),
            accentPrimary = Color(0xFFA3E635),
            accentSecondary = Color(0xFF2DD4BF),
            accentHighlight = Color(0xFF6EE7B7),
            tableOuterStart = Color(0xFF0F352E),
            tableOuterEnd = Color(0xFF081F1B),
            tableFeltTop = Color(0xFF174F44),
            tableFeltBottom = Color(0xFF0B2B24),
            tableRail = Color(0xFF3D7A5E),
            chessLight = Color(0xFFECFDF5),
            chessDark = Color(0xFF15803D),
            chessFrameStart = Color(0xFF166534),
            chessFrameEnd = Color(0xFF0A2E1A),
            patternColor = Color(0xFFBEF264)
        ),
        FluxSkin(
            id = "skin_mawar_gelap",
            name = "Mawar Gelap",
            shortBadge = "Mawar",
            description = "Velvet merah anggur elegan bertabur kelopak mawar.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 500,
            pattern = SkinPattern.PETALS,
            bgTop = Color(0xFF16050D),
            bgMid = Color(0xFF2D0B1B),
            bgBot = Color(0xFF1E0614),
            orbTop = Color(0xFFF43F5E),
            orbMid = Color(0xFFBE123C),
            orbPink = Color(0xFFEC4899),
            orbBot = Color(0xFF9F1239),
            accentPrimary = Color(0xFFFB7185),
            accentSecondary = Color(0xFFE11D48),
            accentHighlight = Color(0xFFFECDD3),
            tableOuterStart = Color(0xFF380C1F),
            tableOuterEnd = Color(0xFF1C050F),
            tableFeltTop = Color(0xFF52132D),
            tableFeltBottom = Color(0xFF290817),
            tableRail = Color(0xFF881337),
            chessLight = Color(0xFFFFE4E6),
            chessDark = Color(0xFF9F1239),
            chessFrameStart = Color(0xFF6B0F2A),
            chessFrameEnd = Color(0xFF2B0512),
            patternColor = Color(0xFFFDA4AF)
        ),
        FluxSkin(
            id = "skin_halilintar",
            name = "Halilintar",
            shortBadge = "Petir",
            description = "Langit badai biru tua disambar kilatan petir kuning.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 550,
            pattern = SkinPattern.LIGHTNING,
            bgTop = Color(0xFF060918),
            bgMid = Color(0xFF111B3A),
            bgBot = Color(0xFF0C1229),
            orbTop = Color(0xFFFACC15),
            orbMid = Color(0xFF3B82F6),
            orbPink = Color(0xFF60A5FA),
            orbBot = Color(0xFFEAB308),
            accentPrimary = Color(0xFFFACC15),
            accentSecondary = Color(0xFF60A5FA),
            accentHighlight = Color(0xFFFEF08A),
            tableOuterStart = Color(0xFF132042),
            tableOuterEnd = Color(0xFF0A1024),
            tableFeltTop = Color(0xFF1E3263),
            tableFeltBottom = Color(0xFF101B38),
            tableRail = Color(0xFFCA8A04),
            chessLight = Color(0xFFFEF9C3),
            chessDark = Color(0xFF1D4ED8),
            chessFrameStart = Color(0xFF1E3A8A),
            chessFrameEnd = Color(0xFF0F172A),
            patternColor = Color(0xFFFDE047)
        ),
        FluxSkin(
            id = "skin_hacker_matrix",
            name = "Kode Matrix",
            shortBadge = "Matrix",
            description = "Terminal hijau neon gelap penuh aliran matriks digital.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 700,
            pattern = SkinPattern.MATRIX,
            bgTop = Color(0xFF020B05),
            bgMid = Color(0xFF061B0D),
            bgBot = Color(0xFF031208),
            orbTop = Color(0xFF00FF66),
            orbMid = Color(0xFF10B981),
            orbPink = Color(0xFF22C55E),
            orbBot = Color(0xFF059669),
            accentPrimary = Color(0xFF00FF66),
            accentSecondary = Color(0xFF10B981),
            accentHighlight = Color(0xFFBBF7D0),
            tableOuterStart = Color(0xFF062110),
            tableOuterEnd = Color(0xFF031209),
            tableFeltTop = Color(0xFF0B361B),
            tableFeltBottom = Color(0xFF041C0E),
            tableRail = Color(0xFF16A34A),
            chessLight = Color(0xFFDCFCE7),
            chessDark = Color(0xFF166534),
            chessFrameStart = Color(0xFF14532D),
            chessFrameEnd = Color(0xFF052E16),
            patternColor = Color(0xFF4ADE80)
        ),
        FluxSkin(
            id = "skin_galaksi_nebula",
            name = "Nebula Ungu",
            shortBadge = "Nebula",
            description = "Bentangan galaksi bertabur bintang violet dan magenta.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 750,
            pattern = SkinPattern.STARS,
            bgTop = Color(0xFF09031C),
            bgMid = Color(0xFF1B083D),
            bgBot = Color(0xFF13062E),
            orbTop = Color(0xFFC084FC),
            orbMid = Color(0xFF8B5CF6),
            orbPink = Color(0xFFE879F9),
            orbBot = Color(0xFF6366F1),
            accentPrimary = Color(0xFFE879F9),
            accentSecondary = Color(0xFF8B5CF6),
            accentHighlight = Color(0xFFC4B5FD),
            tableOuterStart = Color(0xFF210A47),
            tableOuterEnd = Color(0xFF100426),
            tableFeltTop = Color(0xFF33116B),
            tableFeltBottom = Color(0xFF170738),
            tableRail = Color(0xFF7E22CE),
            chessLight = Color(0xFFF3E8FF),
            chessDark = Color(0xFF6D28D9),
            chessFrameStart = Color(0xFF581C87),
            chessFrameEnd = Color(0xFF1E1B4B),
            patternColor = Color(0xFFF5D0FE)
        ),
        FluxSkin(
            id = "skin_emas_sultan",
            name = "Emas Sultan",
            shortBadge = "Sultan",
            description = "Hitam obsidian pekat berbingkai emas 24K super mewah.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 800,
            pattern = SkinPattern.DIAMONDS,
            bgTop = Color(0xFF0B0A07),
            bgMid = Color(0xFF1C170D),
            bgBot = Color(0xFF120E08),
            orbTop = Color(0xFFFFD700),
            orbMid = Color(0xFFF59E0B),
            orbPink = Color(0xFFFDE68A),
            orbBot = Color(0xFFD97706),
            accentPrimary = Color(0xFFFFD700),
            accentSecondary = Color(0xFFF59E0B),
            accentHighlight = Color(0xFFFEF08A),
            tableOuterStart = Color(0xFF241C09),
            tableOuterEnd = Color(0xFF110D04),
            tableFeltTop = Color(0xFF33270C),
            tableFeltBottom = Color(0xFF171206),
            tableRail = Color(0xFFD4AF37),
            chessLight = Color(0xFFFEF9C3),
            chessDark = Color(0xFF926F18),
            chessFrameStart = Color(0xFFB48B22),
            chessFrameEnd = Color(0xFF2A2008),
            patternColor = Color(0xFFFFD700)
        ),
        FluxSkin(
            id = "skin_pelangi_pesta",
            name = "Pelangi Pesta",
            shortBadge = "Pesta",
            description = "Semarak warna konfeti pesta penuh energi ceria.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 850,
            pattern = SkinPattern.CONFETTI,
            bgTop = Color(0xFF120A2E),
            bgMid = Color(0xFF1E1348),
            bgBot = Color(0xFF160E36),
            orbTop = Color(0xFFFF4D6D),
            orbMid = Color(0xFFFFC300),
            orbPink = Color(0xFF00F5D4),
            orbBot = Color(0xFF9B5DE5),
            accentPrimary = Color(0xFFFFC300),
            accentSecondary = Color(0xFF00F5D4),
            accentHighlight = Color(0xFFFF4D6D),
            tableOuterStart = Color(0xFF2B1854),
            tableOuterEnd = Color(0xFF18113B),
            tableFeltTop = Color(0xFF39206E),
            tableFeltBottom = Color(0xFF1D1345),
            tableRail = Color(0xFFEC4899),
            chessLight = Color(0xFFFFF1F2),
            chessDark = Color(0xFF7C3AED),
            chessFrameStart = Color(0xFFDB2777),
            chessFrameEnd = Color(0xFF4C1D95),
            patternColor = Color(0xFFFFFFFF)
        ),
        FluxSkin(
            id = "skin_krystal_prism",
            name = "Kristal Prisma",
            shortBadge = "Prisma",
            description = "Pantulan kristal pelangi holografik berkilau tinggi.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 900,
            pattern = SkinPattern.CRYSTALS,
            bgTop = Color(0xFF0B112B),
            bgMid = Color(0xFF1A1E47),
            bgBot = Color(0xFF1C133D),
            orbTop = Color(0xFF67E8F9),
            orbMid = Color(0xFFF0ABFC),
            orbPink = Color(0xFFFDE68A),
            orbBot = Color(0xFFA5B4FC),
            accentPrimary = Color(0xFF67E8F9),
            accentSecondary = Color(0xFFF0ABFC),
            accentHighlight = Color(0xFFFDE68A),
            tableOuterStart = Color(0xFF1E2457),
            tableOuterEnd = Color(0xFF171338),
            tableFeltTop = Color(0xFF2A3170),
            tableFeltBottom = Color(0xFF201A4D),
            tableRail = Color(0xFF818CF8),
            chessLight = Color(0xFFF5F3FF),
            chessDark = Color(0xFF4F46E5),
            chessFrameStart = Color(0xFF6366F1),
            chessFrameEnd = Color(0xFF312E81),
            patternColor = Color(0xFFE0F2FE)
        ),

        // === RANK EKSKLUSIF (5 SKIN) ===
        FluxSkin(
            id = "skin_safir_jawara",
            name = "Safir Jawara",
            shortBadge = "Jawara",
            description = "Eksklusif Tier Jawara+. Kemilau safir biru berbintang.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.JAWARA,
            pattern = SkinPattern.STARS,
            bgTop = Color(0xFF061329),
            bgMid = Color(0xFF0C2A57),
            bgBot = Color(0xFF081B3B),
            orbTop = Color(0xFF38BDF8),
            orbMid = Color(0xFF0284C7),
            orbPink = Color(0xFF7DD3FC),
            orbBot = Color(0xFF2563EB),
            accentPrimary = Color(0xFF38BDF8),
            accentSecondary = Color(0xFF60A5FA),
            accentHighlight = Color(0xFFE0F2FE),
            tableOuterStart = Color(0xFF0C2C5E),
            tableOuterEnd = Color(0xFF071A38),
            tableFeltTop = Color(0xFF123F82),
            tableFeltBottom = Color(0xFF0A244F),
            tableRail = Color(0xFF38BDF8),
            chessLight = Color(0xFFE0F2FE),
            chessDark = Color(0xFF0369A1),
            chessFrameStart = Color(0xFF0284C7),
            chessFrameEnd = Color(0xFF0C4A6E),
            patternColor = Color(0xFFBAE6FD)
        ),
        FluxSkin(
            id = "skin_delima_panglima",
            name = "Delima Panglima",
            shortBadge = "Panglima",
            description = "Eksklusif Tier Panglima+. Merah delima para komandan.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.PANGLIMA,
            pattern = SkinPattern.DIAMONDS,
            bgTop = Color(0xFF1A0710),
            bgMid = Color(0xFF360D20),
            bgBot = Color(0xFF210715),
            orbTop = Color(0xFFFB7185),
            orbMid = Color(0xFFE11D48),
            orbPink = Color(0xFFF43F5E),
            orbBot = Color(0xFFBE123C),
            accentPrimary = Color(0xFFFB7185),
            accentSecondary = Color(0xFFFDA4AF),
            accentHighlight = Color(0xFFF59E0B),
            tableOuterStart = Color(0xFF451128),
            tableOuterEnd = Color(0xFF210714),
            tableFeltTop = Color(0xFF5E1737),
            tableFeltBottom = Color(0xFF2E0B1C),
            tableRail = Color(0xFFFB7185),
            chessLight = Color(0xFFFFE4E6),
            chessDark = Color(0xFFBE123C),
            chessFrameStart = Color(0xFF9F1239),
            chessFrameEnd = Color(0xFF4C0519),
            patternColor = Color(0xFFFECDD3)
        ),
        FluxSkin(
            id = "skin_mahkota_maharaja",
            name = "Mahkota Maharaja",
            shortBadge = "Maharaja",
            description = "Eksklusif Tier Maharaja+. Aura emas penguasa arena.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.MAHARAJA,
            pattern = SkinPattern.EMBERS,
            bgTop = Color(0xFF171005),
            bgMid = Color(0xFF332109),
            bgBot = Color(0xFF211406),
            orbTop = Color(0xFFF59E0B),
            orbMid = Color(0xFFFFD166),
            orbPink = Color(0xFFFB923C),
            orbBot = Color(0xFFD97706),
            accentPrimary = Color(0xFFFFD166),
            accentSecondary = Color(0xFFF59E0B),
            accentHighlight = Color(0xFFFFFBEB),
            tableOuterStart = Color(0xFF42290A),
            tableOuterEnd = Color(0xFF1F1304),
            tableFeltTop = Color(0xFF5E3B10),
            tableFeltBottom = Color(0xFF2D1B06),
            tableRail = Color(0xFFF59E0B),
            chessLight = Color(0xFFFEF3C7),
            chessDark = Color(0xFFD97706),
            chessFrameStart = Color(0xFFB45309),
            chessFrameEnd = Color(0xFF451A03),
            patternColor = Color(0xFFFDE68A)
        ),
        FluxSkin(
            id = "skin_petir_dewata",
            name = "Aura Dewata",
            shortBadge = "Dewata",
            description = "Eksklusif Tier Dewata+. Kilau langit cyan legendaris.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.DEWATA,
            pattern = SkinPattern.LIGHTNING,
            bgTop = Color(0xFF041824),
            bgMid = Color(0xFF08344A),
            bgBot = Color(0xFF0B2942),
            orbTop = Color(0xFF22D3EE),
            orbMid = Color(0xFF67E8F9),
            orbPink = Color(0xFFA5F3FC),
            orbBot = Color(0xFF38BDF8),
            accentPrimary = Color(0xFF22D3EE),
            accentSecondary = Color(0xFFA5F3FC),
            accentHighlight = Color(0xFFFFFFFF),
            tableOuterStart = Color(0xFF0B4159),
            tableOuterEnd = Color(0xFF052030),
            tableFeltTop = Color(0xFF125A7A),
            tableFeltBottom = Color(0xFF082D42),
            tableRail = Color(0xFF67E8F9),
            chessLight = Color(0xFFECFEFF),
            chessDark = Color(0xFF0891B2),
            chessFrameStart = Color(0xFF0E7490),
            chessFrameEnd = Color(0xFF083344),
            patternColor = Color(0xFFA5F3FC)
        ),
        FluxSkin(
            id = RankTier.ABADI.skinRewardId, // "skin_aurora_abadi"
            name = "Aurora Abadi",
            shortBadge = "Aurora",
            description = "Skin Mitos tertinggi Tier Abadi dengan kilau aurora kosmik.",
            rarity = SkinRarity.MYTHIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.ABADI,
            pattern = SkinPattern.AURORA,
            bgTop = Color(0xFF120729),
            bgMid = Color(0xFF211047),
            bgBot = Color(0xFF0B1C3A),
            orbTop = FluxPurple,
            orbMid = FluxPink,
            orbPink = FluxAmber,
            orbBot = FluxCyan,
            accentPrimary = FluxPink,
            accentSecondary = FluxCyan,
            accentHighlight = FluxAmber,
            tableOuterStart = Color(0xFF1D1040),
            tableOuterEnd = Color(0xFF0C1E3C),
            tableFeltTop = Color(0xFF2B1858),
            tableFeltBottom = Color(0xFF11244B),
            tableRail = FluxPink,
            chessLight = Color(0xFFFDF4FF),
            chessDark = Color(0xFF7E22CE),
            chessFrameStart = Color(0xFFEC4899),
            chessFrameEnd = Color(0xFF06B6D4),
            patternColor = FluxCyan
        )
    ) + CustomSkinPack.extraTableSkins

    fun getById(id: String?): FluxSkin {
        if (id.isNullOrBlank()) return CLASSIC
        return all.firstOrNull { it.id == id } ?: CLASSIC
    }

    fun isUnlocked(
        skin: FluxSkin,
        ownedSkins: List<String>,
        highestRankTier: RankTier
    ): Boolean {
        return when (skin.unlockType) {
            SkinUnlockType.FREE -> true
            SkinUnlockType.COINS -> ownedSkins.contains(skin.id)
            SkinUnlockType.RANK -> {
                val req = skin.requiredRankTier ?: return true
                ownedSkins.contains(skin.id) || highestRankTier.ordinal >= req.ordinal
            }
        }
    }
}

val LocalActiveSkin = staticCompositionLocalOf { SkinCatalog.CLASSIC }

@Composable
fun SkinPatternOverlay(
    pattern: SkinPattern,
    color: Color,
    modifier: Modifier = Modifier,
    alpha: Float = 0.22f
) {
    if (pattern == SkinPattern.NONE) return
    val tint = color.copy(alpha = alpha)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        when (pattern) {
            SkinPattern.NONE -> Unit

            SkinPattern.GRID -> {
                val step = 28.dp.toPx().coerceAtLeast(16f)
                var x = 0f
                while (x <= w) {
                    drawLine(tint, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y <= h) {
                    drawLine(tint, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    y += step
                }
            }

            SkinPattern.STARS -> {
                val pts = listOf(
                    0.12f to 0.16f, 0.28f to 0.08f, 0.48f to 0.20f, 0.72f to 0.12f, 0.88f to 0.24f,
                    0.18f to 0.46f, 0.38f to 0.62f, 0.64f to 0.44f, 0.84f to 0.56f,
                    0.10f to 0.80f, 0.30f to 0.86f, 0.56f to 0.78f, 0.78f to 0.84f, 0.92f to 0.72f
                )
                pts.forEachIndexed { idx, (fx, fy) ->
                    val r = if (idx % 3 == 0) 6.dp.toPx() else 3.dp.toPx()
                    val cx = w * fx
                    val cy = h * fy
                    drawLine(tint, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1.6f, cap = StrokeCap.Round)
                    drawLine(tint, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 1.6f, cap = StrokeCap.Round)
                    drawCircle(color.copy(alpha = (alpha * 1.4f).coerceAtMost(1f)), radius = r * 0.28f, center = Offset(cx, cy))
                }
            }

            SkinPattern.PETALS -> {
                val petals = listOf(
                    Triple(0.14f, 0.20f, 25f), Triple(0.42f, 0.12f, -35f), Triple(0.76f, 0.18f, 40f),
                    Triple(0.24f, 0.52f, -20f), Triple(0.62f, 0.42f, 55f), Triple(0.86f, 0.62f, -45f),
                    Triple(0.16f, 0.82f, 30f), Triple(0.52f, 0.84f, -30f), Triple(0.78f, 0.88f, 15f)
                )
                val pw = 10.dp.toPx()
                val ph = 5.5.dp.toPx()
                petals.forEach { (fx, fy, deg) ->
                    val center = Offset(w * fx, h * fy)
                    rotate(degrees = deg, pivot = center) {
                        drawOval(
                            color = tint,
                            topLeft = Offset(center.x - pw / 2f, center.y - ph / 2f),
                            size = Size(pw, ph)
                        )
                    }
                }
            }

            SkinPattern.DIAMONDS -> {
                val step = 36.dp.toPx().coerceAtLeast(22f)
                val r = step * 0.36f
                var row = 0
                var y = 0f
                while (y <= h + step) {
                    val xOff = if (row % 2 == 0) 0f else step / 2f
                    var x = -step + xOff
                    while (x <= w + step) {
                        val p = Path().apply {
                            moveTo(x, y - r)
                            lineTo(x + r, y)
                            lineTo(x, y + r)
                            lineTo(x - r, y)
                            close()
                        }
                        drawPath(p, color = tint, style = Stroke(width = 1.2f))
                        x += step
                    }
                    y += step * 0.72f
                    row++
                }
            }

            SkinPattern.WAVES -> {
                val rows = 5
                for (i in 0 until rows) {
                    val baseY = h * (0.14f + i * 0.19f)
                    val path = Path().apply {
                        moveTo(0f, baseY)
                        val segments = 24
                        for (s in 1..segments) {
                            val px = w * (s.toFloat() / segments)
                            val py = baseY + sin((s * 0.6f) + i * 1.1f).toFloat() * 10.dp.toPx()
                            lineTo(px, py)
                        }
                    }
                    drawPath(path, color = tint, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
                }
            }

            SkinPattern.EMBERS -> {
                val sparks = listOf(
                    0.10f to 0.85f, 0.22f to 0.68f, 0.34f to 0.90f, 0.48f to 0.72f, 0.60f to 0.88f,
                    0.74f to 0.64f, 0.86f to 0.82f, 0.18f to 0.36f, 0.42f to 0.28f, 0.68f to 0.34f,
                    0.82f to 0.22f, 0.30f to 0.14f, 0.54f to 0.52f, 0.90f to 0.48f
                )
                sparks.forEachIndexed { idx, (fx, fy) ->
                    val r = (2.5f + (idx % 4) * 1.2f).dp.toPx()
                    drawCircle(color.copy(alpha = (alpha * (0.9f + (idx % 3) * 0.3f)).coerceAtMost(0.85f)), r, Offset(w * fx, h * fy))
                }
            }

            SkinPattern.LIGHTNING -> {
                val bolts = listOf(
                    0.18f to 0.10f,
                    0.78f to 0.14f,
                    0.46f to 0.58f
                )
                bolts.forEachIndexed { idx, (fx, fy) ->
                    val sx = w * fx
                    val sy = h * fy
                    val scale = if (idx == 2) 0.8f else 1f
                    val p = Path().apply {
                        moveTo(sx, sy)
                        lineTo(sx - 10.dp.toPx() * scale, sy + 20.dp.toPx() * scale)
                        lineTo(sx + 4.dp.toPx() * scale, sy + 22.dp.toPx() * scale)
                        lineTo(sx - 6.dp.toPx() * scale, sy + 44.dp.toPx() * scale)
                    }
                    drawPath(p, color = color.copy(alpha = (alpha * 1.4f).coerceAtMost(0.65f)), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                }
            }

            SkinPattern.CRYSTALS -> {
                val flakes = listOf(
                    Triple(0.16f, 0.20f, 10f), Triple(0.80f, 0.18f, 12f),
                    Triple(0.28f, 0.78f, 11f), Triple(0.76f, 0.80f, 9f),
                    Triple(0.50f, 0.14f, 7f), Triple(0.14f, 0.54f, 8f), Triple(0.88f, 0.50f, 8f)
                )
                flakes.forEach { (fx, fy, rd) ->
                    val cx = w * fx
                    val cy = h * fy
                    val r = rd.dp.toPx()
                    for (k in 0..2) {
                        val ang = (k * 60.0) * PI / 180.0
                        val dx = (cos(ang) * r).toFloat()
                        val dy = (sin(ang) * r).toFloat()
                        drawLine(tint, Offset(cx - dx, cy - dy), Offset(cx + dx, cy + dy), strokeWidth = 1.5f, cap = StrokeCap.Round)
                    }
                }
            }

            SkinPattern.CONFETTI -> {
                val palette = listOf(FluxPink, FluxAmber, FluxCyan, FluxMint, FluxPurple, Color.White)
                val bits = listOf(
                    Triple(0.10f, 0.16f, 20f), Triple(0.26f, 0.28f, -35f), Triple(0.46f, 0.12f, 45f),
                    Triple(0.68f, 0.22f, -20f), Triple(0.86f, 0.14f, 60f), Triple(0.16f, 0.62f, -40f),
                    Triple(0.36f, 0.76f, 30f), Triple(0.58f, 0.68f, -15f), Triple(0.82f, 0.58f, 50f),
                    Triple(0.22f, 0.88f, 10f), Triple(0.72f, 0.86f, -55f), Triple(0.90f, 0.82f, 25f)
                )
                bits.forEachIndexed { idx, (fx, fy, deg) ->
                    val c = palette[idx % palette.size].copy(alpha = (alpha * 1.6f).coerceAtMost(0.75f))
                    val center = Offset(w * fx, h * fy)
                    rotate(deg, center) {
                        drawRoundRect(
                            color = c,
                            topLeft = Offset(center.x - 5.dp.toPx(), center.y - 2.dp.toPx()),
                            size = Size(10.dp.toPx(), 4.dp.toPx()),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                    }
                }
            }

            SkinPattern.MATRIX -> {
                val cols = 10
                val colW = w / cols
                for (c in 0 until cols) {
                    val x = c * colW + colW * 0.5f
                    val dotCount = 5 + (c % 4)
                    val offset = (c * 17 % 23) / 100f
                    for (d in 0 until dotCount) {
                        val y = h * ((offset + d * 0.16f) % 1f)
                        val a = (alpha * (0.5f + d * 0.15f)).coerceAtMost(0.75f)
                        drawLine(
                            color = color.copy(alpha = a),
                            start = Offset(x, y),
                            end = Offset(x, y + 8.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            SkinPattern.AURORA -> {
                val colors = listOf(FluxCyan, FluxPurple, FluxPink, FluxAmber)
                for (i in 0..2) {
                    val path = Path().apply {
                        val startY = h * (0.20f + i * 0.28f)
                        moveTo(0f, startY)
                        cubicTo(
                            w * 0.30f, startY - 28.dp.toPx(),
                            w * 0.65f, startY + 32.dp.toPx(),
                            w, startY - 12.dp.toPx()
                        )
                    }
                    drawPath(
                        path = path,
                        color = colors[i % colors.size].copy(alpha = alpha * 1.15f),
                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            SkinPattern.HEXAGONS -> {
                val r = 18.dp.toPx()
                val dx = r * 1.72f
                val dy = r * 1.5f
                var row = 0
                var cy = r
                while (cy < h + r) {
                    var cx = if (row % 2 == 0) r else r + dx / 2f
                    while (cx < w + r) {
                        val path = Path().apply {
                            for (k in 0..5) {
                                val ang = (60.0 * k - 30.0) * PI / 180.0
                                val px = cx + (cos(ang) * r * 0.85f).toFloat()
                                val py = cy + (sin(ang) * r * 0.85f).toFloat()
                                if (k == 0) moveTo(px, py) else lineTo(px, py)
                            }
                            close()
                        }
                        drawPath(path, color = tint, style = Stroke(width = 1.2.dp.toPx()))
                        cx += dx
                    }
                    cy += dy
                    row++
                }
            }

            SkinPattern.HEARTS -> {
                val pts = listOf(
                    Triple(0.14f, 0.22f, 1.0f), Triple(0.40f, 0.16f, 0.75f), Triple(0.72f, 0.20f, 1.1f),
                    Triple(0.26f, 0.56f, 0.9f), Triple(0.60f, 0.48f, 1.15f), Triple(0.86f, 0.58f, 0.85f),
                    Triple(0.18f, 0.82f, 0.8f), Triple(0.50f, 0.84f, 1.0f), Triple(0.78f, 0.86f, 0.75f)
                )
                pts.forEach { (fx, fy, sc) ->
                    val cx = w * fx
                    val cy = h * fy
                    val s = 6.dp.toPx() * sc
                    val p = Path().apply {
                        moveTo(cx, cy + s)
                        cubicTo(cx - s * 1.4f, cy, cx - s * 1.2f, cy - s * 1.1f, cx, cy - s * 0.35f)
                        cubicTo(cx + s * 1.2f, cy - s * 1.1f, cx + s * 1.4f, cy, cx, cy + s)
                        close()
                    }
                    drawPath(p, color = tint)
                }
            }

            SkinPattern.MOON_CRESCENTS -> {
                val moons = listOf(
                    Triple(0.18f, 0.24f, 10f), Triple(0.76f, 0.22f, 12f),
                    Triple(0.48f, 0.62f, 14f), Triple(0.22f, 0.80f, 8f), Triple(0.82f, 0.78f, 9f)
                )
                moons.forEach { (fx, fy, rd) ->
                    val c = Offset(w * fx, h * fy)
                    val r = rd.dp.toPx()
                    drawCircle(tint, radius = r, center = c, style = Stroke(width = 2.dp.toPx()))
                    drawArc(
                        color = color.copy(alpha = (alpha * 1.2f).coerceAtMost(0.8f)),
                        startAngle = 210f,
                        sweepAngle = 220f,
                        useCenter = false,
                        topLeft = Offset(c.x - r * 0.7f, c.y - r * 0.7f),
                        size = Size(r * 1.4f, r * 1.4f),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            SkinPattern.BUBBLES -> {
                val orbs = listOf(
                    Triple(0.12f, 0.24f, 10f), Triple(0.28f, 0.14f, 6f), Triple(0.56f, 0.26f, 14f),
                    Triple(0.82f, 0.18f, 9f), Triple(0.20f, 0.66f, 13f), Triple(0.44f, 0.56f, 7f),
                    Triple(0.70f, 0.68f, 11f), Triple(0.88f, 0.54f, 6f), Triple(0.34f, 0.86f, 8f),
                    Triple(0.64f, 0.88f, 10f)
                )
                orbs.forEach { (fx, fy, rd) ->
                    val c = Offset(w * fx, h * fy)
                    val r = rd.dp.toPx()
                    drawCircle(tint, radius = r, center = c, style = Stroke(width = 1.6.dp.toPx()))
                    drawCircle(color.copy(alpha = (alpha * 1.3f).coerceAtMost(0.8f)), radius = r * 0.22f, center = Offset(c.x - r * 0.3f, c.y - r * 0.3f))
                }
            }

            SkinPattern.CIRCUIT -> {
                val strokes = 1.6.dp.toPx()
                val tracks = listOf(
                    listOf(0.0f to 0.22f, 0.26f to 0.22f, 0.34f to 0.34f, 0.54f to 0.34f),
                    listOf(1.0f to 0.28f, 0.72f to 0.28f, 0.64f to 0.18f, 0.48f to 0.18f),
                    listOf(0.0f to 0.72f, 0.22f to 0.72f, 0.32f to 0.58f, 0.62f to 0.58f),
                    listOf(1.0f to 0.76f, 0.74f to 0.76f, 0.66f to 0.86f, 0.36f to 0.86f)
                )
                tracks.forEach { pts ->
                    for (i in 0 until pts.size - 1) {
                        val a = Offset(w * pts[i].first, h * pts[i].second)
                        val b = Offset(w * pts[i + 1].first, h * pts[i + 1].second)
                        drawLine(tint, a, b, strokeWidth = strokes, cap = StrokeCap.Round)
                    }
                    val endPt = Offset(w * pts.last().first, h * pts.last().second)
                    drawCircle(color.copy(alpha = (alpha * 1.5f).coerceAtMost(0.9f)), radius = 3.2.dp.toPx(), center = endPt)
                }
            }

            SkinPattern.SUNBURST -> {
                val cx = w * 0.5f
                val cy = h * 0.5f
                val len = (w.coerceAtLeast(h)) * 0.8f
                val rays = 12
                for (i in 0 until rays) {
                    val ang = (i * (360.0 / rays)) * PI / 180.0
                    val ex = cx + (cos(ang) * len).toFloat()
                    val ey = cy + (sin(ang) * len).toFloat()
                    drawLine(tint, Offset(cx, cy), Offset(ex, ey), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                }
                drawCircle(color.copy(alpha = (alpha * 1.3f).coerceAtMost(0.8f)), radius = 14.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
            }

            SkinPattern.CLOUDS -> {
                val puffs = listOf(
                    Triple(0.18f, 0.24f, 1.0f), Triple(0.76f, 0.20f, 1.1f),
                    Triple(0.48f, 0.56f, 1.2f), Triple(0.20f, 0.82f, 0.9f), Triple(0.80f, 0.80f, 1.0f)
                )
                puffs.forEach { (fx, fy, sc) ->
                    val cx = w * fx
                    val cy = h * fy
                    val r = 10.dp.toPx() * sc
                    drawCircle(tint, radius = r * 0.9f, center = Offset(cx - r * 0.85f, cy))
                    drawCircle(tint, radius = r * 1.15f, center = Offset(cx, cy - r * 0.3f))
                    drawCircle(tint, radius = r * 0.85f, center = Offset(cx + r * 0.9f, cy))
                }
            }

            SkinPattern.CHECKER -> {
                val cell = 20.dp.toPx()
                val cols = (w / cell).toInt() + 1
                val rows = (h / cell).toInt() + 1
                for (r in 0..rows) {
                    for (c in 0..cols) {
                        if ((r + c) % 2 == 0) {
                            drawRect(
                                color = tint,
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell, cell)
                            )
                        }
                    }
                }
            }
        }
    }
}
