package com.example

import com.example.rank.RankEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OnlineRankOutcomeRobolectricTest {

    @Test
    fun `online match outcome handles capsa key ties draws and bots`() {
        // Capsa Banting uses "finish" array
        val capsaJson = """{"finish":[1,0,2]}"""
        val players3 = listOf("u1", "u2", "u3")
        assertEquals(
            false,
            RankEngine.evaluateOnlineMatchOutcome("poker", players3, players3, capsaJson, "u1", false)
        )
        assertEquals(
            true,
            RankEngine.evaluateOnlineMatchOutcome("poker", players3, players3, capsaJson, "u2", false)
        )
        assertNull(
            RankEngine.evaluateOnlineMatchOutcome("poker", players3, players3, capsaJson, "u2", true)
        )

        // Word Guess tie -> null (no rank change)
        val players2 = listOf("u1", "u2")
        val tieJson = """{"players":[{"score":40},{"score":40}]}"""
        assertNull(
            RankEngine.evaluateOnlineMatchOutcome("word_guess", players2, players2, tieJson, "u1", false)
        )
        // Draw Guess 0-0 -> null (no rank change)
        val zeroJson = """{"players":[{"score":0},{"score":0}]}"""
        assertNull(
            RankEngine.evaluateOnlineMatchOutcome("draw_guess", players2, players2, zeroJson, "u1", false)
        )
        // Unique winner -> true for winner, false for loser
        val winJson = """{"players":[{"score":60},{"score":20}]}"""
        assertEquals(
            true,
            RankEngine.evaluateOnlineMatchOutcome("word_guess", players2, players2, winJson, "u1", false)
        )
        assertEquals(
            false,
            RankEngine.evaluateOnlineMatchOutcome("word_guess", players2, players2, winJson, "u2", false)
        )

        // Chess draw -> null
        val chessDrawJson = """{"winner":""}"""
        assertNull(
            RankEngine.evaluateOnlineMatchOutcome("chess", players2, players2, chessDrawJson, "u1", false)
        )
        // Chess white win -> true for index 0, false for index 1
        val chessWinJson = """{"winner":"WHITE"}"""
        assertEquals(
            true,
            RankEngine.evaluateOnlineMatchOutcome("chess", players2, players2, chessWinJson, "u1", false)
        )
        assertEquals(
            false,
            RankEngine.evaluateOnlineMatchOutcome("chess", players2, players2, chessWinJson, "u2", false)
        )
    }
}
