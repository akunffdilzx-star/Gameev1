package com.example.skins

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rank.RankTier
import com.example.ui.theme.CardRed
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxBlue
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.TextPrimary

enum class CosmeticKind(val fieldEquipped: String, val fieldOwned: String, val label: String) {
    TABLE("equippedSkin", "ownedSkins", "Tema Meja"),
    CARD("equippedCardSkin", "ownedCardSkins", "Kartu"),
    BORDER("equippedBorder", "ownedBorders", "Border"),
    NICKNAME("equippedNicknameSkin", "ownedNicknameSkins", "Nickname"),
    WIN_FX("equippedWinEffect", "ownedWinEffects", "Efek Menang")
}

// =====================================================================
// 1. CARD BACK & FRAME SKINS (12 Skins — UNO, Flip, No Mercy, Capsa!)
// =====================================================================
data class CardSkin(
    val id: String,
    val name: String,
    val shortBadge: String,
    val description: String,
    val rarity: SkinRarity,
    val unlockType: SkinUnlockType,
    val coinPrice: Int = 0,
    val requiredRankTier: RankTier? = null,
    val backTop: Color,
    val backBottom: Color,
    val ovalTop: Color,
    val ovalBottom: Color,
    val frameColor: Color,
    val rimHighlight: Color,
    val pattern: SkinPattern = SkinPattern.NONE,
    val patternColor: Color = Color.White,
    val isDefault: Boolean = false
) {
    val accentColor: Color get() = rimHighlight
}

object CardSkinCatalog {
    val DEFAULT = CardSkin(
        id = "",
        name = "Klasik Hitam",
        shortBadge = "Klasik",
        description = "Punggung kartu hitam klasik dengan oval merah menyala.",
        rarity = SkinRarity.COMMON,
        unlockType = SkinUnlockType.FREE,
        backTop = Color(0xFF141418),
        backBottom = Color(0xFF050507),
        ovalTop = Color(0xFFEA3509),
        ovalBottom = CardRed,
        frameColor = Color(0xFF141414),
        rimHighlight = Color(0xFFCBD5E1),
        isDefault = true
    )

