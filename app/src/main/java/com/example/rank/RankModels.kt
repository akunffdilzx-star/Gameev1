package com.example.rank

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.data.GameCatalog
import com.example.data.GameId
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import org.json.JSONObject
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.ceil

enum class RankTier(
    val id: String,
    val displayName: String,
    val hasDivisions: Boolean,
    val maxDivision: Int,
    val starsPerDivision: Int, // For Abadi: Int.MAX_VALUE (unlimited)
    val baseCumulativeStars: Int,
    val accentHex: Long,
    val titleReward: String,
    val borderId: String,
    val borderLabel: String,
    val seasonCoinReward: Int,
    val skinRewardId: String = "",
    val skinRewardLabel: String = "",
    val cardSkinRewardId: String = "",
    val cardSkinRewardLabel: String = "",
    val nicknameSkinRewardId: String = "",
    val nicknameSkinRewardLabel: String = "",
    val winEffectRewardId: String = "",
    val winEffectRewardLabel: String = ""
) {
    PEMULA(
        id = "pemula",
        displayName = "Pemula",
        hasDivisions = true,
        maxDivision = 5,
        starsPerDivision = 5,
        baseCumulativeStars = 0,          // 0..24 (5 * 5 = 25 stars to Perintis 1)
        accentHex = 0xFF94A3B8,
        titleReward = "Pejuang Pemula",
        borderId = "border_pemula",
        borderLabel = "Bingkai Perak Pemula",
        seasonCoinReward = 150
    ),
    PERINTIS(
        id = "perintis",
        displayName = "Perintis",
        hasDivisions = true,
        maxDivision = 5,
        starsPerDivision = 5,
        baseCumulativeStars = 25,         // 25..49
        accentHex = 0xFF34D399,
        titleReward = "Penjelajah Perintis",
        borderId = "border_perintis",
        borderLabel = "Bingkai Zamrud Perintis",
        seasonCoinReward = 300,
        cardSkinRewardId = "card_perintis",
        cardSkinRewardLabel = "Skin Kartu Zamrud Perintis"
    ),
    JAWARA(
        id = "jawara",
        displayName = "Jawara",
        hasDivisions = true,
        maxDivision = 5,
        starsPerDivision = 5,
        baseCumulativeStars = 50,         // 50..74
        accentHex = 0xFF38BDF8,
        titleReward = "Bintang Jawara",
        borderId = "border_jawara",
        borderLabel = "Bingkai Safir Jawara",
        seasonCoinReward = 550,
        skinRewardId = "skin_safir_jawara",
        skinRewardLabel = "Skin Safir Jawara",
        cardSkinRewardId = "card_jawara",
        cardSkinRewardLabel = "Skin Kartu Safir Jawara",
        winEffectRewardId = "fx_jawara",
        winEffectRewardLabel = "Efek Menang Kilau Jawara"
    ),
    KESATRIA(
        id = "kesatria",
        displayName = "Kesatria",
        hasDivisions = true,
        maxDivision = 5,
        starsPerDivision = 5,
        baseCumulativeStars = 75,         // 75..99
        accentHex = 0xFFA855F7,
        titleReward = "Penjaga Kesatria",
        borderId = "border_kesatria",
        borderLabel = "Bingkai Ametis Kesatria",
        seasonCoinReward = 900,
        nicknameSkinRewardId = "nick_kesatria",
        nicknameSkinRewardLabel = "Nickname Perisai Kesatria"
    ),
    PANGLIMA(
        id = "panglima",
        displayName = "Panglima",
        hasDivisions = false,
        maxDivision = 1,
        starsPerDivision = 25,
        baseCumulativeStars = 100,        // 100..124 (0/25 -> Maharaja)
        accentHex = 0xFFFB7185,
        titleReward = "Komandan Panglima",
        borderId = "border_panglima",
        borderLabel = "Bingkai Delima Panglima",
        seasonCoinReward = 1400,
        skinRewardId = "skin_delima_panglima",
        skinRewardLabel = "Skin Delima Panglima",
        cardSkinRewardId = "card_panglima",
        cardSkinRewardLabel = "Skin Kartu Delima Panglima",
        nicknameSkinRewardId = "nick_panglima",
        nicknameSkinRewardLabel = "Nickname Bara Panglima"
    ),
    MAHARAJA(
        id = "maharaja",
        displayName = "Maharaja",
        hasDivisions = false,
        maxDivision = 1,
        starsPerDivision = 50,
        baseCumulativeStars = 125,        // 125..174 (0/50 -> Dewata)
        accentHex = 0xFFF59E0B,
        titleReward = "Penguasa Maharaja",
        borderId = "border_maharaja",
        borderLabel = "Bingkai Emas Maharaja",
        seasonCoinReward = 2200,
        skinRewardId = "skin_mahkota_maharaja",
        skinRewardLabel = "Skin Mahkota Maharaja",
        winEffectRewardId = "fx_maharaja",
        winEffectRewardLabel = "Efek Menang Mahkota Maharaja"
    ),
    DEWATA(
        id = "dewata",
        displayName = "Dewata",
        hasDivisions = false,
        maxDivision = 1,
        starsPerDivision = 150,
        baseCumulativeStars = 175,        // 175..324 (0/150 -> Abadi)
        accentHex = 0xFF22D3EE,
        titleReward = "Legenda Dewata",
        borderId = "border_dewata",
        borderLabel = "Bingkai Aurora Dewata",
        seasonCoinReward = 3500,
        skinRewardId = "skin_petir_dewata",
        skinRewardLabel = "Skin Aura Dewata",
        nicknameSkinRewardId = "nick_dewata",
        nicknameSkinRewardLabel = "Nickname Sinar Dewata",
        winEffectRewardId = "fx_dewata",
        winEffectRewardLabel = "Efek Menang Aurora Dewata"
    ),
    ABADI(
        id = "abadi",
        displayName = "Abadi",
        hasDivisions = false,
        maxDivision = 1,
        starsPerDivision = Int.MAX_VALUE, // Unlimited!
        baseCumulativeStars = 325,        // 325+ (Abadi stars = 0, 1, 2, ... unlimited; 500+ = Top 100 bonus)
        accentHex = 0xFFFFD166,
        titleReward = "Sang Abadi",
        borderId = "border_abadi",
        borderLabel = "Bingkai Kosmik Abadi",
        seasonCoinReward = 6000,
        skinRewardId = "skin_aurora_abadi",
        skinRewardLabel = "Skin Meja Aurora Abadi",
        cardSkinRewardId = "card_abadi",
        cardSkinRewardLabel = "Skin Kartu Aurora Abadi",
        nicknameSkinRewardId = "nick_abadi",
        nicknameSkinRewardLabel = "Nickname Kosmik Abadi",
        winEffectRewardId = "fx_abadi",
        winEffectRewardLabel = "Efek Menang Supernova Abadi"
    );

    val accentColor: Color get() = Color(accentHex)

    companion object {
        fun fromId(id: String?): RankTier =
            entries.firstOrNull { it.id == id?.lowercase()?.trim() } ?: PEMULA
    }
}

