package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.AccessControlUiState
import com.example.firebase.AccessControlViewModel
import com.example.firebase.AuthGateViewModel
import com.example.firebase.GoogleAuthUiState
import com.example.firebase.SavedRobloxProfileDoc
import com.example.model.AppSettingsData
import com.example.model.AppSettingsRepository
import com.example.model.AvatarCatalogRepository
import com.example.model.AvatarLoadout
import com.example.model.DefaultRobloxCatalog
import com.example.model.RobloxExperience
import com.example.model.RobloxPerson
import com.example.ui.components.RobloxBottomNavigationBar
import com.example.ui.screens.AccessKeyGateScreen
import com.example.ui.screens.AddFriendsScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreateMomentOverlay
import com.example.ui.screens.GameDetailInfo
import com.example.ui.screens.GameDetailSheetOverlay
import com.example.ui.screens.GetRobloxPlusSheetOverlay
import com.example.ui.screens.HomeBottomTab
import com.example.ui.screens.HomeTopTab
import com.example.ui.screens.MeAvatarScreen
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.OwnerSecurityConsoleSheet
import com.example.ui.screens.PrivateGoogleSignInScreen
import com.example.ui.screens.RobloxDrawerOverlay
import com.example.ui.screens.RobloxHomeScreen
import com.example.ui.screens.RobloxSignInScreen
import com.example.ui.screens.RobloxStudioLoadingScreen
import com.example.ui.screens.RobuxStoreScreen
import com.example.ui.screens.SearchCategoryTab
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SendRobuxAmountSheetOverlay
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SwitchAccountsSheetOverlay
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class FullScreenOverlay {
  NONE,
  ROBUX_STORE,
  ADD_FRIENDS,
  SETTINGS,
  SEARCH,
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      val context = LocalContext.current
      val settingsRepo = remember { AppSettingsRepository(context) }
      val settings = settingsRepo.settings

      LaunchedEffect(settings.isDarkMode) {
        val barStyle = if (settings.isDarkMode) {
          SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
          SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(
          statusBarStyle = barStyle,
          navigationBarStyle = barStyle,
        )
      }

      val authVm: AuthGateViewModel = viewModel()
      val authState by authVm.authState.collectAsStateWithLifecycle()
      val authBusy by authVm.isBusy.collectAsStateWithLifecycle()
      val authError by authVm.authError.collectAsStateWithLifecycle()

      LaunchedEffect(Unit) {
        authVm.attemptAutoSignIn(context)
      }

      var bootFinished by remember { mutableStateOf(false) }
      var cloudState by remember { mutableStateOf<AccessControlUiState?>(null) }
      val signedInUser = (authState as? GoogleAuthUiState.SignedIn)?.user

      LaunchedEffect(signedInUser?.uid) {
        if (signedInUser == null) {
          cloudState = null
        }
      }

      // Strictly gate all Firebase Firestore listeners/queries behind a verified FirebaseAuth user.
      val accessVm: AccessControlViewModel? = if (signedInUser != null) {
        key(signedInUser.uid) {
          val appContext = context.applicationContext
          val vm: AccessControlViewModel = viewModel(
            key = "access_${signedInUser.uid}",
            factory = object : ViewModelProvider.Factory {
              @Suppress("UNCHECKED_CAST")
              override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AccessControlViewModel(signedInUser.uid, appContext) as T
              }
            },
          )
          val collected by vm.uiState.collectAsStateWithLifecycle()
          LaunchedEffect(collected) {
            cloudState = collected
          }
          vm
        }
      } else {
        null
      }

      val isBackendReady = when (authState) {
        GoogleAuthUiState.Loading -> false
        GoogleAuthUiState.SignedOut -> true
        is GoogleAuthUiState.SignedIn -> cloudState?.isInitialLoaded == true
      }

      val bootStatusHint = when (authState) {
        GoogleAuthUiState.Loading -> "Checking encrypted session…"
        GoogleAuthUiState.SignedOut -> "Authentication required — opening private sign-in…"
        is GoogleAuthUiState.SignedIn ->
          if (cloudState?.isInitialLoaded == true) "Workspace verified" else "Syncing access license & permissions…"
      }

      RobloxTheme(darkTheme = settings.isDarkMode) {
        if (!bootFinished || authState is GoogleAuthUiState.Loading) {
          RobloxStudioLoadingScreen(
            isBackendReady = isBackendReady,
            statusHint = bootStatusHint,
            onBootFinished = { bootFinished = true },
          )
        } else if (signedInUser == null || accessVm == null) {
          PrivateGoogleSignInScreen(
            isBusy = authBusy,
            errorMessage = authError,
            onSignInWithGoogle = { authVm.signInWithGoogle(context) },
          )
        } else {
          val accessState = cloudState ?: AccessControlUiState()
          if (!accessState.isInitialLoaded) {
            RobloxStudioLoadingScreen(
              isBackendReady = false,
              statusHint = "Loading encrypted workspace…",
              onBootFinished = { },
            )
          } else if (!accessState.isAccessUnlocked) {
            AccessKeyGateScreen(
              state = accessState,
              signedInEmail = signedInUser.email ?: signedInUser.displayName,
              onSubmitKey = { raw -> accessVm.submitAccessKey(raw) },
              onEnterKeyless = { accessVm.enterWithKeyless() },
              onSignOut = {
                accessVm.logSignOut()
                authVm.signOut(context)
              },
            )
          } else {
            var showRobloxSignIn by remember { mutableStateOf(false) }
            var showOwnerConsole by remember { mutableStateOf(false) }

            val activeSavedDoc = accessState.savedRobloxProfiles.firstOrNull { it.active }
              ?: accessState.savedRobloxProfiles.firstOrNull()

            val activeProfile = remember(activeSavedDoc) {
              activeSavedDoc?.let { doc ->
                RobloxPerson(
                  id = doc.robloxUserId,
                  displayName = doc.displayName.ifBlank { doc.username.removePrefix("@") },
                  username = if (doc.username.startsWith("@")) doc.username else "@${doc.username}",
                  isVerified = doc.verified,
                  avatarUrl = doc.avatarUrl.ifBlank { null },
                  fullAvatarUrl = doc.fullAvatarUrl.ifBlank { doc.avatarUrl.ifBlank { null } },
                )
              }
            }

            if (showRobloxSignIn || activeSavedDoc == null) {
              RobloxSignInScreen(
                canDismiss = activeSavedDoc != null,
                onSignedIn = { person ->
                  val doc = SavedRobloxProfileDoc(
                    id = "rbx_${person.id}",
                    robloxUserId = person.id,
                    username = person.username,
                    displayName = person.displayName,
                    avatarUrl = person.avatarUrl.orEmpty(),
                    fullAvatarUrl = person.fullAvatarUrl ?: person.avatarUrl.orEmpty(),
                    verified = person.isVerified,
                    active = true,
                  )
                  accessVm.saveAndActivateRobloxProfile(doc)
                  showRobloxSignIn = false
                },
                onDismiss = {
                  if (activeSavedDoc != null) {
                    showRobloxSignIn = false
                  }
                },
              )
            } else {
              RobloxApp(
                settings = settings,
                onSaveSettings = { settingsRepo.update(it) },
                activeProfile = activeProfile,
                savedProfiles = accessState.savedRobloxProfiles,
                isOwnerAdmin = accessState.isOwnerAdmin,
                onOpenOwnerConsole = {
                  if (accessState.isOwnerAdmin) showOwnerConsole = true
                },
                onSelectSavedProfile = { doc ->
                  accessVm.saveAndActivateRobloxProfile(doc.copy(active = true))
                },
                onRemoveSavedProfile = { doc ->
                  accessVm.removeSavedRobloxProfile(doc.id)
                },
                onRequestAddRobloxAccount = { showRobloxSignIn = true },
                onSignOutGoogle = {
                  accessVm.logSignOut()
                  authVm.signOut(context)
                },
                signedInUid = signedInUser.uid,
                configOwnerUid = accessState.config.ownerUid,
                configObserverUids = accessState.config.adminUids,
                onLogTransaction = { itemId, itemName, itemType, priceText, status, extUrl ->
                  accessVm.logTransaction(itemId, itemName, itemType, priceText, status, extUrl)
                },
              )
            }

            if (accessState.isOwnerAdmin) {
              OwnerSecurityConsoleSheet(
                visible = showOwnerConsole,
                state = accessState,
                cloudEmail = signedInUser.email ?: signedInUser.displayName,
                onUpdatePlatformConfig = { keyless, allowPublicReg, maintenance ->
                  accessVm.updatePlatformConfig(keyless, allowPublicReg, maintenance)
                },
                onCreateKey = { tier -> accessVm.createKey(tier) },
                onRegenerateKey = { oldKeyId, tier -> accessVm.regenerateKey(oldKeyId, tier) },
                onToggleKeyRevoked = { keyId, revoked -> accessVm.toggleKeyRevoked(keyId, revoked) },
                onRevokeDeviceSession = { activationId -> accessVm.revokeDeviceSession(activationId) },
                onAcknowledgeSecurityEvent = { eventId -> accessVm.acknowledgeSecurityEvent(eventId) },
                onDismissCreatedKeyNotice = { accessVm.dismissCreatedKeyNotice() },
                onSignOut = {
                  showOwnerConsole = false
                  accessVm.logSignOut()
                  authVm.signOut(context)
                },
                onDismiss = { showOwnerConsole = false },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun RobloxApp(
  settings: AppSettingsData,
  onSaveSettings: (AppSettingsData) -> Unit,
  activeProfile: RobloxPerson? = null,
  savedProfiles: List<SavedRobloxProfileDoc> = emptyList(),
  isOwnerAdmin: Boolean = false,
  onOpenOwnerConsole: () -> Unit = { },
  onSelectSavedProfile: (SavedRobloxProfileDoc) -> Unit = { },
  onRemoveSavedProfile: (SavedRobloxProfileDoc) -> Unit = { },
  onRequestAddRobloxAccount: () -> Unit = { },
  onSignOutGoogle: (() -> Unit)? = null,
  signedInUid: String = "",
  configOwnerUid: String = "",
  configObserverUids: List<String> = emptyList(),
  onLogTransaction: (Long, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
) {
  val context = LocalContext.current
  val appContext = context.applicationContext

  val catalogVm: com.example.firebase.CatalogAndInventoryViewModel = key(signedInUid) {
    viewModel(
      key = "catalog_${signedInUid}",
      factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return com.example.firebase.CatalogAndInventoryViewModel(signedInUid, appContext) as T
        }
      },
    )
  }
  val catalogState by catalogVm.uiState.collectAsStateWithLifecycle()

  val momentsVm: com.example.firebase.MomentsViewModel = key(signedInUid) {
    viewModel(
      key = "moments_${signedInUid}",
      factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return com.example.firebase.MomentsViewModel(signedInUid, appContext) as T
        }
      },
    )
  }
  val momentsState by momentsVm.uiState.collectAsStateWithLifecycle()

  var isDrawerOpen by remember { mutableStateOf(false) }
  var isSwitchAccountsOpen by remember { mutableStateOf(false) }
  var activeOverlay by remember { mutableStateOf(FullScreenOverlay.NONE) }
  var searchInitialTab by remember { mutableStateOf(SearchCategoryTab.TOP) }
  var selectedGameDetail by remember { mutableStateOf<GameDetailInfo?>(null) }
  var selectedTopTab by remember { mutableStateOf(HomeTopTab.FOR_YOU) }
  var selectedBottomTab by remember { mutableStateOf(HomeBottomTab.HOME) }
  var recentlyVisited by remember { mutableStateOf(listOf(DefaultRobloxCatalog.bloxFruits)) }

  // Never pre-populate or fetch the signed-in Roblox target account's friends list
  val addedFriendsMap = remember { mutableStateMapOf<Long, RobloxPerson>() }
  var isTransitionLoading by remember { mutableStateOf(false) }
  var transitionJob by remember { mutableStateOf<Job?>(null) }
  var showHomeGetPlusSheet by remember { mutableStateOf(false) }
  var homeSendRobuxTarget by remember { mutableStateOf<RobloxPerson?>(null) }
  var showCreateMoment by remember { mutableStateOf(false) }
  var selectedSpawnEffectId by remember { mutableStateOf("phoenix") }

  val coroutineScope = rememberCoroutineScope()

  val launchTimedAction: (Long, () -> Unit) -> Unit = { durationMs, action ->
    transitionJob?.cancel()
    transitionJob = coroutineScope.launch {
      isTransitionLoading = true
      delay(durationMs)
      isTransitionLoading = false
      action()
    }
  }

  val openRobuxStoreTimed: () -> Unit = {
    launchTimedAction(1000L) {
      activeOverlay = FullScreenOverlay.ROBUX_STORE
    }
  }

  val openSearchTimed: (SearchCategoryTab) -> Unit = { tab ->
    launchTimedAction(900L) {
      searchInitialTab = tab
      activeOverlay = FullScreenOverlay.SEARCH
    }
  }

  val handleRequestSendRobux: (RobloxPerson) -> Unit = { person ->
    isDrawerOpen = false
    isSwitchAccountsOpen = false
    selectedGameDetail = null
    activeOverlay = FullScreenOverlay.NONE
    selectedBottomTab = HomeBottomTab.HOME
    launchTimedAction(900L) {
      if (settings.showRobloxPlusBadge) {
        homeSendRobuxTarget = person
      } else {
        showHomeGetPlusSheet = true
      }
    }
  }

  val toggleFriend: (RobloxPerson) -> Unit = { person ->
    if (addedFriendsMap.containsKey(person.id)) {
      addedFriendsMap.remove(person.id)
    } else {
      addedFriendsMap[person.id] = person
    }
  }

  val openGame: (RobloxExperience) -> Unit = { exp ->
    recentlyVisited = (listOf(exp) + recentlyVisited).distinctBy { it.title }.take(10)
    selectedGameDetail = exp.toGameDetailInfo()
  }

  BackHandler(
    enabled = isTransitionLoading ||
      showCreateMoment ||
      homeSendRobuxTarget != null ||
      showHomeGetPlusSheet ||
      selectedGameDetail != null ||
      isSwitchAccountsOpen ||
      isDrawerOpen ||
      activeOverlay != FullScreenOverlay.NONE ||
      selectedBottomTab != HomeBottomTab.HOME,
  ) {
    when {
      isTransitionLoading -> Unit
      showCreateMoment -> showCreateMoment = false
      homeSendRobuxTarget != null -> homeSendRobuxTarget = null
      showHomeGetPlusSheet -> showHomeGetPlusSheet = false
      selectedGameDetail != null -> selectedGameDetail = null
      isSwitchAccountsOpen -> isSwitchAccountsOpen = false
      isDrawerOpen -> isDrawerOpen = false
      activeOverlay != FullScreenOverlay.NONE -> activeOverlay = FullScreenOverlay.NONE
      selectedBottomTab != HomeBottomTab.HOME -> selectedBottomTab = HomeBottomTab.HOME
    }
  }

  androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 720.dp

    val mainTabContent: @Composable (Modifier) -> Unit = { contentMod ->
      Box(modifier = contentMod) {
        when (selectedBottomTab) {
          HomeBottomTab.HOME -> RobloxHomeScreen(
            selectedTopTab = selectedTopTab,
            recentlyVisited = recentlyVisited,
            hasPlusBadge = settings.showRobloxPlusBadge,
            selectedSpawnEffectId = selectedSpawnEffectId,
            onSelectSpawnEffect = { effectId ->
              selectedSpawnEffectId = effectId
              catalogVm.updateSpawnEffect(effectId)
            },
            onOpenDrawer = { isDrawerOpen = true },
            onOpenSearch = { openSearchTimed(SearchCategoryTab.TOP) },
            onOpenRobuxStore = openRobuxStoreTimed,
            onOpenAddFriends = { activeOverlay = FullScreenOverlay.ADD_FRIENDS },
            onOpenSubscribePlus = openRobuxStoreTimed,
            onSelectTopTab = { selectedTopTab = it },
            onGameClick = openGame,
          )

          HomeBottomTab.MOMENTS -> MomentsScreen(
            state = momentsState,
            activeProfile = activeProfile,
            onSelectFilter = { momentsVm.setFilter(it) },
            onRefreshFeed = { momentsVm.refreshFeed() },
            onLoadMore = { momentsVm.loadMore() },
            onToggleReaction = { moment, emoji -> momentsVm.toggleReaction(moment, emoji) },
            onRecordViewOnce = { momentsVm.recordViewOnce(it) },
            onToggleFollow = { momentsVm.toggleFollowCreator(it) },
            onOpenComments = { momentsVm.openComments(it) },
            onCloseComments = { momentsVm.closeComments() },
            onPostComment = { momentId, text ->
              momentsVm.postComment(
                momentId = momentId,
                authorName = activeProfile?.displayName ?: "Player",
                authorAvatarUrl = activeProfile?.avatarUrl.orEmpty(),
                text = text,
              )
            },
            onShareMoment = { momentsVm.incrementShare(it) },
            onReportMoment = { moment, reason ->
              momentsVm.reportMoment(moment.id, reason, configOwnerUid, configObserverUids)
            },
            onClearStatusBanner = { momentsVm.clearStatusBanner() },
            onOpenDrawer = { isDrawerOpen = true },
            onOpenCreateMoment = { showCreateMoment = true },
            onOpenMeProfile = { selectedBottomTab = HomeBottomTab.ME },
          )

          HomeBottomTab.CHAT -> ChatScreen(
            onOpenDrawer = { isDrawerOpen = true },
            onOpenSearch = { openSearchTimed(SearchCategoryTab.PEOPLE) },
            onOpenAddFriends = { activeOverlay = FullScreenOverlay.ADD_FRIENDS },
          )

          HomeBottomTab.ME -> MeAvatarScreen(
            robuxBalance = settings.navbarRobuxDisplay,
            state = catalogState,
            activeProfile = activeProfile,
            onSearchQueryChanged = { catalogVm.onSearchQueryChanged(it) },
            onSelectCategory = { catalogVm.selectCategory(it) },
            onSelectSort = { catalogVm.selectSort(it) },
            onRetryCatalog = { catalogVm.retryCatalog() },
            onLoadNextPage = { catalogVm.loadNextCatalogPage() },
            onTogglePreviewItem = { catalogVm.togglePreviewItem(it) },
            onOpenItemDetails = { catalogVm.openItemDetails(it) },
            onCloseItemDetails = { catalogVm.closeItemDetails() },
            onClaimFreeItem = { item -> catalogVm.claimFreeCatalogItem(item, onLogTransaction) },
            onOpenExternalPurchase = { item ->
              catalogVm.openExternalRobloxCheckout(context, item, onLogTransaction)
            },
            onToggleEquipInventory = { doc, equipped ->
              catalogVm.setInventoryEquipped(doc, equipped)
            },
            onSyncPublicProfile = { catalogVm.syncPublicProfileInventory(activeProfile?.id) },
            onPlayEmote = { catalogVm.playEmote(it) },
            onStopEmote = { catalogVm.stopEmote() },
            onReplayEmote = { catalogVm.replayEmote() },
            onSaveOutfit = { name -> catalogVm.saveCurrentOutfit(name, activeProfile?.avatarUrl) },
            onApplyOutfit = { catalogVm.applySavedOutfit(it) },
            onDeleteOutfit = { catalogVm.deleteSavedOutfit(it) },
            onClearStatusBanner = { catalogVm.clearStatusBanner() },
            onOpenDrawer = { isDrawerOpen = true },
            onOpenSearch = { openSearchTimed(SearchCategoryTab.MARKETPLACE) },
            onOpenRobuxStore = openRobuxStoreTimed,
            onOpenCreateMoment = { showCreateMoment = true },
          )
        }
      }
    }

    if (useNavigationRail) {
      androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxSize()) {
        com.example.ui.components.RobloxNavigationRail(
          selectedTab = selectedBottomTab,
          onSelectTab = { selectedBottomTab = it },
          activeAvatarUrl = activeProfile?.avatarUrl,
        )
        mainTabContent(Modifier.weight(1f))
      }
    } else {
      Column(modifier = Modifier.fillMaxSize()) {
        mainTabContent(Modifier.weight(1f))
        RobloxBottomNavigationBar(
          selectedTab = selectedBottomTab,
          onSelectTab = { selectedBottomTab = it },
          activeAvatarUrl = activeProfile?.avatarUrl,
        )
      }
    }

    when (activeOverlay) {
      FullScreenOverlay.ROBUX_STORE -> RobuxStoreScreen(
        settings = settings,
        friendsList = addedFriendsMap.values.toList(),
        onRunTimedLoading = launchTimedAction,
        onRequestSendRobux = handleRequestSendRobux,
        onPurchaseGranted = { robuxAward, grantsPlus ->
          var updated = settings
          if (robuxAward > 0L) {
            updated = updated.addRobux(robuxAward)
          }
          if (grantsPlus) {
            updated = updated.copy(showRobloxPlusBadge = true)
          }
          onSaveSettings(updated)
        },
        onClose = { activeOverlay = FullScreenOverlay.NONE },
      )

      FullScreenOverlay.ADD_FRIENDS -> AddFriendsScreen(
        friendsList = addedFriendsMap.values.toList(),
        addedFriendIds = addedFriendsMap.keys,
        onToggleFriend = toggleFriend,
        onBack = { activeOverlay = FullScreenOverlay.NONE },
      )

      FullScreenOverlay.SETTINGS -> SettingsScreen(
        currentSettings = settings,
        onSave = { updated ->
          onSaveSettings(updated)
          activeOverlay = FullScreenOverlay.NONE
        },
        onCancel = { activeOverlay = FullScreenOverlay.NONE },
        onSignOutGoogle = onSignOutGoogle,
      )

      FullScreenOverlay.SEARCH -> SearchScreen(
        settings = settings,
        initialTab = searchInitialTab,
        recentlyVisited = recentlyVisited,
        addedFriendIds = addedFriendsMap.keys,
        onToggleAddFriend = toggleFriend,
        onRequestSendRobux = handleRequestSendRobux,
        onGameClick = openGame,
        onCancel = { activeOverlay = FullScreenOverlay.NONE },
      )

      FullScreenOverlay.NONE -> Unit
    }

    CreateMomentOverlay(
      visible = showCreateMoment,
      isPublishing = momentsState.isPublishing,
      onPublishMoment = { title, caption, videoUrl, thumbUrl, sourceType, durationMs ->
        val cleanName = activeProfile?.displayName ?: "Player"
        val cleanHandle = activeProfile?.username?.let {
          if (it.startsWith("@")) it else "@$it"
        } ?: "@player"
        momentsVm.publishMoment(
          authorName = cleanName,
          authorHandle = cleanHandle,
          authorAvatarUrl = activeProfile?.avatarUrl.orEmpty(),
          title = title,
          caption = caption,
          videoUrl = videoUrl,
          thumbnailUrl = thumbUrl,
          sourceType = sourceType,
          durationMs = durationMs,
          onSuccess = {
            showCreateMoment = false
            selectedBottomTab = HomeBottomTab.MOMENTS
          },
        )
      },
      onClose = { showCreateMoment = false },
    )

    RobloxDrawerOverlay(
      visible = isDrawerOpen,
      settings = settings,
      activeProfile = activeProfile,
      isOwnerAdmin = isOwnerAdmin,
      onOpenOwnerConsole = {
        isDrawerOpen = false
        onOpenOwnerConsole()
      },
      onDismiss = { isDrawerOpen = false },
      onOpenRobuxStore = {
        isDrawerOpen = false
        openRobuxStoreTimed()
      },
      onOpenAddFriends = {
        isDrawerOpen = false
        activeOverlay = FullScreenOverlay.ADD_FRIENDS
      },
      onOpenSettings = {
        isDrawerOpen = false
        activeOverlay = FullScreenOverlay.SETTINGS
      },
      onOpenSwitchAccounts = {
        isSwitchAccountsOpen = true
      },
    )

    SwitchAccountsSheetOverlay(
      visible = isSwitchAccountsOpen,
      settings = settings,
      savedProfiles = savedProfiles,
      activeRobloxUserId = activeProfile?.id,
      onSelectProfile = { doc ->
        onSelectSavedProfile(doc)
        isSwitchAccountsOpen = false
      },
      onRemoveProfile = { doc ->
        onRemoveSavedProfile(doc)
      },
      onAddAccount = {
        isSwitchAccountsOpen = false
        isDrawerOpen = false
        onRequestAddRobloxAccount()
      },
      onDismiss = { isSwitchAccountsOpen = false },
    )

    GameDetailSheetOverlay(
      game = selectedGameDetail,
      onDismiss = { selectedGameDetail = null },
    )

    GetRobloxPlusSheetOverlay(
      visible = showHomeGetPlusSheet,
      settings = settings,
      onDismiss = { showHomeGetPlusSheet = false },
    )

    SendRobuxAmountSheetOverlay(
      person = homeSendRobuxTarget,
      settings = settings,
      onDeductRobux = { amount -> onSaveSettings(settings.deductRobux(amount)) },
      onCompleteToHome = {
        homeSendRobuxTarget = null
        activeOverlay = FullScreenOverlay.NONE
        selectedBottomTab = HomeBottomTab.HOME
      },
      onDismiss = { homeSendRobuxTarget = null },
    )

    if (isTransitionLoading) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.45f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { },
          )
          .testTag("transition_loading_overlay"),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = RobloxCardDark.copy(alpha = 0.94f),
          modifier = Modifier.size(72.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
              color = RobloxTextPrimary,
              strokeWidth = 3.dp,
              modifier = Modifier.size(34.dp),
            )
          }
        }
      }
    }
  }
}
