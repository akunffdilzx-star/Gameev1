package com.example.skins

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.rank.RankTier

/**
 * 56 handcrafted original table/backdrop themes (24 base + 56 = 80 total FluxSkin themes).
 * Every theme has its own unique name, palette, lore description, rarity, unlock path, and pattern.
 */
object CustomSkinPack {

    private fun craft(
        id: String,
        name: String,
        badge: String,
        desc: String,
        rarity: SkinRarity,
        unlock: SkinUnlockType,
        price: Int,
        pattern: SkinPattern,
        primaryHex: Long,
        secondaryHex: Long,
        highlightHex: Long,
        baseHex: Long,
        tier: RankTier? = null
    ): FluxSkin {
        val p = Color(primaryHex)
        val s = Color(secondaryHex)
        val h = Color(highlightHex)
        val base = Color(baseHex)
        return FluxSkin(
            id = id,
            name = name,
            shortBadge = badge,
            description = desc,
            rarity = rarity,
            unlockType = unlock,
            coinPrice = price,
            requiredRankTier = tier,
            pattern = pattern,
            bgTop = lerp(base, Color.Black, 0.25f),
            bgMid = base,
            bgBot = lerp(base, s, 0.24f),
            orbTop = p,
            orbMid = s,
            orbPink = h,
            orbBot = lerp(p, h, 0.5f),
            accentPrimary = p,
            accentSecondary = s,
            accentHighlight = h,
            tableOuterStart = lerp(base, p, 0.28f),
            tableOuterEnd = lerp(base, Color.Black, 0.22f),
            tableFeltTop = lerp(base, p, 0.34f),
            tableFeltBottom = lerp(base, s, 0.16f),
            tableRail = lerp(s, h, 0.35f),
            chessLight = lerp(Color(0xFFFFFDF8), h, 0.22f),
            chessDark = lerp(base, p, 0.45f),
            chessFrameStart = lerp(s, Color.Black, 0.28f),
            chessFrameEnd = lerp(base, Color.Black, 0.35f),
            patternColor = lerp(h, Color.White, 0.22f)
        )
    }