    val all: List<CardSkin> = listOf(
        DEFAULT,
        CardSkin(
            id = "card_neon",
            name = "Neon Cyber",
            shortBadge = "Cyber",
            description = "Kartu grid elektrik biru-magenta futuristik.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            backTop = Color(0xFF081B3E),
            backBottom = Color(0xFF190830),
            ovalTop = Color(0xFF00F5FF),
            ovalBottom = Color(0xFF7C3AED),
            frameColor = Color(0xFF0B1F42),
            rimHighlight = Color(0xFF00F5FF),
            pattern = SkinPattern.GRID,
            patternColor = Color(0xFF00F5FF)
        ),
        CardSkin(
            id = "card_sakura",
            name = "Sakura Rose",
            shortBadge = "Sakura",
            description = "Kartu lembut bertabur kelopak bunga sakura.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            backTop = Color(0xFF471A36),
            backBottom = Color(0xFF210B21),
            ovalTop = Color(0xFFFF8FAB),
            ovalBottom = Color(0xFFDB2777),
            frameColor = Color(0xFF5A2143),
            rimHighlight = Color(0xFFFFC2D1),
            pattern = SkinPattern.PETALS,
            patternColor = Color(0xFFFFD6E0)
        ),
        CardSkin(
            id = "card_gold",
            name = "Emas Sultan",
            shortBadge = "Sultan",
            description = "Bingkai obsidian & foil emas 24 karat berkilau.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 300,
            backTop = Color(0xFF2B2009),
            backBottom = Color(0xFF120D03),
            ovalTop = Color(0xFFFFE57F),
            ovalBottom = Color(0xFFB45309),
            frameColor = Color(0xFFD4AF37),
            rimHighlight = Color(0xFFFFD700),
            pattern = SkinPattern.DIAMONDS,
            patternColor = Color(0xFFFDE68A)
        ),
        CardSkin(
            id = "card_lava",
            name = "Lava Vulkanik",
            shortBadge = "Lava",
            description = "Punggung kartu membara penuh percikan api.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 350,
            backTop = Color(0xFF4A100A),
            backBottom = Color(0xFF1A0505),
            ovalTop = Color(0xFFFF6D00),
            ovalBottom = Color(0xFFDC2626),
            frameColor = Color(0xFF7F1D1D),
            rimHighlight = Color(0xFFFBBF24),
            pattern = SkinPattern.EMBERS,
            patternColor = Color(0xFFFDE047)
        ),
        CardSkin(
            id = "card_atlantis",
            name = "Samudra Atlantis",
            shortBadge = "Atlantis",
            description = "Nuansa laut dalam pirus dengan riak ombak berkilau.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 350,
            backTop = Color(0xFF0A4757),
            backBottom = Color(0xFF04222D),
            ovalTop = Color(0xFF2DD4BF),
            ovalBottom = Color(0xFF0284C7),
            frameColor = Color(0xFF0E7490),
            rimHighlight = Color(0xFF5EEAD4),
            pattern = SkinPattern.WAVES,
            patternColor = Color(0xFF99F6E4)
        ),
        CardSkin(
            id = "card_matrix",
            name = "Kode Matrix",
            shortBadge = "Matrix",
            description = "Aliran kode hijau neon gelap untuk pemain taktis.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 500,
            backTop = Color(0xFF082E17),
            backBottom = Color(0xFF021108),
            ovalTop = Color(0xFF00FF66),
            ovalBottom = Color(0xFF047857),
            frameColor = Color(0xFF0F3D21),
            rimHighlight = Color(0xFF4ADE80),
            pattern = SkinPattern.MATRIX,
            patternColor = Color(0xFF4ADE80)
        ),
        CardSkin(
            id = "card_prism",
            name = "Hologram Prisma",
            shortBadge = "Prisma",
            description = "Pantulan kristal pelangi holografik super langka.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 600,
            backTop = Color(0xFF2B246E),
            backBottom = Color(0xFF1A1040),
            ovalTop = Color(0xFF67E8F9),
            ovalBottom = Color(0xFFF0ABFC),
            frameColor = Color(0xFF6366F1),
            rimHighlight = Color(0xFFFDE68A),
            pattern = SkinPattern.CRYSTALS,
            patternColor = Color(0xFFE0F2FE)
        ),
        // Rank / Season Exclusive Card Skins
        CardSkin(
            id = "card_perintis",
            name = "Zamrud Perintis",
            shortBadge = "Perintis",
            description = "Hadiah Season Tier Perintis+. Kilau zamrud alami.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.PERINTIS,
            backTop = Color(0xFF0C4A38),
            backBottom = Color(0xFF04241B),
            ovalTop = Color(0xFF34D399),
            ovalBottom = Color(0xFF059669),
            frameColor = Color(0xFF10B981),
            rimHighlight = Color(0xFFA7F3D0),
            pattern = SkinPattern.DIAMONDS,
            patternColor = Color(0xFF6EE7B7)
        ),
        CardSkin(
            id = "card_jawara",
            name = "Safir Jawara",
            shortBadge = "Jawara",
            description = "Hadiah Season Tier Jawara+. Biru safir berbintang.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.JAWARA,
            backTop = Color(0xFF0E3A7A),
            backBottom = Color(0xFF061B3D),
            ovalTop = Color(0xFF38BDF8),
            ovalBottom = Color(0xFF2563EB),
            frameColor = Color(0xFF38BDF8),
            rimHighlight = Color(0xFFE0F2FE),
            pattern = SkinPattern.STARS,
            patternColor = Color(0xFFBAE6FD)
        ),
        CardSkin(
            id = "card_panglima",
            name = "Delima Panglima",
            shortBadge = "Panglima",
            description = "Hadiah Season Tier Panglima+. Merah delima bangsawan.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.PANGLIMA,
            backTop = Color(0xFF5A1130),
            backBottom = Color(0xFF240714),
            ovalTop = Color(0xFFFB7185),
            ovalBottom = Color(0xFFE11D48),
            frameColor = Color(0xFFFB7185),
            rimHighlight = Color(0xFFFDE68A),
            pattern = SkinPattern.DIAMONDS,
            patternColor = Color(0xFFFECDD3)
        ),
        CardSkin(
            id = "card_abadi",
            name = "Aurora Abadi",
            shortBadge = "Abadi",
            description = "Hadiah Mitos Tier Abadi. Foil kosmik aurora penuh cahaya.",
            rarity = SkinRarity.MYTHIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.ABADI,
            backTop = Color(0xFF2D165E),
            backBottom = Color(0xFF0D2047),
            ovalTop = FluxPink,
            ovalBottom = FluxCyan,
            frameColor = FluxAmber,
            rimHighlight = FluxAmber,
            pattern = SkinPattern.AURORA,
            patternColor = FluxCyan
        )
    ) + CustomCosmeticsPack.extraCardSkins

