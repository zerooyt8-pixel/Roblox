package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.firebase.SavedRobloxProfileDoc
import com.example.model.AppSettingsData
import com.example.ui.components.RobloxMediaImage
import com.example.ui.components.RobloxPlusHexIcon
import com.example.ui.components.RobloxTiltedSquareIcon
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxButtonElevated
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSheetBackground
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

@Composable
fun SwitchAccountsSheetOverlay(
  visible: Boolean,
  settings: AppSettingsData,
  savedProfiles: List<SavedRobloxProfileDoc> = emptyList(),
  activeRobloxUserId: Long? = null,
  onSelectProfile: (SavedRobloxProfileDoc) -> Unit = { },
  onRemoveProfile: (SavedRobloxProfileDoc) -> Unit = { },
  onAddAccount: () -> Unit = { },
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var manageMode by remember(visible) { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize()) {
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.65f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("switch_accounts_scrim"),
      )
    }

    AnimatedVisibility(
      visible = visible,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = RobloxSheetBackground,
        modifier = Modifier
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
            .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
          Box(
            modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .width(38.dp)
              .height(4.dp)
              .clip(RoundedCornerShape(50))
              .background(RobloxTextSecondary.copy(alpha = 0.5f)),
          )

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.switch_accounts_title),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("switch_accounts_close"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_close),
                tint = RobloxTextPrimary,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(max = 260.dp)
              .verticalScroll(rememberScrollState()),
          ) {
            savedProfiles.forEach { profile ->
              val isSelected = profile.robloxUserId == activeRobloxUserId || profile.active
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    onSelectProfile(profile)
                    onDismiss()
                  }
                  .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RobloxMediaImage(
                  imageUrl = profile.avatarUrl.ifBlank { null },
                  fallbackRes = R.drawable.avatar_king,
                  contentDescription = profile.displayName,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = profile.displayName,
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 15.5.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (profile.verified || settings.showVerifiedBadge) {
                      Spacer(modifier = Modifier.width(5.dp))
                      Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = RobloxAccentBlue,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    if (settings.showRobloxPlusBadge && isSelected) {
                      Spacer(modifier = Modifier.width(4.dp))
                      RobloxPlusHexIcon(
                        tint = RobloxTextPrimary,
                        modifier = Modifier.size(15.dp),
                      )
                    }
                    if (settings.showDeveloperBadge && isSelected) {
                      Spacer(modifier = Modifier.width(4.dp))
                      RobloxTiltedSquareIcon(
                        color = RobloxTextPrimary,
                        modifier = Modifier.size(14.dp),
                      )
                    }
                  }
                  Text(
                    text = profile.username,
                    color = RobloxTextSecondary,
                    fontFamily = RobloxSansFontFamily,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }

                if (manageMode && savedProfiles.size > 1) {
                  IconButton(onClick = { onRemoveProfile(profile) }) {
                    Icon(
                      imageVector = Icons.Filled.DeleteOutline,
                      contentDescription = "Remove account",
                      tint = Color(0xFFEF4444),
                    )
                  }
                } else if (isSelected) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Active account",
                    tint = RobloxTextPrimary,
                    modifier = Modifier.size(24.dp),
                  )
                } else {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RobloxSurfaceElevated,
                  ) {
                    Text(
                      text = "Switch",
                      color = RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Medium,
                      fontSize = 12.5.sp,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RobloxButtonElevated,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable {
                onDismiss()
                onAddAccount()
              }
              .testTag("add_account_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = stringResource(R.string.action_add_an_account),
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RobloxButtonElevated,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { manageMode = !manageMode }
              .testTag("manage_accounts_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = if (manageMode) stringResource(R.string.action_done) else stringResource(R.string.action_manage_accounts),
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
        }
      }
    }
  }
}