    val extraTableSkins: List<FluxSkin> = listOf(
        // === KOLEKSI NUSANTARA (10) ===
        craft("sk_garuda_emas", "Garuda Emas", "Garuda", "Aura emas & merah saga kebanggaan Nusantara.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 750, SkinPattern.SUNBURST, 0xFFFFD54F, 0xFFDC2626, 0xFFFFF8E1, 0xFF280D0B),
        craft("sk_megamendung", "Batik Megamendung", "Batik", "Corak awan biru Cirebon klasik bernuansa elegan.", SkinRarity.EPIC, SkinUnlockType.COINS, 420, SkinPattern.CLOUDS, 0xFF60A5FA, 0xFF1D4ED8, 0xFFBAE6FD, 0xFF0A1D3B),
        craft("sk_raja_ampat", "Raja Ampat", "Ampat", "Laguna pirus Papua jernih bertabur buih ombak.", SkinRarity.EPIC, SkinUnlockType.COINS, 450, SkinPattern.WAVES, 0xFF2DD4BF, 0xFF0EA5E9, 0xFFA7F3D0, 0xFF072B33),
        craft("sk_bromo_sunrise", "Sunrise Bromo", "Bromo", "Kabut fajar oranye & ungu di puncak gunung.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.CLOUDS, 0xFFFB923C, 0xFF9333EA, 0xFFFDE68A, 0xFF1F122E),
        craft("sk_borobudur", "Senja Borobudur", "Candi", "Batu andesit hangat disinari mentari sore.", SkinRarity.RARE, SkinUnlockType.COINS, 280, SkinPattern.DIAMONDS, 0xFFD97706, 0xFF78350F, 0xFFFEF3C7, 0xFF24180F),
        craft("sk_wayang_klasik", "Wayang Klasik", "Wayang", "Panggung kulit emas hitam bernuansa keraton.", SkinRarity.EPIC, SkinUnlockType.COINS, 480, SkinPattern.SUNBURST, 0xFFFBBF24, 0xFF92400E, 0xFFFDE68A, 0xFF1C1308),
        craft("sk_krakatau", "Krakatau Bara", "Krakatau", "Letusan magma vulkanik Selat Sunda membara.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 700, SkinPattern.EMBERS, 0xFFFF5722, 0xFFB91C1C, 0xFFFDE047, 0xFF260807),
        craft("sk_kopi_aren", "Kopi Gula Aren", "Kopi", "Nuansa kafe malam hangat dengan buih krem.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.BUBBLES, 0xFFD4A373, 0xFF7F4F24, 0xFFFEFAE0, 0xFF231710),
        craft("sk_es_cendol", "Es Cendol", "Cendol", "Hijau pandan segar berpadu gula merah manis.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.BUBBLES, 0xFF4ADE80, 0xFFA16207, 0xFFDCFCE7, 0xFF0E2918),
        craft("sk_kuta_malam", "Pantai Kuta", "Kuta", "Kilau lampu tropis dan ombak tenang malam Bali.", SkinRarity.RARE, SkinUnlockType.COINS, 260, SkinPattern.WAVES, 0xFF38BDF8, 0xFFF472B6, 0xFFFEF08A, 0xFF0B2239),

        // === KOLEKSI CYBER & SCI-FI (10) ===
        craft("sk_cyber_tokyo", "Cyber Tokyo", "Tokyo", "Neon distrik Shinjuku hujan pink-cyan tajam.", SkinRarity.EPIC, SkinUnlockType.COINS, 520, SkinPattern.CIRCUIT, 0xFFFF2E93, 0xFF00E5FF, 0xFFFDE047, 0xFF160829),
        craft("sk_vaporwave", "Vaporwave 90s", "Vapor", "Estetika retro grid ungu-teal era kaset 90an.", SkinRarity.RARE, SkinUnlockType.COINS, 300, SkinPattern.GRID, 0xFFFF71CE, 0xFF01CDFE, 0xFFB967FF, 0xFF1A0D33),
        craft("sk_mecha_unit", "Mecha Unit 01", "Mecha", "Pelat baja ungu neon hijau futuristik.", SkinRarity.EPIC, SkinUnlockType.COINS, 500, SkinPattern.HEXAGONS, 0xFFA855F7, 0xFF84CC16, 0xFFE9D5FF, 0xFF170B2A),
        craft("sk_andromeda", "Nebula Andromeda", "Andro", "Galaksi spiral biru-magenta penuh bintang jauh.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 780, SkinPattern.STARS, 0xFF818CF8, 0xFFE879F9, 0xFF67E8F9, 0xFF0C0A29),
        craft("sk_lunar_base", "Astronot Bulan", "Bulan", "Permukaan kawah perak dingin di luar angkasa.", SkinRarity.RARE, SkinUnlockType.COINS, 320, SkinPattern.MOON_CRESCENTS, 0xFFE2E8F0, 0xFF64748B, 0xFF38BDF8, 0xFF0F172A),
        craft("sk_quantum_core", "Inti Kuantum", "Kuantum", "Energi reaktor biru elektrik heksagonal.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 800, SkinPattern.HEXAGONS, 0xFF00F5FF, 0xFF2563EB, 0xFFFFFFFF, 0xFF04142E),
        craft("sk_arcade_80s", "Arcade 80an", "Arcade", "Mesin gim klasik penuh papan catur neon.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.CHECKER, 0xFFFB7185, 0xFF38BDF8, 0xFFFACC15, 0xFF1E1038),
        craft("sk_laser_tag", "Arena Laser", "Laser", "Lorong gelap dengan sorotan sinar hijau-merah.", SkinRarity.EPIC, SkinUnlockType.COINS, 460, SkinPattern.LIGHTNING, 0xFF22C55E, 0xFFEF4444, 0xFF86EFAC, 0xFF091311),
        craft("sk_chrono_gear", "Steampunk Tembaga", "Steam", "Mesin uap klasik tembaga hangat & emas tua.", SkinRarity.EPIC, SkinUnlockType.COINS, 480, SkinPattern.CIRCUIT, 0xFFCD7F32, 0xFF78350F, 0xFFFDE68A, 0xFF24160A),
        craft("sk_holo_city", "Kota Hologram", "Holo", "Siluet gedung kaca biru es & prisma ungu.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 950, SkinPattern.CIRCUIT, 0xFF67E8F9, 0xFFF0ABFC, 0xFFFEF08A, 0xFF110F36),

        // === KOLEKSI FANTASI & MITOLOGI (12) ===
        craft("sk_naga_giok", "Naga Giok", "Naga", "Sisik naga hijau giok berpadu emas kekaisaran.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 760, SkinPattern.HEXAGONS, 0xFF10B981, 0xFFD97706, 0xFFFDE68A, 0xFF05291E),
        craft("sk_samurai_red", "Samurai Crimson", "Samurai", "Pedang baja merah darah & kelopak gugur.", SkinRarity.EPIC, SkinUnlockType.COINS, 520, SkinPattern.PETALS, 0xFFEF4444, 0xFF7F1D1D, 0xFFFCA5A5, 0xFF1F0A0B),
        craft("sk_anubis_gold", "Pharaoh Anubis", "Anubis", "Makam pasir Mesir kuno emas & lapis lazuli.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 740, SkinPattern.DIAMONDS, 0xFFF59E0B, 0xFF1D4ED8, 0xFFFEF3C7, 0xFF1F1606),
        craft("sk_lentera_imlek", "Lentera Festival", "Lentera", "Cahaya lampion merah menyala penuh hoki.", SkinRarity.EPIC, SkinUnlockType.COINS, 440, SkinPattern.MOON_CRESCENTS, 0xFFFF4D4F, 0xFFFACC15, 0xFFFFEDD5, 0xFF360B0B),
        craft("sk_penyihir_ungu", "Penyihir Ungu", "Sihir", "Aura mantra bintang violet misterius.", SkinRarity.RARE, SkinUnlockType.COINS, 310, SkinPattern.STARS, 0xFFC084FC, 0xFF6D28D9, 0xFFF5D0FE, 0xFF1B0B33),
        craft("sk_vampir_velvet", "Vampir Velvet", "Vampir", "Beludru merah anggur gelap khas kastil malam.", SkinRarity.EPIC, SkinUnlockType.COINS, 490, SkinPattern.HEARTS, 0xFFBE123C, 0xFF4C0519, 0xFFFDA4AF, 0xFF1C050D),
        craft("sk_ksatria_baja", "Ksatria Baja", "Baja", "Perisai besi perak dingin dengan garis emas.", SkinRarity.RARE, SkinUnlockType.COINS, 290, SkinPattern.DIAMONDS, 0xFF94A3B8, 0xFF475569, 0xFFE2E8F0, 0xFF121826),
        craft("sk_puteri_es", "Istana Salju", "Salju", "Kristal beku biru muda bak negeri dongeng.", SkinRarity.EPIC, SkinUnlockType.COINS, 450, SkinPattern.CRYSTALS, 0xFF7DD3FC, 0xFF0284C7, 0xFFF0F9FF, 0xFF0A2438),
        craft("sk_bajak_laut", "Bajak Laut", "Kapal", "Kayu dek samudra & kompas emas petualang.", SkinRarity.RARE, SkinUnlockType.COINS, 330, SkinPattern.WAVES, 0xFFF59E0B, 0xFF7C2D12, 0xFF38BDF8, 0xFF1C1917),
        craft("sk_ninja_bayangan", "Ninja Bayangan", "Ninja", "Jubah malam pekat dengan aksen cyan tajam.", SkinRarity.EPIC, SkinUnlockType.COINS, 470, SkinPattern.LIGHTNING, 0xFF22D3EE, 0xFF334155, 0xFF67E8F9, 0xFF070B14),
        craft("sk_peri_hutan", "Peri Hutan", "Peri", "Lumut hijau berkilau & cahaya kunang-kunang.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.STARS, 0xFF86EFAC, 0xFF16A34A, 0xFFFEF08A, 0xFF0B2416),
        craft("sk_phoenix_api", "Sayap Phoenix", "Phoenix", "Kebangkitan api merah jingga keemasan mitos.", SkinRarity.MYTHIC, SkinUnlockType.COINS, 980, SkinPattern.EMBERS, 0xFFFF6D00, 0xFFDC2626, 0xFFFFF59D, 0xFF2A0A04),

        // === KOLEKSI ALAM & MUSIM (10) ===
        craft("sk_hutan_bambu", "Hutan Bambu", "Bambu", "Suasana tenang rumpun bambu hijau embun.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.MATRIX, 0xFF4ADE80, 0xFF15803D, 0xFFBBF7D0, 0xFF0A1F12),
        craft("sk_gua_kristal", "Gua Kristal", "Kristal", "Dinding ametis & safir berkilau di bawah tanah.", SkinRarity.EPIC, SkinUnlockType.COINS, 480, SkinPattern.CRYSTALS, 0xFFA78BFA, 0xFF38BDF8, 0xFFEDE9FE, 0xFF150E2E),
        craft("sk_kunang", "Taman Kunang", "Kunang", "Malam syahdu bertabur titik cahaya kuning.", SkinRarity.RARE, SkinUnlockType.COINS, 270, SkinPattern.STARS, 0xFFFACC15, 0xFF0F766E, 0xFFFEF9C3, 0xFF071F1D),
        craft("sk_gurun_sahara", "Gurun Sahara", "Sahara", "Bukit pasir hangat keemasan diterpa angin.", SkinRarity.RARE, SkinUnlockType.COINS, 260, SkinPattern.WAVES, 0xFFFBBF24, 0xFFB45309, 0xFFFEF3C7, 0xFF2B1907),
        craft("sk_kutub_utara", "Kutub Utara", "Kutub", "Es biru arktik jernih di bawah pita kutub.", SkinRarity.EPIC, SkinUnlockType.COINS, 500, SkinPattern.AURORA, 0xFF38BDF8, 0xFF2DD4BF, 0xFFFFFFFF, 0xFF071E30),
        craft("sk_lembah_pelangi", "Lembah Pelangi", "Pelangi", "Bukit cerah berwarna-warni penuh keceriaan.", SkinRarity.EPIC, SkinUnlockType.COINS, 490, SkinPattern.CONFETTI, 0xFFFF6B6B, 0xFF4ECDC4, 0xFFFFE66D, 0xFF1C1838),
        craft("sk_awan_kapas", "Awan Kapas", "Awan", "Langit pastel biru-pink selembut gula kapas.", SkinRarity.RARE, SkinUnlockType.FREE, 0, SkinPattern.CLOUDS, 0xFFF9A8D4, 0xFF7DD3FC, 0xFFFFFFFF, 0xFF1F1D3A),
        craft("sk_dino_jurassik", "Rimbo Dino", "Dino", "Hutan purba hijau tua dan amber fosil.", SkinRarity.RARE, SkinUnlockType.COINS, 310, SkinPattern.HEXAGONS, 0xFF84CC16, 0xFFD97706, 0xFFECFCCB, 0xFF142108),
        craft("sk_badai_petir", "Badai Petir", "Badai", "Awan mendung biru tua dengan kilatan listrik.", SkinRarity.EPIC, SkinUnlockType.COINS, 460, SkinPattern.LIGHTNING, 0xFFFDE047, 0xFF3B82F6, 0xFFE0F2FE, 0xFF0B142B),
        craft("sk_pesta_kembang", "Kembang Api", "Api", "Pesta tahun baru penuh letupan cahaya warna.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 680, SkinPattern.SUNBURST, 0xFFFF4D6D, 0xFFFFC300, 0xFF00F5D4, 0xFF170B29),

        // === KOLEKSI KULINER, LUCU & RETRO (14) ===
        craft("sk_matcha_latte", "Matcha Latte", "Matcha", "Hijau teh Jepang lembut dengan busa susu.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.CLOUDS, 0xFF84CC16, 0xFF3F6212, 0xFFF7FEE7, 0xFF16210B),
        craft("sk_mochi_berry", "Mochi Berry", "Mochi", "Manis pink stroberi bertabur motif hati lucu.", SkinRarity.RARE, SkinUnlockType.COINS, 280, SkinPattern.HEARTS, 0xFFFF8FAB, 0xFFDB2777, 0xFFFFF1F2, 0xFF2E0D1D),
        craft("sk_boba_karamel", "Boba Karamel", "Boba", "Teh susu gula cokelat dengan mutiara kenyal.", SkinRarity.RARE, SkinUnlockType.COINS, 250, SkinPattern.BUBBLES, 0xFFE0A96D, 0xFF78350F, 0xFFFEF3C7, 0xFF26150A),
        craft("sk_cokelat_lumer", "Cokelat Lumer", "Cokelat", "Beludru kakao pekat dengan kilau karamel.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.WAVES, 0xFFD97706, 0xFF451A03, 0xFFFDE68A, 0xFF1F0F06),
        craft("sk_lemon_soda", "Lemon Soda", "Lemon", "Segar kuning sitrus berbuih tinggi penuh energi.", SkinRarity.RARE, SkinUnlockType.COINS, 240, SkinPattern.BUBBLES, 0xFFFACC15, 0xFF65A30D, 0xFFFEFCE8, 0xFF1F2107),
        craft("sk_anggur_segar", "Anggur Ungu", "Anggur", "Warna ungu jus anggur segar manis menyegarkan.", SkinRarity.RARE, SkinUnlockType.COINS, 260, SkinPattern.BUBBLES, 0xFFC084FC, 0xFF7E22CE, 0xFFFAF5FF, 0xFF1E0B2E),
        craft("sk_mangga_harum", "Mangga Harum", "Mangga", "Oranye kuning tropis manis khas musim panas.", SkinRarity.RARE, SkinUnlockType.COINS, 250, SkinPattern.SUNBURST, 0xFFFF9F1C, 0xFFEA580C, 0xFFFFF7ED, 0xFF291406),
        craft("sk_melon_dingin", "Melon Dingin", "Melon", "Hijau pastel manis menyegarkan mata.", SkinRarity.COMMON, SkinUnlockType.FREE, 0, SkinPattern.HEXAGONS, 0xFF6EE7B7, 0xFF059669, 0xFFECFDF5, 0xFF08241B),
        craft("sk_mint_mojito", "Mint Mojito", "Mojito", "Sensasi segar daun mint & limau es.", SkinRarity.RARE, SkinUnlockType.COINS, 270, SkinPattern.CRYSTALS, 0xFF2DD4BF, 0xFF10B981, 0xFFCCFBF1, 0xFF062622),
        craft("sk_donat_glaze", "Donat Glaze", "Donat", "Topping gula pink cerah penuh taburan meses.", SkinRarity.RARE, SkinUnlockType.COINS, 290, SkinPattern.CONFETTI, 0xFFFF66B2, 0xFF8B5CF6, 0xFFFDE047, 0xFF29102A),
        craft("sk_sirkus_retro", "Sirkus Retro", "Sirkus", "Tenda karnaval merah-kuning meriah klasik.", SkinRarity.EPIC, SkinUnlockType.COINS, 410, SkinPattern.CHECKER, 0xFFEF4444, 0xFFFACC15, 0xFFFFFFFF, 0xFF260909),
        craft("sk_disco_80an", "Disco Ball", "Disco", "Lantai dansa berkilau biru-magenta retro.", SkinRarity.EPIC, SkinUnlockType.COINS, 460, SkinPattern.DIAMONDS, 0xFFE879F9, 0xFF38BDF8, 0xFFFDE68A, 0xFF190A2E),
        craft("sk_kucing_galaksi", "Kucing Galaksi", "Kucing", "Bintang neon imut bernuansa ungu kosmik.", SkinRarity.LEGENDARY, SkinUnlockType.COINS, 720, SkinPattern.HEARTS, 0xFFF472B6, 0xFF6366F1, 0xFF67E8F9, 0xFF130B2E),
        craft("sk_hantu_neon", "Hantu Neon", "Hantu", "Glow hijau-ungu lucu untuk suasana misteri.", SkinRarity.EPIC, SkinUnlockType.COINS, 440, SkinPattern.MOON_CRESCENTS, 0xFF4ADE80, 0xFF9333EA, 0xFFD9F99D, 0xFF110A21)
    )
}
