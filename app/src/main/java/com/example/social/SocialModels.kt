package com.example.social

import androidx.annotation.Keep
import com.example.rank.RankTier
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import java.security.MessageDigest

@Keep
@IgnoreExtraProperties
data class UserAccountProfile(
    val uid: String = "",
    val uniqueId: String = "",
    val nickname: String = "",
    val nicknameSet: Boolean = false,
    val displayName: String = "Pemain",
    val avatarIndex: Int = 0,
    val coins: Int = 0,
    val equippedBorder: String = RankTier.PEMULA.borderId,
    val equippedTitle: String = RankTier.PEMULA.titleReward,
    val equippedSkin: String = "",
    val equippedCardSkin: String = "",
    val equippedNicknameSkin: String = "",
    val equippedWinEffect: String = "",
    val ownedBorders: List<String> = listOf(RankTier.PEMULA.borderId),
    val ownedTitles: List<String> = listOf(RankTier.PEMULA.titleReward),
    val ownedSkins: List<String> = emptyList(),
    val ownedCardSkins: List<String> = emptyList(),
    val ownedNicknameSkins: List<String> = emptyList(),
    val ownedWinEffects: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlayerIdCard(
    val uniqueId: String = "",
    val uid: String = "",
    val nickname: String = "Pemain",
    val avatarIndex: Int = 0,
    val rankTier: String = RankTier.PEMULA.id,
    val rankLevel: Int = 1,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendshipDoc(
    val pairId: String = "",
    val uids: List<String> = emptyList(),
    val requesterUid: String = "",
    val targetUid: String = "",
    val status: String = "pending", // pending | accepted
    val requesterName: String = "Pemain",
    val requesterUniqueId: String = "",
    val requesterAvatar: Int = 0,
    val targetName: String = "Pemain",
    val targetUniqueId: String = "",
    val targetAvatar: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun friendUidFor(myUid: String): String =
        if (requesterUid == myUid) targetUid else requesterUid

    fun friendNameFor(myUid: String): String =
        if (requesterUid == myUid) targetName else requesterName

    fun friendUniqueIdFor(myUid: String): String =
        if (requesterUid == myUid) targetUniqueId else requesterUniqueId

    fun friendAvatarFor(myUid: String): Int =
        if (requesterUid == myUid) targetAvatar else requesterAvatar

    val isAccepted: Boolean get() = status == "accepted"
}

@Keep
@IgnoreExtraProperties
data class RoomInviteDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val toUid: String = "",
    val fromName: String = "Pemain",
    val fromUniqueId: String = "",
    val fromAvatar: Int = 0,
    val roomCode: String = "",
    val gameId: String = "chess",
    val status: String = "pending", // pending | accepted | declined
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

object SocialIdHelper {
    /**
     * Menghasilkan ID Unik 5 angka deterministik dari Firebase Auth UID (10000–99999),
     * sehingga tiap akun Google selalu memiliki ID 5 angka yang konsisten dan mudah diingat.
     */
    fun uniqueIdFromUid(uid: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray(Charsets.UTF_8))
        var hash = 0L
        for (i in 0 until 8) {
            hash = (hash shl 8) or (digest[i].toLong() and 0xFFL)
        }
        val positive = hash and Long.MAX_VALUE
        val num = (positive % 90_000L) + 10_000L
        return num.toString()
    }

    fun normalizeUniqueId(raw: String): String {
        return raw.filter { it.isDigit() }.take(5)
    }

    fun isValidFiveDigitId(id: String): Boolean {
        return id.length == 5 && id.all { it.isDigit() }
    }

    fun friendshipPairId(uidA: String, uidB: String): String {
        return if (uidA <= uidB) "${uidA}_${uidB}" else "${uidB}_${uidA}"
    }
}
