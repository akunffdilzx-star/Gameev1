package com.example.games.unonomercy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.audio.FluxAudioEngine
import com.example.audio.SoundEffect
import com.example.games.uno.OriginalPartyCard
import com.example.games.uno.UnoDrawPileStack
import com.example.games.uno.UnoFeltTableArena
import com.example.games.uno.UnoHandActionDock
import com.example.games.uno.UnoOpponentSeatChip
import com.example.games.uno.UnoOverlayStatusCard
import com.example.games.uno.UnoPenaltyStackBanner
import com.example.games.uno.WildColorPickerDialog
import com.example.rank.RankTier
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassSecondaryButton
import com.example.ui.theme.LiquidGlassTopBar
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun UnoNoMercyGameScreen(
    playerConfigs: List<Pair<String, Boolean>>,
    config: NoMercyConfig,
    isMuted: Boolean,
    audioEngine: FluxAudioEngine,
    onToggleMute: () -> Unit,
    onOpenHelp: () -> Unit,
    onExitGame: () -> Unit,
    equippedSkin: String = ""
) {
    var state by remember { mutableStateOf(UnoNoMercyEngine.startNewGame(playerConfigs, config)) }
    var selectedCardId by remember { mutableStateOf<Int?>(null) }
    var showExitConfirm by remember { mutableStateOf(false) }

    val hasAuroraSkin = equippedSkin == RankTier.ABADI.skinRewardId

    LaunchedEffect(state.currentPlayerIndex, state.waitingForHandoff) {
        selectedCardId = null
    }

    BackHandler {
        if (state.winnerIndex == null) showExitConfirm = true else onExitGame()
    }

    fun playNoMercySfx(prev: UnoNoMercyState, next: UnoNoMercyState) {
        when {
            next.winnerIndex != null -> audioEngine.play(SoundEffect.VICTORY)
            next.lastEliminatedName != null && next.lastEliminatedName != prev.lastEliminatedName ->
                audioEngine.play(SoundEffect.PLAYER_ELIMINATED)
            next.pendingPenalty > prev.pendingPenalty -> audioEngine.play(SoundEffect.CARD_PENALTY)
            next.topCard.isWild() && next.topCard.id != prev.topCard.id -> audioEngine.play(SoundEffect.CARD_WILD)
            next.topCard.id != prev.topCard.id -> audioEngine.play(SoundEffect.CARD_ACTION)
            else -> audioEngine.play(SoundEffect.CARD_DRAW)
        }
    }

    LaunchedEffect(state.currentPlayerIndex, state.winnerIndex, state.waitingForHandoff) {
        if (state.winnerIndex == null && !state.waitingForHandoff && state.currentPlayer.isBot) {
            delay(760L)
            val prev = state
            val next = UnoNoMercyEngine.chooseBotAction(prev)
            playNoMercySfx(prev, next)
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
                title = "UNO No Mercy",
                subtitle = "Mercy Rule: ${config.mercyLimit} Kartu = Eliminasi",
                onBack = { if (state.winnerIndex == null) showExitConfirm = true else onExitGame() },
                isMuted = isMuted,
                onToggleMute = onToggleMute,
                onHelp = onOpenHelp
            )

            // Player seat strip with live Mercy meter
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
                        isEliminated = p.isEliminated,
                        mercyLimit = config.mercyLimit,
                        accentColor = FluxPink
                    )
                }
            }

            if (state.pendingPenalty > 0) {
                UnoPenaltyStackBanner(
                    pendingPenalty = state.pendingPenalty,
                    minDrawPower = state.pendingMinDrawPower
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Crimson danger arena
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
                    isNoMercy = true,
                    hasAuroraSkin = hasAuroraSkin,
                    modifier = Modifier.fillMaxSize(),
                    topBadgeContent = {
                        Surface(
                            color = FluxCoral.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.border(
                                1.2.dp,
                                FluxCoral,
                                RoundedCornerShape(999.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = FluxAmber,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "NO MERCY",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                if (hasAuroraSkin) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "Skin Aurora Abadi",
                                        tint = FluxAmber,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        UnoDrawPileStack(
                            enabled = !state.currentPlayer.isBot && !state.waitingForHandoff && state.winnerIndex == null,
                            pendingPenalty = state.pendingPenalty,
                            onClick = {
                                val prev = state
                                val next = UnoNoMercyEngine.drawOrAcceptPenalty(prev)
                                playNoMercySfx(prev, next)
                                selectedCardId = null
                                state = next
                            },
                            testTag = "nomercy_draw_pile"
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            OriginalPartyCard(
                                cornerLabel = state.topCard.value.shortLabel,
                                centerLabel = state.topCard.value.shortLabel,
                                subLabel = state.topCard.value.label.takeIf { it.length > 2 },
                                cardColor = if (state.topCard.isWild()) state.activeColor else state.topCard.color,
                                width = 94.dp,
                                height = 140.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Kartu Meja",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Bottom sticky dock
            val winnerIdx = state.winnerIndex
            when {
                winnerIdx != null -> {
                    val winner = state.players[winnerIdx]
                    UnoOverlayStatusCard(
                        accentColor = FluxMint,
                        title = "${winner.name} Menang!",
                        subtitle = "Bertahan hidup tanpa ampun di arena No Mercy.",
                        isWinner = true,
                        primaryButtonText = "Main Lagi",
                        onPrimaryClick = {
                            audioEngine.play(SoundEffect.GAME_START)
                            selectedCardId = null
                            state = UnoNoMercyEngine.startNewGame(playerConfigs, config)
                        },
                        primaryTestTag = "nomercy_play_again_button",
                        secondaryButtonText = "Keluar",
                        onSecondaryClick = onExitGame
                    )
                }

                state.waitingForHandoff -> {
                    UnoOverlayStatusCard(
                        accentColor = FluxPink,
                        title = "Giliran ${state.currentPlayer.name}",
                        subtitle = "Serahkan perangkat ke ${state.currentPlayer.name} sebelum membuka kartu.",
                        isHandoff = true,
                        primaryButtonText = "Lihat Kartu Saya",
                        onPrimaryClick = {
                            audioEngine.play(SoundEffect.UI_CLICK)
                            state = state.copy(waitingForHandoff = false)
                        },
                        primaryTestTag = "nomercy_reveal_hand"
                    )
                }

                state.currentPlayer.isBot -> {
                    UnoOverlayStatusCard(
                        accentColor = FluxCoral,
                        title = "${state.currentPlayer.name} sedang menghitung...",
                        subtitle = "Bot mencari cara menumpuk penalti atau menghindari eliminasi."
                    )
                }

                else -> {
                    val current = state.currentPlayer
                    val selectedCard = current.hand.firstOrNull { it.id == selectedCardId }
                    val canPlaySelected = selectedCard != null && UnoNoMercyEngine.canPlayCard(state, selectedCard)

                    UnoHandActionDock(
                        title = "Kartu ${current.name}",
                        subtitle = "Wajib tekan UNO! saat sisa 1 kartu (lupa = +2).",
                        showUnoButton = current.hand.size <= 2 && !current.calledUno,
                        onCallUno = {
                            audioEngine.play(SoundEffect.UNO_CALL)
                            state = UnoNoMercyEngine.callUno(state)
                        },
                        unoTestTag = "nomercy_call_button",
                        canPlaySelected = canPlaySelected,
                        playButtonLabel = if (canPlaySelected) "Mainkan" else "Pilih Kartu",
                        onPlaySelected = {
                            if (canPlaySelected && selectedCard != null) {
                                val prev = state
                                val next = UnoNoMercyEngine.playCard(prev, selectedCard.id)
                                playNoMercySfx(prev, next)
                                selectedCardId = null
                                state = next
                            }
                        },
                        playTestTag = "nomercy_play_selected",
                        playAccentStart = FluxPink,
                        playAccentEnd = FluxPurple,
                        drawButtonLabel = if (state.pendingPenalty > 0) "Ambil +${state.pendingPenalty}" else "Ambil Kartu",
                        drawAccentColor = if (state.pendingPenalty > 0) FluxCoral else FluxAmber,
                        onDraw = {
                            val prev = state
                            val next = UnoNoMercyEngine.drawOrAcceptPenalty(prev)
                            playNoMercySfx(prev, next)
                            selectedCardId = null
                            state = next
                        },
                        drawTestTag = "nomercy_draw_button",
                        mercyCurrent = current.hand.size,
                        mercyLimit = config.mercyLimit
                    ) {
                        val cardSpacing = if (current.hand.size > 6) (-16).dp else (-6).dp
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            items(current.hand, key = { it.id }) { card ->
                                val playable = UnoNoMercyEngine.canPlayCard(state, card)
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
                                        height = 112.dp,
                                        onClick = {
                                            if (!playable) return@OriginalPartyCard
                                            if (isSelected) {
                                                val prev = state
                                                val next = UnoNoMercyEngine.playCard(prev, card.id)
                                                playNoMercySfx(prev, next)
                                                selectedCardId = null
                                                state = next
                                            } else {
                                                selectedCardId = card.id
                                                audioEngine.play(SoundEffect.UI_CLICK)
                                            }
                                        },
                                        testTag = "nomercy_card_${card.id}"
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
            colors = UnoNoMercyEngine.colors,
            onSelect = { color ->
                audioEngine.play(SoundEffect.CARD_WILD)
                val prev = state
                val next = UnoNoMercyEngine.selectWildColor(prev, color)
                playNoMercySfx(prev, next)
                selectedCardId = null
                state = next
            }
        )
    }

    if (state.waitingForSwapTarget) {
        val targets = state.players.indices.filter {
            it != state.currentPlayerIndex && !state.players[it].isEliminated
        }
        AlertDialog(
            onDismissRequest = {},
            containerColor = GlassFillElevated,
            title = { Text("Tukar Tangan dengan Siapa?", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    targets.forEach { idx ->
                        val p = state.players[idx]
                        LiquidGlassSecondaryButton(
                            text = "${p.name} (${p.hand.size} kartu)",
                            onClick = {
                                audioEngine.play(SoundEffect.CARD_ACTION)
                                state = UnoNoMercyEngine.selectSwapTarget(state, idx)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = GlassFillElevated,
            title = { Text("Keluar dari UNO No Mercy?", color = TextPrimary) },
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
