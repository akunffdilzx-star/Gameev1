package com.example.games.unoflip

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.games.uno.WildColorPickerDialog
import com.example.rank.RankTier
import com.example.ui.theme.DarkFlipPink
import com.example.ui.theme.DarkFlipTeal
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassTopBar
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun UnoFlipGameScreen(
    playerConfigs: List<Pair<String, Boolean>>,
    isMuted: Boolean,
    audioEngine: FluxAudioEngine,
    onToggleMute: () -> Unit,
    onOpenHelp: () -> Unit,
    onExitGame: () -> Unit,
    equippedSkin: String = ""
) {
    var state by remember { mutableStateOf(UnoFlipEngine.startNewGame(playerConfigs)) }
    var selectedCardId by remember { mutableStateOf<Int?>(null) }
    var showExitConfirm by remember { mutableStateOf(false) }

    val hasAuroraSkin = equippedSkin == RankTier.ABADI.skinRewardId

    DisposableEffect(Unit) {
        onDispose { audioEngine.setDarkFlipMood(false) }
    }

    LaunchedEffect(state.isDarkSide) {
        audioEngine.setDarkFlipMood(state.isDarkSide)
    }

    LaunchedEffect(state.currentPlayerIndex, state.waitingForHandoff, state.flipAnimationCount) {
        selectedCardId = null
    }

    BackHandler {
        if (state.winnerIndex == null) showExitConfirm = true else onExitGame()
    }

    fun playFlipSfx(prev: UnoFlipState, next: UnoFlipState) {
        when {
            next.winnerIndex != null -> audioEngine.play(SoundEffect.VICTORY)
            next.isDarkSide != prev.isDarkSide -> audioEngine.play(
                if (next.isDarkSide) SoundEffect.FLIP_TO_DARK else SoundEffect.FLIP_TO_LIGHT
            )
            next.topCard.activeFace(next.isDarkSide).isWild() && next.topCard.id != prev.topCard.id ->
                audioEngine.play(SoundEffect.CARD_WILD)
            next.topCard.id != prev.topCard.id -> audioEngine.play(SoundEffect.CARD_PLAY)
            else -> audioEngine.play(SoundEffect.CARD_DRAW)
        }
    }

    LaunchedEffect(state.currentPlayerIndex, state.winnerIndex, state.waitingForHandoff, state.flipAnimationCount) {
        if (state.winnerIndex == null && !state.waitingForHandoff && state.currentPlayer.isBot) {
            delay(740L)
            val prev = state
            val next = UnoFlipEngine.chooseBotAction(prev)
            playFlipSfx(prev, next)
            state = next
        }
    }

    val sideAccent = if (state.isDarkSide) DarkFlipPink else FluxCyan

    LiquidGlassBackdrop(darkFlipShift = state.isDarkSide) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiquidGlassTopBar(
                title = "UNO Flip",
                subtitle = if (state.isDarkSide) "Sisi Gelap • Penalti Tinggi" else "Sisi Terang • Mode Normal",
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
                        accentColor = sideAccent
                    )
                }
            }

            // Center Light/Dark Flip arena
            val topFace = state.topCard.activeFace(state.isDarkSide)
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
                    isDarkFlip = state.isDarkSide,
                    hasAuroraSkin = hasAuroraSkin,
                    modifier = Modifier.fillMaxSize(),
                    topBadgeContent = {
                        Surface(
                            color = if (state.isDarkSide) DarkFlipPink.copy(alpha = 0.28f) else FluxCyan.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.border(
                                1.2.dp,
                                sideAccent,
                                RoundedCornerShape(999.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flip,
                                    contentDescription = null,
                                    tint = sideAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (state.isDarkSide) "SISI GELAP" else "SISI TERANG",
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
                            isDarkStyle = state.isDarkSide,
                            onClick = {
                                val prev = state
                                val next = UnoFlipEngine.drawAction(prev)
                                playFlipSfx(prev, next)
                                selectedCardId = null
                                state = next
                            },
                            testTag = "uno_flip_draw_pile"
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            OriginalPartyCard(
                                cornerLabel = topFace.value.shortLabel,
                                centerLabel = topFace.value.shortLabel,
                                subLabel = topFace.value.label.takeIf { it.length > 2 },
                                cardColor = if (topFace.isWild()) state.activeColor else topFace.color,
                                isDarkStyle = state.isDarkSide,
                                flipRotationY = if (state.flipAnimationCount % 2 == 1) 360f else 0f,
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
                        subtitle = "Berhasil menghabiskan kartu dua sisi.",
                        isWinner = true,
                        primaryButtonText = "Main Lagi",
                        onPrimaryClick = {
                            audioEngine.play(SoundEffect.GAME_START)
                            selectedCardId = null
                            state = UnoFlipEngine.startNewGame(playerConfigs)
                        },
                        primaryTestTag = "uno_flip_play_again_button",
                        secondaryButtonText = "Keluar",
                        onSecondaryClick = onExitGame
                    )
                }

                state.waitingForHandoff -> {
                    UnoOverlayStatusCard(
                        accentColor = DarkFlipPink,
                        title = "Giliran ${state.currentPlayer.name}",
                        subtitle = "Serahkan perangkat ke ${state.currentPlayer.name} agar kedua sisi kartu tetap rahasia.",
                        isHandoff = true,
                        primaryButtonText = "Lihat Kartu Saya",
                        onPrimaryClick = {
                            audioEngine.play(SoundEffect.UI_CLICK)
                            state = state.copy(waitingForHandoff = false)
                        },
                        primaryTestTag = "uno_flip_reveal_hand"
                    )
                }

                state.currentPlayer.isBot -> {
                    UnoOverlayStatusCard(
                        accentColor = sideAccent,
                        title = "${state.currentPlayer.name} sedang bermain...",
                        subtitle = "Bot memeriksa sisi terang & gelap kartunya."
                    )
                }

                else -> {
                    val current = state.currentPlayer
                    val selectedCard = current.hand.firstOrNull { it.id == selectedCardId }
                    val canPlaySelected = selectedCard != null && UnoFlipEngine.canPlayCard(state, selectedCard)

                    UnoHandActionDock(
                        title = "Kartu ${current.name} • ${if (state.isDarkSide) "Sisi Gelap" else "Sisi Terang"}",
                        subtitle = "Label kecil di bawah menunjukkan sisi baliknya.",
                        showUnoButton = current.hand.size <= 2 && !current.calledUno,
                        onCallUno = {
                            audioEngine.play(SoundEffect.UNO_CALL)
                            state = UnoFlipEngine.callUno(state)
                        },
                        unoTestTag = "uno_flip_call_button",
                        canPlaySelected = canPlaySelected,
                        playButtonLabel = if (canPlaySelected) "Mainkan" else "Pilih Kartu",
                        onPlaySelected = {
                            if (canPlaySelected && selectedCard != null) {
                                val prev = state
                                val next = UnoFlipEngine.playCard(prev, selectedCard.id)
                                playFlipSfx(prev, next)
                                selectedCardId = null
                                state = next
                            }
                        },
                        playTestTag = "uno_flip_play_selected",
                        playAccentStart = if (state.isDarkSide) DarkFlipPink else FluxMint,
                        playAccentEnd = if (state.isDarkSide) DarkFlipTeal else FluxCyan,
                        drawButtonLabel = "Ambil Kartu",
                        drawAccentColor = FluxAmber,
                        onDraw = {
                            val prev = state
                            val next = UnoFlipEngine.drawAction(prev)
                            playFlipSfx(prev, next)
                            selectedCardId = null
                            state = next
                        },
                        drawTestTag = "uno_flip_draw_button"
                    ) {
                        val cardSpacing = if (current.hand.size > 6) (-12).dp else (-4).dp
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            items(current.hand, key = { it.id }) { card ->
                                val face = card.activeFace(state.isDarkSide)
                                val oppositeFace = card.activeFace(!state.isDarkSide)
                                val playable = UnoFlipEngine.canPlayCard(state, card)
                                val isSelected = selectedCardId == card.id
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.zIndex(if (isSelected) 2f else 0f)
                                ) {
                                    OriginalPartyCard(
                                        cornerLabel = face.value.shortLabel,
                                        centerLabel = face.value.shortLabel,
                                        subLabel = face.value.label.takeIf { it.length > 2 },
                                        cardColor = face.color,
                                        isDarkStyle = state.isDarkSide,
                                        playable = playable,
                                        isSelected = isSelected,
                                        width = 76.dp,
                                        height = 112.dp,
                                        flipRotationY = if (state.flipAnimationCount % 2 == 1) 360f else 0f,
                                        onClick = {
                                            if (!playable) return@OriginalPartyCard
                                            if (isSelected) {
                                                val prev = state
                                                val next = UnoFlipEngine.playCard(prev, card.id)
                                                playFlipSfx(prev, next)
                                                selectedCardId = null
                                                state = next
                                            } else {
                                                selectedCardId = card.id
                                                audioEngine.play(SoundEffect.UI_CLICK)
                                            }
                                        },
                                        testTag = "uno_flip_card_${card.id}"
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(oppositeFace.color.color.copy(alpha = 0.25f))
                                            .border(0.8.dp, oppositeFace.color.color, RoundedCornerShape(999.dp))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = oppositeFace.value.shortLabel,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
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
            title = if (state.isDarkSide) "Pilih Warna Sisi Gelap" else "Pilih Warna Sisi Terang",
            colors = UnoFlipEngine.activePalette(state.isDarkSide),
            onSelect = { color ->
                audioEngine.play(SoundEffect.CARD_WILD)
                val prev = state
                val next = UnoFlipEngine.selectWildColor(prev, color)
                playFlipSfx(prev, next)
                selectedCardId = null
                state = next
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = GlassFillElevated,
            title = { Text("Keluar dari UNO Flip?", color = TextPrimary) },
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
