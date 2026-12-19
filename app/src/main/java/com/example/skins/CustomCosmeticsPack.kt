package com.example.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/**
 * Handcrafted original expansion packs bringing total cosmetics to exactly 250 items:
 * - Table skins: 24 + 56 = 80
 * - Card skins: 12 + 33 = 45
 * - Border skins: 14 + 31 = 45
 * - Nickname skins: 12 + 28 = 40
 * - Win Effect skins: 10 + 30 = 40
 * Total = 250
 */
object CustomCosmeticsPack {

    private fun card(
        id: String, name: String, badge: String, desc: String,
        rarity: SkinRarity, unlock: SkinUnlockType, price: Int,
        pattern: SkinPattern, cTop: Long, cBot: Long, rim: Long
    ): CardSkin {
        val top = Color(cTop)
        val bot = Color(cBot)
        val r = Color(rim)
        return CardSkin(
            id = id, name = name, shortBadge = badge, description = desc,
            rarity = rarity, unlockType = unlock, coinPrice = price,
            backTop = lerp(bot, Color.Black, 0.35f),
            backBottom = lerp(bot, Color.Black, 0.72f),
            ovalTop = top, ovalBottom = bot,
            frameColor = lerp(bot, Color.Black, 0.55f),
            rimHighlight = r, pattern = pattern, patternColor = r
        )
    }

    private fun border(
        id: String, name: String, desc: String,
        rarity: SkinRarity, unlock: SkinUnlockType, price: Int,
        c1: Long, c2: Long, c3: Long, inner: Boolean = false
    ): BorderSkin = BorderSkin(
        id = id, name = name, description = desc,
        rarity = rarity, unlockType = unlock, coinPrice = price,
        gradientColors = listOf(Color(c1), Color(c2), Color(c3), Color(c1)),
        glowColor = Color(c2),
        widthDp = if (inner) 3.4.dp else 3.0.dp,
        hasInnerRing = inner
    )

    private fun nick(
        id: String, name: String, desc: String,
        rarity: SkinRarity, unlock: SkinUnlockType, price: Int,
        c1: Long, c2: Long, c3: Long, symbol: String
    ): NicknameSkin = NicknameSkin(
        id = id, name = name, description = desc,
        rarity = rarity, unlockType = unlock, coinPrice = price,
        gradientColors = listOf(Color(c1), Color(c2), Color(c3)),
        glowColor = Color(c2),
        badgeSymbol = symbol
    )

    private fun fx(
        id: String, name: String, badge: String, desc: String,
        rarity: SkinRarity, unlock: SkinUnlockType, price: Int,
        pattern: SkinPattern, c1: Long, c2: Long, emoji: String
    ): WinEffectSkin = WinEffectSkin(
        id = id, name = name, shortBadge = badge, description = desc,
        rarity = rarity, unlockType = unlock, coinPrice = price,
        pattern = pattern, primaryColor = Color(c1), secondaryColor = Color(c2), iconEmoji = emoji
    )

