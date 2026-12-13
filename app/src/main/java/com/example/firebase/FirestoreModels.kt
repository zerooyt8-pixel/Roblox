package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class KeyTier(
  val label: String,
  val durationMillis: Long,
) {
  HOURS_12("12hours", 12L * 60L * 60L * 1000L),
  HOURS_24("24hours", 24L * 60L * 60L * 1000L),
  DAYS_3("3days", 3L * 24L * 60L * 60L * 1000L),
  DAYS_7("7days", 7L * 24L * 60L * 60L * 1000L),
  DAYS_15("15days", 15L * 24L * 60L * 60L * 1000L),
  DAYS_30("30days", 30L * 24L * 60L * 60L * 1000L),
  LIFETIME("Lifetime", 0L);

  companion object {
    fun fromLabel(raw: String): KeyTier =
      entries.firstOrNull { it.label.equals(raw, ignoreCase = true) } ?: HOURS_12
  }
}

data class CreatedKeyNotice(
  val rawKey: String,
  val keyHash: String,
  val tier: KeyTier,
  val createdAtMillis: Long,
)

@Keep
@IgnoreExtraProperties
data class AppConfigDoc(
  val keylessEnabled: Boolean = false,
  val allowPublicRegistration: Boolean = true,
  val maintenanceMode: Boolean = false,
  val ownerUid: String = "",
  val adminUids: List<String> = emptyList(),
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toWriteMap(): Map<String, Any> = mapOf(
    "keylessEnabled" to keylessEnabled,
    "allowPublicRegistration" to allowPublicRegistration,
    "maintenanceMode" to maintenanceMode,
    "ownerUid" to ownerUid,
    "adminUids" to adminUids.take(10),
    "updatedAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class AccessKeyDoc(
  @DocumentId val id: String = "",
  val tier: String = KeyTier.HOURS_12.label,
  val durationMillis: Long = KeyTier.HOURS_12.durationMillis,
  val keyHint: String = "",
  val createdByUid: String = "",
  val ownerUid: String = "",
  val observerUids: List<String> = emptyList(),
  val redeemedByUid: String = "",
  val redeemedDeviceId: String = "",
  val redeemedDeviceModel: String = "",
  val maxUses: Int = 1,
  val useCount: Int = 0,
  val revoked: Boolean = false,
  val expiresAt: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "tier" to tier,
    "durationMillis" to durationMillis,
    "keyHint" to keyHint.take(32),
    "createdByUid" to createdByUid,
    "ownerUid" to ownerUid,
    "observerUids" to observerUids.take(10),
    "redeemedByUid" to redeemedByUid,
    "redeemedDeviceId" to redeemedDeviceId,
    "redeemedDeviceModel" to redeemedDeviceModel,
    "maxUses" to maxUses,
    "useCount" to useCount,
    "revoked" to revoked,
    "expiresAt" to expiresAt,
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class DeviceActivationDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val ownerUid: String = "",
  val observerUids: List<String> = emptyList(),
  val deviceId: String = "",
  val deviceModel: String = "",
  val manufacturer: String = "",
  val androidVersion: String = "",
  val appSignatureSha256: String = "",
  val keyId: String = "",
  val tier: String = "Keyless",
  val active: Boolean = true,
  val tamperFlagged: Boolean = false,
  val tamperSummary: String = "",
  val expiresAtMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "userId" to userId,
    "ownerUid" to ownerUid,
    "observerUids" to observerUids.take(10),
    "deviceId" to deviceId,
    "deviceModel" to deviceModel,
    "manufacturer" to manufacturer,
    "androidVersion" to androidVersion,
    "appSignatureSha256" to appSignatureSha256,
    "keyId" to keyId,
    "tier" to tier,
    "active" to active,
    "tamperFlagged" to tamperFlagged,
    "tamperSummary" to tamperSummary,
    "expiresAtMillis" to expiresAtMillis,
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp(),
  )

  fun toUpdateMap(): Map<String, Any> = mapOf(
    "ownerUid" to ownerUid,
    "observerUids" to observerUids.take(10),
    "deviceModel" to deviceModel,
    "manufacturer" to manufacturer,
    "androidVersion" to androidVersion,
    "appSignatureSha256" to appSignatureSha256,
    "keyId" to keyId,
    "tier" to tier,
    "active" to active,
    "tamperFlagged" to tamperFlagged,
    "tamperSummary" to tamperSummary,
    "expiresAtMillis" to expiresAtMillis,
    "updatedAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class SecurityEventDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val ownerUid: String = "",
  val observerUids: List<String> = emptyList(),
  val deviceId: String = "",
  val deviceModel: String = "",
  val severity: String = "WARNING",
  val eventType: String = "",
  val details: String = "",
  val acknowledged: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "userId" to userId,
    "ownerUid" to ownerUid,
    "observerUids" to observerUids.take(10),
    "deviceId" to deviceId,
    "deviceModel" to deviceModel,
    "severity" to severity,
    "eventType" to eventType,
    "details" to details,
    "acknowledged" to false,
    "createdAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class AccessLogDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val userEmail: String = "",
  val ownerUid: String = "",
  val observerUids: List<String> = emptyList(),
  val deviceId: String = "",
  val deviceModel: String = "",
  val action: String = "AUTH_SIGN_IN",
  val details: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "userId" to userId,
    "userEmail" to userEmail.take(128),
    "ownerUid" to ownerUid,
    "observerUids" to observerUids.take(10),
    "deviceId" to deviceId.take(128),
    "deviceModel" to deviceModel.take(128),
    "action" to action,
    "details" to details.take(300),
    "createdAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class TransactionLogDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val ownerUid: String = "",
  val observerUids: List<String> = emptyList(),
  val itemId: Long = 0L,
  val itemName: String = "",
  val itemType: String = "Asset",
  val priceText: String = "Free",
  val status: String = "FREE_CLAIMED",
  val externalUrl: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "userId" to userId,
    "ownerUid" to ownerUid,
    "observerUids" to observerUids.take(10),
    "itemId" to itemId,
    "itemName" to itemName.take(120),
    "itemType" to itemType.take(48),
    "priceText" to priceText.take(40),
    "status" to status,
    "externalUrl" to externalUrl.take(300),
    "createdAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class SavedRobloxProfileDoc(
  @DocumentId val id: String = "",
  val robloxUserId: Long = 0L,
  val username: String = "",
  val displayName: String = "",
  val avatarUrl: String = "",
  val fullAvatarUrl: String = "",
  val verified: Boolean = false,
  val active: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "robloxUserId" to robloxUserId,
    "username" to username.take(50),
    "displayName" to displayName.take(60),
    "avatarUrl" to avatarUrl.take(600),
    "fullAvatarUrl" to fullAvatarUrl.take(600),
    "verified" to verified,
    "active" to active,
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class InventoryItemDoc(
  @DocumentId val id: String = "",
  val assetId: Long = 0L,
  val name: String = "",
  val creatorName: String = "Roblox",
  val category: String = "Accessories",
  val itemType: String = "Asset",
  val priceText: String = "Free",
  val imageUrl: String = "",
  val ownershipSource: String = "FREE_CLAIM",
  val equipped: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "assetId" to assetId,
    "name" to name.take(120),
    "creatorName" to creatorName.ifBlank { "Roblox" }.take(80),
    "category" to category.ifBlank { "Accessories" }.take(48),
    "itemType" to itemType.ifBlank { "Asset" }.take(48),
    "priceText" to priceText.ifBlank { "Free" }.take(40),
    "imageUrl" to imageUrl.take(600),
    "ownershipSource" to ownershipSource,
    "equipped" to equipped,
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class SavedOutfitDoc(
  @DocumentId val id: String = "",
  val name: String = "",
  val bodyStyle: String = "default",
  val animationKey: String = "idle",
  val spawnEffectKey: String = "none",
  val wornItemIds: List<Long> = emptyList(),
  val previewAvatarUrl: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "name" to name.take(60),
    "bodyStyle" to bodyStyle.ifBlank { "default" }.take(32),
    "animationKey" to animationKey.ifBlank { "idle" }.take(32),
    "spawnEffectKey" to spawnEffectKey.ifBlank { "none" }.take(32),
    "wornItemIds" to wornItemIds.take(50),
    "previewAvatarUrl" to previewAvatarUrl.take(600),
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class FollowingCreatorDoc(
  @DocumentId val id: String = "",
  val creatorKey: String = "",
  val creatorName: String = "",
  val creatorHandle: String = "",
  val avatarUrl: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "creatorKey" to creatorKey.take(80),
    "creatorName" to creatorName.take(80),
    "creatorHandle" to creatorHandle.take(80),
    "avatarUrl" to avatarUrl.take(600),
    "createdAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class MomentDoc(
  @DocumentId val id: String = "",
  val authorUid: String = "",
  val authorName: String = "",
  val authorHandle: String = "",
  val authorAvatarUrl: String = "",
  val creatorKey: String = "",
  val title: String = "",
  val caption: String = "",
  val videoUrl: String = "",
  val thumbnailUrl: String = "",
  val sourceType: String = "URL",
  val durationMs: Long = 0L,
  val reactionCount: Long = 0L,
  val commentCount: Long = 0L,
  val shareCount: Long = 0L,
  val viewCount: Long = 0L,
  val trendingScore: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "authorUid" to authorUid,
    "authorName" to authorName.take(60),
    "authorHandle" to authorHandle.take(60),
    "authorAvatarUrl" to authorAvatarUrl.take(600),
    "creatorKey" to creatorKey.take(80),
    "title" to title.ifBlank { "Moment" }.take(100),
    "caption" to caption.take(400),
    "videoUrl" to videoUrl.take(800),
    "thumbnailUrl" to thumbnailUrl.take(600),
    "sourceType" to sourceType,
    "durationMs" to durationMs.coerceAtLeast(0L),
    "reactionCount" to 0L,
    "commentCount" to 0L,
    "shareCount" to 0L,
    "viewCount" to 0L,
    "trendingScore" to trendingScore.coerceAtLeast(0L),
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class MomentReactionDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val emoji: String = "FIRE",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MomentCommentDoc(
  @DocumentId val id: String = "",
  val authorUid: String = "",
  val authorName: String = "",
  val authorAvatarUrl: String = "",
  val text: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toCreateMap(): Map<String, Any> = mapOf(
    "authorUid" to authorUid,
    "authorName" to authorName.take(60),
    "authorAvatarUrl" to authorAvatarUrl.take(600),
    "text" to text.take(300),
    "createdAt" to FieldValue.serverTimestamp(),
  )
}
