package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.firebase.CatalogAndInventoryUiState
import com.example.firebase.InventoryItemDoc
import com.example.firebase.SavedOutfitDoc
import com.example.model.AvatarLoadout
import com.example.model.CatalogCategoryFilter
import com.example.model.CatalogSortOption
import com.example.model.RobloxMarketplaceItem
import com.example.model.RobloxPerson
import com.example.ui.components.AnimatedRobloxAvatar
import com.example.ui.components.HamburgerMenuWithBadgeIcon
import com.example.ui.components.RobloxMediaImage
import com.example.ui.components.RobuxCoinIcon
import com.example.ui.components.ThreeJsAvatarController
import com.example.ui.components.ThreeJsAvatarViewport
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSheetBackground
import com.example.ui.theme.RobloxStageGray
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary
import kotlinx.coroutines.delay

private enum class MeSegment {
  MARKETPLACE,
  INVENTORY,
  EMOTES,
}

@Composable
fun MeAvatarScreen(
  robuxBalance: String,
  state: CatalogAndInventoryUiState,
  activeProfile: RobloxPerson? = null,
  onSearchQueryChanged: (String) -> Unit,
  onSelectCategory: (CatalogCategoryFilter) -> Unit,
  onSelectSort: (CatalogSortOption) -> Unit,
  onRetryCatalog: () -> Unit,
  onLoadNextPage: () -> Unit,
  onTogglePreviewItem: (RobloxMarketplaceItem) -> Unit,
  onOpenItemDetails: (RobloxMarketplaceItem) -> Unit,
  onCloseItemDetails: () -> Unit,
  onClaimFreeItem: (RobloxMarketplaceItem) -> Unit,
  onOpenExternalPurchase: (RobloxMarketplaceItem) -> Unit,
  onToggleEquipInventory: (InventoryItemDoc, Boolean) -> Unit,
  onSyncPublicProfile: () -> Unit,
  onPlayEmote: (String) -> Unit,
  onStopEmote: () -> Unit,
  onReplayEmote: () -> Unit,
  onSaveOutfit: (String) -> Unit,
  onApplyOutfit: (SavedOutfitDoc) -> Unit,
  onDeleteOutfit: (String) -> Unit,
  onClearStatusBanner: () -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenRobuxStore: () -> Unit,
  onOpenCreateMoment: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var segment by remember { mutableStateOf(MeSegment.MARKETPLACE) }
  var isStageExpanded by remember { mutableStateOf(false) }
  var showAddOutfitDialog by remember { mutableStateOf(false) }
  var newOutfitName by remember { mutableStateOf("") }
  var confirmExternalPurchaseItem by remember { mutableStateOf<RobloxMarketplaceItem?>(null) }

  val threeController = remember { ThreeJsAvatarController() }

  LaunchedEffect(state.statusBanner) {
    if (state.statusBanner != null) {
      delay(2800)
      onClearStatusBanner()
    }
  }

  val ownedByAssetId = remember(state.inventoryItems) {
    state.inventoryItems.associateBy { it.assetId }
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(RobloxBackground)
      .testTag("me_avatar_screen"),
  ) {
    val isWideSplit = maxWidth >= 720.dp
    val stageHeight by animateDpAsState(
      targetValue = if (isStageExpanded) 450.dp else 330.dp,
      label = "me_stage_height",
    )

    if (isWideSplit) {
      Row(modifier = Modifier.fillMaxSize()) {
        Avatar3DStageBox(
          loadout = state.avatarLoadout,
          previewItem = state.previewItem,
          activeEmoteKey = state.activeEmoteKey,
          isEmotePlaying = state.isEmotePlaying,
          controller = threeController,
          activeProfile = activeProfile,
          robuxBalance = robuxBalance,
          segment = segment,
          isStageExpanded = false,
          showExpandToggle = false,
          onSelectSegment = {
            segment = it
            if (it == MeSegment.EMOTES && state.selectedCategory != CatalogCategoryFilter.EMOTES) {
              onSelectCategory(CatalogCategoryFilter.EMOTES)
            }
          },
          onCyclePose = {
            val next = when (state.activeEmoteKey) {
              "idle" -> "vibing"
              "vibing" -> "wave"
              "wave" -> "dance"
              else -> "idle"
            }
            onPlayEmote(next)
          },
          onTogglePlayStop = {
            if (state.isEmotePlaying) onStopEmote() else onPlayEmote(state.activeEmoteKey)
          },
          onReplay = onReplayEmote,
          onToggleExpand = { },
          onOpenDrawer = onOpenDrawer,
          onOpenSearch = onOpenSearch,
          onOpenRobuxStore = onOpenRobuxStore,
          onOpenCreateMoment = onOpenCreateMoment,
          modifier = Modifier
            .weight(0.45f)
            .fillMaxHeight(),
        )

        Surface(
          color = RobloxBackground,
          modifier = Modifier
            .weight(0.55f)
            .fillMaxHeight()
            .statusBarsPadding(),
        ) {
          Column(modifier = Modifier.fillMaxSize()) {
            AvatarStudioSheetContent(
              segment = segment,
              state = state,
              ownedByAssetId = ownedByAssetId,
              activeProfileAvatarUrl = activeProfile?.fullAvatarUrl ?: activeProfile?.avatarUrl,
              onSearchQueryChanged = onSearchQueryChanged,
              onSelectCategory = onSelectCategory,
              onSelectSort = onSelectSort,
              onRetryCatalog = onRetryCatalog,
              onLoadNextPage = onLoadNextPage,
              onTogglePreviewItem = onTogglePreviewItem,
              onOpenItemDetails = onOpenItemDetails,
              onClaimFreeItem = onClaimFreeItem,
              onRequestExternalPurchase = { confirmExternalPurchaseItem = it },
              onToggleEquipInventory = onToggleEquipInventory,
              onSyncPublicProfile = onSyncPublicProfile,
              onPlayEmote = onPlayEmote,
              onStopEmote = onStopEmote,
              onReplayEmote = onReplayEmote,
              onAddOutfitClick = {
                newOutfitName = "Fit #${state.savedOutfits.size + 1}"
                showAddOutfitDialog = true
              },
              onApplyOutfit = onApplyOutfit,
              onDeleteOutfit = onDeleteOutfit,
            )
          }
        }
      }
    } else {
      Column(modifier = Modifier.fillMaxSize()) {
        Avatar3DStageBox(
          loadout = state.avatarLoadout,
          previewItem = state.previewItem,
          activeEmoteKey = state.activeEmoteKey,
          isEmotePlaying = state.isEmotePlaying,
          controller = threeController,
          activeProfile = activeProfile,
          robuxBalance = robuxBalance,
          segment = segment,
          isStageExpanded = isStageExpanded,
          showExpandToggle = true,
          onSelectSegment = {
            segment = it
            if (it == MeSegment.EMOTES && state.selectedCategory != CatalogCategoryFilter.EMOTES) {
              onSelectCategory(CatalogCategoryFilter.EMOTES)
            }
          },
          onCyclePose = {
            val next = when (state.activeEmoteKey) {
              "idle" -> "vibing"
              "vibing" -> "wave"
              "wave" -> "dance"
              else -> "idle"
            }
            onPlayEmote(next)
          },
          onTogglePlayStop = {
            if (state.isEmotePlaying) onStopEmote() else onPlayEmote(state.activeEmoteKey)
          },
          onReplay = onReplayEmote,
          onToggleExpand = { isStageExpanded = !isStageExpanded },
          onOpenDrawer = onOpenDrawer,
          onOpenSearch = onOpenSearch,
          onOpenRobuxStore = onOpenRobuxStore,
          onOpenCreateMoment = onOpenCreateMoment,
          modifier = Modifier
            .fillMaxWidth()
            .height(stageHeight),
        )

        Surface(
          shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
          color = RobloxBackground,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
              modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(RobloxSurfaceElevated),
            )
            AvatarStudioSheetContent(
              segment = segment,
              state = state,
              ownedByAssetId = ownedByAssetId,
              activeProfileAvatarUrl = activeProfile?.fullAvatarUrl ?: activeProfile?.avatarUrl,
              onSearchQueryChanged = onSearchQueryChanged,
              onSelectCategory = onSelectCategory,
              onSelectSort = onSelectSort,
              onRetryCatalog = onRetryCatalog,
              onLoadNextPage = onLoadNextPage,
              onTogglePreviewItem = onTogglePreviewItem,
              onOpenItemDetails = onOpenItemDetails,
              onClaimFreeItem = onClaimFreeItem,
              onRequestExternalPurchase = { confirmExternalPurchaseItem = it },
              onToggleEquipInventory = onToggleEquipInventory,
              onSyncPublicProfile = onSyncPublicProfile,
              onPlayEmote = onPlayEmote,
              onStopEmote = onStopEmote,
              onReplayEmote = onReplayEmote,
              onAddOutfitClick = {
                newOutfitName = "Fit #${state.savedOutfits.size + 1}"
                showAddOutfitDialog = true
              },
              onApplyOutfit = onApplyOutfit,
              onDeleteOutfit = onDeleteOutfit,
            )
          }
        }
      }
    }

    AnimatedVisibility(
      visible = state.statusBanner != null,
      modifier = Modifier
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .padding(top = 64.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFF1F2B1F),
        border = BorderStroke(1.dp, Color(0xFF4BE885)),
        modifier = Modifier.clickable(onClick = onClearStatusBanner),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = Color(0xFF4BE885),
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = state.statusBanner.orEmpty(),
            color = Color.White,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
          )
        }
      }
    }

    CatalogItemDetailSheet(
      item = state.detailItem,
      isLoadingDetail = state.isLoadingDetail,
      ownedDoc = state.detailItem?.let { ownedByAssetId[it.id] },
      isPreviewing = state.detailItem != null && state.previewItem?.id == state.detailItem.id,
      onTogglePreviewOn3d = onTogglePreviewItem,
      onToggleEquipOwned = { doc -> onToggleEquipInventory(doc, !doc.equipped) },
      onClaimFreeItem = onClaimFreeItem,
      onRequestOpenRoblox = { item -> confirmExternalPurchaseItem = item },
      onDismiss = onCloseItemDetails,
    )

    ExternalPurchaseConfirmDialog(
      item = confirmExternalPurchaseItem,
      onConfirmOpenRoblox = { item ->
        confirmExternalPurchaseItem = null
        onOpenExternalPurchase(item)
      },
      onDismiss = { confirmExternalPurchaseItem = null },
    )

    if (showAddOutfitDialog) {
      SaveOutfitDialog(
        value = newOutfitName,
        onValueChange = { newOutfitName = it },
        onCancel = { showAddOutfitDialog = false },
        onSave = {
          onSaveOutfit(newOutfitName)
          showAddOutfitDialog = false
        },
      )
    }
  }
}