    // 33 Custom Card Skins (12 + 33 = 45)
    val extraCardSkins: List<CardSkin> = listOf(
        card("cd_garuda", "Kartu Garuda", "Garuda", "Punggung kartu merah-emas kebanggaan Nusantara.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 480, SkinPattern.SUNBURST, 0xFFFFD54F, 0xFFB91C1C, 0xFFFFF8E1),
        card("cd_batik", "Batik Biru", "Batik", "Corak awan Megamendung di balik kartu.", SkinRarity.EPIC, SkinUnlockType.COINS, 320, SkinPattern.CLOUDS, 0xFF60A5FA, 0xFF1E3A8A, 0xFFBAE6FD),
        card("cd_wayang", "Foil Wayang", "Wayang", "Bingkai cokelat keraton dengan ukiran emas.", SkinRarity.EPIC, SkinUnlockType.COINS, 340, SkinPattern.DIAMONDS, 0xFFFBBF24, 0xFF78350F, 0xFFFEF3C7),
        card("cd_raja_ampat", "Laguna Papua", "Papua", "Warna pirus laut Raja Ampat berombak lembut.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.WAVES, 0xFF2DD4BF, 0xFF0369A1, 0xFFCCFBF1),
        card("cd_bromo", "Kabut Bromo", "Bromo", "Gradasi fajar jingga dan ungu pegunungan.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.CLOUDS, 0xFFFB923C, 0xFF6D28D9, 0xFFFDE68A),
        card("cd_cendol", "Cendol Manis", "Cendol", "Kartu hijau pandan bertabur bulir segar.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.BUBBLES, 0xFF4ADE80, 0xFF854D0E, 0xFFDCFCE7),
        card("cd_kopi", "Kopi Aren", "Kopi", "Nuansa cokelat espresso hangat & krim.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.BUBBLES, 0xFFD4A373, 0xFF4A2C1D, 0xFFFEFAE0),
        card("cd_tokyo", "Cyber Tokyo", "Tokyo", "Sirkuit neon pink-cyan jalanan Shibuya.", SkinRarity.EPIC, SkinUnlockType.COINS, 380, SkinPattern.CIRCUIT, 0xFFFF2E93, 0xFF0891B2, 0xFF67E8F9),
        card("cd_vapor", "Vaporwave", "Vapor", "Kartu grid ungu-biru era kaset retro.", SkinRarity.RARE, SkinUnlockType.COINS, 220, SkinPattern.GRID, 0xFFFF71CE, 0xFF4F46E5, 0xFF01CDFE),
        card("cd_mecha", "Mecha 01", "Mecha", "Pola sarang lebah ungu-hijau robot tempur.", SkinRarity.EPIC, SkinUnlockType.COINS, 360, SkinPattern.HEXAGONS, 0xFFA855F7, 0xFF3F6212, 0xFFA3E635),
        card("cd_bulan", "Sabit Perak", "Bulan", "Kartu malam bertabur bulan sabit perak.", SkinRarity.RARE, SkinUnlockType.COINS, 240, SkinPattern.MOON_CRESCENTS, 0xFFE2E8F0, 0xFF334155, 0xFF7DD3FC),
        card("cd_kuantum", "Kuantum Core", "Kuantum", "Heksagon energi biru listrik super terang.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 520, SkinPattern.HEXAGONS, 0xFF00F5FF, 0xFF1D4ED8, 0xFFE0F2FE),
        card("cd_arcade", "Arcade Pixel", "Arcade", "Papan catur retro merah-kuning-biru.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.CHECKER, 0xFFFB7185, 0xFF1D4ED8, 0xFFFACC15),
        card("cd_steam", "Steampunk", "Steam", "Sirkuit tembaga mesin uap klasik.", SkinRarity.EPIC, SkinUnlockType.COINS, 350, SkinPattern.CIRCUIT, 0xFFCD7F32, 0xFF451A03, 0xFFFDE68A),
        card("cd_naga", "Sisik Naga", "Naga", "Sisik hijau giok bertabur garis emas.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 540, SkinPattern.HEXAGONS, 0xFF10B981, 0xFF064E3B, 0xFFFDE68A),
        card("cd_samurai", "Pedang Merah", "Samurai", "Belahan merah crimson berhiaskan kelopak.", SkinRarity.EPIC, SkinUnlockType.COINS, 360, SkinPattern.PETALS, 0xFFEF4444, 0xFF450A0A, 0xFFFCA5A5),
        card("cd_anubis", "Emas Mesir", "Anubis", "Belian emas kuno dan biru lapis lazuli.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 500, SkinPattern.DIAMONDS, 0xFFF59E0B, 0xFF1E3A8A, 0xFFFEF3C7),
        card("cd_lentera", "Lentera Merah", "Lentera", "Merah keberuntungan dengan aksen kuning.", SkinRarity.RARE, SkinUnlockType.COINS, 260, SkinPattern.SUNBURST, 0xFFFF4D4F, 0xFF991B1B, 0xFFFACC15),
        card("cd_vampir", "Beludru Darah", "Vampir", "Kartu ungu-merah gelap bermotif hati.", SkinRarity.EPIC, SkinUnlockType.COINS, 340, SkinPattern.HEARTS, 0xFFBE123C, 0xFF3B0764, 0xFFFDA4AF),
        card("cd_salju", "Kristal Salju", "Salju", "Bunga es arktik berkilau biru jernih.", SkinRarity.RARE, SkinUnlockType.COINS, 250, SkinPattern.CRYSTALS, 0xFF7DD3FC, 0xFF0C4A6E, 0xFFF0F9FF),
        card("cd_bajak_laut", "Kompas Laut", "Laut", "Ombak samudra & aksen kayu perunggu.", SkinRarity.RARE, SkinUnlockType.COINS, 240, SkinPattern.WAVES, 0xFFF59E0B, 0xFF1E3A5F, 0xFF38BDF8),
        card("cd_ninja", "Bayangan Cyan", "Ninja", "Kilatan petir cyan di atas hitam pekat.", SkinRarity.EPIC, SkinUnlockType.COINS, 370, SkinPattern.LIGHTNING, 0xFF22D3EE, 0xFF0F172A, 0xFF67E8F9),
        card("cd_phoenix", "Api Phoenix", "Phoenix", "Sayap bara oranye-merah berkilau mitos.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 680, SkinPattern.EMBERS, 0xFFFF6D00, 0xFF991B1B, 0xFFFFF59D),
        card("cd_bambu", "Daun Bambu", "Bambu", "Garis hijau embun alam yang menenangkan.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.MATRIX, 0xFF4ADE80, 0xFF14532D, 0xFFBBF7D0),
        card("cd_kristal", "Ametis Gua", "Ametis", "Pantulan kristal ungu dan biru safir.", SkinRarity.EPIC, SkinUnlockType.COINS, 330, SkinPattern.CRYSTALS, 0xFFA78BFA, 0xFF312E81, 0xFFEDE9FE),
        card("cd_sahara", "Pasir Sahara", "Sahara", "Gelombang pasir emas gurun hangat.", SkinRarity.RARE, SkinUnlockType.COINS, 220, SkinPattern.WAVES, 0xFFFBBF24, 0xFF92400E, 0xFFFEF3C7),
        card("cd_pelangi", "Pesta Pelangi", "Pelangi", "Taburan konfeti warna-warni penuh tawa.", SkinRarity.EPIC, SkinUnlockType.COINS, 390, SkinPattern.CONFETTI, 0xFFFF6B6B, 0xFF6D28D9, 0xFFFFE66D),
        card("cd_mochi", "Mochi Pink", "Mochi", "Hati manis pink stroberi menggemaskan.", SkinRarity.RARE, SkinUnlockType.COINS, 230, SkinPattern.HEARTS, 0xFFFF8FAB, 0xFF9D174D, 0xFFFFE4E6),
        card("cd_boba", "Boba Susu", "Boba", "Buih mutiara cokelat susu yang hangat.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.BUBBLES, 0xFFE0A96D, 0xFF5C3A21, 0xFFFEF3C7),
        card("cd_lemon", "Soda Lemon", "Lemon", "Kuning sitrus cerah berbuih dingin.", SkinRarity.RARE, SkinUnlockType.COINS, 210, SkinPattern.BUBBLES, 0xFFFACC15, 0xFF4D7C0F, 0xFFFEF9C3),
        card("cd_donat", "Donat Meses", "Donat", "Pink glaze manis dengan taburan warna.", SkinRarity.RARE, SkinUnlockType.COINS, 240, SkinPattern.CONFETTI, 0xFFFF66B2, 0xFF5B21B6, 0xFFFDE047),
        card("cd_kucing", "Kucing Galaksi", "Kucing", "Bintang hati ungu neon luar angkasa.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 510, SkinPattern.HEARTS, 0xFFF472B6, 0xFF312E81, 0xFF67E8F9),
        card("cd_hantu", "Hantu Glow", "Hantu", "Sabit neon hijau-ungu lucu misterius.", SkinRarity.EPIC, SkinUnlockType.COINS, 350, SkinPattern.MOON_CRESCENTS, 0xFF4ADE80, 0xFF581C87, 0xFFD9F99D)
    )

    // 31 Custom Border Skins (14 + 31 = 45)
    val extraBorderSkins: List<BorderSkin> = listOf(
        border("bd_garuda", "Sayap Garuda", "Lingkaran merah-emas berkilau kebanggaan Nusantara.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 480, 0xFFFFD54F, 0xFFDC2626, 0xFFFFF8E1, true),
        border("bd_batik", "Awan Batik", "Gradasi biru indigo & putih awan klasik.", SkinRarity.RARE, SkinUnlockType.FREE, 0, 0xFF60A5FA, 0xFF1D4ED8, 0xFFBAE6FD),
        border("bd_ampat", "Pirus Papua", "Cincin bening biru laut Raja Ampat.", SkinRarity.EPIC, SkinUnlockType.COINS, 290, 0xFF2DD4BF, 0xFF0284C7, 0xFFA7F3D0, true),
        border("bd_bromo", "Fajar Bromo", "Cahaya jingga-ungu puncak gunung pagi.", SkinRarity.RARE, SkinUnlockType.FREE, 0, 0xFFFB923C, 0xFF9333EA, 0xFFFDE68A),
        border("bd_krakatau", "Lava Krakatau", "Aura merah bara membara ganda.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 460, 0xFFFF5722, 0xFFB91C1C, 0xFFFDE047, true),
        border("bd_kopi", "Krim Espresso", "Bingkai cokelat kopi & krem hangat.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, 0xFFD4A373, 0xFF7F4F24, 0xFFFEFAE0),
        border("bd_cendol", "Pandan Gula", "Segar hijau daun pandan & amber manis.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, 0xFF4ADE80, 0xFFA16207, 0xFFDCFCE7),
        border("bd_tokyo", "Neon Tokyo", "Cincin elektrik pink Shinjuku & cyan.", SkinRarity.EPIC, SkinUnlockType.COINS, 340, 0xFFFF2E93, 0xFF00E5FF, 0xFFFDE047, true),
        border("bd_vapor", "Vapor Grid", "Bingkai retro pastel magenta-biru.", SkinRarity.RARE, SkinUnlockType.COINS, 210, 0xFFFF71CE, 0xFF01CDFE, 0xFFB967FF),
        border("bd_mecha", "Unit Mecha", "Ring baja ungu-hijau neon robotik.", SkinRarity.EPIC, SkinUnlockType.COINS, 360, 0xFFA855F7, 0xFF84CC16, 0xFF6D28D9, true),
        border("bd_andromeda", "Spiral Galaksi", "Orbita bintang ungu-biru-cyan bercahaya.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 520, 0xFF818CF8, 0xFFE879F9, 0xFF67E8F9, true),
        border("bd_bulan", "Cincin Bulan", "Perak bersih dengan pantulan biru pucat.", SkinRarity.RARE, SkinUnlockType.FREE, 0, 0xFFE2E8F0, 0xFF64748B, 0xFF38BDF8),
        border("bd_kuantum", "Reaktor Kuantum", "Sirkuit cyan-biru berenergi tinggi.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 640, 0xFF00F5FF, 0xFF2563EB, 0xFFFFFFFF, true),
        border("bd_steam", "Roda Tembaga", "Logam perunggu klasik bergaris emas.", SkinRarity.EPIC, SkinUnlockType.COINS, 310, 0xFFCD7F32, 0xFF78350F, 0xFFFDE68A, true),
        border("bd_naga", "Giok Naga", "Hijau giok kekaisaran dengan cahaya emas.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 500, 0xFF10B981, 0xFFD97706, 0xFFFDE68A, true),
        border("bd_samurai", "Bilah Crimson", "Garis pedang merah menyala tajam.", SkinRarity.EPIC, SkinUnlockType.COINS, 330, 0xFFEF4444, 0xFF7F1D1D, 0xFFFCA5A5, true),
        border("bd_anubis", "Mahkota Mesir", "Emas Firaun & biru lapis lazuli.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 490, 0xFFF59E0B, 0xFF1D4ED8, 0xFFFEF3C7, true),
        border("bd_lentera", "Hoki Lentera", "Bingkai festival merah-kuning cerah.", SkinRarity.RARE, SkinUnlockType.COINS, 220, 0xFFFF4D4F, 0xFFFACC15, 0xFFFFEDD5),
        border("bd_vampir", "Velvet Anggur", "Cincin merah tua mewah misterius.", SkinRarity.EPIC, SkinUnlockType.COINS, 320, 0xFFBE123C, 0xFF4C0519, 0xFFFDA4AF, true),
        border("bd_baja", "Baja Perak", "Logam ksatria kokoh mengilap.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, 0xFFCBD5E1, 0xFF475569, 0xFFF8FAFC),
        border("bd_salju", "Beku Arktik", "Lingkaran es biru tipis kristal.", SkinRarity.RARE, SkinUnlockType.COINS, 230, 0xFF7DD3FC, 0xFF0284C7, 0xFFFFFFFF),
        border("bd_phoenix", "Api Phoenix", "Aura sayap jingga-emas legendaris.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 680, 0xFFFF6D00, 0xFFDC2626, 0xFFFFF59D, true),
        border("bd_bambu", "Tunas Bambu", "Hijau alam segar minimalis.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, 0xFF4ADE80, 0xFF15803D, 0xFFBBF7D0),
        border("bd_ametis", "Batu Ametis", "Kilau kristal ungu dalam elegan.", SkinRarity.EPIC, SkinUnlockType.COINS, 300, 0xFFA78BFA, 0xFF6D28D9, 0xFF38BDF8, true),
        border("bd_kunang", "Lampu Kunang", "Kuning kunang-kunang hangat di tepi hijau.", SkinRarity.RARE, SkinUnlockType.COINS, 220, 0xFFFACC15, 0xFF0F766E, 0xFFFEF9C3),
        border("bd_mochi", "Pink Mochi", "Cincin manis stroberi pastel lucu.", SkinRarity.RARE, SkinUnlockType.COINS, 210, 0xFFFF8FAB, 0xFFDB2777, 0xFFFFE4E6),
        border("bd_matcha", "Busa Matcha", "Hijau teh Jepang & putih lembut.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, 0xFF84CC16, 0xFF3F6212, 0xFFF7FEE7),
        border("bd_lemon", "Soda Sitrus", "Kuning lemon segar berenergi.", SkinRarity.RARE, SkinUnlockType.COINS, 190, 0xFFFACC15, 0xFF65A30D, 0xFFFEFCE8),
        border("bd_disco", "Cahaya Disco", "Gradasi lantai dansa magenta-biru.", SkinRarity.EPIC, SkinUnlockType.COINS, 340, 0xFFE879F9, 0xFF38BDF8, 0xFFFDE68A, true),
        border("bd_kucing", "Orbit Kucing", "Pink neon & ungu galaksi menggemaskan.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 470, 0xFFF472B6, 0xFF6366F1, 0xFF67E8F9, true),
        border("bd_hantu", "Aura Hantu", "Hijau fosfor & ungu malam menyala.", SkinRarity.EPIC, SkinUnlockType.COINS, 320, 0xFF4ADE80, 0xFF9333EA, 0xFFD9F99D, true)
    )

    // 28 Custom Nickname Skins (12 + 28 = 40)
    val extraNicknameSkins: List<NicknameSkin> = listOf(
        nick("nk_garuda", "Emas Garuda", "Nama merah-emas berkobar megah.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 460, 0xFFFFD54F, 0xFFEF4444, 0xFFFFF8E1, "🦅"),
        nick("nk_batik", "Biru Cirebon", "Gradasi biru awan klasik elegan.", SkinRarity.RARE, SkinUnlockType.FREE, 0, 0xFF93C5FD, 0xFF2563EB, 0xFFBAE6FD, "☁"),
        nick("nk_ampat", "Pirus Laut", "Biru kehijauan jernih tropis.", SkinRarity.RARE, SkinUnlockType.COINS, 200, 0xFF5EEAD4, 0xFF0EA5E9, 0xFFA7F3D0, "🌊"),
        nick("nk_bromo", "Senja Bromo", "Jingga hangat berpadu ungu fajar.", SkinRarity.RARE, SkinUnlockType.FREE, 0, 0xFFFDBA74, 0xFF9333EA, 0xFFFDE68A, "⛰"),
        nick("nk_krakatau", "Bara Krakatau", "Merah-kuning lava menyala tajam.", SkinRarity.EPIC, SkinUnlockType.COINS, 320, 0xFFFDE047, 0xFFFF5722, 0xFFDC2626, "🌋"),
        nick("nk_kopi", "Cokelat Aren", "Teks hangat manis warna gula aren.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, 0xFFFEFAE0, 0xFFD4A373, 0xFFA16207, "☕"),
        nick("nk_cendol", "Segar Pandan", "Hijau pandan & krem santan segar.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, 0xFFBBF7D0, 0xFF4ADE80, 0xFFFDE047, "🌿"),
        nick("nk_tokyo", "Cyber Tokyo", "Pink neon & cyan futuristik Jepang.", SkinRarity.EPIC, SkinUnlockType.COINS, 360, 0xFFFF2E93, 0xFF00E5FF, 0xFFFDE047, "⚡"),
        nick("nk_vapor", "Vapor 90s", "Magenta lembut & biru digital retro.", SkinRarity.RARE, SkinUnlockType.COINS, 220, 0xFFFF71CE, 0xFF01CDFE, 0xFFB967FF, "📼"),
        nick("nk_mecha", "Mecha Neon", "Ungu elektrik & hijau cyber tajam.", SkinRarity.EPIC, SkinUnlockType.COINS, 340, 0xFFA855F7, 0xFF84CC16, 0xFFE9D5FF, "🤖"),
        nick("nk_andromeda", "Bintang Nebula", "Gradasi galaksi ungu-pink-cyan.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 520, 0xFF818CF8, 0xFFE879F9, 0xFF67E8F9, "🌌"),
        nick("nk_bulan", "Cahaya Bulan", "Perak pucat bersih menawan.", SkinRarity.RARE, SkinUnlockType.FREE, 0, 0xFFFFFFFF, 0xFF94A3B8, 0xFF7DD3FC, "🌙"),
        nick("nk_kuantum", "Inti Kuantum", "Biru energi terang bercahaya putih.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 640, 0xFF00F5FF, 0xFF3B82F6, 0xFFFFFFFF, "⚛"),
        nick("nk_naga", "Naga Giok", "Hijau giok bertabur aksen emas.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 490, 0xFF34D399, 0xFFF59E0B, 0xFFFEF3C7, "🐉"),
        nick("nk_samurai", "Samurai Merah", "Bilah merah crimson penuh wibawa.", SkinRarity.EPIC, SkinUnlockType.COINS, 330, 0xFFFCA5A5, 0xFFEF4444, 0xFF991B1B, "⚔"),
        nick("nk_anubis", "Emas Firaun", "Kuning emas tua & biru keramat.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 480, 0xFFFEF08A, 0xFFF59E0B, 0xFF38BDF8, "𓂀"),
        nick("nk_lentera", "Hoki Lentera", "Merah-kuning meriah pembawa hoki.", SkinRarity.RARE, SkinUnlockType.COINS, 210, 0xFFFFEDD5, 0xFFFF4D4F, 0xFFFACC15, "🏮"),
        nick("nk_vampir", "Malam Vampir", "Merah anggur gelap memikat.", SkinRarity.EPIC, SkinUnlockType.COINS, 320, 0xFFFDA4AF, 0xFFBE123C, 0xFF881337, "🦇"),
        nick("nk_salju", "Beku Kristal", "Biru es dingin bercahaya putih.", SkinRarity.RARE, SkinUnlockType.COINS, 220, 0xFFFFFFFF, 0xFF7DD3FC, 0xFF0284C7, "❄"),
        nick("nk_phoenix", "Api Phoenix", "Cahaya kebangkitan merah-jingga-emas.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 680, 0xFFFFF59D, 0xFFFF6D00, 0xFFDC2626, "🔥"),
        nick("nk_ametis", "Ungu Ametis", "Kristal ungu berkilau lembut.", SkinRarity.EPIC, SkinUnlockType.COINS, 290, 0xFFEDE9FE, 0xFFA855F7, 0xFF6366F1, "💜"),
        nick("nk_mochi", "Pink Mochi", "Merah muda stroberi manis.", SkinRarity.RARE, SkinUnlockType.COINS, 210, 0xFFFFE4E6, 0xFFFF8FAB, 0xFFDB2777, "🍓"),
        nick("nk_matcha", "Hijau Matcha", "Lembut hijau teh Jepang & krim.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, 0xFFF7FEE7, 0xFF84CC16, 0xFF4D7C0F, "🍵"),
        nick("nk_lemon", "Sitrus Kuning", "Segar cerah kuning limau.", SkinRarity.RARE, SkinUnlockType.COINS, 180, 0xFFFEF9C3, 0xFFFACC15, 0xFF65A30D, "🍋"),
        nick("nk_donat", "Glaze Pelangi", "Pink gula & ungu seru.", SkinRarity.RARE, SkinUnlockType.COINS, 230, 0xFFFF66B2, 0xFFFDE047, 0xFF8B5CF6, "🍩"),
        nick("nk_disco", "Disco Retro", "Kilau pink-cyan panggung pesta.", SkinRarity.EPIC, SkinUnlockType.COINS, 330, 0xFFE879F9, 0xFF38BDF8, 0xFFFDE68A, "🪩"),
        nick("nk_kucing", "Kucing Neon", "Pink-ungu galaksi super imut.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 450, 0xFFF472B6, 0xFF6366F1, 0xFF67E8F9, "🐾"),
        nick("nk_hantu", "Glow Hantu", "Hijau fosfor terang penuh misteri.", SkinRarity.EPIC, SkinUnlockType.COINS, 310, 0xFFD9F99D, 0xFF4ADE80, 0xFF9333EA, "👻")
    )

    // 30 Custom Win Effects & Banners (10 + 30 = 40)
    val extraWinEffects: List<WinEffectSkin> = listOf(
        fx("fx_garuda", "Cahaya Garuda", "Garuda", "Sorotan sinar emas merah menyala megah.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 480, SkinPattern.SUNBURST, 0xFFFFD54F, 0xFFDC2626, "🦅"),
        fx("fx_batik", "Awan Megamendung", "Batik", "Awan biru Cirebon berarak lembut.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.CLOUDS, 0xFF60A5FA, 0xFF1D4ED8, "☁️"),
        fx("fx_ampat", "Ombak Ampat", "Papua", "Riak ombak pirus laut tropis segar.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.WAVES, 0xFF2DD4BF, 0xFF0EA5E9, "🌊"),
        fx("fx_bromo", "Fajar Bromo", "Bromo", "Sinar jingga lembut puncak gunung.", SkinRarity.RARE, SkinUnlockType.COINS, 200, SkinPattern.CLOUDS, 0xFFFB923C, 0xFF9333EA, "🌄"),
        fx("fx_krakatau", "Erupsi Krakatau", "Krakatau", "Percikan bara api merah eksplosif.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 460, SkinPattern.EMBERS, 0xFFFF5722, 0xFFFDE047, "🌋"),
        fx("fx_kopi", "Buih Espresso", "Kopi", "Gelembung aroma kopi hangat santai.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.BUBBLES, 0xFFD4A373, 0xFF7F4F24, "☕"),
        fx("fx_cendol", "Segar Cendol", "Cendol", "Buih hijau pandan manis menyegarkan.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.BUBBLES, 0xFF4ADE80, 0xFFA16207, "🍧"),
        fx("fx_tokyo", "Sirkuit Tokyo", "Tokyo", "Garis neon pink-cyan berlari cepat.", SkinRarity.EPIC, SkinUnlockType.COINS, 350, SkinPattern.CIRCUIT, 0xFFFF2E93, 0xFF00E5FF, "🗼"),
        fx("fx_vapor", "Grid Retro", "Vapor", "Lantai grid ungu neon era 90an.", SkinRarity.RARE, SkinUnlockType.COINS, 210, SkinPattern.GRID, 0xFFFF71CE, 0xFF01CDFE, "🎮"),
        fx("fx_mecha", "Heksagon Mecha", "Mecha", "Perisai sarang lebah ungu-hijau.", SkinRarity.EPIC, SkinUnlockType.COINS, 340, SkinPattern.HEXAGONS, 0xFFA855F7, 0xFF84CC16, "🤖"),
        fx("fx_andromeda", "Ledakan Nebula", "Nebula", "Pita bintang galaksi biru-magenta.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 520, SkinPattern.STARS, 0xFF818CF8, 0xFFE879F9, "🌌"),
        fx("fx_bulan", "Bulan Sabit", "Bulan", "Malam syahdu bertabur bulan perak.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.MOON_CRESCENTS, 0xFFE2E8F0, 0xFF38BDF8, "🌙"),
        fx("fx_kuantum", "Gelombang Kuantum", "Kuantum", "Pola energi biru elektrik super cepat.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 640, SkinPattern.HEXAGONS, 0xFF00F5FF, 0xFF2563EB, "⚛️"),
        fx("fx_arcade", "Bendera Finis", "Finis", "Papan catur balap klasik pemenang.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.CHECKER, 0xFFFB7185, 0xFFFACC15, "🏁"),
        fx("fx_steam", "Roda Mesin", "Steam", "Alur tembaga mekanik uap antik.", SkinRarity.EPIC, SkinUnlockType.COINS, 310, SkinPattern.CIRCUIT, 0xFFCD7F32, 0xFFFDE68A, "⚙️"),
        fx("fx_naga", "Sisik Giok", "Naga", "Aura hijau giok naga penguasa langit.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 510, SkinPattern.HEXAGONS, 0xFF10B981, 0xFFD97706, "🐉"),
        fx("fx_samurai", "Gugur Sakura", "Samurai", "Kelopak merah melayang usai duel.", SkinRarity.EPIC, SkinUnlockType.COINS, 340, SkinPattern.PETALS, 0xFFEF4444, 0xFFFCA5A5, "🗡️"),
        fx("fx_anubis", "Sinar Piramida", "Anubis", "Belian emas bersinar khas Mesir kuno.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 480, SkinPattern.DIAMONDS, 0xFFF59E0B, 0xFF1D4ED8, "🏛️"),
        fx("fx_lentera", "Hoki Festival", "Lentera", "Pancaran merah-kuning hangat meriah.", SkinRarity.RARE, SkinUnlockType.COINS, 220, SkinPattern.SUNBURST, 0xFFFF4D4F, 0xFFFACC15, "🏮"),
        fx("fx_vampir", "Malam Hati", "Vampir", "Hati merah gelap elegan misterius.", SkinRarity.EPIC, SkinUnlockType.COINS, 320, SkinPattern.HEARTS, 0xFFBE123C, 0xFFFDA4AF, "🦇"),
        fx("fx_salju", "Badai Salju", "Salju", "Kristal beku berjatuhan lembut.", SkinRarity.RARE, SkinUnlockType.COINS, 230, SkinPattern.CRYSTALS, 0xFF7DD3FC, 0xFFFFFFFF, "❄️"),
        fx("fx_phoenix", "Kobaran Phoenix", "Phoenix", "Kebangkitan bara emas mitos abadi.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 680, SkinPattern.EMBERS, 0xFFFF6D00, 0xFFFFF59D, "🔥"),
        fx("fx_bambu", "Hujan Matrix", "Matrix", "Aliran garis hijau tenang & fokus.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.MATRIX, 0xFF4ADE80, 0xFF15803D, "🎋"),
        fx("fx_pelangi", "Pesta Konfeti", "Pelangi", "Hujan konfeti warna-warni meriah!", SkinRarity.EPIC, SkinUnlockType.COINS, 350, SkinPattern.CONFETTI, 0xFFFF6B6B, 0xFFFFE66D, "🎊"),
        fx("fx_mochi", "Cinta Mochi", "Mochi", "Hati manis pink bertebaran ceria.", SkinRarity.RARE, SkinUnlockType.COINS, 210, SkinPattern.HEARTS, 0xFFFF8FAB, 0xFFFFE4E6, "💖"),
        fx("fx_boba", "Buih Boba", "Boba", "Gelembung mutiara manis melayang.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.BUBBLES, 0xFFE0A96D, 0xFFFEF3C7, "🧋"),
        fx("fx_lemon", "Gelembung Soda", "Lemon", "Percikan kuning limau super segar.", SkinRarity.RARE, SkinUnlockType.COINS, 190, SkinPattern.BUBBLES, 0xFFFACC15, 0xFF65A30D, "🍋"),
        fx("fx_disco", "Lampu Disco", "Disco", "Kilauan belian magenta-biru pesta.", SkinRarity.EPIC, SkinUnlockType.COINS, 330, SkinPattern.DIAMONDS, 0xFFE879F9, 0xFF38BDF8, "🪩"),
        fx("fx_kucing", "Cinta Galaksi", "Kucing", "Hati & bintang neon lucu penuh pesona.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 460, SkinPattern.HEARTS, 0xFFF472B6, 0xFF67E8F9, "🐱"),
        fx("fx_hantu", "Pesta Hantu", "Hantu", "Bulan sabit neon hijau bercahaya.", SkinRarity.EPIC, SkinUnlockType.COINS, 310, SkinPattern.MOON_CRESCENTS, 0xFF4ADE80, 0xFF9333EA, "👻")
    )
}
