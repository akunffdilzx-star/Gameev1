package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxBlue
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple

enum class GameId(val routeKey: String) {
    CHESS("chess"),
    WORD_GUESS("word_guess"),
    UNO("uno"),
    UNO_FLIP("uno_flip"),
    UNO_NO_MERCY("uno_no_mercy"),
    DRAW_GUESS("draw_guess"),
    POKER("poker")
}

data class GameCatalogItem(
    val id: GameId,
    val title: String,
    val tagline: String,
    val playersLabel: String,
    val maxPlayers: Int,
    val minPlayers: Int,
    val supportsBot: Boolean,
    val botHonestyNote: String,
    val accentStart: Color,
    val accentEnd: Color,
    val rulesTitle: String,
    val rulesSections: List<Pair<String, String>>
)

object GameCatalog {
    val items: List<GameCatalogItem> = listOf(
        GameCatalogItem(
            id = GameId.CHESS,
            title = "Catur",
            tagline = "Duel strategi 8×8 dengan rokade, en passant & promosi.",
            playersLabel = "2 Pemain / Bot",
            maxPlayers = 2,
            minPlayers = 2,
            supportsBot = true,
            botHonestyNote = "",
            accentStart = FluxBlue,
            accentEnd = FluxCyan,
            rulesTitle = "Aturan Catur",
            rulesSections = listOf(
                "Dasar" to "Putih jalan duluan. Ketuk bidak untuk melihat langkah legal.",
                "Aturan Khusus" to "Mendukung Rokade, En Passant, dan Promosi Pion (Menteri, Benteng, Gajah, Kuda).",
                "Akhir Game" to "Berakhir saat Skakmat, Pat, atau materi tidak cukup."
            )
        ),
        GameCatalogItem(
            id = GameId.WORD_GUESS,
            title = "Tebak Kata",
            tagline = "Sambung huruf sesuai kategori wajib.",
            playersLabel = "2–8 Pemain",
            maxPlayers = 8,
            minPlayers = 2,
            supportsBot = false,
            botHonestyNote = "",
            accentStart = FluxMint,
            accentEnd = FluxCyan,
            rulesTitle = "Aturan Tebak Kata",
            rulesSections = listOf(
                "Kategori" to "Semua kata wajib sesuai kategori aktif (Hewan, Benda, Negara, Buah, Makanan, Kota, Profesi).",
                "Sambung Huruf" to "Jawab dengan huruf awal sesuai huruf terakhir pemain sebelumnya. Contoh: DOMBA → AYAM.",
                "Validasi" to "Kata tidak boleh diulang. Jika valid tapi belum ada di kamus, gunakan 'Terima (Valid)'."
            )
        ),
        GameCatalogItem(
            id = GameId.UNO,
            title = "UNO",
            tagline = "Cocokkan warna atau simbol, teriak UNO!",
            playersLabel = "2–8 Pemain / Bot",
            maxPlayers = 8,
            minPlayers = 2,
            supportsBot = true,
            botHonestyNote = "",
            accentStart = FluxCoral,
            accentEnd = FluxAmber,
            rulesTitle = "Aturan UNO",
            rulesSections = listOf(
                "Dasar" to "Cocokkan warna, angka, atau simbol dengan kartu atas. Wild mengganti warna aktif.",
                "Kartu Aksi" to "Skip, Reverse, Draw +2, Wild, dan Wild +4.",
                "Teriak UNO" to "Tekan UNO! saat sisa 1 kartu agar tidak kena penalti +2."
            )
        ),
        GameCatalogItem(
            id = GameId.UNO_FLIP,
            title = "UNO Flip",
            tagline = "Kartu dua sisi! Flip ke Sisi Gelap.",
            playersLabel = "2–8 Pemain / Bot",
            maxPlayers = 8,
            minPlayers = 2,
            supportsBot = true,
            botHonestyNote = "",
            accentStart = FluxPurple,
            accentEnd = FluxPink,
            rulesTitle = "Aturan UNO Flip",
            rulesSections = listOf(
                "Dua Sisi" to "Kartu memiliki Sisi Terang dan Sisi Gelap. Mainkan Flip untuk membalik semua kartu.",
                "Sisi Terang" to "Draw +1, Skip, Reverse, Flip, Wild, Wild Draw +2.",
                "Sisi Gelap" to "Draw +5, Skip Everyone, Reverse, Flip, Wild, Wild Draw Color."
            )
        ),
        GameCatalogItem(
            id = GameId.UNO_NO_MERCY,
            title = "UNO No Mercy",
            tagline = "Penalti hingga +10 & eliminasi 25 kartu!",
            playersLabel = "2–8 Pemain / Bot",
            maxPlayers = 8,
            minPlayers = 2,
            supportsBot = true,
            botHonestyNote = "",
            accentStart = FluxPink,
            accentEnd = FluxPurple,
            rulesTitle = "Aturan UNO No Mercy",
            rulesSections = listOf(
                "Eliminasi 25 Kartu" to "Mencapai 25 kartu atau lebih langsung gugur.",
                "Stacking" to "Kartu +2, +4, Wild +6, Wild +10 bisa ditumpuk dengan nilai ≥ kartu sebelumnya.",
                "Kartu Khusus" to "• Discard All: Buang semua warna sama.\n• Skip Everyone: Jalan lagi.\n• 0: Oper tangan searah.\n• 7: Tukar tangan dengan pemain pilihan.\n• Color Roulette: Tarik hingga warna pilihan."
            )
        ),
        GameCatalogItem(
            id = GameId.DRAW_GUESS,
            title = "Tebak Gambar",
            tagline = "Gambar 50 detik, lalu tebak 40 detik!",
            playersLabel = "2–8 Pemain",
            maxPlayers = 8,
            minPlayers = 2,
            supportsBot = false,
            botHonestyNote = "",
            accentStart = FluxCyan,
            accentEnd = FluxBlue,
            rulesTitle = "Aturan Tebak Gambar",
            rulesSections = listOf(
                "Pilih Kata" to "Tiap pemain memilih kata rahasia di awal ronde.",
                "Menggambar" to "Waktu 50 detik dengan warna, ukuran kuas, penghapus & undo.",
                "Menebak" to "Waktu 40 detik. Pembuat gambar tidak boleh menebak gambarnya sendiri."
            )
        ),
        GameCatalogItem(
            id = GameId.POKER,
            title = "Capsa Banting",
            tagline = "Big Two 3–4 pemain! 3♦ mulai duluan.",
            playersLabel = "3–4 Pemain / Bot",
            maxPlayers = 4,
            minPlayers = 3,
            supportsBot = true,
            botHonestyNote = "",
            accentStart = FluxMint,
            accentEnd = FluxAmber,
            rulesTitle = "Aturan Capsa Banting",
            rulesSections = listOf(
                "Urutan Kartu" to "Angka: 3 < ... < A < 2. Bunga: ♦ < ♣ < ♥ < ♠.",
                "Kombinasi" to "Single, Pair, Tris, Straight, Flush, Full House, Bomb (4 sama), Straight Flush.",
                "Aturan Main" to "Pemegang 3♦ jalan pertama. Pass tetap boleh masuk lagi di putaran yang sama. Kartu habis duluan menang."
            )
        )
    )

    fun getById(id: GameId): GameCatalogItem = items.first { it.id == id }
}
