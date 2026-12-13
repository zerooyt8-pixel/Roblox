package com.example.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.security.AppSecurityGuard
import com.example.security.SecurityPosture
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
  null -> null
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

sealed interface GoogleAuthUiState {
  data object Loading : GoogleAuthUiState
  data object SignedOut : GoogleAuthUiState
  data class SignedIn(val user: FirebaseUser) : GoogleAuthUiState
}

data class AccessControlUiState(
  val config: AppConfigDoc = AppConfigDoc(),
  val isInitialLoaded: Boolean = false,
  val isOwnerAdmin: Boolean = false,
  val currentDevice: DeviceActivationDoc? = null,
  val isAccessUnlocked: Boolean = false,
  val isBlockedByMaintenance: Boolean = false,
  val isBlockedByPrivateMode: Boolean = false,
  val isSubmitting: Boolean = false,
  val statusMessage: String? = null,
  val errorMessage: String? = null,
  val createdKeyNotice: CreatedKeyNotice? = null,
  val ownerKeys: List<AccessKeyDoc> = emptyList(),
  val ownerDevices: List<DeviceActivationDoc> = emptyList(),
  val ownerSecurityEvents: List<SecurityEventDoc> = emptyList(),
  val ownerAccessLogs: List<AccessLogDoc> = emptyList(),
  val ownerTransactionLogs: List<TransactionLogDoc> = emptyList(),
  val savedRobloxProfiles: List<SavedRobloxProfileDoc> = emptyList(),
  val profilesLoaded: Boolean = false,
  val posture: SecurityPosture? = null,
)

class AuthGateViewModel : ViewModel() {
  private val auth: FirebaseAuth = FirebaseAuth.getInstance()
  private val _authState = MutableStateFlow<GoogleAuthUiState>(GoogleAuthUiState.Loading)
  val authState: StateFlow<GoogleAuthUiState> = _authState.asStateFlow()

  private val _authError = MutableStateFlow<String?>(null)
  val authError: StateFlow<String?> = _authError.asStateFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private var autoSignInAttempted = false

  private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
    val current = firebaseAuth.currentUser
    _authState.value = if (current == null) {
      GoogleAuthUiState.SignedOut
    } else {
      GoogleAuthUiState.SignedIn(current)
    }
  }

  init {
    auth.addAuthStateListener(authListener)
  }

  override fun onCleared() {
    auth.removeAuthStateListener(authListener)
    super.onCleared()
  }

  fun attemptAutoSignIn(context: Context) {
    if (autoSignInAttempted || auth.currentUser != null) return
    autoSignInAttempted = true
    val activity = context.findActivity() ?: return
    val webClientId = context.getString(R.string.default_web_client_id)
    viewModelScope.launch {
      try {
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
          .setFilterByAuthorizedAccounts(true)
          .setServerClientId(webClientId)
          .setAutoSelectEnabled(true)
          .build()
        val request = GetCredentialRequest.Builder()
          .addCredentialOption(googleIdOption)
          .build()
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
          credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
          val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
          auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        }
      } catch (_: NoCredentialException) {
        _authState.value = GoogleAuthUiState.SignedOut
      } catch (_: GetCredentialCancellationException) {
        _authState.value = GoogleAuthUiState.SignedOut
      } catch (_: Exception) {
        _authState.value = GoogleAuthUiState.SignedOut
      }
    }
  }

  fun signInWithGoogle(context: Context) {
    val activity = context.findActivity()
    if (activity == null) {
      _authError.value = "Unable to launch Google Sign-In from this screen."
      return
    }
    val webClientId = context.getString(R.string.default_web_client_id)
    viewModelScope.launch {
      _isBusy.value = true
      _authError.value = null
      try {
        val credentialManager = CredentialManager.create(context)
        val googleOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder()
          .addCredentialOption(googleOption)
          .build()
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
          credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
          val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
          auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
        } else {
          _authError.value = "Unsupported credential returned."
        }
      } catch (_: GetCredentialCancellationException) {
        _authError.value = "Google Sign-In was cancelled. Tap Sign in with Google to retry."
      } catch (e: Exception) {
        _authError.value = e.localizedMessage ?: "Google Sign-In failed. Please try again."
      } finally {
        _isBusy.value = false
      }
    }
  }

  fun signOut(context: Context) {
    viewModelScope.launch {
      withContext(NonCancellable) {
        runCatching {
          CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
        auth.signOut()
      }
    }
  }
}