    fun getById(id: String?): CardSkin {
        if (id.isNullOrBlank()) return DEFAULT
        return all.firstOrNull { it.id == id } ?: DEFAULT
    }

    fun isUnlocked(skin: CardSkin, ownedIds: List<String>, highestTier: RankTier): Boolean = when (skin.unlockType) {
        SkinUnlockType.FREE -> true
        SkinUnlockType.COINS -> ownedIds.contains(skin.id)
        SkinUnlockType.RANK -> ownedIds.contains(skin.id) || (skin.requiredRankTier?.let { highestTier.ordinal >= it.ordinal } ?: true)
    }
}

// =====================================================================
// 2. AVATAR BORDERS (14 Borders — Multi-stop gradient & glow rings!)
// =====================================================================
data class BorderSkin(
    val id: String,
    val name: String,
    val description: String,
    val rarity: SkinRarity,
    val unlockType: SkinUnlockType,
    val coinPrice: Int = 0,
    val requiredRankTier: RankTier? = null,
    val gradientColors: List<Color>,
    val glowColor: Color,
    val widthDp: Dp = 2.8.dp,
    val hasInnerRing: Boolean = false
)

object BorderSkinCatalog {
    val all: List<BorderSkin> = listOf(
        BorderSkin(
            id = RankTier.PEMULA.borderId,
            name = "Perak Pemula",
            description = "Bingkai perak bersih standar pejuang baru.",
            rarity = SkinRarity.COMMON,
            unlockType = SkinUnlockType.FREE,
            gradientColors = listOf(Color(0xFFCBD5E1), Color(0xFF64748B)),
            glowColor = Color(0xFF94A3B8)
        ),
        BorderSkin(
            id = "border_neon_rainbow",
            name = "Pelangi Neon",
            description = "Cincin gradasi biru, ungu, dan pink menyala.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            gradientColors = listOf(FluxCyan, FluxPurple, FluxPink, FluxAmber),
            glowColor = FluxPink,
            widthDp = 3.dp
        ),
        BorderSkin(
            id = "border_sakura",
            name = "Bunga Sakura",
            description = "Bingkai kelopak merah muda lembut dan elegan.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 200,
            gradientColors = listOf(Color(0xFFFFC2D1), Color(0xFFFF6B9D), Color(0xFFC084FC)),
            glowColor = Color(0xFFFF8FAB),
            widthDp = 3.dp
        ),
        BorderSkin(
            id = "border_ice",
            name = "Es Nordik",
            description = "Kristal biru arktik super jernih berkilau.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 280,
            gradientColors = listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFF0284C7)),
            glowColor = Color(0xFF7DD3FC),
            widthDp = 3.dp
        ),
        BorderSkin(
            id = "border_magma",
            name = "Api Magma",
            description = "Cincin lava merah menyala bertepi bara emas.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 300,
            gradientColors = listOf(Color(0xFFFDE047), Color(0xFFFF5722), Color(0xFF991B1B)),
            glowColor = Color(0xFFFF5722),
            widthDp = 3.2.dp,
            hasInnerRing = true
        ),
        BorderSkin(
            id = "border_cyber",
            name = "Petir Cyber",
            description = "Sirkuit neon ganda cyan & magenta berdaya tinggi.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 450,
            gradientColors = listOf(Color(0xFF00F5FF), Color(0xFF3B82F6), Color(0xFFFF00A8)),
            glowColor = Color(0xFF00F5FF),
            widthDp = 3.2.dp,
            hasInnerRing = true
        ),
        BorderSkin(
            id = "border_sultan",
            name = "Sultan 24K",
            description = "Bingkai emas murni ganda untuk pemain VIP.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 550,
            gradientColors = listOf(Color(0xFFFEF08A), Color(0xFFFFD700), Color(0xFFB45309), Color(0xFFFFD700)),
            glowColor = Color(0xFFFFD700),
            widthDp = 3.6.dp,
            hasInnerRing = true
        ),
        // Rank / Season Exclusive Borders
        BorderSkin(
            id = RankTier.PERINTIS.borderId,
            name = "Zamrud Perintis",
            description = "Hadiah Season Tier Perintis.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.PERINTIS,
            gradientColors = listOf(Color(0xFF6EE7B7), Color(0xFF10B981), Color(0xFF047857)),
            glowColor = FluxMint,
            widthDp = 3.dp
        ),
        BorderSkin(
            id = RankTier.JAWARA.borderId,
            name = "Safir Jawara",
            description = "Hadiah Season Tier Jawara.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.JAWARA,
            gradientColors = listOf(Color(0xFFBAE6FD), Color(0xFF38BDF8), Color(0xFF1D4ED8)),
            glowColor = Color(0xFF38BDF8),
            widthDp = 3.2.dp
        ),
        BorderSkin(
            id = RankTier.KESATRIA.borderId,
            name = "Ametis Kesatria",
            description = "Hadiah Season Tier Kesatria.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.KESATRIA,
            gradientColors = listOf(Color(0xFFE9D5FF), Color(0xFFA855F7), Color(0xFF6D28D9)),
            glowColor = Color(0xFFA855F7),
            widthDp = 3.2.dp,
            hasInnerRing = true
        ),
        BorderSkin(
            id = RankTier.PANGLIMA.borderId,
            name = "Delima Panglima",
            description = "Hadiah Season Tier Panglima.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.PANGLIMA,
            gradientColors = listOf(Color(0xFFFECDD3), Color(0xFFFB7185), Color(0xFFBE123C)),
            glowColor = Color(0xFFFB7185),
            widthDp = 3.4.dp,
            hasInnerRing = true
        ),
        BorderSkin(
            id = RankTier.MAHARAJA.borderId,
            name = "Emas Maharaja",
            description = "Hadiah Season Tier Maharaja.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.MAHARAJA,
            gradientColors = listOf(Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFF92400E), Color(0xFFFCD34D)),
            glowColor = FluxAmber,
            widthDp = 3.5.dp,
            hasInnerRing = true
        ),
        BorderSkin(
            id = RankTier.DEWATA.borderId,
            name = "Aurora Dewata",
            description = "Hadiah Season Tier Dewata.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.DEWATA,
            gradientColors = listOf(Color(0xFFFFFFFF), Color(0xFF22D3EE), Color(0xFF3B82F6), Color(0xFFA5F3FC)),
            glowColor = Color(0xFF22D3EE),
            widthDp = 3.6.dp,
            hasInnerRing = true
        ),
        BorderSkin(
            id = RankTier.ABADI.borderId,
            name = "Kosmik Abadi",
            description = "Hadiah Mitos tertinggi Tier Abadi.",
            rarity = SkinRarity.MYTHIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.ABADI,
            gradientColors = listOf(FluxCyan, FluxPurple, FluxPink, FluxAmber, FluxCyan),
            glowColor = FluxPink,
            widthDp = 4.dp,
            hasInnerRing = true
        )
    ) + CustomCosmeticsPack.extraBorderSkins

    fun getById(id: String?): BorderSkin =
        all.firstOrNull { it.id == id } ?: all.first()

    fun isUnlocked(skin: BorderSkin, ownedIds: List<String>, highestTier: RankTier): Boolean = when (skin.unlockType) {
        SkinUnlockType.FREE -> true
        SkinUnlockType.COINS -> ownedIds.contains(skin.id)
        SkinUnlockType.RANK -> ownedIds.contains(skin.id) || (skin.requiredRankTier?.let { highestTier.ordinal >= it.ordinal } ?: true)
    }
}

