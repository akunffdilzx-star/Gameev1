package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.rank.RankTier
import com.example.skins.BorderSkin
import com.example.skins.CardSkin
import com.example.skins.CardSkinMiniBack
import com.example.skins.NicknameSkin
import com.example.skins.SkinPatternOverlay
import com.example.skins.SkinRarity
import com.example.skins.SkinUnlockType
import com.example.skins.StyledAvatarFrame
import com.example.skins.StyledNicknameText
import com.example.skins.WinEffectSkin
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSecondaryButton
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun CosmeticRarityPill(rarity: SkinRarity) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.dp, rarity.color.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = rarity.label,
            fontSize = 8.sp,
            fontWeight = FontWeight.ExtraBold,
            color = rarity.color
        )
    }
}

@Composable
internal fun CosmeticActionFooter(
    shortLabel: String,
    isDefault: Boolean,
    isEquipped: Boolean,
    isUnlocked: Boolean,
    unlockType: SkinUnlockType,
    coinPrice: Int,
    coins: Int,
    requiredRankTier: RankTier?,
    accentStart: Color,
    accentEnd: Color,
    isBusy: Boolean,
    onEquip: () -> Unit,
    onRequestBuy: () -> Unit,
    onUnequip: () -> Unit
) {
    when {
        isEquipped && isDefault -> {
            LiquidGlassSecondaryButton(
                text = "Klasik Aktif ✓",
                onClick = {},
                enabled = false,
                accentColor = FluxMint,
                leadingIcon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FluxMint, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        isEquipped -> {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidGlassSecondaryButton(
                    text = "Sedang Dipakai ✓",
                    onClick = {},
                    enabled = false,
                    accentColor = FluxMint,
                    leadingIcon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FluxMint, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.weight(1f)
                )
                LiquidGlassSecondaryButton(
                    text = "Lepas",
                    onClick = onUnequip,
                    enabled = !isBusy,
                    accentColor = FluxPink,
                    testTag = "unequip_skin_button"
                )
            }
        }
        isUnlocked -> {
            LiquidGlassButton(
                text = "Pakai $shortLabel",
                onClick = onEquip,
                enabled = !isBusy,
                accentStart = accentStart,
                accentEnd = accentEnd,
                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "equip_skin_button"
            )
        }
        unlockType == SkinUnlockType.COINS -> {
            val affordable = coins >= coinPrice
            LiquidGlassButton(
                text = if (affordable) "Beli • $coinPrice Koin" else "Butuh $coinPrice Koin (Saldo: $coins)",
                onClick = onRequestBuy,
                enabled = !isBusy,
                accentStart = if (affordable) FluxAmber else Color(0xFF475569),
                accentEnd = if (affordable) accentStart else Color(0xFF334155),
                leadingIcon = { Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "buy_skin_button"
            )
        }
        else -> {
            val reqName = requiredRankTier?.displayName ?: "Rank Tinggi"
            LiquidGlassSecondaryButton(
                text = "Terkunci • Capai Rank $reqName",
                onClick = {},
                enabled = false,
                accentColor = requiredRankTier?.accentColor ?: FluxPink,
                leadingIcon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SwatchStatusLine(
    isEquipped: Boolean,
    isUnlocked: Boolean,
    unlockType: SkinUnlockType,
    coinPrice: Int,
    requiredRankTier: RankTier?
) {
    when {
        isEquipped -> Text("Dipakai", style = MaterialTheme.typography.labelSmall, color = FluxMint, fontWeight = FontWeight.Bold)
        isUnlocked -> Text(
            text = if (unlockType == SkinUnlockType.FREE) "Gratis • Siap" else "Dimiliki",
            style = MaterialTheme.typography.labelSmall,
            color = FluxCyan
        )
        unlockType == SkinUnlockType.COINS -> Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = FluxAmber, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text("$coinPrice Koin", style = MaterialTheme.typography.labelSmall, color = FluxAmber, fontWeight = FontWeight.Bold)
        }
        else -> Text(
            text = "Rank ${requiredRankTier?.displayName.orEmpty()}",
            style = MaterialTheme.typography.labelSmall,
            color = requiredRankTier?.accentColor ?: FluxPink,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SwatchStatusCorner(isEquipped: Boolean, isUnlocked: Boolean, modifier: Modifier = Modifier) {
    if (isEquipped) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = "Sedang dipakai", tint = FluxMint, modifier = modifier.size(18.dp))
    } else if (!isUnlocked) {
        Icon(Icons.Rounded.Lock, contentDescription = "Terkunci", tint = Color.White.copy(alpha = 0.85f), modifier = modifier.size(16.dp))
    }
}

// ---------- CARD SKINS ----------
@Composable
internal fun CardSkinPreviewStage(
    skin: CardSkin,
    isEquipped: Boolean,
    isUnlocked: Boolean,
    coins: Int,
    isBusy: Boolean,
    onEquip: () -> Unit,
    onRequestBuy: () -> Unit,
    onUnequip: () -> Unit
) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), fillColor = GlassFillElevated, accentColor = skin.accentColor) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(skin.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                CosmeticRarityPill(skin.rarity)
            }
            Text(skin.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.32f))
                    .border(1.dp, skin.rimHighlight.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                SkinPatternOverlay(pattern = skin.pattern, color = skin.patternColor, alpha = 0.16f)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    CardSkinMiniBack(skin = skin, modifier = Modifier.width(56.dp).height(82.dp))
                    CardSkinMiniBack(skin = skin, modifier = Modifier.width(64.dp).height(94.dp))
                    CardSkinMiniBack(skin = skin, modifier = Modifier.width(56.dp).height(82.dp))
                }
            }
            CosmeticActionFooter(
                shortLabel = skin.shortBadge,
                isDefault = skin.isDefault,
                isEquipped = isEquipped,
                isUnlocked = isUnlocked,
                unlockType = skin.unlockType,
                coinPrice = skin.coinPrice,
                coins = coins,
                requiredRankTier = skin.requiredRankTier,
                accentStart = skin.ovalTop,
                accentEnd = skin.ovalBottom,
                isBusy = isBusy,
                onEquip = onEquip,
                onRequestBuy = onRequestBuy,
                onUnequip = onUnequip
            )
        }
    }
}

