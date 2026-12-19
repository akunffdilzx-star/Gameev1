package com.example

import com.example.data.GameId
import com.example.rank.RankEngine
import com.example.rank.RankPosition
import com.example.rank.RankTier
import com.example.social.SocialIdHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class RankSystemTest {

    @Test
    fun `tier progression follows exact star thresholds`() {
        assertEquals(RankPosition(RankTier.PEMULA, 1, 0), RankEngine.fromTotalStars(0))
        assertEquals(RankPosition(RankTier.PEMULA, 1, 4), RankEngine.fromTotalStars(4))
        assertEquals(RankPosition(RankTier.PEMULA, 2, 0), RankEngine.fromTotalStars(5))
        assertEquals(RankPosition(RankTier.PEMULA, 5, 4), RankEngine.fromTotalStars(24))

        assertEquals(RankPosition(RankTier.PERINTIS, 1, 0), RankEngine.fromTotalStars(25))
        assertEquals(RankPosition(RankTier.PERINTIS, 5, 4), RankEngine.fromTotalStars(49))

        assertEquals(RankPosition(RankTier.JAWARA, 1, 0), RankEngine.fromTotalStars(50))
        assertEquals(RankPosition(RankTier.KESATRIA, 1, 0), RankEngine.fromTotalStars(75))
        assertEquals(RankPosition(RankTier.KESATRIA, 5, 4), RankEngine.fromTotalStars(99))

        assertEquals(RankPosition(RankTier.PANGLIMA, 1, 0), RankEngine.fromTotalStars(100))
        assertEquals(RankPosition(RankTier.PANGLIMA, 1, 24), RankEngine.fromTotalStars(124))

        assertEquals(RankPosition(RankTier.MAHARAJA, 1, 0), RankEngine.fromTotalStars(125))
        assertEquals(RankPosition(RankTier.MAHARAJA, 1, 49), RankEngine.fromTotalStars(174))

        assertEquals(RankPosition(RankTier.DEWATA, 1, 0), RankEngine.fromTotalStars(175))
        assertEquals(RankPosition(RankTier.DEWATA, 1, 149), RankEngine.fromTotalStars(324))

        assertEquals(RankPosition(RankTier.ABADI, 1, 0), RankEngine.fromTotalStars(325))
        assertEquals(RankPosition(RankTier.ABADI, 1, 250), RankEngine.fromTotalStars(575))
        assertEquals(RankPosition(RankTier.ABADI, 1, 600), RankEngine.fromTotalStars(925))
    }

    @Test
    fun `reset table matches all 9 required rules including user examples`() {
        // Pemula 1-5 -> tetap Pemula 1 (0/5)
        val (r1, b1) = RankEngine.computeResetTarget(RankPosition(RankTier.PEMULA, 4, 3))
        assertEquals(RankPosition(RankTier.PEMULA, 1, 0), r1)
        assertFalse(b1)

        // Perintis 1-5 -> Pemula 3 (0/5)
        val (r2, b2) = RankEngine.computeResetTarget(RankPosition(RankTier.PERINTIS, 5, 4))
        assertEquals(RankPosition(RankTier.PEMULA, 3, 0), r2)
        assertFalse(b2)

        // Jawara 1-5 -> Perintis 3 (0/5)
        val (r3, b3) = RankEngine.computeResetTarget(RankPosition(RankTier.JAWARA, 2, 1))
        assertEquals(RankPosition(RankTier.PERINTIS, 3, 0), r3)
        assertFalse(b3)

        // Contoh 1: Kesatria 5 -> Jawara 3 (0/5)
        val (r4, b4) = RankEngine.computeResetTarget(RankPosition(RankTier.KESATRIA, 5, 3))
        assertEquals(RankPosition(RankTier.JAWARA, 3, 0), r4)
        assertFalse(b4)

        // Panglima -> Kesatria 5 (0/5)
        val (r5, b5) = RankEngine.computeResetTarget(RankPosition(RankTier.PANGLIMA, 1, 20))
        assertEquals(RankPosition(RankTier.KESATRIA, 5, 0), r5)
        assertFalse(b5)

        // Contoh 3: Maharaja 45/50 -> Panglima (0/25)
        val (r6, b6) = RankEngine.computeResetTarget(RankPosition(RankTier.MAHARAJA, 1, 45))
        assertEquals(RankPosition(RankTier.PANGLIMA, 1, 0), r6)
        assertFalse(b6)

        // Dewata -> Maharaja (0/50)
        val (r7, b7) = RankEngine.computeResetTarget(RankPosition(RankTier.DEWATA, 1, 140))
        assertEquals(RankPosition(RankTier.MAHARAJA, 1, 0), r7)
        assertFalse(b7)

        // Contoh 2: Abadi 250 bintang -> Dewata 0/150
        val (r8, b8) = RankEngine.computeResetTarget(RankPosition(RankTier.ABADI, 1, 250))
        assertEquals(RankPosition(RankTier.DEWATA, 1, 0), r8)
        assertFalse(b8)

        // Abadi Top 100 (500+ bintang) -> Dewata 75/150 (bonus!)
        val (r9, b9) = RankEngine.computeResetTarget(RankPosition(RankTier.ABADI, 1, 500))
        assertEquals(RankPosition(RankTier.DEWATA, 1, 75), r9)
        assertTrue(b9)
    }

    @Test
    fun `season rewards use highest tier before reset and grant skin only for Abadi`() {
        val outcome = RankEngine.evaluateSeasonReset(
            oldSeasonId = "2026_S5",
            newSeasonId = "2026_S6",
            currentBeforeReset = RankPosition(RankTier.DEWATA, 1, 20),
            highestBeforeReset = RankPosition(RankTier.ABADI, 1, 120)
        )
        assertEquals(RankTier.ABADI, outcome.reward.tier)
        assertEquals(RankTier.ABADI.seasonCoinReward, outcome.reward.coins)
        assertEquals("skin_aurora_abadi", outcome.reward.skinId)
        assertEquals(RankPosition(RankTier.MAHARAJA, 1, 0), outcome.newRank)
        assertEquals("Season Baru! Rank kamu sekarang Maharaja", outcome.popupTitle)

        val nonAbadi = RankEngine.rewardForHighestTier(RankTier.KESATRIA)
        assertEquals("", nonAbadi.skinId)
        assertEquals(RankTier.KESATRIA.seasonCoinReward, nonAbadi.coins)
    }

    @Test
    fun `season clock resets every 2 months and formats countdown`() {
        val dec18 = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 18, 0, 0, 0)
        }.timeInMillis
        val season = RankEngine.currentSeason(dec18)
        assertEquals("2026_S6", season.seasonId)
        assertEquals(14L, season.daysRemaining(dec18))
        assertEquals("Season berakhir dalam 14 hari", season.remainingText(dec18))

        val jan1 = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2027, Calendar.JANUARY, 1, 0, 0, 0)
        }.timeInMillis
        assertEquals("2027_S1", RankEngine.currentSeason(jan1).seasonId)
        assertNotEquals(season.seasonId, RankEngine.currentSeason(jan1).seasonId)
    }

    @Test
    fun `unique player ID is deterministic 5 digits and normalized`() {
        val idA = SocialIdHelper.uniqueIdFromUid("google_uid_abc123")
        val idA2 = SocialIdHelper.uniqueIdFromUid("google_uid_abc123")
        val idB = SocialIdHelper.uniqueIdFromUid("google_uid_xyz789")
        assertEquals(idA, idA2)
        assertNotEquals(idA, idB)
        assertEquals(5, idA.length)
        assertTrue(idA.all { it.isDigit() })
        assertTrue(SocialIdHelper.isValidFiveDigitId(idA))
        assertFalse(SocialIdHelper.isValidFiveDigitId("FP-8K4M2N"))
        assertEquals("48291", SocialIdHelper.normalizeUniqueId("48291"))
        assertEquals("48291", SocialIdHelper.normalizeUniqueId("ID: 48-2919"))
        assertEquals("123", SocialIdHelper.normalizeUniqueId("ab12c3"))
    }

    @Test
    fun `ranked eligibility blocks solo bot duplicates and insufficient players`() {
        // Reject bots
        assertFalse(
            RankEngine.isEligibleForRankedMatch(
                gameId = GameId.CHESS,
                memberUids = listOf("u1", "u2"),
                playerUids = listOf("u1", "u2"),
                hasBots = true
            )
        )
        // Reject solo
        assertFalse(
            RankEngine.isEligibleForRankedMatch(
                gameId = GameId.CHESS,
                memberUids = listOf("u1"),
                playerUids = listOf("u1"),
                hasBots = false
            )
        )
        // Reject duplicate UIDs
        assertFalse(
            RankEngine.isEligibleForRankedMatch(
                gameId = GameId.UNO,
                memberUids = listOf("u1", "u2"),
                playerUids = listOf("u1", "u1"),
                hasBots = false
            )
        )
        // Reject 2-player Poker / Capsa Banting (minPlayers = 3)
        assertFalse(
            RankEngine.isEligibleForRankedMatch(
                gameId = GameId.POKER,
                memberUids = listOf("u1", "u2"),
                playerUids = listOf("u1", "u2"),
                hasBots = false
            )
        )
        // Reject player not in memberUids
        assertFalse(
            RankEngine.isEligibleForRankedMatch(
                gameId = GameId.CHESS,
                memberUids = listOf("u1", "u2"),
                playerUids = listOf("u1", "u3"),
                hasBots = false
            )
        )
        // Accept valid 2-player Chess / UNO / Word / Draw
        assertTrue(
            RankEngine.isEligibleForRankedMatch(
                gameId = GameId.CHESS,
                memberUids = listOf("u1", "u2"),
                playerUids = listOf("u1", "u2"),
                hasBots = false
            )
        )
        // Accept valid 3-player Capsa Banting
        assertTrue(
            RankEngine.isEligibleForRankedMatch(
                gameId = GameId.POKER,
                memberUids = listOf("u1", "u2", "u3"),
                playerUids = listOf("u1", "u2", "u3"),
                hasBots = false
            )
        )
    }
}