@Composable
private fun Avatar3DStageBox(
  loadout: AvatarLoadout,
  previewItem: RobloxMarketplaceItem?,
  activeEmoteKey: String,
  isEmotePlaying: Boolean,
  controller: ThreeJsAvatarController,
  activeProfile: RobloxPerson?,
  robuxBalance: String,
  segment: MeSegment,
  isStageExpanded: Boolean,
  showExpandToggle: Boolean,
  onSelectSegment: (MeSegment) -> Unit,
  onCyclePose: () -> Unit,
  onTogglePlayStop: () -> Unit,
  onReplay: () -> Unit,
  onToggleExpand: () -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenRobuxStore: () -> Unit,
  onOpenCreateMoment: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier) {
    val stageGray = RobloxStageGray
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFF3E414C), stageGray, Color(0xFF23252C)),
        ),
      )
      drawRect(
        color = Color(0xFF4B4E59),
        topLeft = Offset(0f, size.height * 0.14f),
        size = Size(size.width * 0.24f, size.height * 0.72f),
      )
      drawRect(
        color = Color(0xFF525561),
        topLeft = Offset(size.width * 0.65f, size.height * 0.10f),
        size = Size(size.width * 0.28f, size.height * 0.65f),
      )
    }

    // Real Interactive Three.js 3D Avatar Viewport (Drag to orbit, Pinch to zoom)
    ThreeJsAvatarViewport(
      loadout = loadout,
      previewItem = previewItem,
      isEmotePlaying = isEmotePlaying,
      controller = controller,
      modifier = Modifier
        .fillMaxSize()
        .padding(top = 56.dp, bottom = 12.dp),
    )

    // Top overlay bar: Drawer, Segmented Nav (Marketplace | Inventory | Emotes), Search
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(start = 8.dp, end = 10.dp, top = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onOpenDrawer,
        modifier = Modifier.testTag("me_menu_button"),
      ) {
        HamburgerMenuWithBadgeIcon()
      }

      Spacer(modifier = Modifier.weight(1f))

      Surface(
        shape = RoundedCornerShape(50),
        color = RobloxCardDark.copy(alpha = 0.90f),
        border = BorderStroke(0.8.dp, RobloxBorder.copy(alpha = 0.7f)),
      ) {
        Row(modifier = Modifier.padding(3.dp)) {
          SegmentButton(
            label = stringResource(R.string.seg_marketplace),
            selected = segment == MeSegment.MARKETPLACE,
            onClick = { onSelectSegment(MeSegment.MARKETPLACE) },
            tag = "seg_marketplace",
          )
          SegmentButton(
            label = stringResource(R.string.seg_inventory),
            selected = segment == MeSegment.INVENTORY,
            onClick = { onSelectSegment(MeSegment.INVENTORY) },
            tag = "seg_inventory",
          )
          SegmentButton(
            label = stringResource(R.string.seg_emotes),
            selected = segment == MeSegment.EMOTES,
            onClick = { onSelectSegment(MeSegment.EMOTES) },
            tag = "seg_emotes",
          )
        }
      }

      Spacer(modifier = Modifier.weight(1f))

      IconButton(
        onClick = onOpenSearch,
        modifier = Modifier.testTag("me_search_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Search,
          contentDescription = stringResource(R.string.cd_search),
          tint = RobloxTextPrimary,
          modifier = Modifier.size(24.dp),
        )
      }
    }

    // Left floating 3D camera & shortcut rail
    Surface(
      shape = RoundedCornerShape(50),
      color = RobloxCardDark.copy(alpha = 0.88f),
      modifier = Modifier
        .align(Alignment.TopStart)
        .statusBarsPadding()
        .padding(start = 12.dp, top = 62.dp),
    ) {
      Column(
        modifier = Modifier.padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        RobloxMediaImage(
          imageUrl = activeProfile?.avatarUrl,
          fallbackRes = R.drawable.avatar_king,
          contentDescription = stringResource(R.string.cd_avatar),
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable { controller.resetCamera() },
        )
        StageMiniButton(
          icon = Icons.Outlined.AccessibilityNew,
          contentDescription = stringResource(R.string.cd_pose_settings),
          tint = if (activeEmoteKey != "idle") RobloxAccentBlue else RobloxTextPrimary,
          onClick = onCyclePose,
          tag = "me_pose_toggle_button",
        )
        StageMiniButton(
          icon = Icons.Outlined.MovieCreation,
          contentDescription = stringResource(R.string.create_moment_title),
          tint = RobloxTextPrimary,
          onClick = onOpenCreateMoment,
          tag = "me_create_moment_shortcut",
        )
        StageMiniButton(
          icon = Icons.Filled.ZoomIn,
          contentDescription = stringResource(R.string.avatar_3d_zoom_in),
          tint = RobloxTextPrimary,
          onClick = { controller.zoomBy(0.84f) },
          tag = "me_3d_zoom_in",
        )
        StageMiniButton(
          icon = Icons.Filled.ZoomOut,
          contentDescription = stringResource(R.string.avatar_3d_zoom_out),
          tint = RobloxTextPrimary,
          onClick = { controller.zoomBy(1.18f) },
          tag = "me_3d_zoom_out",
        )
      }
    }

    // Right floating Robux pill
    Surface(
      shape = RoundedCornerShape(50),
      color = RobloxCardDark.copy(alpha = 0.88f),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .statusBarsPadding()
        .padding(end = 12.dp, top = 62.dp)
        .clip(RoundedCornerShape(50))
        .clickable(onClick = onOpenRobuxStore)
        .testTag("me_robux_pill"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        RobuxCoinIcon(sizeDp = 16.dp, tint = RobloxTextPrimary)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = robuxBalance,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
      }
    }

    // Bottom-left 3D Rotate / Reset / Emote Play-Stop pill
    Surface(
      shape = RoundedCornerShape(50),
      color = RobloxCardDark.copy(alpha = 0.88f),
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(start = 12.dp, bottom = 10.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StageMiniButton(
          icon = Icons.AutoMirrored.Filled.RotateLeft,
          contentDescription = "Rotate left",
          tint = RobloxTextPrimary,
          onClick = { controller.rotateBy(-45f) },
          tag = "me_3d_rotate_left",
        )
        StageMiniButton(
          icon = Icons.AutoMirrored.Filled.RotateRight,
          contentDescription = "Rotate right",
          tint = RobloxTextPrimary,
          onClick = { controller.rotateBy(45f) },
          tag = "me_3d_rotate_right",
        )
        StageMiniButton(
          icon = Icons.Filled.Refresh,
          contentDescription = stringResource(R.string.avatar_3d_reset_cam),
          tint = RobloxTextPrimary,
          onClick = { controller.resetCamera() },
          tag = "me_3d_reset_cam",
        )
        StageMiniButton(
          icon = if (isEmotePlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
          contentDescription = stringResource(if (isEmotePlaying) R.string.action_stop else R.string.action_play),
          tint = RobloxAccentBlue,
          onClick = onTogglePlayStop,
          tag = "me_3d_play_stop",
        )
      }
    }

    // Orbit hint badge or Expand button at bottom-right
    Row(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 12.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.45f),
      ) {
        Text(
          text = "3D · ${activeEmoteKey.replaceFirstChar { it.uppercase() }}",
          color = Color.White.copy(alpha = 0.88f),
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 11.sp,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
        )
      }

      if (showExpandToggle) {
        Surface(
          shape = CircleShape,
          color = RobloxCardDark.copy(alpha = 0.88f),
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggleExpand),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (isStageExpanded) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
              contentDescription = "Expand avatar preview",
              tint = RobloxTextPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StageMiniButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  tint: Color,
  onClick: () -> Unit,
  tag: String,
) {
  Box(
    modifier = Modifier
      .size(32.dp)
      .clip(CircleShape)
      .clickable(onClick = onClick)
      .testTag(tag),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
private fun SegmentButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = if (selected) RobloxSurfaceElevated else Color.Transparent,
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .clickable(onClick = onClick)
      .testTag(tag),
  ) {
    Text(
      text = label,
      color = if (selected) RobloxTextPrimary else RobloxTextSecondary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun ColumnScope.AvatarStudioSheetContent(
  segment: MeSegment,
  state: CatalogAndInventoryUiState,
  ownedByAssetId: Map<Long, InventoryItemDoc>,
  activeProfileAvatarUrl: String?,
  onSearchQueryChanged: (String) -> Unit,
  onSelectCategory: (CatalogCategoryFilter) -> Unit,
  onSelectSort: (CatalogSortOption) -> Unit,
  onRetryCatalog: () -> Unit,
  onLoadNextPage: () -> Unit,
  onTogglePreviewItem: (RobloxMarketplaceItem) -> Unit,
  onOpenItemDetails: (RobloxMarketplaceItem) -> Unit,
  onClaimFreeItem: (RobloxMarketplaceItem) -> Unit,
  onRequestExternalPurchase: (RobloxMarketplaceItem) -> Unit,
  onToggleEquipInventory: (InventoryItemDoc, Boolean) -> Unit,
  onSyncPublicProfile: () -> Unit,
  onPlayEmote: (String) -> Unit,
  onStopEmote: () -> Unit,
  onReplayEmote: () -> Unit,
  onAddOutfitClick: () -> Unit,
  onApplyOutfit: (SavedOutfitDoc) -> Unit,
  onDeleteOutfit: (String) -> Unit,
) {
  when (segment) {
    MeSegment.MARKETPLACE -> GlobalCatalogContent(
      state = state,
      ownedByAssetId = ownedByAssetId,
      onSearchQueryChanged = onSearchQueryChanged,
      onSelectCategory = onSelectCategory,
      onSelectSort = onSelectSort,
      onRetryCatalog = onRetryCatalog,
      onLoadNextPage = onLoadNextPage,
      onSelectItem = onTogglePreviewItem,
      onOpenDetails = onOpenItemDetails,
      onClaimFreeItem = onClaimFreeItem,
      onRequestExternalPurchase = onRequestExternalPurchase,
      onToggleEquipInventory = onToggleEquipInventory,
    )

    MeSegment.INVENTORY -> InventoryStudioContent(
      state = state,
      activeProfileAvatarUrl = activeProfileAvatarUrl,
      onToggleEquip = onToggleEquipInventory,
      onSyncPublicProfile = onSyncPublicProfile,
      onAddOutfitClick = onAddOutfitClick,
      onApplyOutfit = onApplyOutfit,
      onDeleteOutfit = onDeleteOutfit,
    )

    MeSegment.EMOTES -> EmoteShopAndControlsPanel(
      activeEmoteKey = state.activeEmoteKey,
      isEmotePlaying = state.isEmotePlaying,
      catalogEmotes = state.catalogItems.filter {
        it.categoryLabel.equals("Emotes", true) || it.categoryLabel.equals("Animations", true)
      },
      previewItem = state.previewItem,
      onPlayEmote = onPlayEmote,
      onStopEmote = onStopEmote,
      onReplayEmote = onReplayEmote,
      onSelectCatalogEmote = { item ->
        onTogglePreviewItem(item)
        val lower = item.name.lowercase()
        val emoteKey = when {
          lower.contains("dance") -> "dance"
          lower.contains("wave") -> "wave"
          lower.contains("run") -> "run"
          lower.contains("walk") -> "walk"
          lower.contains("jump") -> "jump"
          lower.contains("sit") -> "sit"
          else -> "vibing"
        }
        onPlayEmote(emoteKey)
      },
      onOpenEmoteDetails = onOpenItemDetails,
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun ColumnScope.GlobalCatalogContent(
  state: CatalogAndInventoryUiState,
  ownedByAssetId: Map<Long, InventoryItemDoc>,
  onSearchQueryChanged: (String) -> Unit,
  onSelectCategory: (CatalogCategoryFilter) -> Unit,
  onSelectSort: (CatalogSortOption) -> Unit,
  onRetryCatalog: () -> Unit,
  onLoadNextPage: () -> Unit,
  onSelectItem: (RobloxMarketplaceItem) -> Unit,
  onOpenDetails: (RobloxMarketplaceItem) -> Unit,
  onClaimFreeItem: (RobloxMarketplaceItem) -> Unit,
  onRequestExternalPurchase: (RobloxMarketplaceItem) -> Unit,
  onToggleEquipInventory: (InventoryItemDoc, Boolean) -> Unit,
) {
  var sortMenuOpen by remember { mutableStateOf(false) }

  // Search bar + Sort dropdown button
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = RobloxCardDark,
      border = BorderStroke(1.dp, RobloxBorder),
      modifier = Modifier
        .weight(1f)
        .height(40.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.Search,
          contentDescription = null,
          tint = RobloxTextSecondary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
          if (state.searchQuery.isEmpty()) {
            Text(
              text = stringResource(R.string.catalog_search_hint),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 13.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = state.searchQuery,
            onValueChange = onSearchQueryChanged,
            singleLine = true,
            textStyle = TextStyle(
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 13.5.sp,
            ),
            cursorBrush = SolidColor(RobloxAccentBlue),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("catalog_search_input"),
          )
        }
        if (state.searchQuery.isNotEmpty()) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Clear",
            tint = RobloxTextSecondary,
            modifier = Modifier
              .size(16.dp)
              .clickable { onSearchQueryChanged("") },
          )
        }
      }
    }

    Box {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = RobloxCardDark,
        border = BorderStroke(1.dp, RobloxBorder),
        modifier = Modifier
          .height(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { sortMenuOpen = true }
          .testTag("catalog_sort_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.SwapVert,
            contentDescription = stringResource(R.string.catalog_sort_label),
            tint = RobloxTextPrimary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = state.selectedSort.label.split(" ").first(),
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
          )
        }
      }

      DropdownMenu(
        expanded = sortMenuOpen,
        onDismissRequest = { sortMenuOpen = false },
        containerColor = RobloxSheetBackground,
      ) {
        CatalogSortOption.entries.forEach { option ->
          DropdownMenuItem(
            text = {
              Text(
                text = option.label,
                color = if (state.selectedSort == option) RobloxAccentBlue else RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = if (state.selectedSort == option) FontWeight.Bold else FontWeight.Normal,
              )
            },
            onClick = {
              sortMenuOpen = false
              onSelectSort(option)
            },
          )
        }
      }
    }
  }

  // Search Suggestions row when query is empty
  if (state.searchQuery.isBlank()) {
    LazyRow(
      contentPadding = PaddingValues(horizontal = 14.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      items(state.searchSuggestions, key = { it }) { suggestion ->
        Surface(
          shape = RoundedCornerShape(50),
          color = RobloxSurfaceElevated.copy(alpha = 0.7f),
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onSearchQueryChanged(suggestion) },
        ) {
          Text(
            text = suggestion,
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 11.5.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
  }

  // All 16 CatalogCategoryFilter chips
  LazyRow(
    contentPadding = PaddingValues(horizontal = 14.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items(CatalogCategoryFilter.entries, key = { it.name }) { cat ->
      val selected = state.selectedCategory == cat
      Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) RobloxAccentBlue else RobloxCardDark,
        border = BorderStroke(1.dp, if (selected) RobloxAccentBlue else RobloxBorder),
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .clickable { onSelectCategory(cat) }
          .testTag("catalog_cat_${cat.name.lowercase()}"),
      ) {
        Text(
          text = cat.label,
          color = if (selected) Color.White else RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          fontSize = 12.sp,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }
  }

  Spacer(modifier = Modifier.height(8.dp))
  HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)

  if (state.isLoadingCatalog) {
    LinearProgressIndicator(
      color = RobloxAccentBlue,
      trackColor = RobloxSurfaceElevated,
      modifier = Modifier
        .fillMaxWidth()
        .height(2.dp),
    )
  }

  Box(modifier = Modifier.weight(1f)) {
    if (state.catalogError != null && state.catalogItems.isEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = state.catalogError,
          color = RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
          fontSize = 13.5.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = RobloxAccentBlue,
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onRetryCatalog),
        ) {
          Text(
            text = stringResource(R.string.action_retry),
            color = Color.White,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
          )
        }
      }
    } else if (!state.isLoadingCatalog && state.catalogItems.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
          text = stringResource(R.string.search_no_results),
          color = RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
          fontSize = 14.sp,
        )
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 104.dp),
        contentPadding = PaddingValues(
          start = 14.dp,
          end = 14.dp,
          top = 12.dp,
          bottom = if (state.previewItem != null) 82.dp else 18.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
          .fillMaxSize()
          .testTag("global_catalog_grid"),
      ) {
        itemsIndexed(
          items = state.catalogItems,
          key = { _, item -> "${item.itemType}_${item.id}" },
        ) { index, item ->
          if (index >= state.catalogItems.lastIndex - 5 &&
            state.nextCursor != null &&
            !state.isLoadingMore
          ) {
            LaunchedEffect(state.nextCursor) {
              onLoadNextPage()
            }
          }

          val ownedDoc = ownedByAssetId[item.id]
          GlobalCatalogCard(
            item = item,
            isSelected = state.previewItem?.id == item.id,
            isOwned = ownedDoc != null,
            onClick = { onSelectItem(item) },
            onOpenDetails = { onOpenDetails(item) },
          )
        }

        if (state.isLoadingMore) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = RobloxAccentBlue, modifier = Modifier.size(24.dp))
            }
          }
        }
      }
    }

    val preview = state.previewItem
    if (preview != null) {
      val ownedDoc = ownedByAssetId[preview.id]
      Surface(
        color = RobloxCardDark.copy(alpha = 0.97f),
        border = BorderStroke(0.8.dp, RobloxBorder),
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = preview.name,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "By ${preview.creatorName} · #${preview.id}",
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 11.5.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RobloxSurfaceElevated,
            modifier = Modifier
              .height(38.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { onOpenDetails(preview) },
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 12.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.action_details),
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
              )
            }
          }
          Spacer(modifier = Modifier.width(6.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RobloxAccentBlue,
            modifier = Modifier
              .height(38.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable {
                when {
                  ownedDoc != null -> onToggleEquipInventory(ownedDoc, !ownedDoc.equipped)
                  preview.isFree -> onClaimFreeItem(preview)
                  else -> onRequestExternalPurchase(preview)
                }
              }
              .testTag("avatar_preview_cta_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              when {
                ownedDoc != null -> Text(
                  text = stringResource(if (ownedDoc.equipped) R.string.action_unequip else R.string.action_equip),
                  color = Color.White,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.5.sp,
                )

                preview.isFree -> Text(
                  text = stringResource(R.string.action_wear),
                  color = Color.White,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.5.sp,
                )

                else -> {
                  RobuxCoinIcon(sizeDp = 14.dp, tint = Color.White)
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = preview.priceText,
                    color = Color.White,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GlobalCatalogCard(
  item: RobloxMarketplaceItem,
  isSelected: Boolean,
  isOwned: Boolean,
  onClick: () -> Unit,
  onOpenDetails: () -> Unit,
) {
  Column(
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
      .testTag("mkt_item_${item.id}"),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .clip(RoundedCornerShape(10.dp))
        .background(RobloxCardDark)
        .then(
          if (isSelected) Modifier.border(2.dp, Color.White, RoundedCornerShape(10.dp)) else Modifier,
        ),
    ) {
      RobloxMediaImage(
        imageUrl = item.imageUrl,
        fallbackRes = item.localImageRes,
        contentDescription = item.name,
        contentScale = ContentScale.Crop,
        isItemPlaceholder = true,
        modifier = Modifier.fillMaxSize(),
      )
      if (isSelected) {
        Surface(
          shape = RoundedCornerShape(50),
          color = Color.Black.copy(alpha = 0.80f),
          modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onOpenDetails),
        ) {
          Text(
            text = stringResource(R.string.action_details),
            color = Color.White,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(5.dp))
    Text(
      text = item.name,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 12.5.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = item.creatorName,
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 11.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
      )
      if (item.creatorHasVerifiedBadge) {
        Spacer(modifier = Modifier.width(3.dp))
        Icon(
          imageVector = Icons.Filled.Verified,
          contentDescription = null,
          tint = RobloxAccentBlue,
          modifier = Modifier.size(12.dp),
        )
      }
    }
    when {
      isOwned -> Text(
        text = "Owned",
        color = Color(0xFF4BE885),
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
      )

      item.isFree -> Text(
        text = stringResource(R.string.price_free),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 11.5.sp,
      )

      item.priceRobux != null && item.priceRobux > 0 -> Row(verticalAlignment = Alignment.CenterVertically) {
        RobuxCoinIcon(sizeDp = 12.dp, tint = RobloxTextPrimary)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = item.priceText,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 11.5.sp,
        )
      }

      else -> Text(
        text = item.priceText,
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 11.5.sp,
      )
    }
  }
}

@Composable
private fun ColumnScope.InventoryStudioContent(
  state: CatalogAndInventoryUiState,
  activeProfileAvatarUrl: String?,
  onToggleEquip: (InventoryItemDoc, Boolean) -> Unit,
  onSyncPublicProfile: () -> Unit,
  onAddOutfitClick: () -> Unit,
  onApplyOutfit: (SavedOutfitDoc) -> Unit,
  onDeleteOutfit: (String) -> Unit,
) {
  var invQuery by remember { mutableStateOf("") }
  var invCategory by remember { mutableStateOf("All") }

  val categories = remember(state.inventoryItems) {
    listOf("All", "Equipped") + state.inventoryItems.map { it.category }.distinct()
  }

  val filteredInventory = remember(state.inventoryItems, invQuery, invCategory) {
    state.inventoryItems.filter { doc ->
      val matchesQuery = invQuery.isBlank() ||
        doc.name.contains(invQuery, ignoreCase = true) ||
        doc.creatorName.contains(invQuery, ignoreCase = true)
      val matchesCat = when (invCategory) {
        "All" -> true
        "Equipped" -> doc.equipped
        else -> doc.category.equals(invCategory, ignoreCase = true)
      }
      matchesQuery && matchesCat
    }
  }

  Column(
    modifier = Modifier
      .weight(1f)
      .padding(horizontal = 14.dp, vertical = 10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = RobloxCardDark,
        border = BorderStroke(1.dp, RobloxBorder),
        modifier = Modifier
          .weight(1f)
          .height(38.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = RobloxTextSecondary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (invQuery.isEmpty()) {
              Text(
                text = "Search your inventory…",
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 12.5.sp,
              )
            }
            BasicTextField(
              value = invQuery,
              onValueChange = { invQuery = it },
              singleLine = true,
              textStyle = TextStyle(
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 13.sp,
              ),
              cursorBrush = SolidColor(RobloxAccentBlue),
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = RobloxAccentBlue.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, RobloxAccentBlue),
        modifier = Modifier
          .height(38.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable(enabled = !state.isSyncingProfile, onClick = onSyncPublicProfile)
          .testTag("sync_public_worn_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (state.isSyncingProfile) {
            CircularProgressIndicator(color = RobloxAccentBlue, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
          } else {
            Icon(
              imageVector = Icons.Filled.Sync,
              contentDescription = null,
              tint = RobloxAccentBlue,
              modifier = Modifier.size(16.dp),
            )
          }
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "Sync Worn",
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Saved Outfits shelf
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = RobloxSurfaceElevated,
          modifier = Modifier
            .size(74.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onAddOutfitClick)
            .testTag("add_edit_outfit_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = stringResource(R.string.action_add_edit),
              tint = RobloxTextSecondary,
            )
          }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Save Fit",
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontSize = 11.5.sp,
        )
      }

      state.savedOutfits.forEach { outfit ->
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .width(74.dp)
            .clickable { onApplyOutfit(outfit) },
        ) {
          Box(modifier = Modifier.size(74.dp)) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = RobloxCardDark,
              border = BorderStroke(1.dp, RobloxBorder),
              modifier = Modifier.fillMaxSize(),
            ) {
              AnimatedRobloxAvatar(
                loadout = AvatarLoadout(
                  bodyStyle = outfit.bodyStyle,
                  animationKey = outfit.animationKey,
                  spawnEffectKey = outfit.spawnEffectKey,
                  wornItemIds = outfit.wornItemIds.toSet(),
                ),
                avatarImageUrl = outfit.previewAvatarUrl.ifBlank { activeProfileAvatarUrl },
                modifier = Modifier.fillMaxSize(),
              )
            }
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable { onDeleteOutfit(outfit.id) },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Delete outfit",
                tint = Color.White,
                modifier = Modifier.size(12.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = outfit.name,
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Inventory category filter pills
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      categories.forEach { cat ->
        val selected = invCategory == cat
        Surface(
          shape = RoundedCornerShape(50),
          color = if (selected) RobloxAccentBlue else RobloxCardDark,
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { invCategory = cat },
        ) {
          Text(
            text = cat,
            color = if (selected) Color.White else RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    if (filteredInventory.isEmpty()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.inventory_empty_hint),
          color = RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
          fontSize = 13.sp,
        )
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 104.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.weight(1f),
      ) {
        itemsIndexed(filteredInventory, key = { _, item -> item.id.ifBlank { item.assetId } }) { _, doc ->
          Column(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .clickable { onToggleEquip(doc, !doc.equipped) }
              .testTag("inv_item_${doc.assetId}"),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(RobloxCardDark)
                .then(
                  if (doc.equipped) Modifier.border(2.dp, RobloxAccentBlue, RoundedCornerShape(10.dp)) else Modifier,
                ),
            ) {
              RobloxMediaImage(
                imageUrl = doc.imageUrl.ifBlank { null },
                fallbackRes = R.drawable.mkt_starwisp,
                contentDescription = doc.name,
                contentScale = ContentScale.Crop,
                isItemPlaceholder = true,
                modifier = Modifier.fillMaxSize(),
              )
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (doc.equipped) RobloxAccentBlue else Color.Black.copy(alpha = 0.68f),
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .padding(5.dp),
              ) {
                Text(
                  text = if (doc.equipped) "Equipped" else "Equip",
                  color = Color.White,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = doc.name,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = doc.ownershipSource.replace("_", " "),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 10.5.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SaveOutfitDialog(
  value: String,
  onValueChange: (String) -> Unit,
  onCancel: () -> Unit,
  onSave: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.6f))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onCancel,
      ),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = RobloxSheetBackground,
      border = BorderStroke(1.dp, RobloxBorder),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 32.dp)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { },
        ),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "Save Current Outfit",
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = RobloxSurfaceElevated,
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            BasicTextField(
              value = value,
              onValueChange = onValueChange,
              singleLine = true,
              textStyle = TextStyle(
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 14.5.sp,
              ),
              cursorBrush = SolidColor(RobloxAccentBlue),
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RobloxSurfaceElevated,
            modifier = Modifier
              .weight(1f)
              .height(42.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onCancel),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = stringResource(R.string.action_cancel),
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RobloxAccentBlue,
            modifier = Modifier
              .weight(1f)
              .height(42.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onSave),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = "Save",
                color = Color.White,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
              )
            }
          }
        }
      }
    }
  }
}