@Composable
internal fun CardSkinSwatchCard(
    skin: CardSkin,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = when {
        isEquipped -> Brush.linearGradient(listOf(FluxMint, FluxCyan))
        isSelected -> Brush.linearGradient(listOf(skin.rimHighlight, skin.ovalTop))
        else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.25f), skin.rimHighlight.copy(alpha = 0.25f)))
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xB8111A36))
            .border(if (isSelected || isEquipped) 2.dp else 1.dp, borderBrush, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("card_skin_${skin.id.ifBlank { "default" }}")
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(skin.backTop.copy(alpha = 0.6f), Color(0xFF0A1024)))),
            contentAlignment = Alignment.Center
        ) {
            CardSkinMiniBack(skin = skin, modifier = Modifier.width(46.dp).height(66.dp))
            Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) { CosmeticRarityPill(skin.rarity) }
            SwatchStatusCorner(isEquipped, isUnlocked, Modifier.align(Alignment.TopEnd).padding(6.dp))
        }
        Column(modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(skin.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            SwatchStatusLine(isEquipped, isUnlocked, skin.unlockType, skin.coinPrice, skin.requiredRankTier)
        }
    }
}

// ---------- BORDER SKINS ----------
@Composable
internal fun BorderSkinPreviewStage(
    skin: BorderSkin,
    avatarIndex: Int,
    photoPath: String?,
    nickname: String,
    activeNicknameSkin: NicknameSkin,
    isEquipped: Boolean,
    isUnlocked: Boolean,
    coins: Int,
    isBusy: Boolean,
    onEquip: () -> Unit,
    onRequestBuy: () -> Unit,
    onUnequip: () -> Unit
) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), fillColor = GlassFillElevated, accentColor = skin.glowColor) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(skin.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                CosmeticRarityPill(skin.rarity)
            }
            Text(skin.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.34f))
                    .border(1.dp, skin.glowColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                StyledAvatarFrame(borderSkin = skin) {
                    AvatarBadge(index = avatarIndex, photoPath = photoPath, modifier = Modifier.size(64.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    StyledNicknameText(
                        text = nickname,
                        nicknameSkin = activeNicknameSkin,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Border: ${skin.name}", style = MaterialTheme.typography.labelSmall, color = skin.glowColor)
                }
            }
            CosmeticActionFooter(
                shortLabel = "Border",
                isDefault = skin.id == RankTier.PEMULA.borderId,
                isEquipped = isEquipped,
                isUnlocked = isUnlocked,
                unlockType = skin.unlockType,
                coinPrice = skin.coinPrice,
                coins = coins,
                requiredRankTier = skin.requiredRankTier,
                accentStart = skin.gradientColors.first(),
                accentEnd = skin.gradientColors.last(),
                isBusy = isBusy,
                onEquip = onEquip,
                onRequestBuy = onRequestBuy,
                onUnequip = onUnequip
            )
        }
    }
}