// =====================================================================
// 3. NICKNAME SKINS (12 Gradient & Glow Name Styles!)
// =====================================================================
data class NicknameSkin(
    val id: String,
    val name: String,
    val description: String,
    val rarity: SkinRarity,
    val unlockType: SkinUnlockType,
    val coinPrice: Int = 0,
    val requiredRankTier: RankTier? = null,
    val gradientColors: List<Color>,
    val glowColor: Color = Color.Transparent,
    val badgeSymbol: String = "",
    val isDefault: Boolean = false
)

object NicknameSkinCatalog {
    val DEFAULT = NicknameSkin(
        id = "",
        name = "Putih Klasik",
        description = "Warna teks nama putih jernih standar.",
        rarity = SkinRarity.COMMON,
        unlockType = SkinUnlockType.FREE,
        gradientColors = listOf(TextPrimary, TextPrimary),
        isDefault = true
    )

    val all: List<NicknameSkin> = listOf(
        DEFAULT,
        NicknameSkin(
            id = "nick_cyan",
            name = "Cyan Neon",
            description = "Gradasi biru langit dan cyan bercahaya.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            gradientColors = listOf(Color(0xFF67E8F9), FluxBlue, Color(0xFF22D3EE)),
            glowColor = FluxCyan,
            badgeSymbol = "◈"
        ),
        NicknameSkin(
            id = "nick_sakura",
            name = "Sakura Pink",
            description = "Teks lembut pink sakura dan ungu pastel.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            gradientColors = listOf(Color(0xFFFFE5EC), Color(0xFFFF8FAB), Color(0xFFC084FC)),
            glowColor = Color(0xFFFF8FAB),
            badgeSymbol = "✿"
        ),
        NicknameSkin(
            id = "nick_mint",
            name = "Mint Elektrik",
            description = "Hijau mint neon tajam berenergi.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 250,
            gradientColors = listOf(Color(0xFFBBF7D0), Color(0xFF10B981), Color(0xFF2DD4BF)),
            glowColor = FluxMint,
            badgeSymbol = "✦"
        ),
        NicknameSkin(
            id = "nick_fire",
            name = "Api Emas",
            description = "Gradasi bara merah, oranye, dan kuning api.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 250,
            gradientColors = listOf(Color(0xFFFEF08A), Color(0xFFF97316), Color(0xFFEF4444)),
            glowColor = FluxCoral,
            badgeSymbol = "🔥"
        ),
        NicknameSkin(
            id = "nick_rainbow",
            name = "Pelangi Pesta",
            description = "Nama warna-warni meriah penuh keceriaan.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 450,
            gradientColors = listOf(Color(0xFFFF4D6D), Color(0xFFFFC300), Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFA855F7)),
            glowColor = FluxPink,
            badgeSymbol = "★"
        ),
        NicknameSkin(
            id = "nick_gold",
            name = "Emas 24K",
            description = "Kilau emas mewah bak juara dunia.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 500,
            gradientColors = listOf(Color(0xFFFFFBEB), Color(0xFFFFD700), Color(0xFFD97706), Color(0xFFFEF08A)),
            glowColor = Color(0xFFFFD700),
            badgeSymbol = "♛"
        ),
        NicknameSkin(
            id = "nick_holo",
            name = "Hologram",
            description = "Nama kristal cyan-ungu-pink holografik.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 600,
            gradientColors = listOf(Color(0xFF67E8F9), Color(0xFFE879F9), Color(0xFFFDE68A), Color(0xFF67E8F9)),
            glowColor = Color(0xFFE879F9),
            badgeSymbol = "❖"
        ),
        // Rank / Season Exclusive Nickname Skins
        NicknameSkin(
            id = "nick_kesatria",
            name = "Perisai Kesatria",
            description = "Hadiah Season Tier Kesatria+. Ungu ametis berkilau.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.KESATRIA,
            gradientColors = listOf(Color(0xFFF3E8FF), Color(0xFFA855F7), Color(0xFF6366F1)),
            glowColor = Color(0xFFA855F7),
            badgeSymbol = "🛡"
        ),
        NicknameSkin(
            id = "nick_panglima",
            name = "Bara Panglima",
            description = "Hadiah Season Tier Panglima+. Merah delima elit.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.PANGLIMA,
            gradientColors = listOf(Color(0xFFFFE4E6), Color(0xFFFB7185), Color(0xFFE11D48)),
            glowColor = Color(0xFFFB7185),
            badgeSymbol = "⚔"
        ),
        NicknameSkin(
            id = "nick_dewata",
            name = "Sinar Dewata",
            description = "Hadiah Season Tier Dewata+. Kilau langit legendaris.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.DEWATA,
            gradientColors = listOf(Color(0xFFFFFFFF), Color(0xFF22D3EE), Color(0xFF38BDF8), Color(0xFFA5F3FC)),
            glowColor = Color(0xFF22D3EE),
            badgeSymbol = "⚡"
        ),
        NicknameSkin(
            id = "nick_abadi",
            name = "Kosmik Abadi",
            description = "Hadiah Mitos Tier Abadi. Aurora kosmik bercahaya penuh.",
            rarity = SkinRarity.MYTHIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.ABADI,
            gradientColors = listOf(FluxCyan, FluxPink, FluxAmber, FluxPurple, FluxCyan),
            glowColor = FluxAmber,
            badgeSymbol = "👑"
        )
    ) + CustomCosmeticsPack.extraNicknameSkins

    fun getById(id: String?): NicknameSkin {
        if (id.isNullOrBlank()) return DEFAULT
        return all.firstOrNull { it.id == id } ?: DEFAULT
    }

    fun isUnlocked(skin: NicknameSkin, ownedIds: List<String>, highestTier: RankTier): Boolean = when (skin.unlockType) {
        SkinUnlockType.FREE -> true
        SkinUnlockType.COINS -> ownedIds.contains(skin.id)
        SkinUnlockType.RANK -> ownedIds.contains(skin.id) || (skin.requiredRankTier?.let { highestTier.ordinal >= it.ordinal } ?: true)
    }
}

