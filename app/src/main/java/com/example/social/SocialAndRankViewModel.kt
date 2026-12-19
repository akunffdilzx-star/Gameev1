package com.example.social

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameId
import com.example.rank.PlayerRankDoc
import com.example.rank.RankEngine
import com.example.rank.RankHistoryDoc
import com.example.rank.SeasonInfo
import com.example.rank.SeasonResetOutcome
import com.example.online.FirebaseSafe
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SocialAndRankViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = SocialAndRankRepository(application.applicationContext)
    private val auth: FirebaseAuth? = FirebaseSafe.authOrNull(application.applicationContext)

    private val _accountProfile = MutableStateFlow<UserAccountProfile?>(null)
    val accountProfile: StateFlow<UserAccountProfile?> = _accountProfile.asStateFlow()

    private val _isInitializingAccount = MutableStateFlow(false)
    val isInitializingAccount: StateFlow<Boolean> = _isInitializingAccount.asStateFlow()

    private val _myRank = MutableStateFlow<PlayerRankDoc?>(null)
    val myRank: StateFlow<PlayerRankDoc?> = _myRank.asStateFlow()

    private val _rankHistory = MutableStateFlow<List<RankHistoryDoc>>(emptyList())
    val rankHistory: StateFlow<List<RankHistoryDoc>> = _rankHistory.asStateFlow()

    private val _leaderboard = MutableStateFlow<List<PlayerRankDoc>>(emptyList())
    val leaderboard: StateFlow<List<PlayerRankDoc>> = _leaderboard.asStateFlow()

    private val _friendships = MutableStateFlow<List<FriendshipDoc>>(emptyList())
    val friendships: StateFlow<List<FriendshipDoc>> = _friendships.asStateFlow()

    private val _incomingInvites = MutableStateFlow<List<RoomInviteDoc>>(emptyList())
    val incomingInvites: StateFlow<List<RoomInviteDoc>> = _incomingInvites.asStateFlow()

    private val _resetPopup = MutableStateFlow<SeasonResetOutcome?>(null)
    val resetPopup: StateFlow<SeasonResetOutcome?> = _resetPopup.asStateFlow()

    private val _currentSeason = MutableStateFlow<SeasonInfo>(RankEngine.currentSeason())
    val currentSeason: StateFlow<SeasonInfo> = _currentSeason.asStateFlow()

    private val _searchResult = MutableStateFlow<PlayerIdCard?>(null)
    val searchResult: StateFlow<PlayerIdCard?> = _searchResult.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _friendPresence = MutableStateFlow<Map<String, PlayerRankDoc>>(emptyMap())
    val friendPresence: StateFlow<Map<String, PlayerRankDoc>> = _friendPresence.asStateFlow()

    private val _lastMatchDeltaMessage = MutableStateFlow<String?>(null)
    val lastMatchDeltaMessage: StateFlow<String?> = _lastMatchDeltaMessage.asStateFlow()

    private var activeUid: String? = null
    private var listenersJob: Job? = null
    private var presenceListenerJob: Job? = null
    private var searchPresenceJob: Job? = null
    private var heartbeatJob: Job? = null
    private val recordedRoomFinishKeys = mutableSetOf<String>()

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun clearSearchResult() {
        searchPresenceJob?.cancel()
        searchPresenceJob = null
        _searchResult.value = null
    }

    fun clearLastMatchDelta() {
        _lastMatchDeltaMessage.value = null
    }

    fun refreshSeasonClock() {
        _currentSeason.value = RankEngine.currentSeason()
    }

    fun retryInitUser(fallbackName: String, avatarIndex: Int) {
        val uid = auth?.currentUser?.uid ?: return
        activeUid = null
        bindSignedInUser(uid, fallbackName, avatarIndex)
    }

    fun startPresenceHeartbeat() {
        val uid = auth?.currentUser?.uid ?: return
        heartbeatJob?.cancel()
        heartbeatJob = viewModelScope.launch {
            while (isActive) {
                repo.setPresence(uid, isOnline = true)
                delay(45_000L)
            }
        }
    }

    fun stopPresenceHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
        val uid = auth?.currentUser?.uid ?: return
        viewModelScope.launch {
            repo.setPresence(uid, isOnline = false)
        }
    }

    suspend fun setOfflineBeforeSignOut() {
        heartbeatJob?.cancel()
        heartbeatJob = null
        val uid = auth?.currentUser?.uid ?: return
        repo.setPresence(uid, isOnline = false)
    }

    fun bindSignedInUser(uid: String, fallbackName: String, avatarIndex: Int) {
        if (activeUid == uid && _accountProfile.value != null) return
        activeUid = uid
        refreshSeasonClock()
        listenersJob?.cancel()
        presenceListenerJob?.cancel()

        viewModelScope.launch {
            _isInitializingAccount.value = true
            _statusBanner.value = null
            val res = repo.ensureAccountAndRankReady(uid, fallbackName, avatarIndex)
            res.onSuccess { (profile, resetOutcome) ->
                _accountProfile.value = profile
                if (resetOutcome != null) {
                    _resetPopup.value = resetOutcome
                }
                startPresenceHeartbeat()
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Gagal memuat profil akun."
            }
            _isInitializingAccount.value = false
        }

        listenersJob = viewModelScope.launch {
            launch {
                repo.observeAccountProfile(uid).collect { res ->
                    res.onSuccess { profile ->
                        if (profile != null) _accountProfile.value = profile
                    }
                }
            }
            launch {
                repo.observeMyRank(uid).collect { res ->
                    res.onSuccess { rank ->
                        _myRank.value = rank
                        if (rank != null && rank.pendingResetPopupJson.isNotBlank() && _resetPopup.value == null) {
                            _resetPopup.value = SeasonResetOutcome.fromJson(rank.pendingResetPopupJson)
                        }
                    }
                }
            }
            launch {
                repo.observeRankHistory(uid).collect { res ->
                    res.onSuccess { _rankHistory.value = it }
                }
            }
            launch {
                repo.observeLeaderboard(100L).collect { res ->
                    res.onSuccess { _leaderboard.value = it }
                }
            }
            launch {
                repo.observeFriendships(uid).collect { res ->
                    res.onSuccess { list ->
                        _friendships.value = list
                        val friendUids = list.map { it.friendUidFor(uid) }.filter { it.isNotBlank() }.distinct()
                        presenceListenerJob?.cancel()
                        presenceListenerJob = viewModelScope.launch {
                            repo.observeFriendPresence(friendUids).collect { map ->
                                _friendPresence.value = map
                            }
                        }
                    }
                }
            }
            launch {
                repo.observeIncomingInvites(uid).collect { res ->
                    res.onSuccess { _incomingInvites.value = it }
                }
            }
        }
    }

    fun clearSession() {
        heartbeatJob?.cancel()
        heartbeatJob = null
        activeUid = null
        listenersJob?.cancel()
        presenceListenerJob?.cancel()
        searchPresenceJob?.cancel()
        searchPresenceJob = null
        _accountProfile.value = null
        _myRank.value = null
        _rankHistory.value = emptyList()
        _leaderboard.value = emptyList()
        _friendships.value = emptyList()
        _friendPresence.value = emptyMap()
        _incomingInvites.value = emptyList()
        _resetPopup.value = null
        _searchResult.value = null
        _statusBanner.value = null
        _isInitializingAccount.value = false
        recordedRoomFinishKeys.clear()
    }

    fun saveNickname(nickname: String, avatarIndex: Int, onSaved: (String) -> Unit = {}) {
        val uid = auth?.currentUser?.uid ?: return
        val profile = _accountProfile.value ?: return
        val cleaned = nickname.trim()
        if (cleaned.length < 2) {
            _statusBanner.value = "Nickname minimal 2 karakter."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.saveNicknameOnboarding(
                uid = uid,
                rawNickname = cleaned,
                avatarIndex = avatarIndex,
                uniqueId = profile.uniqueId,
                currentRank = _myRank.value?.currentPosition ?: com.example.rank.RankPosition(com.example.rank.RankTier.PEMULA, 1, 0)
            )
            _isBusy.value = false
            res.onSuccess {
                _accountProfile.value = profile.copy(nickname = cleaned, displayName = cleaned, nicknameSet = true, avatarIndex = avatarIndex)
                onSaved(cleaned)
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Gagal menyimpan nickname."
            }
        }
    }

    fun dismissResetPopup() {
        val uid = auth?.currentUser?.uid
        _resetPopup.value = null
        if (uid != null) {
            viewModelScope.launch { repo.dismissResetPopup(uid) }
        }
    }

    fun equipCosmetics(borderId: String, title: String, skinId: String) {
        val uid = auth?.currentUser?.uid ?: return
        viewModelScope.launch {
            repo.equipCosmetics(uid, borderId, title, skinId)
                .onSuccess { _statusBanner.value = "Tampilan profil diperbarui!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Gagal memperbarui tampilan." }
        }
    }

    fun equipSkin(skinId: String, skinName: String) {
        val uid = auth?.currentUser?.uid ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.equipSkinOnly(uid, skinId)
            _isBusy.value = false
            res.onSuccess {
                _accountProfile.value = _accountProfile.value?.copy(equippedSkin = skinId)
                _statusBanner.value = if (skinId.isBlank()) "Kembali ke Skin Klasik!" else "Skin $skinName aktif!"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Gagal mengganti skin."
            }
        }
    }

    fun purchaseSkin(skinId: String, skinName: String, cost: Int) =
        purchaseCosmeticItem(com.example.skins.CosmeticKind.TABLE, skinId, skinName, cost)

    fun equipCosmeticItem(kind: com.example.skins.CosmeticKind, itemId: String, itemName: String) {
        val uid = auth?.currentUser?.uid ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.equipCosmeticItem(uid, kind, itemId)
            _isBusy.value = false
            res.onSuccess {
                val prof = _accountProfile.value
                if (prof != null) {
                    _accountProfile.value = when (kind) {
                        com.example.skins.CosmeticKind.TABLE -> prof.copy(equippedSkin = itemId)
                        com.example.skins.CosmeticKind.CARD -> prof.copy(equippedCardSkin = itemId)
                        com.example.skins.CosmeticKind.BORDER -> prof.copy(equippedBorder = itemId)
                        com.example.skins.CosmeticKind.NICKNAME -> prof.copy(equippedNicknameSkin = itemId)
                        com.example.skins.CosmeticKind.WIN_FX -> prof.copy(equippedWinEffect = itemId)
                    }
                }
                _statusBanner.value = "${kind.label} $itemName aktif!"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Gagal mengganti ${kind.label.lowercase()}."
            }
        }
    }

    fun purchaseCosmeticItem(kind: com.example.skins.CosmeticKind, itemId: String, itemName: String, cost: Int) {
        val uid = auth?.currentUser?.uid ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.purchaseCosmeticItem(uid, kind, itemId, cost)
            _isBusy.value = false
            res.onSuccess { remaining ->
                val prof = _accountProfile.value
                if (prof != null) {
                    _accountProfile.value = when (kind) {
                        com.example.skins.CosmeticKind.TABLE -> prof.copy(
                            coins = remaining,
                            ownedSkins = (prof.ownedSkins + itemId).distinct().take(260),
                            equippedSkin = itemId
                        )
                        com.example.skins.CosmeticKind.CARD -> prof.copy(
                            coins = remaining,
                            ownedCardSkins = (prof.ownedCardSkins + itemId).distinct().take(260),
                            equippedCardSkin = itemId
                        )
                        com.example.skins.CosmeticKind.BORDER -> prof.copy(
                            coins = remaining,
                            ownedBorders = (prof.ownedBorders + itemId).distinct().take(260),
                            equippedBorder = itemId
                        )
                        com.example.skins.CosmeticKind.NICKNAME -> prof.copy(
                            coins = remaining,
                            ownedNicknameSkins = (prof.ownedNicknameSkins + itemId).distinct().take(260),
                            equippedNicknameSkin = itemId
                        )
                        com.example.skins.CosmeticKind.WIN_FX -> prof.copy(
                            coins = remaining,
                            ownedWinEffects = (prof.ownedWinEffects + itemId).distinct().take(260),
                            equippedWinEffect = itemId
                        )
                    }
                }
                _statusBanner.value = "Berhasil membeli & memakai $itemName!"
            }.onFailure {
                _statusBanner.value = it.localizedMessage ?: "Gagal membeli $itemName."
            }
        }
    }

    fun searchFriendById(rawId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _searchResult.value = null
            _statusBanner.value = null
            val res = repo.findPlayerByUniqueId(rawId)
            _isBusy.value = false
            res.onSuccess { card ->
                if (card == null) {
                    _statusBanner.value = "ID '${SocialIdHelper.normalizeUniqueId(rawId)}' tidak ditemukan."
                } else {
                    _searchResult.value = card
                    searchPresenceJob?.cancel()
                    searchPresenceJob = viewModelScope.launch {
                        repo.observeFriendPresence(listOf(card.uid)).collect { map ->
                            if (map.isNotEmpty()) {
                                _friendPresence.value = _friendPresence.value + map
                            }
                        }
                    }
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Gagal mencari ID teman."
            }
        }
    }

    fun sendFriendRequest(target: PlayerIdCard) {
        val me = _accountProfile.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repo.sendFriendRequest(me, target)
            _isBusy.value = false
            res.onSuccess {
                _statusBanner.value = "Permintaan pertemanan terkirim ke ${target.nickname}!"
                _searchResult.value = null
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Gagal mengirim permintaan."
            }
        }
    }

    fun acceptFriendRequest(friendship: FriendshipDoc) {
        viewModelScope.launch {
            repo.acceptFriendRequest(friendship)
                .onSuccess { _statusBanner.value = "Sekarang kamu berteman dengan ${friendship.requesterName}!" }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Gagal menerima pertemanan." }
        }
    }

    fun removeFriendship(pairId: String) {
        viewModelScope.launch {
            repo.removeFriendship(pairId)
                .onSuccess { _statusBanner.value = "Daftar teman diperbarui." }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Gagal menghapus." }
        }
    }

    fun inviteFriendToRoom(friendUid: String, friendName: String, roomCode: String, gameId: GameId) {
        val me = _accountProfile.value ?: return
        viewModelScope.launch {
            repo.sendRoomInvite(me, friendUid, roomCode, gameId)
                .onSuccess {
                    val gameTitle = com.example.data.GameCatalog.getById(gameId).title
                    _statusBanner.value = "Undangan $gameTitle dikirim ke $friendName!"
                }
                .onFailure { _statusBanner.value = it.localizedMessage ?: "Gagal mengirim undangan." }
        }
    }

    fun respondToInvite(inviteId: String, accept: Boolean) {
        viewModelScope.launch {
            repo.respondToInvite(inviteId, accept)
        }
    }

    fun recordMatchOutcomeOnce(
        roomCode: String,
        version: Long,
        didWin: Boolean,
        isRankedEligible: Boolean = true
    ) {
        if (!isRankedEligible) return
        val uid = auth?.currentUser?.uid ?: return
        val profile = _accountProfile.value ?: return
        val key = "${roomCode}_v${version}"
        if (!recordedRoomFinishKeys.add(key)) return
        viewModelScope.launch {
            val res = repo.recordOnlineMatchResult(
                uid = uid,
                nickname = profile.nickname,
                uniqueId = profile.uniqueId,
                avatarIndex = profile.avatarIndex,
                didWin = didWin
            )
            res.onSuccess { (nextPos, delta) ->
                val deltaStr = if (delta >= 0) "+$delta bintang" else "$delta bintang"
                val coinGain = if (didWin) 60 else 25
                _lastMatchDeltaMessage.value = if (didWin) {
                    "Menang! $deltaStr, +$coinGain koin → ${nextPos.fullText}"
                } else {
                    "Kalah ($deltaStr), +$coinGain koin → ${nextPos.fullText}"
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        listenersJob?.cancel()
        presenceListenerJob?.cancel()
        searchPresenceJob?.cancel()
        heartbeatJob?.cancel()
    }
}