@Composable
internal fun BorderSkinSwatchCard(
    skin: BorderSkin,
    avatarIndex: Int,
    photoPath: String?,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = when {
        isEquipped -> Brush.linearGradient(listOf(FluxMint, FluxCyan))
        isSelected -> Brush.linearGradient(skin.gradientColors)
        else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.25f), skin.glowColor.copy(alpha = 0.25f)))
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xB8111A36))
            .border(if (isSelected || isEquipped) 2.dp else 1.dp, borderBrush, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("border_skin_${skin.id}")
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A1024)),
            contentAlignment = Alignment.Center
        ) {
            StyledAvatarFrame(borderSkin = skin) {
                AvatarBadge(index = avatarIndex, photoPath = photoPath, modifier = Modifier.size(46.dp))
            }
            Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) { CosmeticRarityPill(skin.rarity) }
            SwatchStatusCorner(isEquipped, isUnlocked, Modifier.align(Alignment.TopEnd).padding(6.dp))
        }
        Column(modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(skin.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            SwatchStatusLine(isEquipped, isUnlocked, skin.unlockType, skin.coinPrice, skin.requiredRankTier)
        }
    }
}

// ---------- NICKNAME SKINS ----------
@Composable
internal fun NicknameSkinPreviewStage(
    skin: NicknameSkin,
    nickname: String,
    activeBorder: BorderSkin,
    avatarIndex: Int,
    photoPath: String?,
    isEquipped: Boolean,
    isUnlocked: Boolean,
    coins: Int,
    isBusy: Boolean,
    onEquip: () -> Unit,
    onRequestBuy: () -> Unit,
    onUnequip: () -> Unit
) {
    val accent = skin.gradientColors.first()
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), fillColor = GlassFillElevated, accentColor = accent) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(skin.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                CosmeticRarityPill(skin.rarity)
            }
            Text(skin.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.36f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                StyledAvatarFrame(borderSkin = activeBorder) {
                    AvatarBadge(index = avatarIndex, photoPath = photoPath, modifier = Modifier.size(44.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                StyledNicknameText(
                    text = nickname,
                    nicknameSkin = skin,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            CosmeticActionFooter(
                shortLabel = "Gaya Nama",
                isDefault = skin.isDefault,
                isEquipped = isEquipped,
                isUnlocked = isUnlocked,
                unlockType = skin.unlockType,
                coinPrice = skin.coinPrice,
                coins = coins,
                requiredRankTier = skin.requiredRankTier,
                accentStart = skin.gradientColors.first(),
                accentEnd = skin.gradientColors.last(),
                isBusy = isBusy,
                onEquip = onEquip,
                onRequestBuy = onRequestBuy,
                onUnequip = onUnequip
            )
        }
    }
}

@Composable
internal fun NicknameSkinSwatchCard(
    skin: NicknameSkin,
    nickname: String,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = when {
        isEquipped -> Brush.linearGradient(listOf(FluxMint, FluxCyan))
        isSelected -> Brush.linearGradient(skin.gradientColors)
        else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.25f), skin.gradientColors.first().copy(alpha = 0.25f)))
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xB8111A36))
            .border(if (isSelected || isEquipped) 2.dp else 1.dp, borderBrush, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("nick_skin_${skin.id.ifBlank { "default" }}")
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A1024))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            StyledNicknameText(
                text = nickname,
                nicknameSkin = skin,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
            Box(modifier = Modifier.align(Alignment.TopStart).padding(2.dp)) { CosmeticRarityPill(skin.rarity) }
            SwatchStatusCorner(isEquipped, isUnlocked, Modifier.align(Alignment.TopEnd).padding(2.dp))
        }
        Column(modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(skin.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            SwatchStatusLine(isEquipped, isUnlocked, skin.unlockType, skin.coinPrice, skin.requiredRankTier)
        }
    }
}

