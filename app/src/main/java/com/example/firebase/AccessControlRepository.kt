package com.example.firebase

import android.content.Context
import com.example.R
import com.example.security.AppSecurityGuard
import com.example.security.SecurityPosture
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import java.security.SecureRandom
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await

sealed interface RepoResource<out T> {
  data object Loading : RepoResource<Nothing>
  data class Success<T>(val data: T) : RepoResource<T>
  data class Error(val message: String) : RepoResource<Nothing>
}

class AccessControlRepository(context: Context) {
  private val appContext = context.applicationContext
  private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
    appContext.getString(R.string.firestore_database_id),
  )
  private val auth: FirebaseAuth = FirebaseAuth.getInstance()
  private val secureRandom = SecureRandom()

  private fun requireUid(): String =
    auth.currentUser?.uid ?: throw IllegalStateException("Google Sign-In required")

  fun currentEmail(): String = auth.currentUser?.email.orEmpty()

  fun isBootstrappedAdmin(): Boolean {
    val user = auth.currentUser ?: return false
    return user.isEmailVerified && user.email == BOOTSTRAP_ADMIN_EMAIL
  }

  fun observeGlobalConfig(): Flow<RepoResource<AppConfigDoc>> = callbackFlow {
    trySend(RepoResource.Loading)
    val reg = db.collection("app_config").document("global")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          val msg = handleFirestoreError(error, OperationType.GET, "app_config/global")
          trySend(RepoResource.Error(msg))
          return@addSnapshotListener
        }
        val doc = snapshot?.toObject(
          AppConfigDoc::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        ) ?: AppConfigDoc()
        trySend(RepoResource.Success(doc))
      }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    val fsEx = generateSequence(throwable) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    emit(RepoResource.Error(fsEx?.localizedMessage ?: throwable.localizedMessage ?: "Config stream error"))
  }

  fun observeOwnerRole(uid: String): Flow<Boolean> = callbackFlow {
    if (isBootstrappedAdmin()) {
      trySend(true)
    }
    val reg = db.collection("admins").document(uid)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          trySend(isBootstrappedAdmin())
          return@addSnapshotListener
        }
        trySend(isBootstrappedAdmin() || (snapshot != null && snapshot.exists()))
      }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(isBootstrappedAdmin())
  }

  fun observeCurrentDeviceActivation(uid: String, deviceId: String): Flow<DeviceActivationDoc?> = callbackFlow {
    val docId = "${uid}_${deviceId}"
    val reg = db.collection("device_activations").document(docId)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          trySend(null)
          return@addSnapshotListener
        }
        val doc = if (snapshot != null && snapshot.exists()) {
          snapshot.toObject(
            DeviceActivationDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        } else null
        trySend(doc)
      }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(null)
  }

  fun observeOwnerAccessKeys(uid: String): Flow<List<AccessKeyDoc>> = callbackFlow {
    val query = if (isBootstrappedAdmin()) {
      db.collection("access_keys")
    } else {
      db.collection("access_keys").whereArrayContains("observerUids", uid)
    }
    val reg = query.addSnapshotListener { snapshot, error ->
      if (error != null) {
        handleFirestoreError(error, OperationType.LIST, "access_keys")
        trySend(emptyList())
        return@addSnapshotListener
      }
      val items = snapshot?.documents?.mapNotNull { doc ->
        doc.toObject(AccessKeyDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }?.sortedByDescending { it.createdAt?.seconds ?: 0L }.orEmpty()
      trySend(items)
    }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(emptyList())
  }

  fun observeOwnerDevices(uid: String): Flow<List<DeviceActivationDoc>> = callbackFlow {
    val query = if (isBootstrappedAdmin()) {
      db.collection("device_activations")
    } else {
      db.collection("device_activations").whereArrayContains("observerUids", uid)
    }
    val reg = query.addSnapshotListener { snapshot, error ->
      if (error != null) {
        handleFirestoreError(error, OperationType.LIST, "device_activations")
        trySend(emptyList())
        return@addSnapshotListener
      }
      val items = snapshot?.documents?.mapNotNull { doc ->
        doc.toObject(DeviceActivationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }?.sortedByDescending { it.updatedAt?.seconds ?: 0L }.orEmpty()
      trySend(items)
    }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(emptyList())
  }

  fun observeOwnerSecurityEvents(uid: String): Flow<List<SecurityEventDoc>> = callbackFlow {
    val query = if (isBootstrappedAdmin()) {
      db.collection("security_events")
    } else {
      db.collection("security_events").whereArrayContains("observerUids", uid)
    }
    val reg = query.addSnapshotListener { snapshot, error ->
      if (error != null) {
        handleFirestoreError(error, OperationType.LIST, "security_events")
        trySend(emptyList())
        return@addSnapshotListener
      }
      val items = snapshot?.documents?.mapNotNull { doc ->
        doc.toObject(SecurityEventDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }?.sortedByDescending { it.createdAt?.seconds ?: 0L }.orEmpty()
      trySend(items)
    }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(emptyList())
  }

  fun observeOwnerAccessLogs(uid: String): Flow<List<AccessLogDoc>> = callbackFlow {
    val query = if (isBootstrappedAdmin()) {
      db.collection("access_logs")
    } else {
      db.collection("access_logs").whereArrayContains("observerUids", uid)
    }
    val reg = query.addSnapshotListener { snapshot, error ->
      if (error != null) {
        handleFirestoreError(error, OperationType.LIST, "access_logs")
        trySend(emptyList())
        return@addSnapshotListener
      }
      val items = snapshot?.documents?.mapNotNull { doc ->
        doc.toObject(AccessLogDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }?.sortedByDescending { it.createdAt?.seconds ?: 0L }?.take(100).orEmpty()
      trySend(items)
    }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(emptyList())
  }

  fun observeOwnerTransactionLogs(uid: String): Flow<List<TransactionLogDoc>> = callbackFlow {
    val query = if (isBootstrappedAdmin()) {
      db.collection("transaction_logs")
    } else {
      db.collection("transaction_logs").whereArrayContains("observerUids", uid)
    }
    val reg = query.addSnapshotListener { snapshot, error ->
      if (error != null) {
        handleFirestoreError(error, OperationType.LIST, "transaction_logs")
        trySend(emptyList())
        return@addSnapshotListener
      }
      val items = snapshot?.documents?.mapNotNull { doc ->
        doc.toObject(TransactionLogDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }?.sortedByDescending { it.createdAt?.seconds ?: 0L }?.take(100).orEmpty()
      trySend(items)
    }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(emptyList())
  }

  fun observeSavedRobloxProfiles(uid: String): Flow<List<SavedRobloxProfileDoc>> = callbackFlow {
    val reg = db.collection("users").document(uid).collection("roblox_profiles")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          handleFirestoreError(error, OperationType.LIST, "users/$uid/roblox_profiles")
          trySend(emptyList())
          return@addSnapshotListener
        }
        val items = snapshot?.documents?.mapNotNull { doc ->
          doc.toObject(SavedRobloxProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }?.sortedByDescending { it.updatedAt?.seconds ?: 0L }.orEmpty()
        trySend(items)
      }
    awaitClose { reg.remove() }
  }.catch { throwable ->
    if (throwable is CancellationException) throw throwable
    emit(emptyList())
  }

  suspend fun claimGlobalOwner(
    keyDigest: String,
    posture: SecurityPosture,
    currentConfig: AppConfigDoc,
  ): Result<Unit> = runCatchingFirestore(OperationType.WRITE, "admins") {
    val uid = requireUid()
    val adminRef = db.collection("admins").document(uid)
    val adminSnap = adminRef.get().await()
    if (!adminSnap.exists()) {
      val adminPayload = mapOf(
        "userId" to uid,
        "keyDigest" to keyDigest,
        "deviceModel" to posture.deviceModel.take(128),
        "createdAt" to FieldValue.serverTimestamp(),
      )
      adminRef.set(adminPayload).await()
    }
    val mergedAdmins = (currentConfig.adminUids + uid).distinct().take(10)
    val updatedConfig = currentConfig.copy(
      ownerUid = currentConfig.ownerUid.ifBlank { uid },
      adminUids = mergedAdmins,
    )
    val configRef = db.collection("app_config").document("global")
    val configSnap = configRef.get().await()
    if (configSnap.exists()) {
      configRef.update(updatedConfig.toWriteMap()).await()
    } else {
      configRef.set(updatedConfig.toWriteMap()).await()
    }
    upsertDeviceActivationInternal(
      uid = uid,
      posture = posture,
      config = updatedConfig,
      keyId = "OWNER-GLOBAL",
      tier = "Owner",
      expiresAtMillis = 0L,
    )
    logAccessInternal(
      uid = uid,
      posture = posture,
      config = updatedConfig,
      action = "OWNER_UNLOCK",
      details = "Owner keyless console authenticated",
    )
  }

  suspend fun updatePlatformConfig(
    keylessEnabled: Boolean,
    allowPublicRegistration: Boolean,
    maintenanceMode: Boolean,
    currentConfig: AppConfigDoc,
  ): Result<Unit> = runCatchingFirestore(OperationType.UPDATE, "app_config/global") {
    val uid = requireUid()
    val mergedAdmins = (currentConfig.adminUids + uid).distinct().take(10)
    val next = currentConfig.copy(
      keylessEnabled = keylessEnabled,
      allowPublicRegistration = allowPublicRegistration,
      maintenanceMode = maintenanceMode,
      ownerUid = currentConfig.ownerUid.ifBlank { uid },
      adminUids = mergedAdmins,
    )
    val ref = db.collection("app_config").document("global")
    val snap = ref.get().await()
    if (snap.exists()) {
      ref.update(next.toWriteMap()).await()
    } else {
      ref.set(next.toWriteMap()).await()
    }
  }

  suspend fun generateAccessKey(
    tier: KeyTier,
    currentConfig: AppConfigDoc,
  ): Result<CreatedKeyNotice> =
    runCatchingFirestore(OperationType.CREATE, "access_keys") {
      val uid = requireUid()
      val observers = (currentConfig.adminUids + uid).distinct().take(10)

      // Collision-resistant random generation stored under SHA-256 doc ID
      var rawKey = AppSecurityGuard.generatePortableKey(tier)
      var keyHash = AppSecurityGuard.hashAccessKey(rawKey)
      var attempts = 0
      while (attempts < 4) {
        val existingSnap = db.collection("access_keys").document(keyHash).get().await()
        if (!existingSnap.exists()) break
        rawKey = AppSecurityGuard.generatePortableKey(tier)
        keyHash = AppSecurityGuard.hashAccessKey(rawKey)
        attempts++
      }

      val doc = AccessKeyDoc(
        id = keyHash,
        tier = tier.label,
        durationMillis = tier.durationMillis,
        keyHint = AppSecurityGuard.maskKeyHint(rawKey),
        createdByUid = uid,
        ownerUid = currentConfig.ownerUid.ifBlank { uid },
        observerUids = observers,
        maxUses = 1,
        useCount = 0,
        revoked = false,
        expiresAt = 0L,
      )
      db.collection("access_keys").document(keyHash).set(doc.toCreateMap()).await()
      CreatedKeyNotice(
        rawKey = rawKey,
        keyHash = keyHash,
        tier = tier,
        createdAtMillis = System.currentTimeMillis(),
      )
    }

  suspend fun regenerateAccessKey(
    oldKeyDocId: String,
    tier: KeyTier,
    currentConfig: AppConfigDoc,
    posture: SecurityPosture,
  ): Result<CreatedKeyNotice> = runCatchingFirestore(OperationType.WRITE, "access_keys") {
    val uid = requireUid()
    db.collection("access_keys").document(oldKeyDocId).update(
      mapOf(
        "revoked" to true,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    ).await()

    val created = generateAccessKey(tier, currentConfig).getOrThrow()
    logAccessInternal(
      uid = uid,
      posture = posture,
      config = currentConfig,
      action = "KEY_CREATED",
      details = "Regenerated ${tier.label} key (${created.keyHash.take(10)}) replacing ${oldKeyDocId.take(10)}",
    )
    created
  }

  suspend fun setAccessKeyRevoked(
    keyId: String,
    revoked: Boolean,
    posture: SecurityPosture,
    config: AppConfigDoc,
  ): Result<Unit> = runCatchingFirestore(OperationType.UPDATE, "access_keys/$keyId") {
    val uid = requireUid()
    db.collection("access_keys").document(keyId).update(
      mapOf(
        "revoked" to revoked,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    ).await()
    if (revoked) {
      logAccessInternal(
        uid = uid,
        posture = posture,
        config = config,
        action = "KEY_REVOKED",
        details = "Revoked key ${keyId.take(16)}",
      )
    }
  }

  suspend fun revokeDeviceSession(activationId: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "device_activations/$activationId") {
      requireUid()
      db.collection("device_activations").document(activationId).update(
        mapOf(
          "active" to false,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
    }

  suspend fun redeemAccessKey(
    rawKey: String,
    posture: SecurityPosture,
    config: AppConfigDoc,
  ): Result<DeviceActivationDoc> = runCatchingFirestore(OperationType.UPDATE, "access_keys") {
    val uid = requireUid()
    val normalized = rawKey.trim().uppercase()
    require(normalized.matches(Regex("^[a-zA-Z0-9_\\-]{4,128}$"))) {
      "Invalid key format."
    }
    val hashedDocId = AppSecurityGuard.hashAccessKey(normalized)
    var keyRef = db.collection("access_keys").document(hashedDocId)
    var snap = keyRef.get().await()
    if (!snap.exists()) {
      // Fallback for legacy unhashed doc IDs if any existed before upgrade
      keyRef = db.collection("access_keys").document(normalized)
      snap = keyRef.get().await()
    }
    if (!snap.exists()) {
      logAccessInternal(
        uid = uid,
        posture = posture,
        config = config,
        action = "KEY_FAILED",
        details = "Key lookup failed on ${posture.deviceModel}",
      )
      throw IllegalArgumentException("Key not found.")
    }

    val keyDoc = snap.toObject(
      AccessKeyDoc::class.java,
      DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
    ) ?: throw IllegalStateException("Malformed key record.")

    if (keyDoc.revoked) {
      logAccessInternal(
        uid = uid,
        posture = posture,
        config = config,
        action = "KEY_FAILED",
        details = "Attempted revoked key ${keyDoc.keyHint.ifBlank { snap.id.take(12) }}",
      )
      throw IllegalStateException("This key has been revoked by the owner.")
    }

    val boundToOtherUser = keyDoc.redeemedByUid.isNotEmpty() && keyDoc.redeemedByUid != uid
    val boundToOtherDevice = keyDoc.redeemedDeviceId.isNotEmpty() && keyDoc.redeemedDeviceId != posture.deviceId
    if (boundToOtherUser || boundToOtherDevice) {
      logSecurityEventInternal(
        uid = uid,
        posture = posture,
        config = config,
        severity = "CRITICAL",
        eventType = "KEY_SHARE_BLOCKED",
        details = "Device ${posture.deviceModel} attempted to reuse bound key ${keyDoc.keyHint.ifBlank { snap.id.take(12) }}",
      )
      throw IllegalStateException("Key is already bound to another device.")
    }

    val nowMs = System.currentTimeMillis()
    val existingExpiry = keyDoc.expiresAt
    if (keyDoc.durationMillis > 0L && existingExpiry > 0L && nowMs > existingExpiry) {
      logAccessInternal(
        uid = uid,
        posture = posture,
        config = config,
        action = "KEY_FAILED",
        details = "Expired ${keyDoc.tier} key rejected",
      )
      throw IllegalStateException("This ${keyDoc.tier} key has expired.")
    }

    val finalExpiry = when {
      keyDoc.durationMillis == 0L -> 0L
      existingExpiry > 0L -> existingExpiry
      else -> nowMs + keyDoc.durationMillis
    }

    val nextUses = if (keyDoc.redeemedByUid.isEmpty()) (keyDoc.useCount + 1).coerceAtMost(keyDoc.maxUses) else keyDoc.useCount
    keyRef.update(
      mapOf(
        "redeemedByUid" to uid,
        "redeemedDeviceId" to posture.deviceId,
        "redeemedDeviceModel" to posture.deviceModel.take(128),
        "useCount" to nextUses,
        "expiresAt" to finalExpiry,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    ).await()

    val activation = upsertDeviceActivationInternal(
      uid = uid,
      posture = posture,
      config = config,
      keyId = keyDoc.keyHint.ifBlank { snap.id.take(16) },
      tier = keyDoc.tier,
      expiresAtMillis = finalExpiry,
    )
    logAccessInternal(
      uid = uid,
      posture = posture,
      config = config,
      action = "KEY_REDEEM",
      details = "Activated ${keyDoc.tier} license (${keyDoc.keyHint.ifBlank { snap.id.take(12) }})",
    )
    activation
  }

  suspend fun activateKeylessSession(
    posture: SecurityPosture,
    config: AppConfigDoc,
  ): Result<DeviceActivationDoc> = runCatchingFirestore(OperationType.WRITE, "device_activations") {
    val uid = requireUid()
    val doc = upsertDeviceActivationInternal(
      uid = uid,
      posture = posture,
      config = config,
      keyId = "KEYLESS-GLOBAL",
      tier = "Keyless",
      expiresAtMillis = 0L,
    )
    logAccessInternal(
      uid = uid,
      posture = posture,
      config = config,
      action = "KEYLESS_ENTER",
      details = "Entered via global keyless mode",
    )
    doc
  }

  suspend fun recordAccessLog(
    action: String,
    details: String,
    posture: SecurityPosture,
    config: AppConfigDoc,
  ): Result<Unit> = runCatchingFirestore(OperationType.CREATE, "access_logs") {
    val uid = requireUid()
    logAccessInternal(uid, posture, config, action, details)
  }

  suspend fun recordTransactionLog(
    itemId: Long,
    itemName: String,
    itemType: String,
    priceText: String,
    status: String,
    externalUrl: String,
    config: AppConfigDoc,
  ): Result<Unit> = runCatchingFirestore(OperationType.CREATE, "transaction_logs") {
    val uid = requireUid()
    val txId = "tx_${System.currentTimeMillis()}_${secureRandom.nextInt(9000) + 1000}"
    val observers = config.adminUids.ifEmpty {
      if (config.ownerUid.isNotBlank()) listOf(config.ownerUid) else emptyList()
    }
    val doc = TransactionLogDoc(
      id = txId,
      userId = uid,
      ownerUid = config.ownerUid,
      observerUids = observers,
      itemId = itemId,
      itemName = itemName,
      itemType = itemType,
      priceText = priceText,
      status = status,
      externalUrl = externalUrl,
    )
    db.collection("transaction_logs").document(txId).set(doc.toCreateMap()).await()
  }

  suspend fun recordSecurityEvent(
    posture: SecurityPosture,
    config: AppConfigDoc,
    severity: String,
    eventType: String,
    details: String,
  ): Result<Unit> = runCatchingFirestore(OperationType.CREATE, "security_events") {
    val uid = requireUid()
    logSecurityEventInternal(uid, posture, config, severity, eventType, details)
  }

  suspend fun acknowledgeSecurityEvent(eventId: String): Result<Unit> =
    runCatchingFirestore(OperationType.UPDATE, "security_events/$eventId") {
      requireUid()
      db.collection("security_events").document(eventId)
        .update("acknowledged", true)
        .await()
    }

  suspend fun saveAndActivateRobloxProfile(
    profile: SavedRobloxProfileDoc,
  ): Result<SavedRobloxProfileDoc> = runCatchingFirestore(OperationType.WRITE, "roblox_profiles") {
    val uid = requireUid()
    val colRef = db.collection("users").document(uid).collection("roblox_profiles")
    val existing = colRef.get().await()
    val batch = db.batch()
    for (doc in existing.documents) {
      batch.update(
        doc.reference,
        mapOf(
          "active" to false,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
    }
    val docId = "rbx_${profile.robloxUserId}"
    val targetRef = colRef.document(docId)
    val existingTarget = existing.documents.firstOrNull { it.id == docId }
    if (existingTarget != null) {
      batch.update(
        targetRef,
        mapOf(
          "username" to profile.username.take(50),
          "displayName" to profile.displayName.take(60),
          "avatarUrl" to profile.avatarUrl.take(600),
          "fullAvatarUrl" to profile.fullAvatarUrl.take(600),
          "verified" to profile.verified,
          "active" to true,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
    } else {
      batch.set(targetRef, profile.copy(active = true).toCreateMap())
    }
    batch.commit().await()
    profile.copy(id = docId, active = true)
  }

  suspend fun deleteSavedRobloxProfile(profileId: String): Result<Unit> =
    runCatchingFirestore(OperationType.DELETE, "roblox_profiles/$profileId") {
      val uid = requireUid()
      db.collection("users").document(uid).collection("roblox_profiles").document(profileId)
        .delete()
        .await()
    }

  private suspend fun upsertDeviceActivationInternal(
    uid: String,
    posture: SecurityPosture,
    config: AppConfigDoc,
    keyId: String,
    tier: String,
    expiresAtMillis: Long,
  ): DeviceActivationDoc {
    val docId = "${uid}_${posture.deviceId}"
    val ref = db.collection("device_activations").document(docId)
    val observers = config.adminUids.ifEmpty {
      if (config.ownerUid.isNotBlank()) listOf(config.ownerUid) else emptyList()
    }
    val model = DeviceActivationDoc(
      id = docId,
      userId = uid,
      ownerUid = config.ownerUid,
      observerUids = observers,
      deviceId = posture.deviceId,
      deviceModel = posture.deviceModel,
      manufacturer = posture.manufacturer,
      androidVersion = posture.androidVersion,
      appSignatureSha256 = posture.appSignatureSha256,
      keyId = keyId.take(128),
      tier = tier,
      active = true,
      tamperFlagged = posture.tamperFlagged,
      tamperSummary = posture.tamperSummary,
      expiresAtMillis = expiresAtMillis,
    )
    val snap = ref.get().await()
    if (snap.exists()) {
      ref.update(model.toUpdateMap()).await()
    } else {
      ref.set(model.toCreateMap()).await()
    }
    return model
  }

  private suspend fun logAccessInternal(
    uid: String,
    posture: SecurityPosture,
    config: AppConfigDoc,
    action: String,
    details: String,
  ) {
    val logId = "log_${System.currentTimeMillis()}_${secureRandom.nextInt(9000) + 1000}"
    val observers = config.adminUids.ifEmpty {
      if (config.ownerUid.isNotBlank()) listOf(config.ownerUid) else emptyList()
    }
    val log = AccessLogDoc(
      id = logId,
      userId = uid,
      userEmail = currentEmail().take(128),
      ownerUid = config.ownerUid,
      observerUids = observers,
      deviceId = posture.deviceId,
      deviceModel = posture.deviceModel,
      action = action,
      details = details,
    )
    runCatching {
      db.collection("access_logs").document(logId).set(log.toCreateMap()).await()
    }
  }

  private suspend fun logSecurityEventInternal(
    uid: String,
    posture: SecurityPosture,
    config: AppConfigDoc,
    severity: String,
    eventType: String,
    details: String,
  ) {
    val eventId = "evt_${System.currentTimeMillis()}_${secureRandom.nextInt(9000) + 1000}"
    val observers = config.adminUids.ifEmpty {
      if (config.ownerUid.isNotBlank()) listOf(config.ownerUid) else emptyList()
    }
    val event = SecurityEventDoc(
      id = eventId,
      userId = uid,
      ownerUid = config.ownerUid,
      observerUids = observers,
      deviceId = posture.deviceId,
      deviceModel = posture.deviceModel,
      severity = severity,
      eventType = eventType.take(64),
      details = details.take(500),
      acknowledged = false,
    )
    db.collection("security_events").document(eventId).set(event.toCreateMap()).await()
  }

  private inline fun <T> runCatchingFirestore(
    op: OperationType,
    path: String,
    block: () -> T,
  ): Result<T> {
    return try {
      Result.success(block())
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val msg = handleFirestoreError(e, op, path)
      Result.failure(IllegalStateException(msg, e))
    }
  }

  companion object {
    private const val BOOTSTRAP_ADMIN_EMAIL = "johnangac21@gmail.com"
  }
}
