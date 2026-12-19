package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.GameId
import com.example.rank.IncomingInviteBanner
import com.example.rank.PlayerRankDoc
import com.example.rank.RankTier
import com.example.social.FriendshipDoc
import com.example.social.PlayerIdCard
import com.example.social.RoomInviteDoc
import com.example.social.UserAccountProfile
import com.example.ui.theme.FluxAmber
import com.example.ui.theme.FluxCoral
import com.example.ui.theme.FluxCyan
import com.example.ui.theme.FluxMint
import com.example.ui.theme.FluxPink
import com.example.ui.theme.FluxPurple
import com.example.ui.theme.GameCustomIcon
import com.example.ui.theme.GlassFillElevated
import com.example.ui.theme.LiquidGlassBackdrop
import com.example.ui.theme.LiquidGlassButton
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.LiquidGlassSecondaryButton
import com.example.ui.theme.LiquidGlassTopBar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FriendsScreen(
    account: UserAccountProfile?,
    friendships: List<FriendshipDoc>,
    friendPresence: Map<String, PlayerRankDoc> = emptyMap(),
    incomingInvites: List<RoomInviteDoc>,
    searchResult: PlayerIdCard?,
    statusBanner: String?,
    isBusy: Boolean,
    isMuted: Boolean,
    activeRoomCode: String?,
    onToggleMute: () -> Unit,
    onSearchById: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSendFriendRequest: (PlayerIdCard) -> Unit,
    onAcceptFriendRequest: (FriendshipDoc) -> Unit,
    onRemoveFriendship: (String) -> Unit,
    onInviteFriendToNewOrActiveRoom: (friendUid: String, friendName: String, gameId: GameId) -> Unit,
    onAcceptInvite: (RoomInviteDoc) -> Unit,
    onDeclineInvite: (RoomInviteDoc) -> Unit,
    onClearBanner: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var idInput by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }
    var inviteTarget by remember { mutableStateOf<Pair<String, String>?>(null) } // uid to name

    val myUid = account?.uid.orEmpty()
    val acceptedFriends = remember(friendships, friendPresence, myUid) {
        friendships
            .filter { it.isAccepted }
            .sortedByDescending { friendPresence[it.friendUidFor(myUid)]?.isCurrentlyOnline() == true }
    }
    val onlineCount = remember(acceptedFriends, friendPresence, myUid) {
        acceptedFriends.count { friendPresence[it.friendUidFor(myUid)]?.isCurrentlyOnline() == true }
    }
    val incomingRequests = remember(friendships, myUid) {
        friendships.filter { !it.isAccepted && it.targetUid == myUid }
    }
    val sentRequests = remember(friendships, myUid) {
        friendships.filter { !it.isAccepted && it.requesterUid == myUid }
    }

    LiquidGlassBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            LiquidGlassTopBar(
                title = "Teman",
                subtitle = "${acceptedFriends.size} teman • $onlineCount online",
                onBack = onBack,
                isMuted = isMuted,
                onToggleMute = onToggleMute
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status banner
                if (!statusBanner.isNullOrBlank()) {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = FluxAmber) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = statusBanner,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onClearBanner) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Tutup pesan", tint = TextSecondary)
                                }
                            }
                        }
                    }
                }

                // My Unique ID Card
                if (account != null) {
                    item {
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            fillColor = GlassFillElevated,
                            accentColor = FluxCyan
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarBadge(index = account.avatarIndex, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = account.nickname,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Badge, contentDescription = null, tint = FluxCyan, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = account.uniqueId,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = FluxCyan
                                        )
                                    }
                                    if (copiedNotice) {
                                        Text("ID berhasil disalin!", style = MaterialTheme.typography.labelSmall, color = FluxMint)
                                    }
                                }
                                LiquidGlassSecondaryButton(
                                    text = "Salin ID",
                                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Flux Party ID", account.uniqueId))
                                        copiedNotice = true
                                    },
                                    testTag = "copy_unique_id_button"
                                )
                            }
                        }
                    }
                }

                // Add Friend by Unique ID
                item {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = FluxMint) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = FluxMint, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Cari ID Teman",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = idInput,
                                    onValueChange = { raw ->
                                        idInput = raw.filter { it.isDigit() }.take(5)
                                    },
                                    placeholder = { Text("Contoh: 48291") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("friend_id_search_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = FluxMint,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                LiquidGlassButton(
                                    text = "Cari",
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                                    onClick = { onSearchById(idInput) },
                                    accentStart = FluxMint,
                                    accentEnd = FluxCyan,
                                    testTag = "friend_search_button"
                                )
                            }

                            if (isBusy) {
                                CircularProgressIndicator(color = FluxMint, modifier = Modifier.size(24.dp))
                            }

                            if (searchResult != null) {
                                val rTier = RankTier.fromId(searchResult.rankTier)
                                val pDoc = friendPresence[searchResult.uid]
                                val isOnline = pDoc?.isCurrentlyOnline() == true
                                val statusText = pDoc?.lastSeenLabel() ?: "Offline"
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, rTier.accentColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box {
                                        AvatarBadge(index = searchResult.avatarIndex, modifier = Modifier.size(40.dp))
                                        PresenceStatusDot(
                                            isOnline = isOnline,
                                            modifier = Modifier.align(Alignment.BottomEnd)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(searchResult.nickname, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                        Text(
                                            text = "ID ${searchResult.uniqueId} • ${rTier.displayName}${if (rTier.hasDivisions) " ${searchResult.rankLevel}" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = rTier.accentColor
                                        )
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isOnline) FluxMint else TextMuted
                                        )
                                    }
                                    LiquidGlassButton(
                                        text = "Add",
                                        leadingIcon = { Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                                        onClick = { onSendFriendRequest(searchResult) },
                                        accentStart = FluxMint,
                                        accentEnd = FluxCyan
                                    )
                                }
                            }
                        }
                    }
                }

                // Incoming Room Invites
                if (incomingInvites.isNotEmpty()) {
                    item {
                        Text(
                            text = "Undangan Mabar Masuk (${incomingInvites.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FluxMint
                        )
                    }
                    items(incomingInvites, key = { it.id }) { inv ->
                        IncomingInviteBanner(
                            invite = inv,
                            onAccept = { onAcceptInvite(inv) },
                            onDecline = { onDeclineInvite(inv) }
                        )
                    }
                }

                // Incoming Friend Requests
                if (incomingRequests.isNotEmpty()) {
                    item {
                        Text(
                            text = "Permintaan Pertemanan (${incomingRequests.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FluxCyan
                        )
                    }
                    items(incomingRequests, key = { it.pairId }) { req ->
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = FluxCyan) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarBadge(index = req.requesterAvatar, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.requesterName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(req.requesterUniqueId, style = MaterialTheme.typography.labelSmall, color = FluxCyan)
                                }
                                IconButton(onClick = { onAcceptFriendRequest(req) }) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Terima teman", tint = FluxMint)
                                }
                                IconButton(onClick = { onRemoveFriendship(req.pairId) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Tolak teman", tint = FluxCoral)
                                }
                            }
                        }
                    }
                }

                // Friends List
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daftar Teman (${acceptedFriends.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(FluxMint.copy(alpha = 0.16f))
                                .border(1.dp, FluxMint.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (onlineCount > 0) FluxMint else TextMuted)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$onlineCount Online",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (onlineCount > 0) FluxMint else TextSecondary
                            )
                        }
                    }
                }

                if (acceptedFriends.isEmpty()) {
                    item {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = FluxPurple) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = FluxPurple, modifier = Modifier.size(38.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Belum ada teman. Bagikan ID kamu (${account?.uniqueId ?: "-"}) atau cari ID di atas.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(acceptedFriends, key = { it.pairId }) { f ->
                        val fUid = f.friendUidFor(myUid)
                        val fName = f.friendNameFor(myUid)
                        val fId = f.friendUniqueIdFor(myUid)
                        val fAvatar = f.friendAvatarFor(myUid)
                        val presenceDoc = friendPresence[fUid]
                        val isOnline = presenceDoc?.isCurrentlyOnline() == true
                        val statusText = presenceDoc?.lastSeenLabel() ?: "Offline"
                        val shownId = presenceDoc?.uniqueId?.takeIf { it.isNotBlank() } ?: fId
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = if (isOnline) FluxMint else FluxPink
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    AvatarBadge(index = fAvatar, modifier = Modifier.size(44.dp))
                                    PresenceStatusDot(
                                        isOnline = isOnline,
                                        modifier = Modifier.align(Alignment.BottomEnd)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(fName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("ID: $shownId", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isOnline) FluxMint else TextMuted
                                    )
                                }
                                LiquidGlassButton(
                                    text = if (activeRoomCode != null) "Invite" else "Mabar",
                                    leadingIcon = { Icon(Icons.Rounded.Mail, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) },
                                    onClick = { inviteTarget = fUid to fName },
                                    accentStart = if (isOnline) FluxMint else FluxPurple,
                                    accentEnd = FluxCyan
                                )
                                IconButton(onClick = { onRemoveFriendship(f.pairId) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus teman", tint = TextMuted)
                                }
                            }
                        }
                    }
                }

                if (sentRequests.isNotEmpty()) {
                    item {
                        Text(
                            text = "Menunggu Konfirmasi (${sentRequests.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                    }
                    items(sentRequests, key = { "sent_${it.pairId}" }) { req ->
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = FluxPurple) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AvatarBadge(index = req.targetAvatar, modifier = Modifier.size(34.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.targetName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("${req.targetUniqueId} • Menunggu diterima", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                TextButton(onClick = { onRemoveFriendship(req.pairId) }) {
                                    Text("Batal", color = FluxCoral)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog pilih game untuk invite mabar
    val target = inviteTarget
    if (target != null) {
        AlertDialog(
            onDismissRequest = { inviteTarget = null },
            containerColor = Color(0xFF151C36),
            title = {
                Text(
                    text = "Undang ${target.second} Mabar",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (activeRoomCode != null) {
                            "Undang ke ruang $activeRoomCode:"
                        } else {
                            "Pilih game untuk membuat ruang & undang:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    GameCatalog.items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(item.accentStart.copy(alpha = 0.14f))
                                .border(1.dp, item.accentStart.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .clickable {
                                    inviteTarget = null
                                    onInviteFriendToNewOrActiveRoom(target.first, target.second, item.id)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GameCustomIcon(gameId = item.id, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text("Undang →", style = MaterialTheme.typography.labelMedium, color = item.accentStart)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { inviteTarget = null }) {
                    Text("Tutup", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun PresenceStatusDot(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(13.dp)
            .clip(CircleShape)
            .background(Color(0xFF0E1428))
            .padding(2.dp)
            .clip(CircleShape)
            .background(if (isOnline) FluxMint else Color(0xFF64748B))
    )
}
