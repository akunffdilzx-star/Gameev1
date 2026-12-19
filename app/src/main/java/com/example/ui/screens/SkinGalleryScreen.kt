package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rank.PlayerRankDoc
import com.example.rank.RankTier
import com.example.skins.BorderSkinCatalog
import com.example.skins.CardSkinCatalog
import com.example.skins.CosmeticKind
import com.example.skins.FluxSkin
import com.example.skins.LocalActiveSkin
import com.example.skins.NicknameSkinCatalog
import com.example.skins.SkinCatalog
import com.example.skins.SkinPatternOverlay
import com.example.skins.SkinRarity
import com.example.skins.SkinUnlockType
import com.example.skins.StyledAvatarFrame
import com.example.skins.StyledNicknameText
import com.example.skins.WinEffectCatalog
import com.example.social.UserAccountProfile
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassTopBar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class PendingCosmeticPurchase(
    val kind: CosmeticKind,
    val id: String,
    val name: String,
    val description: String,
    val rarity: SkinRarity,
    val price: Int,
    val accentStart: Color,
    val accentEnd: Color
)

@Composable
fun SkinGalleryScreen(
    account: UserAccountProfile?,
    myRank: PlayerRankDoc?,
    avatarIndex: Int,
    photoPath: String?,
    statusBanner: String?,
    isBusy: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onEquipCosmetic: (CosmeticKind, String, String) -> Unit,
    onPurchaseCosmetic: (CosmeticKind, String, String, Int) -> Unit,
    onClearBanner: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val coins = account?.coins ?: 0
    val highestTier = myRank?.highestPosition?.tier ?: RankTier.PEMULA
    val nickname = account?.nickname ?: "Pemain"
    val titleText = account?.equippedTitle ?: highestTier.titleReward

    val eqTable = account?.equippedSkin.orEmpty()
    val eqCard = account?.equippedCardSkin.orEmpty()
    val eqBorder = account?.equippedBorder ?: RankTier.PEMULA.borderId
    val eqNick = account?.equippedNicknameSkin.orEmpty()
    val eqFx = account?.equippedWinEffect.orEmpty()

    val ownTable = account?.ownedSkins.orEmpty()
    val ownCard = account?.ownedCardSkins.orEmpty()
    val ownBorder = account?.ownedBorders.orEmpty()
    val ownNick = account?.ownedNicknameSkins.orEmpty()
    val ownFx = account?.ownedWinEffects.orEmpty()

    var activeCategory by remember { mutableStateOf(CosmeticKind.TABLE) }
    var activeFilter by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var pendingPurchase by remember { mutableStateOf<PendingCosmeticPurchase?>(null) }

    var selTableId by remember(eqTable) { mutableStateOf(eqTable) }
    var selCardId by remember(eqCard) { mutableStateOf(eqCard) }
    var selBorderId by remember(eqBorder) { mutableStateOf(eqBorder) }
    var selNickId by remember(eqNick) { mutableStateOf(eqNick) }
    var selFxId by remember(eqFx) { mutableStateOf(eqFx) }

    val selTable = remember(selTableId) { SkinCatalog.getById(selTableId) }
    val selCard = remember(selCardId) { CardSkinCatalog.getById(selCardId) }
    val selBorder = remember(selBorderId) { BorderSkinCatalog.getById(selBorderId) }
    val selNick = remember(selNickId) { NicknameSkinCatalog.getById(selNickId) }
    val selFx = remember(selFxId) { WinEffectCatalog.getById(selFxId) }

    val totalCatalogSize = remember {
        SkinCatalog.all.size + CardSkinCatalog.all.size + BorderSkinCatalog.all.size +
            NicknameSkinCatalog.all.size + WinEffectCatalog.all.size
    }
    val totalUnlocked = remember(ownTable, ownCard, ownBorder, ownNick, ownFx, highestTier) {
        SkinCatalog.all.count { SkinCatalog.isUnlocked(it, ownTable, highestTier) } +
            CardSkinCatalog.all.count { CardSkinCatalog.isUnlocked(it, ownCard, highestTier) } +
            BorderSkinCatalog.all.count { BorderSkinCatalog.isUnlocked(it, ownBorder, highestTier) } +
            NicknameSkinCatalog.all.count { NicknameSkinCatalog.isUnlocked(it, ownNick, highestTier) } +
            WinEffectCatalog.all.count { WinEffectCatalog.isUnlocked(it, ownFx, highestTier) }
    }

    val categoryCounts = remember {
        mapOf(
            CosmeticKind.TABLE to SkinCatalog.all.size,
            CosmeticKind.CARD to CardSkinCatalog.all.size,
            CosmeticKind.BORDER to BorderSkinCatalog.all.size,
            CosmeticKind.NICKNAME to NicknameSkinCatalog.all.size,
            CosmeticKind.WIN_FX to WinEffectCatalog.all.size
        )
    }

    val filterLabels = listOf("Semua", "Gratis", "Toko", "Rank", "Dimiliki", "Legendaris", "Mitos")

    val previewAccent = when (activeCategory) {
        CosmeticKind.TABLE -> selTable.accentPrimary
        CosmeticKind.CARD -> selCard.rimHighlight
        CosmeticKind.BORDER -> selBorder.glowColor
        CosmeticKind.NICKNAME -> selNick.gradientColors.first()
        CosmeticKind.WIN_FX -> selFx.primaryColor
    }

    CompositionLocalProvider(LocalActiveSkin provides selTable) {
        LiquidGlassBackdrop {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                LiquidGlassTopBar(
                    title = "Studio Kosmetik",
                    subtitle = "$totalUnlocked/$totalCatalogSize terbuka • Preview langsung",
                    onBack = onBack,
                    isMuted = isMuted,
                    onToggleMute = onToggleMute,
                    extraActions = {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(FluxAmber.copy(alpha = 0.20f))
                                .border(1.dp, FluxAmber.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = "Saldo koin", tint = FluxAmber, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("$coins", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        }
                    }
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!statusBanner.isNullOrBlank()) {
                        item {
                            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = FluxMint, onClick = onClearBanner) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = FluxMint, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(statusBanner, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // 5-Category Selector Row
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CosmeticKind.entries.forEach { kind ->
                                val count = categoryCounts[kind] ?: 0
                                LiquidGlassChip(
                                    label = "${kind.label} ($count)",
                                    selected = activeCategory == kind,
                                    accentColor = if (activeCategory == kind) previewAccent else FluxCyan,
                                    onClick = {
                                        activeCategory = kind
                                        activeFilter = 0
                                    },
                                    modifier = Modifier.testTag("cosmetic_cat_${kind.name.lowercase()}")
                                )
                            }
                        }
                    }

                    // Live Preview Stage per Category
                    item {
                        when (activeCategory) {
                            CosmeticKind.TABLE -> TableSkinPreviewStage(
                                skin = selTable,
                                isEquipped = eqTable == selTable.id,
                                isUnlocked = SkinCatalog.isUnlocked(selTable, ownTable, highestTier),
                                coins = coins,
                                nickname = nickname,
                                titleText = titleText,
                                avatarIndex = avatarIndex,
                                photoPath = photoPath,
                                activeBorder = selBorder,
                                activeNick = selNick,
                                isBusy = isBusy,
                                onEquip = { onEquipCosmetic(CosmeticKind.TABLE, selTable.id, selTable.name) },
                                onRequestBuy = {
                                    pendingPurchase = PendingCosmeticPurchase(
                                        CosmeticKind.TABLE, selTable.id, selTable.name, selTable.description,
                                        selTable.rarity, selTable.coinPrice, selTable.accentPrimary, selTable.accentSecondary
                                    )
                                },
                                onUnequip = { onEquipCosmetic(CosmeticKind.TABLE, SkinCatalog.CLASSIC.id, SkinCatalog.CLASSIC.name) }
                            )
                            CosmeticKind.CARD -> CardSkinPreviewStage(
                                skin = selCard,
                                isEquipped = eqCard == selCard.id,
                                isUnlocked = CardSkinCatalog.isUnlocked(selCard, ownCard, highestTier),
                                coins = coins,
                                isBusy = isBusy,
                                onEquip = { onEquipCosmetic(CosmeticKind.CARD, selCard.id, selCard.name) },
                                onRequestBuy = {
                                    pendingPurchase = PendingCosmeticPurchase(
                                        CosmeticKind.CARD, selCard.id, selCard.name, selCard.description,
                                        selCard.rarity, selCard.coinPrice, selCard.ovalTop, selCard.ovalBottom
                                    )
                                },
                                onUnequip = { onEquipCosmetic(CosmeticKind.CARD, CardSkinCatalog.DEFAULT.id, CardSkinCatalog.DEFAULT.name) }
                            )
                            CosmeticKind.BORDER -> BorderSkinPreviewStage(
                                skin = selBorder,
                                avatarIndex = avatarIndex,
                                photoPath = photoPath,
                                nickname = nickname,
                                activeNicknameSkin = selNick,
                                isEquipped = eqBorder == selBorder.id,
                                isUnlocked = BorderSkinCatalog.isUnlocked(selBorder, ownBorder, highestTier),
                                coins = coins,
                                isBusy = isBusy,
                                onEquip = { onEquipCosmetic(CosmeticKind.BORDER, selBorder.id, selBorder.name) },
                                onRequestBuy = {
                                    pendingPurchase = PendingCosmeticPurchase(
                                        CosmeticKind.BORDER, selBorder.id, selBorder.name, selBorder.description,
                                        selBorder.rarity, selBorder.coinPrice, selBorder.gradientColors.first(), selBorder.gradientColors.last()
                                    )
                                },
                                onUnequip = {
                                    val def = BorderSkinCatalog.all.first()
                                    onEquipCosmetic(CosmeticKind.BORDER, def.id, def.name)
                                }
                            )
                            CosmeticKind.NICKNAME -> NicknameSkinPreviewStage(
                                skin = selNick,
                                nickname = nickname,
                                activeBorder = selBorder,
                                avatarIndex = avatarIndex,
                                photoPath = photoPath,
                                isEquipped = eqNick == selNick.id,
                                isUnlocked = NicknameSkinCatalog.isUnlocked(selNick, ownNick, highestTier),
                                coins = coins,
                                isBusy = isBusy,
                                onEquip = { onEquipCosmetic(CosmeticKind.NICKNAME, selNick.id, selNick.name) },
                                onRequestBuy = {
                                    pendingPurchase = PendingCosmeticPurchase(
                                        CosmeticKind.NICKNAME, selNick.id, selNick.name, selNick.description,
                                        selNick.rarity, selNick.coinPrice, selNick.gradientColors.first(), selNick.gradientColors.last()
                                    )
                                },
                                onUnequip = { onEquipCosmetic(CosmeticKind.NICKNAME, NicknameSkinCatalog.DEFAULT.id, NicknameSkinCatalog.DEFAULT.name) }
                            )
                            CosmeticKind.WIN_FX -> WinEffectPreviewStage(
                                skin = selFx,
                                nickname = nickname,
                                activeNicknameSkin = selNick,
                                isEquipped = eqFx == selFx.id,
                                isUnlocked = WinEffectCatalog.isUnlocked(selFx, ownFx, highestTier),
                                coins = coins,
                                isBusy = isBusy,
                                onEquip = { onEquipCosmetic(CosmeticKind.WIN_FX, selFx.id, selFx.name) },
                                onRequestBuy = {
                                    pendingPurchase = PendingCosmeticPurchase(
                                        CosmeticKind.WIN_FX, selFx.id, selFx.name, selFx.description,
                                        selFx.rarity, selFx.coinPrice, selFx.primaryColor, selFx.secondaryColor
                                    )
                                },
                                onUnequip = { onEquipCosmetic(CosmeticKind.WIN_FX, WinEffectCatalog.DEFAULT.id, WinEffectCatalog.DEFAULT.name) }
                            )
                        }
                    }

                    // Compact Search Bar for browsing 250 skins
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it.take(32) },
                            placeholder = {
                                Text(
                                    text = "Cari skin (Garuda, Naga, Neon, Mochi...)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = "Cari skin", tint = previewAccent, modifier = Modifier.size(18.dp))
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Hapus pencarian", tint = TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = previewAccent,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                                focusedContainerColor = Color(0x99101936),
                                unfocusedContainerColor = Color(0x7A0E152E),
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("skin_search_input")
                        )
                    }

                    // Filter chips
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filterLabels.forEachIndexed { idx, label ->
                                LiquidGlassChip(
                                    label = label,
                                    selected = activeFilter == idx,
                                    accentColor = if (activeFilter == idx) previewAccent else FluxCyan,
                                    onClick = { activeFilter = idx },
                                    modifier = Modifier.testTag("skin_filter_$idx")
                                )
                            }
                        }
                    }

                    // Category 2-column grids
                    when (activeCategory) {
                        CosmeticKind.TABLE -> {
                            val list = SkinCatalog.all.filter {
                                matchesFilter(activeFilter, it.unlockType, it.rarity, SkinCatalog.isUnlocked(it, ownTable, highestTier)) &&
                                    matchesQuery(searchQuery, it.name, it.description, it.shortBadge)
                            }
                            if (list.isEmpty()) {
                                item { EmptySkinSearchRow(query = searchQuery) }
                            } else {
                                val rows = list.chunked(2)
                                items(rows.size) { rowIdx ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        rows[rowIdx].forEach { skin ->
                                            TableSkinSwatchCard(
                                                skin = skin,
                                                isUnlocked = SkinCatalog.isUnlocked(skin, ownTable, highestTier),
                                                isEquipped = eqTable == skin.id,
                                                isSelected = selTableId == skin.id,
                                                onClick = { selTableId = skin.id },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rows[rowIdx].size < 2) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        CosmeticKind.CARD -> {
                            val list = CardSkinCatalog.all.filter {
                                matchesFilter(activeFilter, it.unlockType, it.rarity, CardSkinCatalog.isUnlocked(it, ownCard, highestTier)) &&
                                    matchesQuery(searchQuery, it.name, it.description, it.shortBadge)
                            }
                            if (list.isEmpty()) {
                                item { EmptySkinSearchRow(query = searchQuery) }
                            } else {
                                val rows = list.chunked(2)
                                items(rows.size) { rowIdx ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        rows[rowIdx].forEach { skin ->
                                            CardSkinSwatchCard(
                                                skin = skin,
                                                isUnlocked = CardSkinCatalog.isUnlocked(skin, ownCard, highestTier),
                                                isEquipped = eqCard == skin.id,
                                                isSelected = selCardId == skin.id,
                                                onClick = { selCardId = skin.id },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rows[rowIdx].size < 2) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        CosmeticKind.BORDER -> {
                            val list = BorderSkinCatalog.all.filter {
                                matchesFilter(activeFilter, it.unlockType, it.rarity, BorderSkinCatalog.isUnlocked(it, ownBorder, highestTier)) &&
                                    matchesQuery(searchQuery, it.name, it.description, "")
                            }
                            if (list.isEmpty()) {
                                item { EmptySkinSearchRow(query = searchQuery) }
                            } else {
                                val rows = list.chunked(2)
                                items(rows.size) { rowIdx ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        rows[rowIdx].forEach { skin ->
                                            BorderSkinSwatchCard(
                                                skin = skin,
                                                avatarIndex = avatarIndex,
                                                photoPath = photoPath,
                                                isUnlocked = BorderSkinCatalog.isUnlocked(skin, ownBorder, highestTier),
                                                isEquipped = eqBorder == skin.id,
                                                isSelected = selBorderId == skin.id,
                                                onClick = { selBorderId = skin.id },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rows[rowIdx].size < 2) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        CosmeticKind.NICKNAME -> {
                            val list = NicknameSkinCatalog.all.filter {
                                matchesFilter(activeFilter, it.unlockType, it.rarity, NicknameSkinCatalog.isUnlocked(it, ownNick, highestTier)) &&
                                    matchesQuery(searchQuery, it.name, it.description, it.badgeSymbol)
                            }
                            if (list.isEmpty()) {
                                item { EmptySkinSearchRow(query = searchQuery) }
                            } else {
                                val rows = list.chunked(2)
                                items(rows.size) { rowIdx ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        rows[rowIdx].forEach { skin ->
                                            NicknameSkinSwatchCard(
                                                skin = skin,
                                                nickname = nickname,
                                                isUnlocked = NicknameSkinCatalog.isUnlocked(skin, ownNick, highestTier),
                                                isEquipped = eqNick == skin.id,
                                                isSelected = selNickId == skin.id,
                                                onClick = { selNickId = skin.id },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rows[rowIdx].size < 2) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        CosmeticKind.WIN_FX -> {
                            val list = WinEffectCatalog.all.filter {
                                matchesFilter(activeFilter, it.unlockType, it.rarity, WinEffectCatalog.isUnlocked(it, ownFx, highestTier)) &&
                                    matchesQuery(searchQuery, it.name, it.description, it.shortBadge)
                            }
                            if (list.isEmpty()) {
                                item { EmptySkinSearchRow(query = searchQuery) }
                            } else {
                                val rows = list.chunked(2)
                                items(rows.size) { rowIdx ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        rows[rowIdx].forEach { skin ->
                                            WinEffectSwatchCard(
                                                skin = skin,
                                                isUnlocked = WinEffectCatalog.isUnlocked(skin, ownFx, highestTier),
                                                isEquipped = eqFx == skin.id,
                                                isSelected = selFxId == skin.id,
                                                onClick = { selFxId = skin.id },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rows[rowIdx].size < 2) Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }

    val toBuy = pendingPurchase
    if (toBuy != null) {
        val canAfford = coins >= toBuy.price
        AlertDialog(
            onDismissRequest = { pendingPurchase = null },
            containerColor = Color(0xFF151C36),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = toBuy.accentStart)
                    Text(
                        text = if (canAfford) "Beli ${toBuy.kind.label}?" else "Koin Belum Cukup",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${toBuy.name} (${toBuy.rarity.label})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = toBuy.accentStart)
                    Text(toBuy.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Harga", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text("${toBuy.price} Koin", fontWeight = FontWeight.Bold, color = FluxAmber)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(if (canAfford) "Sisa Saldo" else "Saldo Kamu", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text("${if (canAfford) coins - toBuy.price else coins} Koin", fontWeight = FontWeight.Bold, color = if (canAfford) FluxMint else FluxCoral)
                        }
                    }
                    if (!canAfford) {
                        Text(
                            text = "Mainkan mabar online (+60 menang, +25 main) atau raih hadiah reset season untuk menambah koin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            },
            confirmButton = {
                if (canAfford) {
                    LiquidGlassButton(
                        text = "Beli & Pakai",
                        onClick = {
                            pendingPurchase = null
                            onPurchaseCosmetic(toBuy.kind, toBuy.id, toBuy.name, toBuy.price)
                        },
                        accentStart = toBuy.accentStart,
                        accentEnd = toBuy.accentEnd,
                        testTag = "confirm_buy_skin_button"
                    )
                } else {
                    TextButton(onClick = { pendingPurchase = null }) { Text("Mengerti", color = FluxCyan) }
                }
            },
            dismissButton = {
                if (canAfford) {
                    TextButton(onClick = { pendingPurchase = null }) { Text("Batal", color = TextSecondary) }
                }
            }
        )
    }
}

private fun matchesFilter(filterIdx: Int, unlockType: SkinUnlockType, rarity: SkinRarity, isUnlocked: Boolean): Boolean = when (filterIdx) {
    1 -> unlockType == SkinUnlockType.FREE
    2 -> unlockType == SkinUnlockType.COINS
    3 -> unlockType == SkinUnlockType.RANK
    4 -> isUnlocked
    5 -> rarity == SkinRarity.LEGENDARY
    6 -> rarity == SkinRarity.MYTHIC
    else -> true
}

private fun matchesQuery(query: String, name: String, description: String, extra: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    return name.lowercase().contains(q) || description.lowercase().contains(q) || extra.lowercase().contains(q)
}

@Composable
private fun EmptySkinSearchRow(query: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x80101936))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (query.isNotBlank()) "Tidak ada skin yang cocok dengan \"$query\"." else "Tidak ada skin di filter ini.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun TableSkinPreviewStage(
    skin: FluxSkin,
    isEquipped: Boolean,
    isUnlocked: Boolean,
    coins: Int,
    nickname: String,
    titleText: String,
    avatarIndex: Int,
    photoPath: String?,
    activeBorder: com.example.skins.BorderSkin,
    activeNick: com.example.skins.NicknameSkin,
    isBusy: Boolean,
    onEquip: () -> Unit,
    onRequestBuy: () -> Unit,
    onUnequip: () -> Unit
) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), fillColor = GlassFillElevated, accentColor = skin.accentPrimary) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(skin.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    CosmeticRarityPill(rarity = skin.rarity)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(skin.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .height(104.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(skin.tableOuterStart, skin.tableOuterEnd)))
                        .border(2.dp, Brush.linearGradient(skin.borderGradient), RoundedCornerShape(18.dp))
                        .padding(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(13.dp))
                            .background(Brush.verticalGradient(listOf(skin.tableFeltTop, skin.tableFeltBottom)))
                    ) {
                        SkinPatternOverlay(pattern = skin.pattern, color = skin.patternColor, alpha = 0.36f)
                        Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color.Black.copy(alpha = 0.42f))
                                        .border(1.dp, skin.accentPrimary.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(skin.shortBadge, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = skin.accentHighlight)
                                }
                                Icon(Icons.Rounded.Palette, contentDescription = null, tint = skin.accentPrimary, modifier = Modifier.size(14.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                StyledAvatarFrame(borderSkin = activeBorder) {
                                    AvatarBadge(index = avatarIndex, photoPath = photoPath, modifier = Modifier.size(26.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    StyledNicknameText(text = nickname, nicknameSkin = activeNick, style = MaterialTheme.typography.labelMedium, showBadge = false)
                                    Text(titleText, fontSize = 9.sp, color = skin.accentPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(0.75f)
                        .height(104.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(skin.chessFrameStart, skin.chessFrameEnd)))
                        .border(1.5.dp, skin.accentPrimary.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Column(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        ) {
                            for (r in 0..3) {
                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    for (c in 0..3) {
                                        Box(modifier = Modifier.weight(1f).fillMaxSize().background(if ((r + c) % 2 == 0) skin.chessLight else skin.chessDark))
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf(skin.accentPrimary, skin.accentSecondary, skin.accentHighlight).forEach { col ->
                                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(col).border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape))
                            }
                        }
                    }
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
                accentStart = skin.accentPrimary,
                accentEnd = skin.accentSecondary,
                isBusy = isBusy,
                onEquip = onEquip,
                onRequestBuy = onRequestBuy,
                onUnequip = onUnequip
            )
        }
    }
}

@Composable
private fun TableSkinSwatchCard(
    skin: FluxSkin,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = when {
        isEquipped -> Brush.linearGradient(listOf(FluxMint, FluxCyan))
        isSelected -> Brush.linearGradient(skin.borderGradient)
        else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.25f), skin.accentPrimary.copy(alpha = 0.30f)))
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xB8111A36))
            .border(width = if (isSelected || isEquipped) 2.dp else 1.dp, brush = borderBrush, shape = RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("skin_card_${skin.id.ifBlank { "klasik" }}")
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(skin.tableFeltTop, skin.bgBot)))
                .border(1.dp, skin.accentPrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(Brush.radialGradient(listOf(skin.orbTop.copy(alpha = 0.65f), Color.Transparent), center = Offset(size.width * 0.2f, size.height * 0.2f), radius = size.maxDimension * 0.7f))
                drawCircle(Brush.radialGradient(listOf(skin.orbPink.copy(alpha = 0.50f), Color.Transparent), center = Offset(size.width * 0.85f, size.height * 0.85f), radius = size.maxDimension * 0.6f))
            }
            SkinPatternOverlay(pattern = skin.pattern, color = skin.patternColor, alpha = 0.38f)
            Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) { CosmeticRarityPill(rarity = skin.rarity) }
            if (isEquipped) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Sedang dipakai", tint = FluxMint, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(18.dp))
            } else if (!isUnlocked) {
                Icon(Icons.Rounded.Lock, contentDescription = "Terkunci", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(16.dp))
            }
        }
        Column(modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(skin.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            when {
                isEquipped -> Text("Dipakai", style = MaterialTheme.typography.labelSmall, color = FluxMint, fontWeight = FontWeight.Bold)
                isUnlocked -> Text(if (skin.unlockType == SkinUnlockType.FREE) "Gratis • Siap" else "Dimiliki", style = MaterialTheme.typography.labelSmall, color = FluxCyan)
                skin.unlockType == SkinUnlockType.COINS -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = FluxAmber, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${skin.coinPrice} Koin", style = MaterialTheme.typography.labelSmall, color = FluxAmber, fontWeight = FontWeight.Bold)
                }
                else -> Text("Rank ${skin.requiredRankTier?.displayName.orEmpty()}", style = MaterialTheme.typography.labelSmall, color = skin.requiredRankTier?.accentColor ?: FluxPink, fontWeight = FontWeight.Bold)
            }
        }
    }
}
