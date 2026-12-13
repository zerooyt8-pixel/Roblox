package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.firebase.CORE_EMOTE_PRESETS
import com.example.firebase.EmotePreset
import com.example.firebase.InventoryItemDoc
import com.example.model.RobloxMarketplaceItem
import com.example.ui.components.RobloxMediaImage
import com.example.ui.components.RobuxCoinIcon
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSheetBackground
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

@Composable
fun CatalogItemDetailSheet(
  item: RobloxMarketplaceItem?,
  isLoadingDetail: Boolean,
  ownedDoc: InventoryItemDoc?,
  isPreviewing: Boolean,
  onTogglePreviewOn3d: (RobloxMarketplaceItem) -> Unit,
  onToggleEquipOwned: (InventoryItemDoc) -> Unit,
  onClaimFreeItem: (RobloxMarketplaceItem) -> Unit,
  onRequestOpenRoblox: (RobloxMarketplaceItem) -> Unit,
  onDismiss: () -> Unit,
) {
  if (item == null) return
  val isOwned = ownedDoc != null
  val isEquipped = ownedDoc?.equipped == true

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.56f))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onDismiss,
      )
      .testTag("catalog_item_detail_sheet"),
  ) {
    Surface(
      shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
      color = RobloxSheetBackground,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { },
        ),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 18.dp),
      ) {
        if (isLoadingDetail) {
          LinearProgressIndicator(
            color = RobloxAccentBlue,
            trackColor = RobloxSurfaceElevated,
            modifier = Modifier
              .fillMaxWidth()
              .height(2.dp)
              .padding(bottom = 10.dp),
          )
        }

        Row(verticalAlignment = Alignment.Top) {
          RobloxMediaImage(
            imageUrl = item.imageUrl,
            fallbackRes = item.localImageRes,
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            isItemPlaceholder = true,
            modifier = Modifier
              .size(84.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(RobloxSurfaceElevated),
          )
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = item.name,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "By ${item.creatorName}",
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              if (item.creatorHasVerifiedBadge) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = Icons.Filled.Verified,
                  contentDescription = "Verified creator",
                  tint = RobloxAccentBlue,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              MetaBadge(text = "#${item.id}")
              MetaBadge(text = item.categoryLabel)
              MetaBadge(
                text = when {
                  isOwned -> "Owned (${ownedDoc?.ownershipSource ?: "INV"})"
                  item.isLimited -> "Limited"
                  item.isForSale -> "For Sale"
                  else -> "Offsale"
                },
                accentColor = if (isOwned) Color(0xFF4BE885) else if (item.isLimited) Color(0xFFF59E0B) else null,
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.cd_close),
              tint = RobloxTextPrimary,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (!item.isFree && item.priceRobux != null && item.priceRobux > 0) {
              RobuxCoinIcon(sizeDp = 18.dp, tint = RobloxTextPrimary)
              Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
              text = item.priceText,
              color = if (item.isFree) Color(0xFF4BE885) else RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
            )
          }

          OutlinedButton(
            onClick = { onTogglePreviewOn3d(item) },
            border = BorderStroke(1.dp, if (isPreviewing) RobloxAccentBlue else RobloxBorder),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = if (isPreviewing) "Previewing on 3D" else "Preview on 3D",
              color = if (isPreviewing) RobloxAccentBlue else RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            )
          }
        }

        if (item.description.isNotBlank()) {
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = item.description,
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        when {
          isOwned && ownedDoc != null -> {
            Button(
              onClick = {
                onToggleEquipOwned(ownedDoc)
                onDismiss()
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isEquipped) RobloxSurfaceElevated else RobloxAccentBlue,
              ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_equip_button"),
            ) {
              Icon(
                imageVector = if (isEquipped) Icons.Filled.Close else Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(if (isEquipped) R.string.action_unequip else R.string.action_equip),
                color = Color.White,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              )
            }
          }

          item.isFree -> {
            Button(
              onClick = { onClaimFreeItem(item) },
              colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_claim_free_button"),
            ) {
              Text(
                text = stringResource(R.string.action_claim_free),
                color = Color.White,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              )
            }
          }

          else -> {
            Button(
              onClick = { onRequestOpenRoblox(item) },
              colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("detail_open_roblox_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (item.isForSale) {
                  "Buy on Roblox.com (${item.priceText})"
                } else {
                  "View on Roblox.com"
                },
                color = Color.White,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun ExternalPurchaseConfirmDialog(
  item: RobloxMarketplaceItem?,
  onConfirmOpenRoblox: (RobloxMarketplaceItem) -> Unit,
  onDismiss: () -> Unit,
) {
  if (item == null) return
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = RobloxSheetBackground,
    title = {
      Text(
        text = stringResource(R.string.catalog_buy_roblox_title),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.catalog_buy_roblox_body, item.name),
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
      )
    },
    confirmButton = {
      Button(
        onClick = { onConfirmOpenRoblox(item) },
        colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
        modifier = Modifier.testTag("confirm_open_roblox_button"),
      ) {
        Text(
          text = stringResource(R.string.catalog_open_roblox),
          color = Color.White,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
        )
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(
          text = stringResource(R.string.action_cancel),
          color = RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
        )
      }
    },
  )
}

@Composable
fun EmoteShopAndControlsPanel(
  activeEmoteKey: String,
  isEmotePlaying: Boolean,
  catalogEmotes: List<RobloxMarketplaceItem>,
  previewItem: RobloxMarketplaceItem?,
  onPlayEmote: (String) -> Unit,
  onStopEmote: () -> Unit,
  onReplayEmote: () -> Unit,
  onSelectCatalogEmote: (RobloxMarketplaceItem) -> Unit,
  onOpenEmoteDetails: (RobloxMarketplaceItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
  ) {
    // Active Playback Bar
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = RobloxCardDark,
      border = BorderStroke(1.dp, RobloxBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "3D Animation Engine",
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 11.5.sp,
          )
          Text(
            text = "${activeEmoteKey.replaceFirstChar { it.uppercase() }} · ${if (isEmotePlaying) "Playing" else "Paused"}",
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
          )
        }
        IconButton(
          onClick = { if (isEmotePlaying) onStopEmote() else onPlayEmote(activeEmoteKey) },
          modifier = Modifier.testTag("emote_play_stop_button"),
        ) {
          Icon(
            imageVector = if (isEmotePlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
            contentDescription = stringResource(if (isEmotePlaying) R.string.action_stop else R.string.action_play),
            tint = RobloxAccentBlue,
          )
        }
        IconButton(
          onClick = onReplayEmote,
          modifier = Modifier.testTag("emote_replay_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Replay,
            contentDescription = stringResource(R.string.action_replay),
            tint = RobloxTextPrimary,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))
    Text(
      text = "Core Studio Animations & Emotes",
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 16.sp,
    )
    Spacer(modifier = Modifier.height(10.dp))

    CORE_EMOTE_PRESETS.chunked(2).forEach { pair ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        pair.forEach { preset ->
          EmotePresetCard(
            preset = preset,
            selected = activeEmoteKey == preset.key && isEmotePlaying,
            onClick = { onPlayEmote(preset.key) },
            modifier = Modifier.weight(1f),
          )
        }
        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
      }
    }

    Spacer(modifier = Modifier.height(14.dp))
    HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)
    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Roblox Marketplace Emotes",
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 16.sp,
    )
    Spacer(modifier = Modifier.height(10.dp))

    if (catalogEmotes.isEmpty()) {
      Text(
        text = "Switch Marketplace category to Emotes or Animations to load live Roblox emote packs.",
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 13.sp,
      )
    } else {
      catalogEmotes.chunked(3).forEach { row ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          row.forEach { item ->
            val selected = previewItem?.id == item.id
            Column(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onSelectCatalogEmote(item) },
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .aspectRatio(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(RobloxCardDark),
              ) {
                RobloxMediaImage(
                  imageUrl = item.imageUrl,
                  fallbackRes = item.localImageRes,
                  contentDescription = item.name,
                  contentScale = ContentScale.Crop,
                  isItemPlaceholder = true,
                  modifier = Modifier.fillMaxSize(),
                )
                if (selected) {
                  Surface(
                    shape = CircleShape,
                    color = RobloxAccentBlue,
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(6.dp)
                      .clickable { onOpenEmoteDetails(item) },
                  ) {
                    Text(
                      text = "Info",
                      color = Color.White,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 10.sp,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = item.name,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = item.priceText,
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 11.5.sp,
              )
            }
          }
          repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
      }
    }
  }
}

@Composable
private fun EmotePresetCard(
  preset: EmotePreset,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (selected) RobloxAccentBlue.copy(alpha = 0.2f) else RobloxCardDark,
    border = BorderStroke(1.dp, if (selected) RobloxAccentBlue else RobloxBorder),
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .testTag("emote_preset_${preset.key}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(30.dp)
          .clip(CircleShape)
          .background(if (selected) RobloxAccentBlue else RobloxSurfaceElevated),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = preset.label,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 13.5.sp,
          maxLines = 1,
        )
        Text(
          text = preset.subtitle,
          color = RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
          fontSize = 11.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun MetaBadge(
  text: String,
  accentColor: Color? = null,
) {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = (accentColor ?: RobloxSurfaceElevated).copy(alpha = if (accentColor != null) 0.18f else 1f),
    border = accentColor?.let { BorderStroke(0.8.dp, it.copy(alpha = 0.7f)) },
  ) {
    Text(
      text = text,
      color = accentColor ?: RobloxTextSecondary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 11.sp,
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
    )
  }
}