// =====================================================================
// 4. VICTORY & BANNER EFFECTS (10 Effects!)
// =====================================================================
data class WinEffectSkin(
    val id: String,
    val name: String,
    val shortBadge: String,
    val description: String,
    val rarity: SkinRarity,
    val unlockType: SkinUnlockType,
    val coinPrice: Int = 0,
    val requiredRankTier: RankTier? = null,
    val pattern: SkinPattern,
    val primaryColor: Color,
    val secondaryColor: Color,
    val iconEmoji: String,
    val isDefault: Boolean = false
)

object WinEffectCatalog {
    val DEFAULT = WinEffectSkin(
        id = "",
        name = "Konfeti Klasik",
        shortBadge = "Konfeti",
        description = "Efek konfeti pesta standar saat menang & profil.",
        rarity = SkinRarity.COMMON,
        unlockType = SkinUnlockType.FREE,
        pattern = SkinPattern.CONFETTI,
        primaryColor = FluxCyan,
        secondaryColor = FluxPink,
        iconEmoji = "🎉",
        isDefault = true
    )

    val all: List<WinEffectSkin> = listOf(
        DEFAULT,
        WinEffectSkin(
            id = "fx_stars",
            name = "Bintang Berkilau",
            shortBadge = "Bintang",
            description = "Taburan bintang perak & biru saat tampil di profil.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.FREE,
            pattern = SkinPattern.STARS,
            primaryColor = Color(0xFF7DD3FC),
            secondaryColor = Color(0xFFFFFFFF),
            iconEmoji = "✨"
        ),
        WinEffectSkin(
            id = "fx_petals",
            name = "Kelopak Sakura",
            shortBadge = "Sakura",
            description = "Kelopak bunga pink lembut menghiasi kartu & profil.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 250,
            pattern = SkinPattern.PETALS,
            primaryColor = Color(0xFFFF8FAB),
            secondaryColor = Color(0xFFFFC2D1),
            iconEmoji = "🌸"
        ),
        WinEffectSkin(
            id = "fx_embers",
            name = "Bara Api",
            shortBadge = "Api",
            description = "Percikan api vulkanik menyala di banner profil.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 350,
            pattern = SkinPattern.EMBERS,
            primaryColor = Color(0xFFFF5722),
            secondaryColor = Color(0xFFFACC15),
            iconEmoji = "🔥"
        ),
        WinEffectSkin(
            id = "fx_lightning",
            name = "Petir Kemenangan",
            shortBadge = "Petir",
            description = "Kilatan halilintar kuning tajam penuh adrenalin.",
            rarity = SkinRarity.EPIC,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 450,
            pattern = SkinPattern.LIGHTNING,
            primaryColor = Color(0xFFFACC15),
            secondaryColor = Color(0xFF60A5FA),
            iconEmoji = "⚡"
        ),
        WinEffectSkin(
            id = "fx_gold_rain",
            name = "Hujan Emas",
            shortBadge = "Emas",
            description = "Kemewahan kilau berlian & emas 24K.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.COINS,
            coinPrice = 500,
            pattern = SkinPattern.DIAMONDS,
            primaryColor = Color(0xFFFFD700),
            secondaryColor = Color(0xFFFEF08A),
            iconEmoji = "💎"
        ),
        // Rank / Season Exclusive Win Effects
        WinEffectSkin(
            id = "fx_jawara",
            name = "Kilau Jawara",
            shortBadge = "Jawara",
            description = "Hadiah Season Tier Jawara+. Aura bintang safir.",
            rarity = SkinRarity.RARE,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.JAWARA,
            pattern = SkinPattern.STARS,
            primaryColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFFBAE6FD),
            iconEmoji = "🌟"
        ),
        WinEffectSkin(
            id = "fx_maharaja",
            name = "Mahkota Maharaja",
            shortBadge = "Maharaja",
            description = "Hadiah Season Tier Maharaja+. Aura api keemasan.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.MAHARAJA,
            pattern = SkinPattern.EMBERS,
            primaryColor = FluxAmber,
            secondaryColor = Color(0xFFFEF08A),
            iconEmoji = "👑"
        ),
        WinEffectSkin(
            id = "fx_dewata",
            name = "Aurora Dewata",
            shortBadge = "Dewata",
            description = "Hadiah Season Tier Dewata+. Kilatan langit abadi.",
            rarity = SkinRarity.LEGENDARY,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.DEWATA,
            pattern = SkinPattern.LIGHTNING,
            primaryColor = Color(0xFF22D3EE),
            secondaryColor = Color(0xFFFFFFFF),
            iconEmoji = "☄️"
        ),
        WinEffectSkin(
            id = "fx_abadi",
            name = "Supernova Abadi",
            shortBadge = "Abadi",
            description = "Hadiah Mitos Tier Abadi. Pita aurora penuh warna!",
            rarity = SkinRarity.MYTHIC,
            unlockType = SkinUnlockType.RANK,
            requiredRankTier = RankTier.ABADI,
            pattern = SkinPattern.AURORA,
            primaryColor = FluxPink,
            secondaryColor = FluxCyan,
            iconEmoji = "🌌"
        )
    ) + CustomCosmeticsPack.extraWinEffects

    fun getById(id: String?): WinEffectSkin {
        if (id.isNullOrBlank()) return DEFAULT
        return all.firstOrNull { it.id == id } ?: DEFAULT
    }

    fun isUnlocked(skin: WinEffectSkin, ownedIds: List<String>, highestTier: RankTier): Boolean = when (skin.unlockType) {
        SkinUnlockType.FREE -> true
        SkinUnlockType.COINS -> ownedIds.contains(skin.id)
        SkinUnlockType.RANK -> ownedIds.contains(skin.id) || (skin.requiredRankTier?.let { highestTier.ordinal >= it.ordinal } ?: true)
    }
}

