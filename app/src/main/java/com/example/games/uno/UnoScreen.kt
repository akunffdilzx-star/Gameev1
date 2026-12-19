package com.example.games.uno

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.audio.FluxAudioEngine
import com.example.audio.SoundEffect
import com.example.rank.RankTier
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassTopBar
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun UnoGameScreen(
    playerConfigs: List<Pair<String, Boolean>>,
    rules: UnoRulesConfig,
    isMuted: Boolean,
    audioEngine: FluxAudioEngine,
    onToggleMute: () -> Unit,
    onOpenHelp: () -> Unit,
    onExitGame: () -> Unit,
    equippedSkin: String = ""
) {
    var state by remember { mutableStateOf(UnoEngine.startNewGame(playerConfigs, rules)) }
    var selectedCardId by remember { mutableStateOf<Int?>(null) }
    var showExitConfirm by remember { mutableStateOf(false) }

    val hasAuroraSkin = equippedSkin == RankTier.ABADI.skinRewardId

    BackHandler {
        if (state.winnerIndex == null) showExitConfirm = true else onExitGame()
    }

    fun playSoundForStateTransition(prev: UnoGameState, next: UnoGameState) {
        when {
            next.winnerIndex != null -> audioEngine.play(SoundEffect.VICTORY)
            next.players.any { it.hand.size == 1 } && prev.players.none { it.hand.size == 1 } ->
                audioEngine.play(SoundEffect.ONE_CARD_WARN)
            next.pendingDrawPenalty > prev.pendingDrawPenalty -> audioEngine.play(SoundEffect.CARD_PENALTY)
            next.direction != prev.direction -> audioEngine.play(SoundEffect.CARD_REVERSE)
            next.topCard.isWild() && next.topCard.id != prev.topCard.id -> audioEngine.play(SoundEffect.CARD_WILD)
            next.topCard.id != prev.topCard.id -> {
                if (next.topCard.value in listOf(UnoValue.SKIP, UnoValue.DRAW_TWO)) {
                    audioEngine.play(SoundEffect.CARD_ACTION)
                } else {
                    audioEngine.play(SoundEffect.CARD_PLAY)
                }
            }
            else -> audioEngine.play(SoundEffect.CARD_DRAW)
        }
    }

    LaunchedEffect(state.currentPlayerIndex, state.waitingForHandoff) {
        selectedCardId = null
    }

    LaunchedEffect(state.currentPlayerIndex, state.winnerIndex, state.waitingForHandoff) {
        if (state.winnerIndex == null && !state.waitingForHandoff && state.currentPlayer.isBot) {
            delay(720L)
            val prev = state
            val next = UnoEngine.chooseBotAction(prev)
            playSoundForStateTransition(prev, next)
            state = next
        }
    }

    LiquidGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiquidGlassTopBar(
                title = "UNO Classic",
                subtitle = if (state.pendingDrawPenalty > 0) {
                    "Stack +${state.pendingDrawPenalty} • Giliran ${state.currentPlayer.name}"
                } else {
                    "Giliran ${state.currentPlayer.name}"
                },
                onBack = { if (state.winnerIndex == null) showExitConfirm = true else onExitGame() },
                isMuted = isMuted,
                onToggleMute = onToggleMute,
                onHelp = onOpenHelp
            )

            // Player seat strip
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(state.players) { idx, p ->
                    val isTurn = idx == state.currentPlayerIndex && state.winnerIndex == null
                    UnoOpponentSeatChip(
                        name = p.name,
                        cardCount = p.hand.size,
                        isTurn = isTurn,
                        isBot = p.isBot,
                        calledUno = p.calledUno,
                        accentColor = FluxCyan
                    )
                }
            }

            // Center casino-felt table arena
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                UnoFeltTableArena(
                    activeColor = state.activeColor,
                    direction = state.direction,
                    lastActionLog = state.lastActionLog,
                    hasAuroraSkin = hasAuroraSkin,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        UnoDrawPileStack(
                            enabled = !state.currentPlayer.isBot && !state.waitingForHandoff && state.winnerIndex == null,
                            pendingPenalty = state.pendingDrawPenalty,
                            onClick = {
                                val prev = state
                                val next = UnoEngine.drawAction(prev)
                                playSoundForStateTransition(prev, next)
                                selectedCardId = null
                                state = next
                            },
                            testTag = "uno_draw_pile"
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            OriginalPartyCard(
                                cornerLabel = state.topCard.value.shortLabel,
                                centerLabel = state.topCard.value.shortLabel,
                                subLabel = state.topCard.value.label.takeIf { it.length > 2 },
                                cardColor = if (state.topCard.isWild()) state.activeColor else state.topCard.color,
                                playable = true,
                                width = 94.dp,
                                height = 140.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kartu Meja",
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Bottom sticky dock: winner / handoff / bot / player hand
            val winnerIdx = state.winnerIndex
            when {
                winnerIdx != null -> {
                    val winner = state.players[winnerIdx]
                    val pts = UnoEngine.calculateRemainingPoints(state.players, winnerIdx)
                    UnoOverlayStatusCard(
                        accentColor = FluxMint,
                        title = "${winner.name} Menang!",
                        subtitle = "Skor bonus kartu lawan: $pts poin",
                        isWinner = true,
                        primaryButtonText = "Main Lagi",
                        onPrimaryClick = {
                            audioEngine.play(SoundEffect.GAME_START)
                            selectedCardId = null
                            state = UnoEngine.startNewGame(playerConfigs, rules)
                        },
                        primaryTestTag = "uno_play_again_button",
                        secondaryButtonText = "Keluar",
                        onSecondaryClick = onExitGame
                    )
                }

                state.waitingForHandoff -> {
                    UnoOverlayStatusCard(
                        accentColor = FluxPurple,
                        title = "Giliran ${state.currentPlayer.name}",
                        subtitle = "Serahkan perangkat ke ${state.currentPlayer.name} agar kartu tidak terlihat pemain lain.",
                        isHandoff = true,
                        primaryButtonText = "Buka Kartu Saya",
                        onPrimaryClick = {
                            audioEngine.play(SoundEffect.UI_CLICK)
                            state = state.copy(waitingForHandoff = false)
                        },
                        primaryTestTag = "uno_reveal_hand"
                    )
                }

                state.currentPlayer.isBot -> {
                    UnoOverlayStatusCard(
                        accentColor = FluxCyan,
                        title = "${state.currentPlayer.name} sedang berpikir...",
                        subtitle = "Bot sedang memilih kartu terbaik untuk meja saat ini."
                    )
                }

                else -> {
                    val current = state.currentPlayer
                    val selectedCard = current.hand.firstOrNull { it.id == selectedCardId }
                    val canPlaySelected = selectedCard != null && UnoEngine.canPlayCard(state, selectedCard)

                    UnoHandActionDock(
                        title = "Kartu ${current.name} (${current.hand.size})",
                        subtitle = if (canPlaySelected) {
                            "Ketuk kartu lagi atau tekan Mainkan."
                        } else {
                            "Ketuk kartu menyala untuk memilih."
                        },
                        showUnoButton = current.hand.size <= 2 && !current.calledUno,
                        onCallUno = {
                            audioEngine.play(SoundEffect.UNO_CALL)
                            state = UnoEngine.callUno(state)
                        },
                        unoTestTag = "uno_call_button",
                        canPlaySelected = canPlaySelected,
                        playButtonLabel = if (canPlaySelected) "Mainkan" else "Pilih Kartu",
                        onPlaySelected = {
                            if (canPlaySelected && selectedCard != null) {
                                val prev = state
                                val next = UnoEngine.playCard(prev, selectedCard.id)
                                playSoundForStateTransition(prev, next)
                                selectedCardId = null
                                state = next
                            }
                        },
                        playTestTag = "uno_play_selected_button",
                        playAccentStart = FluxMint,
                        playAccentEnd = FluxCyan,
                        drawButtonLabel = if (state.pendingDrawPenalty > 0) "Ambil +${state.pendingDrawPenalty}" else "Ambil Kartu",
                        drawAccentColor = if (state.pendingDrawPenalty > 0) FluxCoral else FluxAmber,
                        onDraw = {
                            val prev = state
                            val next = UnoEngine.drawAction(prev)
                            playSoundForStateTransition(prev, next)
                            selectedCardId = null
                            state = next
                        },
                        drawTestTag = "uno_draw_button"
                    ) {
                        val cardSpacing = if (current.hand.size > 6) (-16).dp else (-6).dp
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            items(current.hand, key = { it.id }) { card ->
                                val playable = UnoEngine.canPlayCard(state, card)
                                val isSelected = selectedCardId == card.id
                                Box(modifier = Modifier.zIndex(if (isSelected) 2f else 0f)) {
                                    OriginalPartyCard(
                                        cornerLabel = card.value.shortLabel,
                                        centerLabel = card.value.shortLabel,
                                        subLabel = card.value.label.takeIf { it.length > 2 },
                                        cardColor = card.color,
                                        playable = playable,
                                        isSelected = isSelected,
                                        width = 76.dp,
                                        height = 114.dp,
                                        onClick = {
                                            if (!playable) return@OriginalPartyCard
                                            if (isSelected) {
                                                val prev = state
                                                val next = UnoEngine.playCard(prev, card.id)
                                                playSoundForStateTransition(prev, next)
                                                selectedCardId = null
                                                state = next
                                            } else {
                                                selectedCardId = card.id
                                                audioEngine.play(SoundEffect.UI_CLICK)
                                            }
                                        },
                                        testTag = "uno_card_${card.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.waitingForColorChoice) {
        WildColorPickerDialog(
            colors = UnoEngine.classicColors,
            onSelect = { color ->
                audioEngine.play(SoundEffect.CARD_WILD)
                val prev = state
                val next = UnoEngine.selectWildColor(prev, color)
                playSoundForStateTransition(prev, next)
                selectedCardId = null
                state = next
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = GlassFillElevated,
            title = { Text("Keluar dari UNO?", color = TextPrimary) },
            text = { Text("Progres kartu ronde ini akan hilang.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    audioEngine.play(SoundEffect.GAME_END)
                    onExitGame()
                }) { Text("Keluar", color = FluxCoral) }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Batal", color = FluxCyan) }
            }
        )
    }
}