data class RankPosition(
    val tier: RankTier,
    val level: Int = 1, // 1..5 for divided tiers; 1 for Panglima..Abadi
    val stars: Int = 0  // Current progress stars in tier/division (unlimited for Abadi)
) {
    val label: String
        get() = if (tier.hasDivisions) "${tier.displayName} $level" else tier.displayName

    val progressText: String
        get() = if (tier == RankTier.ABADI) "$stars Bintang" else "$stars/${tier.starsPerDivision}"

    val fullText: String
        get() = "$label ($progressText)"

    val totalStars: Int
        get() = when {
            tier.hasDivisions -> tier.baseCumulativeStars + ((level.coerceIn(1, 5) - 1) * tier.starsPerDivision) + stars.coerceAtLeast(0)
            else -> tier.baseCumulativeStars + stars.coerceAtLeast(0)
        }

    fun compareStrength(other: RankPosition): Int = totalStars.compareTo(other.totalStars)
}

data class SeasonInfo(
    val seasonId: String,      // e.g. "2026_S6"
    val seasonNumber: Int,     // monotonic index since 2026-01
    val label: String,         // e.g. "Season 6 • Nov–Des 2026"
    val startMillisUtc: Long,
    val endMillisUtc: Long
) {
    fun remainingText(nowMillis: Long = System.currentTimeMillis()): String {
        val diff = (endMillisUtc - nowMillis).coerceAtLeast(0L)
        val hours = diff / 3_600_000L
        return if (hours >= 24L) {
            val days = ceil(diff.toDouble() / 86_400_000.0).toLong().coerceAtLeast(1L)
            "Season berakhir dalam $days hari"
        } else {
            val h = hours.coerceAtLeast(1L)
            "Season berakhir dalam $h jam"
        }
    }

    fun daysRemaining(nowMillis: Long = System.currentTimeMillis()): Long {
        val diff = (endMillisUtc - nowMillis).coerceAtLeast(0L)
        return ceil(diff.toDouble() / 86_400_000.0).toLong()
    }
}

