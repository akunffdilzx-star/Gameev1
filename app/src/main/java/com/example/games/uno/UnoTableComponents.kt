package com.example.games.uno

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkFlipPink
import com.example.ui.theme.DarkFlipTeal
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassSecondaryButton
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Shared oval felt/arena table with active-color aura, inner dashed stitching,
 * directional indicator badge, and optional Aurora Abadi cosmic skin sheen.
 */
@Composable
fun UnoFeltTableArena(
    activeColor: PartyCardColor,
    direction: Int,
    lastActionLog: String,
    modifier: Modifier = Modifier,
    isDarkFlip: Boolean = false,
    isNoMercy: Boolean = false,
    hasAuroraSkin: Boolean = false,
    topBadgeContent: @Composable (() -> Unit)? = null,
    centerCardsContent: @Composable () -> Unit
) {
    val animatedGlow by animateColorAsState(
        targetValue = activeColor.color,
        animationSpec = tween(durationMillis = 360),
        label = "uno_table_glow"
    )

    val activeSkin = com.example.skins.LocalActiveSkin.current
    val useCustomSkin = !activeSkin.isDefault || hasAuroraSkin
    val resolvedSkin = if (hasAuroraSkin && activeSkin.isDefault) {
        com.example.skins.SkinCatalog.getById(com.example.rank.RankTier.ABADI.skinRewardId)
    } else {
        activeSkin
    }

    val outerBaseStart = when {
        useCustomSkin && !isDarkFlip && !isNoMercy -> resolvedSkin.tableOuterStart
        useCustomSkin -> resolvedSkin.tableOuterStart
        isDarkFlip -> Color(0xFF190C2E)
        isNoMercy -> Color(0xFF280D16)
        else -> Color(0xFF0A2A2F)
    }
    val outerBaseEnd = when {
        useCustomSkin -> resolvedSkin.tableOuterEnd
        isDarkFlip -> Color(0xFF0E1428)
        isNoMercy -> Color(0xFF140D1B)
        else -> Color(0xFF081A2B)
    }
    val innerFeltTop = when {
        useCustomSkin -> resolvedSkin.tableFeltTop
        isDarkFlip -> Color(0xFF21113B)
        isNoMercy -> Color(0xFF33111B)
        else -> Color(0xFF0F3D3E)
    }
    val innerFeltBottom = when {
        useCustomSkin -> resolvedSkin.tableFeltBottom
        isDarkFlip -> Color(0xFF111936)
        isNoMercy -> Color(0xFF1B0B15)
        else -> Color(0xFF0A2433)
    }
    val borderAccent = when {
        useCustomSkin -> resolvedSkin.accentPrimary
        isDarkFlip -> DarkFlipPink
        isNoMercy -> FluxCoral
        else -> animatedGlow
    }

    val infiniteTransition = rememberInfiniteTransition(label = "uno_arena_pulse")
    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "uno_aura_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp)
            .shadow(16.dp, RoundedCornerShape(36.dp), ambientColor = animatedGlow, spotColor = animatedGlow)
            .clip(RoundedCornerShape(36.dp))
            .background(
                Brush.linearGradient(listOf(outerBaseStart, outerBaseEnd))
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    if (useCustomSkin) {
                        resolvedSkin.borderGradient
                    } else {
                        listOf(
                            borderAccent.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.28f),
                            animatedGlow.copy(alpha = 0.72f)
                        )
                    }
                ),
                shape = RoundedCornerShape(36.dp)
            )
            .padding(10.dp)
    ) {
        // Inner felt surface with ambient radial glow + stitched oval rail
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(listOf(innerFeltTop, innerFeltBottom))
                )
        ) {
            if (useCustomSkin && resolvedSkin.pattern != com.example.skins.SkinPattern.NONE) {
                com.example.skins.SkinPatternOverlay(
                    pattern = resolvedSkin.pattern,
                    color = resolvedSkin.patternColor,
                    alpha = 0.24f
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            animatedGlow.copy(alpha = auraAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.65f
                    ),
                    center = center,
                    radius = size.minDimension * 0.65f
                )

                if (useCustomSkin) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                resolvedSkin.accentSecondary.copy(alpha = 0.14f),
                                resolvedSkin.accentPrimary.copy(alpha = 0.12f),
                                resolvedSkin.accentHighlight.copy(alpha = 0.10f)
                            )
                        )
                    )
                }

                // Subtle stitched inner rail
                drawRoundRect(
                    color = if (useCustomSkin) resolvedSkin.accentPrimary.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.16f),
                    topLeft = Offset(14.dp.toPx(), 14.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(
                        width = (size.width - 28.dp.toPx()).coerceAtLeast(1f),
                        height = (size.height - 28.dp.toPx()).coerceAtLeast(1f)
                    ),
                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                    style = Stroke(
                        width = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row inside table: Direction chip + optional Aurora / mode badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.border(
                            1.dp,
                            Color.White.copy(alpha = 0.22f),
                            RoundedCornerShape(999.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (direction > 0) "↻" else "↺",
                                color = if (isDarkFlip) DarkFlipTeal else FluxCyan,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (direction > 0) "Searah" else "Balik Arah",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                    }

                    if (topBadgeContent != null) {
                        topBadgeContent()
                    } else if (useCustomSkin) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.border(
                                1.dp,
                                resolvedSkin.accentHighlight.copy(alpha = 0.72f),
                                RoundedCornerShape(999.dp)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Skin ${resolvedSkin.name}",
                                    tint = resolvedSkin.accentHighlight,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = resolvedSkin.shortBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = resolvedSkin.accentHighlight,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Center card arena (draw pile + discard pile)
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    centerCardsContent()
                }

                // Active color pill + last action log strip
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.border(
                            1.dp,
                            animatedGlow.copy(alpha = 0.75f),
                            RoundedCornerShape(999.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(animatedGlow)
                                    .border(1.dp, Color.White, CircleShape)
                            )
                            Text(
                                text = "Warna Aktif: ${activeColor.displayName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = lastActionLog,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary.copy(alpha = 0.86f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

/**
 * Compact seat chip for every player in the top strip around the UNO table.
 */
@Composable
fun UnoOpponentSeatChip(
    name: String,
    cardCount: Int,
    isTurn: Boolean,
    isBot: Boolean = false,
    calledUno: Boolean = false,
    isEliminated: Boolean = false,
    mercyLimit: Int? = null,
    accentColor: Color = FluxCyan
) {
    val nearLimit = mercyLimit != null && !isEliminated && cardCount >= mercyLimit - 5
    val chipAccent = when {
        isEliminated -> TextMuted
        nearLimit -> FluxCoral
        cardCount == 1 -> FluxAmber
        isTurn -> accentColor
        else -> Color.White.copy(alpha = 0.22f)
    }

    val bgBrush = when {
        isEliminated -> Brush.linearGradient(listOf(Color(0x881A1A26), Color(0x8814141F)))
        isTurn -> Brush.linearGradient(listOf(accentColor.copy(alpha = 0.28f), Color(0xCC121A36)))
        else -> Brush.linearGradient(listOf(Color(0xAA161F3B), Color(0xAA0E1529)))
    }

    Column(
        modifier = Modifier
            .widthIn(min = 88.dp, max = 122.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bgBrush)
            .border(
                width = if (isTurn || cardCount == 1 || nearLimit) 1.6.dp else 1.dp,
                color = chipAccent,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 9.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(
                        if (isEliminated) Color(0xFF3A3A4A)
                        else if (isTurn) accentColor
                        else FluxPurple.copy(alpha = 0.7f)
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isBot) {
                    Icon(
                        imageVector = Icons.Rounded.SmartToy,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    Text(
                        text = name.trim().take(1).uppercase().ifBlank { "P" },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isEliminated) TextMuted else if (isTurn) Color.White else TextPrimary,
                    fontWeight = if (isTurn) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isEliminated) {
            Text(
                text = "ELIMINASI",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = FluxCoral
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Mini card fan badge showing remaining count
                Box(
                    modifier = Modifier
                        .size(width = 20.dp, height = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = 0.dp, y = 1.dp)
                            .rotate(-10f)
                            .size(width = 11.dp, height = 15.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF1E293B))
                            .border(0.7.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = 6.dp, y = 0.dp)
                            .rotate(8f)
                            .size(width = 12.dp, height = 16.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (cardCount == 1) FluxCoral else accentColor)
                            .border(0.7.dp, Color.White, RoundedCornerShape(3.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cardCount.toString(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                            lineHeight = 8.sp
                        )
                    }
                }

                Text(
                    text = if (mercyLimit != null) "$cardCount/$mercyLimit" else "$cardCount kartu",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        nearLimit -> FluxCoral
                        cardCount == 1 -> FluxAmber
                        else -> TextSecondary
                    },
                    fontWeight = if (cardCount == 1 || nearLimit) FontWeight.Bold else FontWeight.Medium
                )
            }

            if (mercyLimit != null) {
                LinearProgressIndicator(
                    progress = { (cardCount.toFloat() / mercyLimit.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = when {
                        nearLimit -> FluxCoral
                        cardCount >= mercyLimit / 2 -> FluxAmber
                        else -> FluxMint
                    },
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
            }

            if (cardCount == 1) {
                Surface(
                    color = if (calledUno) FluxAmber.copy(alpha = 0.28f) else FluxCoral.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = if (calledUno) "UNO!" else "SISA 1!",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = if (calledUno) FluxAmber else Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

/**
 * Layered card stack representing the draw deck with thickness depth and tap-to-draw feedback.
 */
@Composable
fun UnoDrawPileStack(
    enabled: Boolean,
    isDarkStyle: Boolean = false,
    pendingPenalty: Int = 0,
    onClick: () -> Unit,
    testTag: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 96.dp, height = 134.dp)
                .alpha(if (enabled) 1f else 0.72f),
            contentAlignment = Alignment.Center
        ) {
            // Back stack depth cards
            Box(
                modifier = Modifier
                    .offset(x = (-6).dp, y = 4.dp)
                    .rotate(-5f)
                    .size(width = 76.dp, height = 114.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDarkStyle) Color(0xFF1F1033) else Color(0xFF141827))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            )
            Box(
                modifier = Modifier
                    .offset(x = (-3).dp, y = 2.dp)
                    .rotate(-2f)
                    .size(width = 76.dp, height = 114.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDarkStyle) Color(0xFF281242) else Color(0xFF1D243A))
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            )
            OriginalPartyCard(
                cornerLabel = "",
                centerLabel = "",
                cardColor = PartyCardColor.WILD,
                isBack = true,
                isDarkStyle = isDarkStyle,
                playable = enabled,
                width = 80.dp,
                height = 118.dp,
                onClick = { if (enabled) onClick() },
                testTag = testTag
            )
            if (pendingPenalty > 0) {
                Surface(
                    color = FluxCoral,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .border(1.2.dp, Color.White, RoundedCornerShape(999.dp))
                ) {
                    Text(
                        text = "+$pendingPenalty",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (pendingPenalty > 0) "Ambil +$pendingPenalty" else "Ambil Kartu",
            style = MaterialTheme.typography.labelSmall,
            color = if (pendingPenalty > 0) FluxCoral else TextSecondary,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Sticky bottom tray holding the player's hand info, optional UNO! callout,
 * scrollable fanned cards slot, and sticky Play/Draw action buttons.
 */
@Composable
fun UnoHandActionDock(
    title: String,
    subtitle: String,
    showUnoButton: Boolean,
    onCallUno: () -> Unit,
    unoTestTag: String,
    canPlaySelected: Boolean,
    playButtonLabel: String,
    onPlaySelected: () -> Unit,
    playTestTag: String,
    playAccentStart: Color = FluxMint,
    playAccentEnd: Color = FluxCyan,
    drawButtonLabel: String,
    drawAccentColor: Color = FluxAmber,
    onDraw: () -> Unit,
    drawTestTag: String,
    mercyCurrent: Int? = null,
    mercyLimit: Int? = null,
    handContent: @Composable BoxScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp)
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xE8131B38), Color(0xF50B1126))
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            )
            .padding(top = 10.dp, bottom = 10.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showUnoButton) {
                Spacer(modifier = Modifier.width(8.dp))
                LiquidGlassButton(
                    text = "UNO!",
                    onClick = onCallUno,
                    accentStart = FluxCoral,
                    accentEnd = FluxPink,
                    leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    testTag = unoTestTag
                )
            }
        }

        if (mercyCurrent != null && mercyLimit != null) {
            val ratio = (mercyCurrent.toFloat() / mercyLimit.toFloat()).coerceIn(0f, 1f)
            val danger = mercyCurrent >= mercyLimit - 5
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (danger) "Bahaya Mercy!" else "Meter Mercy",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (danger) FluxCoral else TextSecondary
                    )
                    Text(
                        text = "$mercyCurrent / $mercyLimit kartu",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (danger) FluxCoral else FluxMint
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (danger) FluxCoral else if (mercyCurrent >= mercyLimit / 2) FluxAmber else FluxMint,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
            }
        }

        // Scrollable hand tray
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            content = handContent
        )

        // Sticky action dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LiquidGlassButton(
                text = playButtonLabel,
                onClick = onPlaySelected,
                enabled = canPlaySelected,
                accentStart = playAccentStart,
                accentEnd = playAccentEnd,
                modifier = Modifier.weight(1.25f),
                leadingIcon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp)) },
                testTag = playTestTag
            )

            LiquidGlassSecondaryButton(
                text = drawButtonLabel,
                onClick = onDraw,
                accentColor = drawAccentColor,
                modifier = Modifier.weight(1f),
                leadingIcon = { Icon(Icons.Rounded.AddCard, contentDescription = null, modifier = Modifier.size(18.dp)) },
                testTag = drawTestTag
            )
        }
    }
}

/**
 * High-contrast overlay card for Winner, Pass-and-Play Handoff, or Bot Turn states.
 */
@Composable
fun UnoOverlayStatusCard(
    accentColor: Color,
    title: String,
    subtitle: String,
    isWinner: Boolean = false,
    isHandoff: Boolean = false,
    primaryButtonText: String? = null,
    onPrimaryClick: (() -> Unit)? = null,
    primaryTestTag: String? = null,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp)
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(Color(0xF0121B3A))
            .border(
                width = 1.4.dp,
                color = accentColor.copy(alpha = 0.75f),
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isWinner) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = FluxAmber,
                modifier = Modifier.size(40.dp)
            )
        } else if (!isHandoff) {
            Icon(
                imageVector = Icons.Rounded.SmartToy,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(28.dp)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        if (primaryButtonText != null && onPrimaryClick != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassButton(
                    text = primaryButtonText,
                    onClick = onPrimaryClick,
                    modifier = Modifier.weight(1f),
                    accentStart = accentColor,
                    accentEnd = FluxCyan,
                    leadingIcon = if (isHandoff) {
                        { Icon(Icons.Rounded.Visibility, contentDescription = null) }
                    } else null,
                    testTag = primaryTestTag ?: "uno_overlay_primary_button"
                )
                if (secondaryButtonText != null && onSecondaryClick != null) {
                    LiquidGlassSecondaryButton(
                        text = secondaryButtonText,
                        onClick = onSecondaryClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Dramatic penalty warning strip for UNO No Mercy stack chains.
 */
@Composable
fun UnoPenaltyStackBanner(
    pendingPenalty: Int,
    minDrawPower: Int
) {
    Surface(
        color = FluxCoral.copy(alpha = 0.24f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 580.dp)
            .padding(horizontal = 12.dp)
            .border(1.5.dp, FluxCoral, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = FluxCoral,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "STACK +$pendingPenalty AKTIF! Balas dengan kartu ≥+$minDrawPower atau ambil semua.",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