// =====================================================================
// CompositionLocals for Live App-Wide Cosmetics
// =====================================================================
val LocalActiveCardSkin = staticCompositionLocalOf { CardSkinCatalog.DEFAULT }
val LocalActiveNicknameSkin = staticCompositionLocalOf { NicknameSkinCatalog.DEFAULT }
val LocalActiveBorderSkin = staticCompositionLocalOf { BorderSkinCatalog.all.first() }
val LocalActiveWinEffect = staticCompositionLocalOf { WinEffectCatalog.DEFAULT }

// =====================================================================
// Reusable Visual Components
// =====================================================================
@Composable
fun StyledAvatarFrame(
    borderSkin: BorderSkin,
    modifier: Modifier = Modifier,
    innerContent: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = if (borderSkin.rarity.ordinal >= SkinRarity.EPIC.ordinal) 10.dp else 4.dp,
                shape = CircleShape,
                ambientColor = borderSkin.glowColor,
                spotColor = borderSkin.glowColor
            )
            .clip(CircleShape)
            .border(
                width = borderSkin.widthDp,
                brush = Brush.sweepGradient(borderSkin.gradientColors),
                shape = CircleShape
            )
            .padding(if (borderSkin.hasInnerRing) 2.5.dp else 2.dp)
            .then(
                if (borderSkin.hasInnerRing) {
                    Modifier
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                        .padding(1.5.dp)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        innerContent()
    }
}