data class SeasonReward(
    val tier: RankTier,
    val coins: Int,
    val borderId: String,
    val borderLabel: String,
    val title: String,
    val skinId: String,
    val skinLabel: String,
    val cardSkinId: String = "",
    val cardSkinLabel: String = "",
    val nicknameSkinId: String = "",
    val nicknameSkinLabel: String = "",
    val winEffectId: String = "",
    val winEffectLabel: String = ""
)

data class SeasonResetOutcome(
    val oldSeasonId: String,
    val newSeasonId: String,
    val previousRank: RankPosition,
    val highestBeforeReset: RankPosition,
    val newRank: RankPosition,
    val gotTop100Bonus: Boolean,
    val reward: SeasonReward
) {
    val popupTitle: String get() = "Season Baru! Rank kamu sekarang ${newRank.label}"

    fun toJson(): String = JSONObject().apply {
        put("oldSeasonId", oldSeasonId)
        put("newSeasonId", newSeasonId)
        put("prevTier", previousRank.tier.id)
        put("prevLevel", previousRank.level)
        put("prevStars", previousRank.stars)
        put("highTier", highestBeforeReset.tier.id)
        put("highLevel", highestBeforeReset.level)
        put("highStars", highestBeforeReset.stars)
        put("newTier", newRank.tier.id)
        put("newLevel", newRank.level)
        put("newStars", newRank.stars)
        put("top100Bonus", gotTop100Bonus)
        put("coins", reward.coins)
        put("borderId", reward.borderId)
        put("borderLabel", reward.borderLabel)
        put("title", reward.title)
        put("skinId", reward.skinId)
        put("skinLabel", reward.skinLabel)
        put("cardSkinId", reward.cardSkinId)
        put("cardSkinLabel", reward.cardSkinLabel)
        put("nicknameSkinId", reward.nicknameSkinId)
        put("nicknameSkinLabel", reward.nicknameSkinLabel)
        put("winEffectId", reward.winEffectId)
        put("winEffectLabel", reward.winEffectLabel)
    }.toString()

    companion object {
        fun fromJson(json: String?): SeasonResetOutcome? {
            if (json.isNullOrBlank()) return null
            return try {
                val o = JSONObject(json)
                val highTier = RankTier.fromId(o.optString("highTier"))
                val reward = SeasonReward(
                    tier = highTier,
                    coins = o.optInt("coins", highTier.seasonCoinReward),
                    borderId = o.optString("borderId", highTier.borderId),
                    borderLabel = o.optString("borderLabel", highTier.borderLabel),
                    title = o.optString("title", highTier.titleReward),
                    skinId = o.optString("skinId", highTier.skinRewardId),
                    skinLabel = o.optString("skinLabel", highTier.skinRewardLabel),
                    cardSkinId = o.optString("cardSkinId", highTier.cardSkinRewardId),
                    cardSkinLabel = o.optString("cardSkinLabel", highTier.cardSkinRewardLabel),
                    nicknameSkinId = o.optString("nicknameSkinId", highTier.nicknameSkinRewardId),
                    nicknameSkinLabel = o.optString("nicknameSkinLabel", highTier.nicknameSkinRewardLabel),
                    winEffectId = o.optString("winEffectId", highTier.winEffectRewardId),
                    winEffectLabel = o.optString("winEffectLabel", highTier.winEffectRewardLabel)
                )
                SeasonResetOutcome(
                    oldSeasonId = o.optString("oldSeasonId"),
                    newSeasonId = o.optString("newSeasonId"),
                    previousRank = RankPosition(
                        RankTier.fromId(o.optString("prevTier")),
                        o.optInt("prevLevel", 1),
                        o.optInt("prevStars", 0)
                    ),
                    highestBeforeReset = RankPosition(
                        highTier,
                        o.optInt("highLevel", 1),
                        o.optInt("highStars", 0)
                    ),
                    newRank = RankPosition(
                        RankTier.fromId(o.optString("newTier")),
                        o.optInt("newLevel", 1),
                        o.optInt("newStars", 0)
                    ),
                    gotTop100Bonus = o.optBoolean("top100Bonus", false),
                    reward = reward
                )
            } catch (_: Throwable) {
                null
            }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class PlayerRankDoc(
    val uid: String = "",
    val nickname: String = "Pemain",
    val uniqueId: String = "",
    val avatarIndex: Int = 0,
    val seasonId: String = "",
    val tier: String = RankTier.PEMULA.id,
    val level: Int = 1,
    val stars: Int = 0,
    val totalStars: Int = 0,
    val highestTier: String = RankTier.PEMULA.id,
    val highestLevel: Int = 1,
    val highestStars: Int = 0,
    val highestTotalStars: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val winStreak: Int = 0,
    val lastResetFromSeasonId: String = "",
    val pendingResetPopupJson: String = "",
    val isOnline: Boolean = false,
    val lastSeenAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val currentPosition: RankPosition
        get() = RankPosition(RankTier.fromId(tier), level.coerceIn(1, 5), stars.coerceAtLeast(0))

    val highestPosition: RankPosition
        get() = RankPosition(RankTier.fromId(highestTier), highestLevel.coerceIn(1, 5), highestStars.coerceAtLeast(0))

    fun isCurrentlyOnline(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val seenMillis = lastSeenAt?.toDate()?.time ?: return false
        return isOnline && (nowMillis - seenMillis) <= ONLINE_TIMEOUT_MS
    }

    fun lastSeenLabel(nowMillis: Long = System.currentTimeMillis()): String {
        if (isCurrentlyOnline(nowMillis)) return "Online"
        val seenMillis = lastSeenAt?.toDate()?.time ?: return "Offline"
        val diffSec = ((nowMillis - seenMillis) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 60L -> "Offline • baru saja"
            diffSec < 3600L -> "Offline • ${diffSec / 60L} mnt lalu"
            diffSec < 86400L -> "Offline • ${diffSec / 3600L} jam lalu"
            else -> "Offline • ${diffSec / 86400L} hari lalu"
        }
    }

    companion object {
        const val ONLINE_TIMEOUT_MS = 120_000L // 2 minutes heartbeat window
    }
}

@Keep
@IgnoreExtraProperties
data class RankHistoryDoc(
    val seasonId: String = "",
    val finalTier: String = RankTier.PEMULA.id,
    val finalLevel: Int = 1,
    val finalStars: Int = 0,
    val highestTier: String = RankTier.PEMULA.id,
    val highestLevel: Int = 1,
    val highestStars: Int = 0,
    val totalStars: Int = 0,
    val resetToTier: String = RankTier.PEMULA.id,
    val resetToLevel: Int = 1,
    val resetToStars: Int = 0,
    val rewardCoins: Int = 0,
    val rewardBorder: String = "",
    val rewardTitle: String = "",
    val rewardSkin: String = "",
    val endedAt: Timestamp? = null
)

object RankEngine {
    const val ABADI_TOP_100_STARS = 500
    const val ABADI_TOP_100_RESET_STARS = 75

    private val MONTH_PAIRS = listOf(
        "Jan–Feb", "Mar–Apr", "Mei–Jun", "Jul–Agu", "Sep–Okt", "Nov–Des"
    )

    /**
     * Aturan kenaikan rank (ditetapkan oleh Flux Party):
     * - Menang mabar online: +1 bintang (+2 bintang saat win streak >= 3)
     * - Kalah mabar online: -1 bintang (proteksi di Pemula 1 0/5)
     */
    fun starsGainForWin(nextWinStreak: Int): Int = if (nextWinStreak >= 3) 2 else 1

    fun currentSeason(nowMillis: Long = System.currentTimeMillis()): SeasonInfo {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = nowMillis
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) // 0..11
        val block = month / 2 // 0..5 (2 bulan per season)
        val startMonth = block * 2

        val startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, startMonth, 1, 0, 0, 0)
        }
        val endYear = if (startMonth + 2 >= 12) year + 1 else year
        val endMonth = (startMonth + 2) % 12
        val endCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(endYear, endMonth, 1, 0, 0, 0)
        }

        val seasonNumber = (year - 2026) * 6 + block + 1
        val seasonIdxInYear = block + 1
        return SeasonInfo(
            seasonId = "${year}_S${seasonIdxInYear}",
            seasonNumber = seasonNumber,
            label = "Season $seasonIdxInYear • ${MONTH_PAIRS[block]} $year",
            startMillisUtc = startCal.timeInMillis,
            endMillisUtc = endCal.timeInMillis
        )
    }

    fun fromTotalStars(totalStarsRaw: Int): RankPosition {
        val total = totalStarsRaw.coerceAtLeast(0)
        return when {
            total < 25 -> {
                val level = (total / 5) + 1
                val stars = total % 5
                RankPosition(RankTier.PEMULA, level, stars)
            }
            total < 50 -> {
                val rel = total - 25
                RankPosition(RankTier.PERINTIS, (rel / 5) + 1, rel % 5)
            }
            total < 75 -> {
                val rel = total - 50
                RankPosition(RankTier.JAWARA, (rel / 5) + 1, rel % 5)
            }
            total < 100 -> {
                val rel = total - 75
                RankPosition(RankTier.KESATRIA, (rel / 5) + 1, rel % 5)
            }
            total < 125 -> RankPosition(RankTier.PANGLIMA, 1, total - 100)
            total < 175 -> RankPosition(RankTier.MAHARAJA, 1, total - 125)
            total < 325 -> RankPosition(RankTier.DEWATA, 1, total - 175)
            else -> RankPosition(RankTier.ABADI, 1, total - 325)
        }
    }

    fun applyDeltaStars(current: RankPosition, delta: Int): RankPosition {
        return fromTotalStars((current.totalStars + delta).coerceAtLeast(0))
    }

    /**
     * Tabel reset otomatis setiap 2 bulan (EXACT):
     * - Pemula 1-5 -> tetap Pemula 1 (0/5)
     * - Perintis 1-5 -> turun ke Pemula 3 (0/5)
     * - Jawara 1-5 -> turun ke Perintis 3 (0/5)
     * - Kesatria 1-5 -> turun ke Jawara 3 (0/5)
     * - Panglima (x/25) -> turun ke Kesatria 5 (0/5)
     * - Maharaja (x/50) -> turun ke Panglima (0/25)
     * - Dewata (x/150) -> turun ke Maharaja (0/50)
     * - Abadi (unlimited, < 500 bintang) -> turun ke Dewata (0/150)
     * - Abadi Top 100 (500+ bintang) -> turun ke Dewata (75/150)
     */
    fun computeResetTarget(beforeReset: RankPosition): Pair<RankPosition, Boolean> {
        return when (beforeReset.tier) {
            RankTier.PEMULA -> RankPosition(RankTier.PEMULA, 1, 0) to false
            RankTier.PERINTIS -> RankPosition(RankTier.PEMULA, 3, 0) to false
            RankTier.JAWARA -> RankPosition(RankTier.PERINTIS, 3, 0) to false
            RankTier.KESATRIA -> RankPosition(RankTier.JAWARA, 3, 0) to false
            RankTier.PANGLIMA -> RankPosition(RankTier.KESATRIA, 5, 0) to false
            RankTier.MAHARAJA -> RankPosition(RankTier.PANGLIMA, 1, 0) to false
            RankTier.DEWATA -> RankPosition(RankTier.MAHARAJA, 1, 0) to false
            RankTier.ABADI -> {
                if (beforeReset.stars >= ABADI_TOP_100_STARS) {
                    RankPosition(RankTier.DEWATA, 1, ABADI_TOP_100_RESET_STARS) to true
                } else {
                    RankPosition(RankTier.DEWATA, 1, 0) to false
                }
            }
        }
    }

    /**
     * Hadiah season selalu berdasarkan tier TERTINGGI yang dicapai sebelum reset, bukan setelah reset.
     */
    fun rewardForHighestTier(highestTier: RankTier): SeasonReward = SeasonReward(
        tier = highestTier,
        coins = highestTier.seasonCoinReward,
        borderId = highestTier.borderId,
        borderLabel = highestTier.borderLabel,
        title = highestTier.titleReward,
        skinId = highestTier.skinRewardId,
        skinLabel = highestTier.skinRewardLabel,
        cardSkinId = highestTier.cardSkinRewardId,
        cardSkinLabel = highestTier.cardSkinRewardLabel,
        nicknameSkinId = highestTier.nicknameSkinRewardId,
        nicknameSkinLabel = highestTier.nicknameSkinRewardLabel,
        winEffectId = highestTier.winEffectRewardId,
        winEffectLabel = highestTier.winEffectRewardLabel
    )

    fun evaluateSeasonReset(
        oldSeasonId: String,
        newSeasonId: String,
        currentBeforeReset: RankPosition,
        highestBeforeReset: RankPosition
    ): SeasonResetOutcome {
        val (target, bonus) = computeResetTarget(currentBeforeReset)
        val effectiveHighest = if (currentBeforeReset.compareStrength(highestBeforeReset) > 0) {
            currentBeforeReset
        } else {
            highestBeforeReset
        }
        val reward = rewardForHighestTier(effectiveHighest.tier)
        return SeasonResetOutcome(
            oldSeasonId = oldSeasonId,
            newSeasonId = newSeasonId,
            previousRank = currentBeforeReset,
            highestBeforeReset = effectiveHighest,
            newRank = target,
            gotTop100Bonus = bonus,
            reward = reward
        )
    }

    /**
     * Rank hanya berlaku pada Mabar Online dengan pemain manusia asli yang memenuhi syarat:
     * - Tidak boleh ada bot
     * - Tidak boleh main sendiri / jumlah pemain unik < minPlayers game
     * - Semua pemain di room harus merupakan anggota unik terautentikasi
     */
    fun isEligibleForRankedMatch(
        gameId: GameId,
        memberUids: List<String>,
        playerUids: List<String>,
        hasBots: Boolean
    ): Boolean {
        if (hasBots) return false
        val minRequired = GameCatalog.getById(gameId).minPlayers
        val distinctMembers = memberUids.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val distinctPlayers = playerUids.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (distinctMembers.size < minRequired || distinctPlayers.size < minRequired) return false
        if (distinctPlayers.size != playerUids.size) return false
        return distinctPlayers.all { it in distinctMembers }
    }

    /**
     * Mengevaluasi hasil akhir pertandingan online untuk perhitungan rank.
     * Mengembalikan:
     * - true: pemain menang (berhak naik bintang)
     * - false: pemain kalah (turun bintang)
     * - null: tidak eligible (solo/bot/kurang pemain/seri) -> rank tidak berubah
     */
    fun evaluateOnlineMatchOutcome(
        gameIdKey: String,
        memberUids: List<String>,
        playerUids: List<String>,
        gameStateJson: String,
        myUid: String,
        hasBots: Boolean = false
    ): Boolean? {
        val gameId = GameId.entries.firstOrNull { it.routeKey == gameIdKey } ?: return null
        if (!isEligibleForRankedMatch(gameId, memberUids, playerUids, hasBots)) return null
        val myIdx = playerUids.indexOf(myUid)
        if (myIdx < 0) return null
        return try {
            val json = JSONObject(gameStateJson)
            when (gameId) {
                GameId.CHESS -> {
                    val w = json.optString("winner")
                    if (w.isBlank()) null else (if (w == "WHITE") 0 else 1) == myIdx
                }
                GameId.UNO, GameId.UNO_FLIP, GameId.UNO_NO_MERCY -> {
                    val wIdx = json.optInt("winnerIndex", -1)
                    if (wIdx < 0 || wIdx >= playerUids.size) null else wIdx == myIdx
                }
                GameId.POKER -> {
                    val arr = json.optJSONArray("finish") ?: json.optJSONArray("finishedOrder")
                    if (arr != null && arr.length() > 0) {
                        val firstIdx = arr.optInt(0, -1)
                        if (firstIdx < 0 || firstIdx >= playerUids.size) null else firstIdx == myIdx
                    } else null
                }
                GameId.WORD_GUESS, GameId.DRAW_GUESS -> {
                    val scoresArr = json.optJSONArray("players") ?: json.optJSONArray("scores")
                    if (scoresArr != null && scoresArr.length() == playerUids.size) {
                        val scores = (0 until scoresArr.length()).map { i ->
                            val el = scoresArr.opt(i)
                            when (el) {
                                is JSONObject -> el.optInt("score", 0)
                                is Number -> el.toInt()
                                else -> 0
                            }
                        }
                        val maxScore = scores.maxOrNull() ?: return null
                        if (maxScore <= 0) return null
                        val topCount = scores.count { it == maxScore }
                        when {
                            scores[myIdx] == maxScore && topCount == 1 -> true
                            scores[myIdx] == maxScore && topCount > 1 -> null // Seri, tidak naik/turun
                            else -> false
                        }
                    } else null
                }
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun formatMatchRuleSummary(): String =
        "Hanya Mabar Online bersama teman (bukan solo / bot). Menang +1 bintang (+2 saat win streak ≥ 3), kalah -1 (aman di Pemula 1). Reset tiap 2 bulan."
}
