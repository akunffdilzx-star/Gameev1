package com.example.rank

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameId
import com.example.social.RoomInviteDoc
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSecondaryButton
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RankEmblemBadge(
    tier: RankTier,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val accent = tier.accentColor
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.50f), accent.copy(alpha = 0.14f), Color.Transparent)
                )
            )
            .border(1.5.dp, accent.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val shield = Path().apply {
                when (tier) {
                    RankTier.ABADI -> {
                        // 8-point crown star
                        moveTo(cx, h * 0.05f)
                        lineTo(w * 0.64f, h * 0.34f)
                        lineTo(w * 0.96f, cy)
                        lineTo(w * 0.64f, h * 0.66f)
                        lineTo(cx, h * 0.95f)
                        lineTo(w * 0.36f, h * 0.66f)
                        lineTo(w * 0.04f, cy)
                        lineTo(w * 0.36f, h * 0.34f)
                        close()
                    }
                    RankTier.DEWATA, RankTier.MAHARAJA -> {
                        // Diamond crest
                        moveTo(cx, h * 0.06f)
                        lineTo(w * 0.90f, h * 0.42f)
                        lineTo(cx, h * 0.94f)
                        lineTo(w * 0.10f, h * 0.42f)
                        close()
                    }
                    else -> {
                        // Shield crest
                        moveTo(cx, h * 0.08f)
                        lineTo(w * 0.86f, h * 0.24f)
                        lineTo(w * 0.78f, h * 0.68f)
                        lineTo(cx, h * 0.92f)
                        lineTo(w * 0.22f, h * 0.68f)
                        lineTo(w * 0.14f, h * 0.24f)
                        close()
                    }
                }
            }
            drawPath(
                path = shield,
                brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.85f), accent))
            )
            drawPath(
                path = shield,
                color = Color.White.copy(alpha = 0.8f),
                style = Stroke(width = 2f)
            )
        }
    }
}

@Composable
fun RankBadgePill(
    position: RankPosition,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val accent = position.tier.accentColor
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.18f))
            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = position.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(5.dp))
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = FluxAmber,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = if (position.tier == RankTier.ABADI) "${position.stars}" else "${position.stars}/${position.tier.starsPerDivision}",
            style = MaterialTheme.typography.labelSmall,
            color = FluxAmber
        )
    }
}

@Composable
fun SeasonCountdownBanner(
    season: SeasonInfo,
    rankPosition: RankPosition,
    coins: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("season_countdown_banner"),
        accentColor = rankPosition.tier.accentColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RankEmblemBadge(tier = rankPosition.tier, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = rankPosition.fullText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = FluxAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = season.remainingText(),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = FluxAmber
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(FluxAmber.copy(alpha = 0.16f))
                        .border(1.dp, FluxAmber.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MonetizationOn,
                        contentDescription = "Koin",
                        tint = FluxAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$coins",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Lihat Rank →",
                    style = MaterialTheme.typography.labelSmall,
                    color = FluxCyan
                )
            }
        }
    }
}

@Composable
fun IncomingInviteBanner(
    invite: RoomInviteDoc,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val game = GameCatalog.getById(GameId.entries.firstOrNull { it.routeKey == invite.gameId } ?: GameId.CHESS)
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("incoming_invite_banner"),
        accentColor = FluxMint
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Mail,
                    contentDescription = null,
                    tint = FluxMint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${invite.fromName} mengundangmu mabar!",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${game.title} • Ruang ${invite.roomCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = onDecline) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tolak undangan",
                        tint = FluxCoral
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassButton(
                    text = "Gabung Sekarang",
                    onClick = onAccept,
                    accentStart = FluxMint,
                    accentEnd = FluxCyan,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassSecondaryButton(
                    text = "Tolak",
                    onClick = onDecline,
                    modifier = Modifier.weight(0.55f)
                )
            }
        }
    }
}

@Composable
fun SeasonResetPopupDialog(
    outcome: SeasonResetOutcome,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF151C36),
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                RankEmblemBadge(tier = outcome.newRank.tier, size = 68.dp)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = outcome.popupTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Season ${outcome.oldSeasonId} berakhir. Rank sebelum reset: ${outcome.previousRank.fullText}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                if (outcome.gotTop100Bonus) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(FluxAmber.copy(alpha = 0.16f))
                            .border(1.dp, FluxAmber.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = FluxAmber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Bonus Abadi Top 100 (500+ ⭐)! Mulai di Dewata 75/150.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = FluxAmber
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, outcome.highestBeforeReset.tier.accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Hadiah Tier Tertinggi (${outcome.highestBeforeReset.label})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = outcome.highestBeforeReset.tier.accentColor
                    )
                    Text("• +${outcome.reward.coins} Koin", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Text("• Border: ${outcome.reward.borderLabel}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    Text("• Title: \"${outcome.reward.title}\"", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    if (outcome.reward.skinLabel.isNotBlank()) {
                        Text(
                            "• Tema Meja: ${outcome.reward.skinLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = FluxPink
                        )
                    }
                    if (outcome.reward.cardSkinLabel.isNotBlank()) {
                        Text(
                            "• Kartu: ${outcome.reward.cardSkinLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = FluxCyan
                        )
                    }
                    if (outcome.reward.nicknameSkinLabel.isNotBlank()) {
                        Text(
                            "• Nickname: ${outcome.reward.nicknameSkinLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = FluxAmber
                        )
                    }
                    if (outcome.reward.winEffectLabel.isNotBlank()) {
                        Text(
                            "• Efek Menang: ${outcome.reward.winEffectLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = FluxMint
                        )
                    }
                }
            }
        },
        confirmButton = {
            LiquidGlassButton(
                text = "Klaim Hadiah",
                onClick = onDismiss,
                accentStart = outcome.newRank.tier.accentColor,
                accentEnd = FluxCyan,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

fun borderColorForId(borderId: String): Color = when (borderId) {
    RankTier.ABADI.borderId -> RankTier.ABADI.accentColor
    RankTier.DEWATA.borderId -> RankTier.DEWATA.accentColor
    RankTier.MAHARAJA.borderId -> RankTier.MAHARAJA.accentColor
    RankTier.PANGLIMA.borderId -> RankTier.PANGLIMA.accentColor
    RankTier.KESATRIA.borderId -> RankTier.KESATRIA.accentColor
    RankTier.JAWARA.borderId -> RankTier.JAWARA.accentColor
    RankTier.PERINTIS.borderId -> RankTier.PERINTIS.accentColor
    else -> RankTier.PEMULA.accentColor
}
