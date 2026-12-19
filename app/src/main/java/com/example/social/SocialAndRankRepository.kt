package com.example.social

import android.content.Context
import com.example.R
import com.example.data.GameId
import com.example.online.OperationType
import com.example.online.handleFirestoreError
import com.example.rank.PlayerRankDoc
import com.example.rank.RankEngine
import com.example.rank.RankHistoryDoc
import com.example.rank.RankPosition
import com.example.rank.RankTier
import com.example.rank.SeasonResetOutcome
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class SocialAndRankRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
    }

    suspend fun ensureAccountAndRankReady(
        uid: String,
        fallbackName: String,
        avatarIndex: Int
    ): Result<Pair<UserAccountProfile, SeasonResetOutcome?>> {
        val userPath = "users/$uid"
        val rankPath = "ranks/$uid"
        var currentPath = userPath
        var currentOp = OperationType.WRITE
        return try {
            val userRef = db.document(userPath)
            val generatedId = SocialIdHelper.uniqueIdFromUid(uid)
            val cleanFallback = fallbackName.trim().ifBlank { "Pemain" }.take(24)
            val cleanAvatar = avatarIndex.coerceIn(0, 5)

            // Atomic read-then-create/backfill so concurrent sign-in calls never race on immutable createdAt
            currentPath = userPath
            currentOp = OperationType.WRITE
            val accountProfile: UserAccountProfile = db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                if (!userSnap.exists()) {
                    val created = mapOf(
                        "uid" to uid,
                        "uniqueId" to generatedId,
                        "nickname" to cleanFallback,
                        "nicknameSet" to false,
                        "displayName" to cleanFallback.take(40),
                        "avatarIndex" to cleanAvatar,
                        "coins" to 0,
                        "equippedBorder" to RankTier.PEMULA.borderId,
                        "equippedTitle" to RankTier.PEMULA.titleReward,
                        "equippedSkin" to "",
                        "ownedBorders" to listOf(RankTier.PEMULA.borderId),
                        "ownedTitles" to listOf(RankTier.PEMULA.titleReward),
                        "ownedSkins" to emptyList<String>(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.set(userRef, created)
                    UserAccountProfile(
                        uid = uid,
                        uniqueId = generatedId,
                        nickname = cleanFallback,
                        nicknameSet = false,
                        displayName = cleanFallback,
                        avatarIndex = cleanAvatar
                    )
                } else {
                    val existing = userSnap.toUserAccountProfile(uid, generatedId)
                    // Backfill uniqueId & cosmetic fields for accounts created before this update
                    val patch = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                    var needsPatch = false
                    val existingUniqueId = userSnap.getString("uniqueId")?.trim().orEmpty()
                    if (!SocialIdHelper.isValidFiveDigitId(existingUniqueId)) {
                        patch["uniqueId"] = generatedId
                        needsPatch = true
                    }
                    val existingNick = userSnap.getString("nickname")
                    if (existingNick.isNullOrBlank() || existingNick.length > 24) {
                        patch["nickname"] = existing.nickname
                        needsPatch = true
                    }
                    if (userSnap.getBoolean("nicknameSet") == null) {
                        patch["nicknameSet"] = false
                        needsPatch = true
                    }
                    if (userSnap.getLong("coins") == null) {
                        patch["coins"] = existing.coins
                        needsPatch = true
                    }
                    if (userSnap.getString("equippedBorder") == null) {
                        patch["equippedBorder"] = existing.equippedBorder
                        needsPatch = true
                    }
                    if (userSnap.getString("equippedTitle") == null) {
                        patch["equippedTitle"] = existing.equippedTitle
                        needsPatch = true
                    }
                    if (userSnap.getString("equippedSkin") == null) {
                        patch["equippedSkin"] = existing.equippedSkin
                        needsPatch = true
                    }
                    if (userSnap.get("ownedBorders") == null) {
                        patch["ownedBorders"] = existing.ownedBorders
                        needsPatch = true
                    }
                    if (userSnap.get("ownedTitles") == null) {
                        patch["ownedTitles"] = existing.ownedTitles
                        needsPatch = true
                    }
                    if (userSnap.get("ownedSkins") == null) {
                        patch["ownedSkins"] = existing.ownedSkins
                        needsPatch = true
                    }
                    if (needsPatch) {
                        tx.update(userRef, patch)
                    }
                    existing
                }
            }.await()

            // Ensure current rank & automatic 2-month season reset check
            val currentSeason = RankEngine.currentSeason()
            val rankRef = db.document(rankPath)
            currentPath = rankPath
            currentOp = OperationType.GET
            val rankSnap = rankRef.get().await()
            var resetOutcome: SeasonResetOutcome? = null

            val activeRank: PlayerRankDoc = if (!rankSnap.exists()) {
                currentPath = rankPath
                currentOp = OperationType.CREATE
                db.runTransaction { tx ->
                    val fresh = tx.get(rankRef)
                    if (!fresh.exists()) {
                        val initPayload = mapOf(
                            "uid" to uid,
                            "nickname" to accountProfile.nickname.trim().ifBlank { "Pemain" }.take(24),
                            "uniqueId" to accountProfile.uniqueId.take(20),
                            "avatarIndex" to accountProfile.avatarIndex.coerceIn(0, 5),
                            "seasonId" to currentSeason.seasonId,
                            "tier" to RankTier.PEMULA.id,
                            "level" to 1,
                            "stars" to 0,
                            "totalStars" to 0,
                            "highestTier" to RankTier.PEMULA.id,
                            "highestLevel" to 1,
                            "highestStars" to 0,
                            "highestTotalStars" to 0,
                            "wins" to 0,
                            "losses" to 0,
                            "winStreak" to 0,
                            "lastResetFromSeasonId" to "",
                            "pendingResetPopupJson" to "",
                            "isOnline" to true,
                            "lastSeenAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                        tx.set(rankRef, initPayload)
                        PlayerRankDoc(
                            uid = uid,
                            nickname = accountProfile.nickname,
                            uniqueId = accountProfile.uniqueId,
                            avatarIndex = accountProfile.avatarIndex,
                            seasonId = currentSeason.seasonId,
                            isOnline = true
                        )
                    } else {
                        fresh.toPlayerRankDoc(uid)
                    }
                }.await()
            } else {
                val loaded = rankSnap.toPlayerRankDoc(uid)
                if (loaded.seasonId != currentSeason.seasonId && loaded.seasonId.isNotBlank()) {
                    // Season baru telah tiba -> arsipkan history season lalu, berikan hadiah tier tertinggi, reset bintang ke tier baru!
                    val outcome = RankEngine.evaluateSeasonReset(
                        oldSeasonId = loaded.seasonId,
                        newSeasonId = currentSeason.seasonId,
                        currentBeforeReset = loaded.currentPosition,
                        highestBeforeReset = loaded.highestPosition
                    )
                    resetOutcome = outcome

                    val historyPath = "ranks/$uid/history/${loaded.seasonId}"
                    val historyDoc = db.document(historyPath)
                    currentPath = historyPath
                    currentOp = OperationType.CREATE
                    if (!historyDoc.get().await().exists()) {
                        historyDoc.set(
                            mapOf(
                                "seasonId" to loaded.seasonId,
                                "finalTier" to loaded.currentPosition.tier.id,
                                "finalLevel" to loaded.currentPosition.level,
                                "finalStars" to loaded.currentPosition.stars,
                                "highestTier" to outcome.highestBeforeReset.tier.id,
                                "highestLevel" to outcome.highestBeforeReset.level,
                                "highestStars" to outcome.highestBeforeReset.stars,
                                "totalStars" to loaded.currentPosition.totalStars,
                                "resetToTier" to outcome.newRank.tier.id,
                                "resetToLevel" to outcome.newRank.level,
                                "resetToStars" to outcome.newRank.stars,
                                "rewardCoins" to outcome.reward.coins,
                                "rewardBorder" to outcome.reward.borderId,
                                "rewardTitle" to outcome.reward.title,
                                "rewardSkin" to outcome.reward.skinId,
                                "endedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }

                    // Grant full season reward bundle (coin + border + title + table skin + card skin + nickname skin + win effect)
                    val nextBorders = (accountProfile.ownedBorders + outcome.reward.borderId).distinct().take(260)
                    val nextTitles = (accountProfile.ownedTitles + outcome.reward.title).distinct().take(260)
                    val nextSkins = if (outcome.reward.skinId.isNotBlank()) {
                        (accountProfile.ownedSkins + outcome.reward.skinId).distinct().take(260)
                    } else accountProfile.ownedSkins.take(260)
                    val nextCardSkins = if (outcome.reward.cardSkinId.isNotBlank()) {
                        (accountProfile.ownedCardSkins + outcome.reward.cardSkinId).distinct().take(260)
                    } else accountProfile.ownedCardSkins.take(260)
                    val nextNicknameSkins = if (outcome.reward.nicknameSkinId.isNotBlank()) {
                        (accountProfile.ownedNicknameSkins + outcome.reward.nicknameSkinId).distinct().take(260)
                    } else accountProfile.ownedNicknameSkins.take(260)
                    val nextWinEffects = if (outcome.reward.winEffectId.isNotBlank()) {
                        (accountProfile.ownedWinEffects + outcome.reward.winEffectId).distinct().take(260)
                    } else accountProfile.ownedWinEffects.take(260)

                    currentPath = userPath
                    currentOp = OperationType.UPDATE
                    userRef.update(
                        mapOf(
                            "coins" to (accountProfile.coins + outcome.reward.coins).coerceIn(0, 100_000_000),
                            "ownedBorders" to nextBorders,
                            "ownedTitles" to nextTitles,
                            "ownedSkins" to nextSkins,
                            "ownedCardSkins" to nextCardSkins,
                            "ownedNicknameSkins" to nextNicknameSkins,
                            "ownedWinEffects" to nextWinEffects,
                            "equippedBorder" to outcome.reward.borderId.take(64),
                            "equippedTitle" to outcome.reward.title.take(64),
                            "equippedSkin" to (outcome.reward.skinId.ifBlank { accountProfile.equippedSkin }).take(64),
                            "equippedCardSkin" to (outcome.reward.cardSkinId.ifBlank { accountProfile.equippedCardSkin }).take(64),
                            "equippedNicknameSkin" to (outcome.reward.nicknameSkinId.ifBlank { accountProfile.equippedNicknameSkin }).take(64),
                            "equippedWinEffect" to (outcome.reward.winEffectId.ifBlank { accountProfile.equippedWinEffect }).take(64),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()

                    val newPos = outcome.newRank
                    currentPath = rankPath
                    currentOp = OperationType.UPDATE
                    rankRef.update(
                        mapOf(
                            "nickname" to accountProfile.nickname.trim().ifBlank { "Pemain" }.take(24),
                            "uniqueId" to accountProfile.uniqueId.take(20),
                            "avatarIndex" to accountProfile.avatarIndex.coerceIn(0, 5),
                            "seasonId" to currentSeason.seasonId,
                            "tier" to newPos.tier.id,
                            "level" to newPos.level,
                            "stars" to newPos.stars,
                            "totalStars" to newPos.totalStars,
                            "highestTier" to newPos.tier.id,
                            "highestLevel" to newPos.level,
                            "highestStars" to newPos.stars,
                            "highestTotalStars" to newPos.totalStars,
                            "winStreak" to 0,
                            "lastResetFromSeasonId" to loaded.seasonId,
                            "pendingResetPopupJson" to outcome.toJson(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()

                    loaded.copy(
                        seasonId = currentSeason.seasonId,
                        tier = newPos.tier.id,
                        level = newPos.level,
                        stars = newPos.stars,
                        totalStars = newPos.totalStars,
                        highestTier = newPos.tier.id,
                        highestLevel = newPos.level,
                        highestStars = newPos.stars,
                        highestTotalStars = newPos.totalStars,
                        winStreak = 0,
                        lastResetFromSeasonId = loaded.seasonId,
                        pendingResetPopupJson = outcome.toJson()
                    )
                } else {
                    if (loaded.pendingResetPopupJson.isNotBlank()) {
                        resetOutcome = SeasonResetOutcome.fromJson(loaded.pendingResetPopupJson)
                    }
                    // Keep rank doc uniqueId synced to 5 digits and mark online presence
                    val rankPatch = mutableMapOf<String, Any>(
                        "isOnline" to true,
                        "lastSeenAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (!SocialIdHelper.isValidFiveDigitId(loaded.uniqueId)) {
                        rankPatch["uniqueId"] = accountProfile.uniqueId
                    }
                    currentPath = rankPath
                    currentOp = OperationType.UPDATE
                    runCatching { rankRef.update(rankPatch).await() }
                    loaded.copy(uniqueId = accountProfile.uniqueId, isOnline = true)
                }
            }

            // Sync public lookup card by uniqueId
            currentPath = "playerIds/${accountProfile.uniqueId}"
            currentOp = OperationType.WRITE
            syncPlayerIdCard(
                uniqueId = accountProfile.uniqueId,
                uid = uid,
                nickname = accountProfile.nickname,
                avatarIndex = accountProfile.avatarIndex,
                position = activeRank.currentPosition
            )

            Result.success(accountProfile to resetOutcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, currentOp, currentPath)
            Result.failure(e)
        }
    }

    suspend fun saveNicknameOnboarding(
        uid: String,
        rawNickname: String,
        avatarIndex: Int,
        uniqueId: String,
        currentRank: RankPosition
    ): Result<Unit> {
        val nick = rawNickname.trim().ifBlank { "Pemain" }.take(24)
        val userPath = "users/$uid"
        return try {
            db.document(userPath).update(
                mapOf(
                    "nickname" to nick,
                    "displayName" to nick,
                    "nicknameSet" to true,
                    "avatarIndex" to avatarIndex.coerceIn(0, 5),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val rankRef = db.document("ranks/$uid")
            if (rankRef.get().await().exists()) {
                rankRef.update(
                    mapOf(
                        "nickname" to nick,
                        "avatarIndex" to avatarIndex.coerceIn(0, 5),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            syncPlayerIdCard(
                uniqueId = uniqueId,
                uid = uid,
                nickname = nick,
                avatarIndex = avatarIndex.coerceIn(0, 5),
                position = currentRank
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.UPDATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun equipCosmetics(
        uid: String,
        borderId: String,
        title: String,
        skinId: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            db.document(path).update(
                mapOf(
                    "equippedBorder" to borderId.take(64),
                    "equippedTitle" to title.take(64),
                    "equippedSkin" to skinId.take(64),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun equipCosmeticItem(
        uid: String,
        kind: com.example.skins.CosmeticKind,
        itemId: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            db.document(path).update(
                mapOf(
                    kind.fieldEquipped to itemId.take(64),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseCosmeticItem(
        uid: String,
        kind: com.example.skins.CosmeticKind,
        itemId: String,
        cost: Int
    ): Result<Int> {
        val path = "users/$uid"
        val cleanCost = cost.coerceAtLeast(0)
        return try {
            val userRef = db.document(path)
            val remainingCoins = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) throw IllegalStateException("Profil akun belum siap.")
                val currentCoins = (snap.getLong("coins") ?: 0L).toInt().coerceAtLeast(0)
                val owned = (snap.get(kind.fieldOwned) as? List<*>)
                    ?.mapNotNull { it as? String }
                    .orEmpty()
                if (owned.contains(itemId)) {
                    tx.update(
                        userRef,
                        mapOf(
                            kind.fieldEquipped to itemId.take(64),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    return@runTransaction currentCoins
                }
                if (currentCoins < cleanCost) {
                    throw IllegalStateException("Koin kurang! Butuh $cleanCost koin (saldo: $currentCoins).")
                }
                val nextCoins = (currentCoins - cleanCost).coerceIn(0, 100_000_000)
                val nextOwned = (owned + itemId).distinct().take(260)
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to nextCoins,
                        kind.fieldOwned to nextOwned,
                        kind.fieldEquipped to itemId.take(64),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                nextCoins
            }.await()
            Result.success(remainingCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            if (e !is IllegalStateException) {
                handleFirestoreError(e, OperationType.UPDATE, path)
            }
            Result.failure(e)
        }
    }

    suspend fun equipSkinOnly(
        uid: String,
        skinId: String
    ): Result<Unit> = equipCosmeticItem(uid, com.example.skins.CosmeticKind.TABLE, skinId)

    suspend fun purchaseSkin(
        uid: String,
        skinId: String,
        cost: Int
    ): Result<Int> = purchaseCosmeticItem(uid, com.example.skins.CosmeticKind.TABLE, skinId, cost)

    suspend fun dismissResetPopup(uid: String): Result<Unit> {
        val path = "ranks/$uid"
        return try {
            db.document(path).update(
                mapOf(
                    "pendingResetPopupJson" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordOnlineMatchResult(
        uid: String,
        nickname: String,
        uniqueId: String,
        avatarIndex: Int,
        didWin: Boolean
    ): Result<Pair<RankPosition, Int>> {
        val rankPath = "ranks/$uid"
        return try {
            val ref = db.document(rankPath)
            val snap = ref.get().await()
            val season = RankEngine.currentSeason()
            val currentDoc = if (snap.exists()) snap.toPlayerRankDoc(uid) else PlayerRankDoc(
                uid = uid,
                nickname = nickname,
                uniqueId = uniqueId,
                avatarIndex = avatarIndex,
                seasonId = season.seasonId
            )

            val nextStreak = if (didWin) currentDoc.winStreak + 1 else 0
            val delta = if (didWin) RankEngine.starsGainForWin(nextStreak) else -1
            val nextPos = RankEngine.applyDeltaStars(currentDoc.currentPosition, delta)
            val prevHigh = currentDoc.highestPosition
            val nextHigh = if (nextPos.compareStrength(prevHigh) > 0) nextPos else prevHigh

            val payload = mapOf(
                "uid" to uid,
                "nickname" to nickname.trim().ifBlank { currentDoc.nickname }.take(24),
                "uniqueId" to uniqueId.ifBlank { currentDoc.uniqueId },
                "avatarIndex" to avatarIndex.coerceIn(0, 5),
                "seasonId" to season.seasonId,
                "tier" to nextPos.tier.id,
                "level" to nextPos.level,
                "stars" to nextPos.stars,
                "totalStars" to nextPos.totalStars,
                "highestTier" to nextHigh.tier.id,
                "highestLevel" to nextHigh.level,
                "highestStars" to nextHigh.stars,
                "highestTotalStars" to nextHigh.totalStars,
                "wins" to (currentDoc.wins + if (didWin) 1 else 0),
                "losses" to (currentDoc.losses + if (didWin) 0 else 1),
                "winStreak" to nextStreak,
                "lastResetFromSeasonId" to currentDoc.lastResetFromSeasonId,
                "pendingResetPopupJson" to currentDoc.pendingResetPopupJson,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(payload).await()
            } else {
                ref.set(payload).await()
            }

            syncPlayerIdCard(
                uniqueId = uniqueId.ifBlank { SocialIdHelper.uniqueIdFromUid(uid) },
                uid = uid,
                nickname = nickname.trim().ifBlank { "Pemain" }.take(24),
                avatarIndex = avatarIndex.coerceIn(0, 5),
                position = nextPos
            )

            // Award coins for playing real online mabar so players can unlock shop skins
            val coinReward = if (didWin) 60 else 25
            runCatching {
                val userRef = db.document("users/$uid")
                db.runTransaction { tx ->
                    val uSnap = tx.get(userRef)
                    if (uSnap.exists()) {
                        val cur = (uSnap.getLong("coins") ?: 0L).toInt().coerceAtLeast(0)
                        tx.update(
                            userRef,
                            mapOf(
                                "coins" to (cur + coinReward).coerceIn(0, 100_000_000),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }.await()
            }

            Result.success(nextPos to delta)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.WRITE, rankPath)
            Result.failure(e)
        }
    }

    suspend fun setPresence(uid: String, isOnline: Boolean): Result<Unit> {
        val path = "ranks/$uid"
        return try {
            val ref = db.document(path)
            ref.update(
                mapOf(
                    "isOnline" to isOnline,
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    private suspend fun syncPlayerIdCard(
        uniqueId: String,
        uid: String,
        nickname: String,
        avatarIndex: Int,
        position: RankPosition
    ) {
        if (!SocialIdHelper.isValidFiveDigitId(uniqueId)) return
        val path = "playerIds/$uniqueId"
        val payload = mapOf(
            "uniqueId" to uniqueId,
            "uid" to uid,
            "nickname" to nickname.trim().ifBlank { "Pemain" }.take(24),
            "avatarIndex" to avatarIndex.coerceIn(0, 5),
            "rankTier" to position.tier.id,
            "rankLevel" to position.level.coerceIn(1, 5),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.document(path).set(payload).await()
    }

    suspend fun findPlayerByUniqueId(rawUniqueId: String): Result<PlayerIdCard?> {
        val id = SocialIdHelper.normalizeUniqueId(rawUniqueId)
        if (!SocialIdHelper.isValidFiveDigitId(id)) {
            return Result.failure(IllegalArgumentException("Masukkan 5 angka ID Unik (contoh: 48291)."))
        }
        val path = "playerIds/$id"
        return try {
            val snap = db.document(path).get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                Result.success(
                    PlayerIdCard(
                        uniqueId = snap.getString("uniqueId") ?: id,
                        uid = snap.getString("uid") ?: "",
                        nickname = snap.getString("nickname") ?: "Pemain",
                        avatarIndex = ((snap.getLong("avatarIndex") ?: 0L).toInt()).coerceIn(0, 5),
                        rankTier = snap.getString("rankTier") ?: RankTier.PEMULA.id,
                        rankLevel = ((snap.getLong("rankLevel") ?: 1L).toInt()).coerceIn(1, 5),
                        updatedAt = snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(me: UserAccountProfile, target: PlayerIdCard): Result<Unit> {
        if (target.uid.isBlank() || target.uid == me.uid) {
            return Result.failure(IllegalArgumentException("Tidak bisa menambahkan ID sendiri."))
        }
        val pairId = SocialIdHelper.friendshipPairId(me.uid, target.uid)
        val path = "friendships/$pairId"
        return try {
            val ref = db.document(path)
            val snap = ref.get().await()
            if (snap.exists()) {
                val existingStatus = snap.getString("status")
                return if (existingStatus == "accepted") {
                    Result.failure(IllegalStateException("Sudah berteman dengan ${target.nickname}."))
                } else {
                    Result.failure(IllegalStateException("Permintaan pertemanan sudah terkirim."))
                }
            }
            ref.set(
                mapOf(
                    "pairId" to pairId,
                    "uids" to listOf(me.uid, target.uid),
                    "requesterUid" to me.uid,
                    "targetUid" to target.uid,
                    "status" to "pending",
                    "requesterName" to me.nickname.ifBlank { me.displayName }.take(24),
                    "requesterUniqueId" to me.uniqueId.take(20),
                    "requesterAvatar" to me.avatarIndex.coerceIn(0, 5),
                    "targetName" to target.nickname.take(24),
                    "targetUniqueId" to target.uniqueId.take(20),
                    "targetAvatar" to target.avatarIndex.coerceIn(0, 5),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(friendship: FriendshipDoc): Result<Unit> {
        val path = "friendships/${friendship.pairId}"
        return try {
            db.document(path).update(
                mapOf(
                    "status" to "accepted",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriendship(pairId: String): Result<Unit> {
        val path = "friendships/$pairId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomInvite(
        me: UserAccountProfile,
        friendUid: String,
        roomCode: String,
        gameId: GameId
    ): Result<Unit> {
        val path = "roomInvites"
        return try {
            db.collection(path).add(
                mapOf(
                    "fromUid" to me.uid,
                    "toUid" to friendUid,
                    "fromName" to me.nickname.ifBlank { me.displayName }.take(24),
                    "fromUniqueId" to me.uniqueId.take(20),
                    "fromAvatar" to me.avatarIndex.coerceIn(0, 5),
                    "roomCode" to roomCode.trim().uppercase(),
                    "gameId" to gameId.routeKey,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToInvite(inviteId: String, accept: Boolean): Result<Unit> {
        val path = "roomInvites/$inviteId"
        return try {
            db.document(path).update(
                mapOf(
                    "status" to if (accept) "accepted" else "declined",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeAccountProfile(uid: String): Flow<Result<UserAccountProfile?>> = callbackFlow {
        val path = "users/$uid"
        val reg = db.document(path).addSnapshotListener(MetadataChanges.INCLUDE) { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, path)
                trySend(Result.failure(error))
                return@addSnapshotListener
            }
            if (snap == null || !snap.exists()) {
                trySend(Result.success(null))
            } else {
                trySend(Result.success(snap.toUserAccountProfile(uid, SocialIdHelper.uniqueIdFromUid(uid))))
            }
        }
        awaitClose { reg.remove() }
    }

    fun observeMyRank(uid: String): Flow<Result<PlayerRankDoc?>> = callbackFlow {
        val path = "ranks/$uid"
        val reg = db.document(path).addSnapshotListener(MetadataChanges.INCLUDE) { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.GET, path)
                trySend(Result.failure(error))
                return@addSnapshotListener
            }
            if (snap == null || !snap.exists()) {
                trySend(Result.success(null))
            } else {
                trySend(Result.success(snap.toPlayerRankDoc(uid)))
            }
        }
        awaitClose { reg.remove() }
    }

    fun observeRankHistory(uid: String): Flow<Result<List<RankHistoryDoc>>> = callbackFlow {
        val path = "ranks/$uid/history"
        val reg = db.collection(path).addSnapshotListener { snap, error ->
            if (error != null) {
                handleFirestoreError(error, OperationType.LIST, path)
                trySend(Result.failure(error))
                return@addSnapshotListener
            }
            val list = snap?.documents?.map { d ->
                RankHistoryDoc(
                    seasonId = d.getString("seasonId") ?: d.id,
                    finalTier = d.getString("finalTier") ?: RankTier.PEMULA.id,
                    finalLevel = ((d.getLong("finalLevel") ?: 1L).toInt()).coerceIn(1, 5),
                    finalStars = (d.getLong("finalStars") ?: 0L).toInt().coerceAtLeast(0),
                    highestTier = d.getString("highestTier") ?: RankTier.PEMULA.id,
                    highestLevel = ((d.getLong("highestLevel") ?: 1L).toInt()).coerceIn(1, 5),
                    highestStars = (d.getLong("highestStars") ?: 0L).toInt().coerceAtLeast(0),
                    totalStars = (d.getLong("totalStars") ?: 0L).toInt().coerceAtLeast(0),
                    resetToTier = d.getString("resetToTier") ?: RankTier.PEMULA.id,
                    resetToLevel = ((d.getLong("resetToLevel") ?: 1L).toInt()).coerceIn(1, 5),
                    resetToStars = (d.getLong("resetToStars") ?: 0L).toInt().coerceAtLeast(0),
                    rewardCoins = (d.getLong("rewardCoins") ?: 0L).toInt().coerceAtLeast(0),
                    rewardBorder = d.getString("rewardBorder") ?: "",
                    rewardTitle = d.getString("rewardTitle") ?: "",
                    rewardSkin = d.getString("rewardSkin") ?: "",
                    endedAt = d.getTimestamp("endedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                )
            }?.sortedByDescending { it.seasonId }.orEmpty()
            trySend(Result.success(list))
        }
        awaitClose { reg.remove() }
    }

    fun observeFriendPresence(friendUids: List<String>): Flow<Map<String, PlayerRankDoc>> = callbackFlow {
        val uniqueUids = friendUids.filter { it.isNotBlank() }.distinct()
        if (uniqueUids.isEmpty()) {
            trySend(emptyMap())
            awaitClose { }
            return@callbackFlow
        }
        val chunks = uniqueUids.chunked(30)
        val merged = mutableMapOf<String, PlayerRankDoc>()
        val registrations = chunks.map { chunk ->
            db.collection("ranks")
                .whereIn(FieldPath.documentId(), chunk)
                .addSnapshotListener { snap, error ->
                    if (error != null) {
                        handleFirestoreError(error, OperationType.LIST, "ranks")
                        return@addSnapshotListener
                    }
                    chunk.forEach { merged.remove(it) }
                    snap?.documents?.forEach { d ->
                        val doc = d.toPlayerRankDoc(d.id)
                        merged[doc.uid] = doc
                    }
                    trySend(merged.toMap())
                }
        }
        awaitClose { registrations.forEach { it.remove() } }
    }

    fun observeLeaderboard(limitCount: Long = 100L): Flow<Result<List<PlayerRankDoc>>> = callbackFlow {
        val path = "ranks"
        val reg = db.collection(path)
            .orderBy("totalStars", Query.Direction.DESCENDING)
            .limit(limitCount)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.map { it.toPlayerRankDoc(it.id) }.orEmpty()
                trySend(Result.success(list))
            }
        awaitClose { reg.remove() }
    }

    fun observeFriendships(uid: String): Flow<Result<List<FriendshipDoc>>> = callbackFlow {
        val path = "friendships"
        val reg = db.collection(path)
            .whereArrayContains("uids", uid)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val uids = (d.get("uids") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
                    FriendshipDoc(
                        pairId = d.getString("pairId") ?: d.id,
                        uids = uids,
                        requesterUid = d.getString("requesterUid") ?: "",
                        targetUid = d.getString("targetUid") ?: "",
                        status = d.getString("status") ?: "pending",
                        requesterName = d.getString("requesterName") ?: "Pemain",
                        requesterUniqueId = d.getString("requesterUniqueId") ?: "",
                        requesterAvatar = ((d.getLong("requesterAvatar") ?: 0L).toInt()).coerceIn(0, 5),
                        targetName = d.getString("targetName") ?: "Pemain",
                        targetUniqueId = d.getString("targetUniqueId") ?: "",
                        targetAvatar = ((d.getLong("targetAvatar") ?: 0L).toInt()).coerceIn(0, 5),
                        createdAt = d.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                        updatedAt = d.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    )
                }.orEmpty()
                trySend(Result.success(list))
            }
        awaitClose { reg.remove() }
    }

    fun observeIncomingInvites(uid: String): Flow<Result<List<RoomInviteDoc>>> = callbackFlow {
        val path = "roomInvites"
        val reg = db.collection(path)
            .whereEqualTo("toUid", uid)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    handleFirestoreError(error, OperationType.LIST, path)
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.map { d ->
                    RoomInviteDoc(
                        id = d.id,
                        fromUid = d.getString("fromUid") ?: "",
                        toUid = d.getString("toUid") ?: "",
                        fromName = d.getString("fromName") ?: "Pemain",
                        fromUniqueId = d.getString("fromUniqueId") ?: "",
                        fromAvatar = ((d.getLong("fromAvatar") ?: 0L).toInt()).coerceIn(0, 5),
                        roomCode = d.getString("roomCode") ?: "",
                        gameId = d.getString("gameId") ?: "chess",
                        status = d.getString("status") ?: "pending",
                        createdAt = d.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                        updatedAt = d.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    )
                }?.filter { it.status == "pending" }
                    ?.sortedByDescending { it.createdAt?.seconds ?: 0L }
                    .orEmpty()
                trySend(Result.success(list))
            }
        awaitClose { reg.remove() }
    }

    private fun DocumentSnapshot.toUserAccountProfile(uid: String, fallbackUniqueId: String): UserAccountProfile {
        @Suppress("UNCHECKED_CAST")
        val borders = (get("ownedBorders") as? List<*>)?.mapNotNull { it as? String }
            ?.ifEmpty { listOf(RankTier.PEMULA.borderId) }?.take(260) ?: listOf(RankTier.PEMULA.borderId)
        @Suppress("UNCHECKED_CAST")
        val titles = (get("ownedTitles") as? List<*>)?.mapNotNull { it as? String }
            ?.ifEmpty { listOf(RankTier.PEMULA.titleReward) }?.take(260) ?: listOf(RankTier.PEMULA.titleReward)
        @Suppress("UNCHECKED_CAST")
        val skins = (get("ownedSkins") as? List<*>)?.mapNotNull { it as? String }?.take(260).orEmpty()
        @Suppress("UNCHECKED_CAST")
        val cardSkins = (get("ownedCardSkins") as? List<*>)?.mapNotNull { it as? String }?.take(260).orEmpty()
        @Suppress("UNCHECKED_CAST")
        val nickSkins = (get("ownedNicknameSkins") as? List<*>)?.mapNotNull { it as? String }?.take(260).orEmpty()
        @Suppress("UNCHECKED_CAST")
        val winEffects = (get("ownedWinEffects") as? List<*>)?.mapNotNull { it as? String }?.take(260).orEmpty()
        val displayName = (getString("displayName") ?: "Pemain").trim().ifBlank { "Pemain" }.take(40)
        val rawUniqueId = getString("uniqueId")?.trim().orEmpty()
        val safeUniqueId = if (SocialIdHelper.isValidFiveDigitId(rawUniqueId)) rawUniqueId else fallbackUniqueId
        val safeNickname = (getString("nickname")?.takeIf { it.isNotBlank() } ?: displayName).trim().ifBlank { "Pemain" }.take(24)
        return UserAccountProfile(
            uid = getString("uid") ?: uid,
            uniqueId = safeUniqueId,
            nickname = safeNickname,
            nicknameSet = getBoolean("nicknameSet") ?: false,
            displayName = displayName,
            avatarIndex = ((getLong("avatarIndex") ?: 0L).toInt()).coerceIn(0, 5),
            coins = (getLong("coins") ?: 0L).toInt().coerceIn(0, 100_000_000),
            equippedBorder = (getString("equippedBorder") ?: RankTier.PEMULA.borderId).take(64),
            equippedTitle = (getString("equippedTitle") ?: RankTier.PEMULA.titleReward).take(64),
            equippedSkin = (getString("equippedSkin") ?: "").take(64),
            equippedCardSkin = (getString("equippedCardSkin") ?: "").take(64),
            equippedNicknameSkin = (getString("equippedNicknameSkin") ?: "").take(64),
            equippedWinEffect = (getString("equippedWinEffect") ?: "").take(64),
            ownedBorders = borders,
            ownedTitles = titles,
            ownedSkins = skins,
            ownedCardSkins = cardSkins,
            ownedNicknameSkins = nickSkins,
            ownedWinEffects = winEffects,
            createdAt = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun DocumentSnapshot.toPlayerRankDoc(fallbackUid: String): PlayerRankDoc = PlayerRankDoc(
        uid = getString("uid") ?: fallbackUid,
        nickname = getString("nickname") ?: "Pemain",
        uniqueId = getString("uniqueId") ?: "",
        avatarIndex = ((getLong("avatarIndex") ?: 0L).toInt()).coerceIn(0, 5),
        seasonId = getString("seasonId") ?: RankEngine.currentSeason().seasonId,
        tier = getString("tier") ?: RankTier.PEMULA.id,
        level = ((getLong("level") ?: 1L).toInt()).coerceIn(1, 5),
        stars = (getLong("stars") ?: 0L).toInt().coerceAtLeast(0),
        totalStars = (getLong("totalStars") ?: 0L).toInt().coerceAtLeast(0),
        highestTier = getString("highestTier") ?: (getString("tier") ?: RankTier.PEMULA.id),
        highestLevel = ((getLong("highestLevel") ?: 1L).toInt()).coerceIn(1, 5),
        highestStars = (getLong("highestStars") ?: 0L).toInt().coerceAtLeast(0),
        highestTotalStars = (getLong("highestTotalStars") ?: 0L).toInt().coerceAtLeast(0),
        wins = (getLong("wins") ?: 0L).toInt().coerceAtLeast(0),
        losses = (getLong("losses") ?: 0L).toInt().coerceAtLeast(0),
        winStreak = (getLong("winStreak") ?: 0L).toInt().coerceAtLeast(0),
        lastResetFromSeasonId = getString("lastResetFromSeasonId") ?: "",
        pendingResetPopupJson = getString("pendingResetPopupJson") ?: "",
        isOnline = getBoolean("isOnline") ?: false,
        lastSeenAt = getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
        updatedAt = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    )
}