@Composable
fun StyledNicknameText(
    text: String,
    nicknameSkin: NicknameSkin,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight = FontWeight.Bold,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    showBadge: Boolean = true
) {
    val mergedStyle = if (nicknameSkin.isDefault) {
        style.copy(fontWeight = fontWeight, color = TextPrimary)
    } else {
        style.copy(
            fontWeight = fontWeight,
            brush = Brush.linearGradient(nicknameSkin.gradientColors),
            shadow = if (nicknameSkin.glowColor != Color.Transparent) {
                Shadow(
                    color = nicknameSkin.glowColor.copy(alpha = 0.55f),
                    offset = Offset(0f, 0f),
                    blurRadius = 10f
                )
            } else {
                null
            }
        )
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (showBadge && nicknameSkin.badgeSymbol.isNotBlank()) {
            Text(
                text = nicknameSkin.badgeSymbol,
                fontSize = (style.fontSize.value.takeIf { it > 0 } ?: 14f).sp,
                color = nicknameSkin.gradientColors.first()
            )
        }
        Text(
            text = text,
            style = mergedStyle,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}

@Composable
fun CardSkinMiniBack(
    skin: CardSkin,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .background(skin.frameColor)
            .border(1.2.dp, skin.rimHighlight.copy(alpha = 0.85f), androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .padding(3.5.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(7.dp))
            .background(Brush.linearGradient(listOf(skin.backTop, skin.backBottom)))
    ) {
        SkinPatternOverlay(pattern = skin.pattern, color = skin.patternColor, alpha = 0.34f)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ovalW = size.width * 0.84f
            val ovalH = size.height * 0.56f
            val left = (size.width - ovalW) / 2f
            val top = (size.height - ovalH) / 2f
            drawOval(
                brush = Brush.verticalGradient(listOf(skin.ovalTop, skin.ovalBottom)),
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(ovalW, ovalH)
            )
            drawOval(
                color = skin.rimHighlight.copy(alpha = 0.9f),
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(ovalW, ovalH),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6f)
            )
        }
    }
}
