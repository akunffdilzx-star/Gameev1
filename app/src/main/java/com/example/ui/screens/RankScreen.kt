package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rank.PlayerRankDoc
import com.example.rank.RankEmblemBadge
import com.example.rank.RankEngine
import com.example.rank.RankHistoryDoc
import com.example.rank.RankPosition
import com.example.rank.RankTier
import com.example.rank.SeasonInfo
import com.example.social.UserAccountProfile
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassTopBar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RankScreen(
    account: UserAccountProfile?,
    myRank: PlayerRankDoc?,
    history: List<RankHistoryDoc>,
    leaderboard: List<PlayerRankDoc>,
    season: SeasonInfo,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onEquipCosmetics: (borderId: String, title: String, skinId: String) -> Unit,
    onOpenSkins: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var activeTab by remember { mutableIntStateOf(0) }
    var previewAuroraSkin by remember { mutableStateOf(false) }
    val tabs = listOf("Tabel Reset", "Top 100", "Hadiah & Skin", "Riwayat")

    val currentPos = myRank?.currentPosition ?: RankPosition(RankTier.PEMULA, 1, 0)
    val highestPos = myRank?.highestPosition ?: currentPos
    val accent = currentPos.tier.accentColor

    LiquidGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            LiquidGlassTopBar(
                title = "Rank Musiman",
                subtitle = season.label,
                onBack = onBack,
                isMuted = isMuted,
                onToggleMute = onToggleMute
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Current Rank Card + Countdown
                item {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        fillColor = GlassFillElevated,
                        accentColor = accent
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RankEmblemBadge(tier = currentPos.tier, size = 64.dp)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentPos.label,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = account?.equippedTitle ?: currentPos.tier.titleReward,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = accent
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = FluxAmber, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = season.remainingText(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = FluxAmber
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = FluxAmber, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${account?.coins ?: 0}",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextPrimary
                                        )
                                    }
                                    Text(
                                        text = "Koin",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (currentPos.tier == RankTier.ABADI) {
                                        "Bintang Abadi: ${currentPos.stars} ⭐"
                                    } else {
                                        "Progres: ${currentPos.stars} / ${currentPos.tier.starsPerDivision} bintang"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Tertinggi: ${highestPos.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FluxCyan
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val progress = if (currentPos.tier == RankTier.ABADI) {
                                (currentPos.stars.toFloat() / RankEngine.ABADI_TOP_100_STARS.toFloat()).coerceIn(0f, 1f)
                            } else {
                                (currentPos.stars.toFloat() / currentPos.tier.starsPerDivision.toFloat()).coerceIn(0f, 1f)
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = accent,
                                trackColor = Color.White.copy(alpha = 0.14f)
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatMiniPill("Menang", "${myRank?.wins ?: 0}", FluxMint)
                                StatMiniPill("Kalah", "${myRank?.losses ?: 0}", FluxPink)
                                StatMiniPill("Streak", "${myRank?.winStreak ?: 0}🔥", FluxAmber)
                                StatMiniPill("Total ⭐", "${currentPos.totalStars}", FluxCyan)
                            }
                        }
                    }
                }

                // Rule Info Card
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = FluxCyan) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Aturan Rank",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = FluxCyan
                            )
                            Text(
                                text = RankEngine.formatMatchRuleSummary(),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Hadiah dihitung dari tier tertinggi sebelum reset.",
                                style = MaterialTheme.typography.bodySmall,
                                color = FluxAmber
                            )
                        }
                    }
                }

                // Tab Bar
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            LiquidGlassChip(
                                label = label,
                                selected = activeTab == idx,
                                accentColor = if (activeTab == idx) accent else FluxCyan,
                                onClick = { activeTab = idx },
                                modifier = Modifier.testTag("rank_tab_$idx")
                            )
                        }
                    }
                }

                when (activeTab) {
                    0 -> {
                        // Tabel Reset Otomatis 2 Bulan
                        val rows = listOf(
                            Triple(RankTier.PEMULA, "Pemula 1–5 (5 ⭐/div)", "Tetap Pemula 1 (0/5)"),
                            Triple(RankTier.PERINTIS, "Perintis 1–5 (5 ⭐/div)", "Turun ke Pemula 3 (0/5)"),
                            Triple(RankTier.JAWARA, "Jawara 1–5 (5 ⭐/div)", "Turun ke Perintis 3 (0/5)"),
                            Triple(RankTier.KESATRIA, "Kesatria 1–5 (5 ⭐/div)", "Turun ke Jawara 3 (0/5)"),
                            Triple(RankTier.PANGLIMA, "Panglima (0/25)", "Turun ke Kesatria 5 (0/5)"),
                            Triple(RankTier.MAHARAJA, "Maharaja (0/50)", "Turun ke Panglima (0/25)"),
                            Triple(RankTier.DEWATA, "Dewata (0/150)", "Turun ke Maharaja (0/50)"),
                            Triple(RankTier.ABADI, "Abadi (unlimited)", "Turun ke Dewata (0/150)"),
                            Triple(RankTier.ABADI, "Abadi Top 100 (500+ ⭐)", "Turun ke Dewata (75/150) Bonus!")
                        )
                        items(rows) { (tier, before, after) ->
                            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = tier.accentColor) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RankEmblemBadge(tier = tier, size = 38.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = before,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "→ $after",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = tier.accentColor
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "+${tier.seasonCoinReward} 🪙",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = FluxAmber
                                        )
                                        if (tier == RankTier.ABADI) {
                                            Text(
                                                text = "+Skin ✨",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = FluxPink
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Top 100 Leaderboard
                        if (leaderboard.isEmpty()) {
                            item {
                                EmptyRankCard(
                                    icon = Icons.Rounded.Leaderboard,
                                    message = "Belum ada data papan peringkat season ini. Mainkan mabar online untuk masuk Top 100!"
                                )
                            }
                        } else {
                            items(leaderboard.withIndex().toList(), key = { it.value.uid }) { (idx, entry) ->
                                val pos = entry.currentPosition
                                val isMe = entry.uid == account?.uid
                                LiquidGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    accentColor = if (isMe) FluxMint else pos.tier.accentColor
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "#${idx + 1}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (idx < 3) FluxAmber else TextSecondary,
                                            modifier = Modifier.width(38.dp)
                                        )
                                        val isOnline = entry.isCurrentlyOnline()
                                        Box {
                                            AvatarBadge(index = entry.avatarIndex, modifier = Modifier.size(36.dp))
                                            PresenceStatusDot(
                                                isOnline = isOnline,
                                                modifier = Modifier.align(Alignment.BottomEnd)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.nickname + if (isMe) " (Kamu)" else "",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${pos.fullText} • ${if (isOnline) "Online" else "Offline"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isOnline) FluxMint else pos.tier.accentColor
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = FluxAmber, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = "${entry.totalStars}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = FluxAmber
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Penjelasan Hadiah Season & Live Preview Skin Aurora Abadi
                        item {
                            val hasAuroraSkin = account?.ownedSkins?.contains(RankTier.ABADI.skinRewardId) == true
                            val showAuroraEffect = previewAuroraSkin || account?.equippedSkin == RankTier.ABADI.skinRewardId
                            val activeBorderColor = com.example.rank.borderColorForId(account?.equippedBorder ?: RankTier.PEMULA.borderId)
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                accentColor = if (showAuroraEffect) FluxPink else FluxCyan
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (showAuroraEffect) {
                                                Modifier.background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            FluxCyan.copy(alpha = 0.16f),
                                                            FluxPurple.copy(alpha = 0.22f),
                                                            FluxPink.copy(alpha = 0.18f),
                                                            FluxAmber.copy(alpha = 0.12f)
                                                        )
                                                    )
                                                )
                                            } else Modifier
                                        )
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val totalCosmetics = remember {
                                        com.example.skins.SkinCatalog.all.size +
                                            com.example.skins.CardSkinCatalog.all.size +
                                            com.example.skins.BorderSkinCatalog.all.size +
                                            com.example.skins.NicknameSkinCatalog.all.size +
                                            com.example.skins.WinEffectCatalog.all.size
                                    }
                                    val previewBorder = remember(showAuroraEffect, account?.equippedBorder) {
                                        com.example.skins.BorderSkinCatalog.getById(
                                            if (showAuroraEffect) RankTier.ABADI.borderId else account?.equippedBorder
                                        )
                                    }
                                    val previewNick = remember(showAuroraEffect, account?.equippedNicknameSkin) {
                                        com.example.skins.NicknameSkinCatalog.getById(
                                            if (showAuroraEffect) RankTier.ABADI.nicknameSkinRewardId else account?.equippedNicknameSkin
                                        )
                                    }
                                    Text(
                                        text = "Hadiah Season Lengkap",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FluxAmber
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("• Koin — Bonus tiap reset season untuk belanja.", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                        Text("• ${com.example.skins.SkinCatalog.all.size} Tema Meja & Latar (Lobby, UNO, Capsa & Catur).", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                        Text("• ${com.example.skins.CardSkinCatalog.all.size} Skin Kartu (Punggung & Bingkai Foil).", style = MaterialTheme.typography.bodySmall, color = FluxCyan)
                                        Text("• ${com.example.skins.BorderSkinCatalog.all.size} Border Avatar & ${com.example.skins.NicknameSkinCatalog.all.size} Skin Nickname.", style = MaterialTheme.typography.bodySmall, color = FluxAmber)
                                        Text("• ${com.example.skins.WinEffectCatalog.all.size} Efek Menang & Banner + Title Eksklusif.", style = MaterialTheme.typography.bodySmall, color = FluxPink, fontWeight = FontWeight.SemiBold)
                                    }

                                    com.example.ui.theme.LiquidGlassButton(
                                        text = "Buka Studio Kosmetik ($totalCosmetics Item)",
                                        onClick = onOpenSkins,
                                        accentStart = FluxPink,
                                        accentEnd = FluxPurple,
                                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "rank_open_skins_button"
                                    )

                                    // Live preview row
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.Black.copy(alpha = 0.28f))
                                            .border(
                                                width = if (showAuroraEffect) 2.dp else 1.dp,
                                                brush = if (showAuroraEffect) {
                                                    Brush.linearGradient(listOf(FluxCyan, FluxPink, FluxAmber))
                                                } else {
                                                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.2f), Color.White.copy(alpha = 0.2f)))
                                                },
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        com.example.skins.StyledAvatarFrame(borderSkin = previewBorder) {
                                            AvatarBadge(index = account?.avatarIndex ?: 0, modifier = Modifier.size(44.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            com.example.skins.StyledNicknameText(
                                                text = account?.nickname ?: "Pemain",
                                                nicknameSkin = previewNick,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = if (showAuroraEffect) "Bundle Mitos Aurora Abadi ✨" else (account?.equippedTitle ?: currentPos.tier.titleReward),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (showAuroraEffect) FluxAmber else activeBorderColor
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (previewAuroraSkin) FluxPink.copy(alpha = 0.28f) else FluxCyan.copy(alpha = 0.18f))
                                                .border(1.dp, if (previewAuroraSkin) FluxPink else FluxCyan, RoundedCornerShape(10.dp))
                                                .clickable { previewAuroraSkin = !previewAuroraSkin }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = if (previewAuroraSkin) "Tutup Preview" else "Preview Skin",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        }
                                    }

                                    if (hasAuroraSkin) {
                                        val isSkinEquipped = account?.equippedSkin == RankTier.ABADI.skinRewardId
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isSkinEquipped) FluxMint.copy(alpha = 0.22f) else FluxPink.copy(alpha = 0.24f))
                                                .border(1.dp, if (isSkinEquipped) FluxMint else FluxPink, RoundedCornerShape(12.dp))
                                                .clickable {
                                                    onEquipCosmetics(
                                                        account?.equippedBorder ?: RankTier.ABADI.borderId,
                                                        account?.equippedTitle ?: RankTier.ABADI.titleReward,
                                                        if (isSkinEquipped) "" else RankTier.ABADI.skinRewardId
                                                    )
                                                }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isSkinEquipped) "Skin Aurora Abadi Aktif (Ketuk untuk Lepas)" else "Pakai Skin Aurora Abadi ✨",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Hadiah & Skin per tier
                        items(RankTier.entries.reversed(), key = { it.id }) { tier ->
                            val ownedBorder = account?.ownedBorders?.contains(tier.borderId) == true || tier == RankTier.PEMULA
                            val equipped = account?.equippedBorder == tier.borderId
                            val hasSkin = tier.skinRewardId.isNotBlank()
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                accentColor = tier.accentColor
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RankEmblemBadge(tier = tier, size = 44.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Hadiah ${tier.displayName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text("• ${tier.seasonCoinReward} Koin", style = MaterialTheme.typography.bodySmall, color = FluxAmber)
                                        Text("• ${tier.borderLabel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text("• Title: \"${tier.titleReward}\"", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        if (hasSkin) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = FluxPink, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(tier.skinRewardLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = FluxPink)
                                            }
                                        }
                                        if (tier.cardSkinRewardLabel.isNotBlank()) {
                                            Text("• 🃏 ${tier.cardSkinRewardLabel}", style = MaterialTheme.typography.bodySmall, color = FluxCyan, fontWeight = FontWeight.SemiBold)
                                        }
                                        if (tier.nicknameSkinRewardLabel.isNotBlank()) {
                                            Text("• ✨ ${tier.nicknameSkinRewardLabel}", style = MaterialTheme.typography.bodySmall, color = FluxAmber, fontWeight = FontWeight.SemiBold)
                                        }
                                        if (tier.winEffectRewardLabel.isNotBlank()) {
                                            Text("• 🎉 ${tier.winEffectRewardLabel}", style = MaterialTheme.typography.bodySmall, color = FluxMint, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    if (ownedBorder) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (equipped) FluxMint.copy(alpha = 0.25f) else tier.accentColor.copy(alpha = 0.2f))
                                                .border(
                                                    1.dp,
                                                    if (equipped) FluxMint else tier.accentColor,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable(enabled = !equipped) {
                                                    onEquipCosmetics(
                                                        tier.borderId,
                                                        tier.titleReward,
                                                        if (account?.ownedSkins?.contains(tier.skinRewardId) == true) tier.skinRewardId else (account?.equippedSkin ?: "")
                                                    )
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (equipped) {
                                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FluxMint, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                }
                                                Text(
                                                    text = if (equipped) "Dipakai" else "Pakai",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Terkunci",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // Riwayat Season (/ranks/{uid}/history/)
                        if (history.isEmpty()) {
                            item {
                                EmptyRankCard(
                                    icon = Icons.Rounded.History,
                                    message = "Belum ada riwayat season sebelumnya."
                                )
                            }
                        } else {
                            items(history, key = { it.seasonId }) { h ->
                                val highTier = RankTier.fromId(h.highestTier)
                                val finalPos = RankPosition(RankTier.fromId(h.finalTier), h.finalLevel, h.finalStars)
                                val resetPos = RankPosition(RankTier.fromId(h.resetToTier), h.resetToLevel, h.resetToStars)
                                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = highTier.accentColor) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "Season ${h.seasonId}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Akhir: ${finalPos.fullText} • Tertinggi: ${highTier.displayName} ${if (highTier.hasDivisions) h.highestLevel else ""}".trim(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = highTier.accentColor
                                        )
                                        Text(
                                            text = "Reset ke: ${resetPos.fullText}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "Hadiah: +${h.rewardCoins} Koin • ${h.rewardTitle}" + if (h.rewardSkin.isNotBlank()) " • Skin Abadi ✨" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FluxAmber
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
}

@Composable
private fun StatMiniPill(label: String, value: String, color: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = TextPrimary)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun EmptyRankCard(icon: androidx.compose.ui.graphics.vector.ImageVector, message: String) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = FluxPurple) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = FluxPurple, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