// ---------- WIN EFFECTS & BANNERS ----------
@Composable
internal fun WinEffectPreviewStage(
    skin: WinEffectSkin,
    nickname: String,
    activeNicknameSkin: NicknameSkin,
    isEquipped: Boolean,
    isUnlocked: Boolean,
    coins: Int,
    isBusy: Boolean,
    onEquip: () -> Unit,
    onRequestBuy: () -> Unit,
    onUnequip: () -> Unit
) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), fillColor = GlassFillElevated, accentColor = skin.primaryColor) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(skin.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                CosmeticRarityPill(skin.rarity)
            }
            Text(skin.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(102.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(skin.primaryColor.copy(alpha = 0.25f), Color(0xFF0A1024), skin.secondaryColor.copy(alpha = 0.20f))))
                    .border(1.5.dp, skin.primaryColor.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            ) {
                SkinPatternOverlay(pattern = skin.pattern, color = skin.primaryColor, alpha = 0.55f)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(skin.iconEmoji, fontSize = 26.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    StyledNicknameText(text = "$nickname Menang!", nicknameSkin = activeNicknameSkin, style = MaterialTheme.typography.titleMedium)
                }
            }
            CosmeticActionFooter(
                shortLabel = skin.shortBadge,
                isDefault = skin.isDefault,
                isEquipped = isEquipped,
                isUnlocked = isUnlocked,
                unlockType = skin.unlockType,
                coinPrice = skin.coinPrice,
                coins = coins,
                requiredRankTier = skin.requiredRankTier,
                accentStart = skin.primaryColor,
                accentEnd = skin.secondaryColor,
                isBusy = isBusy,
                onEquip = onEquip,
                onRequestBuy = onRequestBuy,
                onUnequip = onUnequip
            )
        }
    }
}

@Composable
internal fun WinEffectSwatchCard(
    skin: WinEffectSkin,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = when {
        isEquipped -> Brush.linearGradient(listOf(FluxMint, FluxCyan))
        isSelected -> Brush.linearGradient(listOf(skin.primaryColor, skin.secondaryColor))
        else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.25f), skin.primaryColor.copy(alpha = 0.25f)))
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xB8111A36))
            .border(if (isSelected || isEquipped) 2.dp else 1.dp, borderBrush, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("fx_skin_${skin.id.ifBlank { "default" }}")
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(skin.primaryColor.copy(alpha = 0.28f), Color(0xFF0A1024)))),
            contentAlignment = Alignment.Center
        ) {
            SkinPatternOverlay(pattern = skin.pattern, color = skin.primaryColor, alpha = 0.55f)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Text(skin.iconEmoji, fontSize = 18.sp)
            }
            Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) { CosmeticRarityPill(skin.rarity) }
            SwatchStatusCorner(isEquipped, isUnlocked, Modifier.align(Alignment.TopEnd).padding(6.dp))
        }
        Column(modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(skin.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            SwatchStatusLine(isEquipped, isUnlocked, skin.unlockType, skin.coinPrice, skin.requiredRankTier)
        }
    }
}