class AccessControlViewModel(
  private val uid: String,
  appContext: Context,
) : ViewModel() {
  private val repo = AccessControlRepository(appContext)
  private val posture = AppSecurityGuard.inspectSecurityPosture(appContext)

  private val _uiState = MutableStateFlow(AccessControlUiState(posture = posture))
  val uiState: StateFlow<AccessControlUiState> = _uiState.asStateFlow()

  private var ownerFeedsAttached = false
  private var tamperReported = false
  private var signInLogged = false

  init {
    combine(
      repo.observeGlobalConfig(),
      repo.observeOwnerRole(uid),
      repo.observeCurrentDeviceActivation(uid, posture.deviceId),
      repo.observeSavedRobloxProfiles(uid),
    ) { configRes, isOwner, deviceDoc, savedProfiles ->
      val config = when (configRes) {
        is RepoResource.Success -> configRes.data
        else -> _uiState.value.config
      }
      val loaded = configRes !is RepoResource.Loading
      val now = System.currentTimeMillis()
      val hasValidTimedDevice = deviceDoc != null &&
        deviceDoc.active &&
        (deviceDoc.expiresAtMillis == 0L || deviceDoc.expiresAtMillis > now) &&
        (!deviceDoc.keyId.equals("KEYLESS-GLOBAL", ignoreCase = true) || config.keylessEnabled)

      val blockedMaintenance = config.maintenanceMode && !isOwner
      val blockedPrivate = !config.allowPublicRegistration &&
        !isOwner &&
        !config.keylessEnabled &&
        !hasValidTimedDevice
      val unlocked = !blockedMaintenance && (isOwner || config.keylessEnabled || hasValidTimedDevice)

      _uiState.value.copy(
        config = config,
        isInitialLoaded = loaded || _uiState.value.isInitialLoaded,
        isOwnerAdmin = isOwner,
        currentDevice = deviceDoc,
        isAccessUnlocked = unlocked,
        isBlockedByMaintenance = blockedMaintenance,
        isBlockedByPrivateMode = blockedPrivate,
        savedRobloxProfiles = savedProfiles,
        profilesLoaded = true,
      )
    }.onEach { updated ->
      _uiState.value = updated
      if (updated.isInitialLoaded && !signInLogged) {
        signInLogged = true
        viewModelScope.launch {
          repo.recordAccessLog(
            action = if (updated.isBlockedByMaintenance) "ACCESS_DENIED" else "AUTH_SIGN_IN",
            details = if (updated.isOwnerAdmin) "Owner session authenticated" else "User session authenticated",
            posture = posture,
            config = updated.config,
          )
        }
      }
      if (updated.isOwnerAdmin && !ownerFeedsAttached) {
        attachOwnerFeeds()
      }
      if (posture.tamperFlagged && !tamperReported) {
        tamperReported = true
        viewModelScope.launch {
          repo.recordSecurityEvent(
            posture = posture,
            config = updated.config,
            severity = "CRITICAL",
            eventType = "INTEGRITY_TAMPER_DETECTED",
            details = posture.tamperSummary,
          )
        }
      }
    }.launchIn(viewModelScope)
  }

  private fun attachOwnerFeeds() {
    ownerFeedsAttached = true
    repo.observeOwnerAccessKeys(uid)
      .onEach { keys -> _uiState.value = _uiState.value.copy(ownerKeys = keys) }
      .launchIn(viewModelScope)
    repo.observeOwnerDevices(uid)
      .onEach { devices -> _uiState.value = _uiState.value.copy(ownerDevices = devices) }
      .launchIn(viewModelScope)
    repo.observeOwnerSecurityEvents(uid)
      .onEach { events -> _uiState.value = _uiState.value.copy(ownerSecurityEvents = events) }
      .launchIn(viewModelScope)
    repo.observeOwnerAccessLogs(uid)
      .onEach { logs -> _uiState.value = _uiState.value.copy(ownerAccessLogs = logs) }
      .launchIn(viewModelScope)
    repo.observeOwnerTransactionLogs(uid)
      .onEach { txs -> _uiState.value = _uiState.value.copy(ownerTransactionLogs = txs) }
      .launchIn(viewModelScope)
  }

  fun dismissCreatedKeyNotice() {
    _uiState.value = _uiState.value.copy(createdKeyNotice = null)
  }

  fun submitAccessKey(rawKey: String) {
    val trimmed = rawKey.trim()
    if (trimmed.isEmpty()) {
      _uiState.value = _uiState.value.copy(errorMessage = "Please enter an access key.")
      return
    }
    val lockoutSec = AppSecurityGuard.remainingLockoutSeconds()
    if (lockoutSec > 0) {
      _uiState.value = _uiState.value.copy(
        errorMessage = "Too many invalid key attempts. Wait ${lockoutSec}s.",
      )
      return
    }

    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null, statusMessage = null)
      if (AppSecurityGuard.isOwnerMasterKey(trimmed)) {
        AppSecurityGuard.resetKeyFailures()
        val digest = AppSecurityGuard.sha256Hex(trimmed)
        val result = repo.claimGlobalOwner(digest, posture, _uiState.value.config)
        _uiState.value = _uiState.value.copy(
          isSubmitting = false,
          isOwnerAdmin = result.isSuccess || _uiState.value.isOwnerAdmin,
          isAccessUnlocked = result.isSuccess || _uiState.value.isAccessUnlocked,
          isBlockedByMaintenance = false,
          statusMessage = if (result.isSuccess) "Owner console unlocked globally." else null,
          errorMessage = result.exceptionOrNull()?.localizedMessage,
        )
        return@launch
      }

      if (_uiState.value.config.maintenanceMode && !_uiState.value.isOwnerAdmin) {
        _uiState.value = _uiState.value.copy(
          isSubmitting = false,
          errorMessage = "Platform is currently in maintenance mode. Owner access only.",
        )
        return@launch
      }

      val result = repo.redeemAccessKey(trimmed, posture, _uiState.value.config)
      if (result.isSuccess) {
        AppSecurityGuard.resetKeyFailures()
        val activation = result.getOrThrow()
        _uiState.value = _uiState.value.copy(
          isSubmitting = false,
          currentDevice = activation,
          isAccessUnlocked = true,
          statusMessage = "Activated (${activation.tier}).",
        )
      } else {
        val tripped = AppSecurityGuard.recordFailedKeyAttempt()
        if (tripped) {
          repo.recordSecurityEvent(
            posture = posture,
            config = _uiState.value.config,
            severity = "WARNING",
            eventType = "BRUTE_FORCE_KEY_ATTEMPT",
            details = "5 consecutive invalid key attempts on ${posture.deviceModel}",
          )
        }
        _uiState.value = _uiState.value.copy(
          isSubmitting = false,
          errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Invalid access key.",
        )
      }
    }
  }

  fun enterWithKeyless() {
    val cur = _uiState.value
    if (cur.config.maintenanceMode && !cur.isOwnerAdmin) return
    if (!cur.config.keylessEnabled && !cur.isOwnerAdmin) return
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
      val res = repo.activateKeylessSession(posture, _uiState.value.config)
      _uiState.value = _uiState.value.copy(
        isSubmitting = false,
        currentDevice = res.getOrNull() ?: _uiState.value.currentDevice,
        isAccessUnlocked = res.isSuccess || _uiState.value.config.keylessEnabled,
        errorMessage = res.exceptionOrNull()?.localizedMessage,
      )
    }
  }

  fun updatePlatformConfig(
    keylessEnabled: Boolean = _uiState.value.config.keylessEnabled,
    allowPublicRegistration: Boolean = _uiState.value.config.allowPublicRegistration,
    maintenanceMode: Boolean = _uiState.value.config.maintenanceMode,
  ) {
    viewModelScope.launch {
      val res = repo.updatePlatformConfig(
        keylessEnabled = keylessEnabled,
        allowPublicRegistration = allowPublicRegistration,
        maintenanceMode = maintenanceMode,
        currentConfig = _uiState.value.config,
      )
      _uiState.value = _uiState.value.copy(
        statusMessage = if (res.isSuccess) "Platform settings updated." else null,
        errorMessage = res.exceptionOrNull()?.localizedMessage,
      )
    }
  }

  fun createKey(tier: KeyTier) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
      val res = repo.generateAccessKey(tier, _uiState.value.config)
      val created = res.getOrNull()
      if (created != null) {
        repo.recordAccessLog(
          action = "KEY_CREATED",
          details = "Generated ${tier.label} key (${created.keyHash.take(10)})",
          posture = posture,
          config = _uiState.value.config,
        )
      }
      _uiState.value = _uiState.value.copy(
        isSubmitting = false,
        createdKeyNotice = created,
        statusMessage = created?.let { "Generated ${tier.label} key. Copy now — shown once." },
        errorMessage = res.exceptionOrNull()?.localizedMessage,
      )
    }
  }

  fun regenerateKey(oldKeyId: String, tier: KeyTier) {
    viewModelScope.launch {
      _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
      val res = repo.regenerateAccessKey(oldKeyId, tier, _uiState.value.config, posture)
      val created = res.getOrNull()
      _uiState.value = _uiState.value.copy(
        isSubmitting = false,
        createdKeyNotice = created,
        statusMessage = created?.let { "Regenerated ${tier.label} key. Old key revoked." },
        errorMessage = res.exceptionOrNull()?.localizedMessage,
      )
    }
  }

  fun toggleKeyRevoked(keyId: String, revoked: Boolean) {
    viewModelScope.launch {
      val res = repo.setAccessKeyRevoked(keyId, revoked, posture, _uiState.value.config)
      _uiState.value = _uiState.value.copy(
        statusMessage = if (res.isSuccess) {
          if (revoked) "Key revoked." else "Key restored."
        } else null,
        errorMessage = res.exceptionOrNull()?.localizedMessage,
      )
    }
  }

  fun revokeDeviceSession(activationId: String) {
    viewModelScope.launch {
      val res = repo.revokeDeviceSession(activationId)
      _uiState.value = _uiState.value.copy(
        statusMessage = if (res.isSuccess) "User/device session revoked." else null,
        errorMessage = res.exceptionOrNull()?.localizedMessage,
      )
    }
  }

  fun acknowledgeSecurityEvent(eventId: String) {
    viewModelScope.launch {
      repo.acknowledgeSecurityEvent(eventId)
    }
  }

  fun logTransaction(
    itemId: Long,
    itemName: String,
    itemType: String,
    priceText: String,
    status: String,
    externalUrl: String = "",
  ) {
    viewModelScope.launch {
      repo.recordTransactionLog(
        itemId = itemId,
        itemName = itemName,
        itemType = itemType,
        priceText = priceText,
        status = status,
        externalUrl = externalUrl,
        config = _uiState.value.config,
      )
    }
  }

  fun logSignOut() {
    viewModelScope.launch {
      repo.recordAccessLog(
        action = "SIGN_OUT",
        details = "User signed out from ${posture.deviceModel}",
        posture = posture,
        config = _uiState.value.config,
      )
    }
  }

  fun saveAndActivateRobloxProfile(profile: SavedRobloxProfileDoc) {
    viewModelScope.launch {
      repo.saveAndActivateRobloxProfile(profile)
    }
  }

  fun removeSavedRobloxProfile(profileId: String) {
    viewModelScope.launch {
      repo.deleteSavedRobloxProfile(profileId)
    }
  }
}
