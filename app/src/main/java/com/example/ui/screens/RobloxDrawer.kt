package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Backpack
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppSettingsData
import androidx.compose.material.icons.filled.AdminPanelSettings
import com.example.model.RobloxPerson
import com.example.ui.components.RobloxMediaImage
import com.example.ui.components.RobloxPlusHexIcon
import com.example.ui.components.RobloxTiltedSquareIcon
import com.example.ui.components.RobuxCoinIcon
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxButtonBorder
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

@Composable
fun RobloxDrawerOverlay(
  visible: Boolean,
  settings: com.example.model.AppSettingsData,
  activeProfile: RobloxPerson? = null,
  isOwnerAdmin: Boolean = false,
  onOpenOwnerConsole: () -> Unit = { },
  onDismiss: () -> Unit,
  onOpenRobuxStore: () -> Unit,
  onOpenAddFriends: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenSwitchAccounts: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize()) {
    androidx.compose.animation.AnimatedVisibility(
      visible = visible,
      enter = androidx.compose.animation.fadeIn(),
      exit = androidx.compose.animation.fadeOut(),
    ) {
      // Scrim revealing the edge of the Home screen on the right just like Screenshot 1
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.42f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("drawer_scrim"),
      )
    }

    androidx.compose.animation.AnimatedVisibility(
      visible = visible,
      enter = androidx.compose.animation.slideInHorizontally(initialOffsetX = { -it }),
      exit = androidx.compose.animation.slideOutHorizontally(targetOffsetX = { -it }),
    ) {
      Column(
        modifier = Modifier
          .fillMaxHeight()
          .fillMaxWidth(0.84f)
          .background(RobloxBackground)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { },
          )
          .statusBarsPadding()
          .navigationBarsPadding(),
      ) {
      DrawerAccountHeader(
        settings = settings,
        activeProfile = activeProfile,
        onOpenSwitchAccounts = onOpenSwitchAccounts,
      )

      DrawerRobuxCard(
        robuxBalance = settings.navbarRobuxDisplay,
        onBuyRobux = onOpenRobuxStore,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState()),
      ) {
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_continue_playing),
          icon = Icons.Outlined.History,
          tag = "drawer_continue_playing",
        )
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_friends),
          icon = Icons.Outlined.PeopleOutline,
          tag = "drawer_friends",
          onClick = onOpenAddFriends,
        )
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_communities),
          icon = Icons.Outlined.Groups,
          tag = "drawer_communities",
        )
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_inventory),
          icon = Icons.Outlined.Backpack,
          tag = "drawer_inventory",
        )
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_trades),
          icon = Icons.Outlined.SwapHoriz,
          tag = "drawer_trades",
        )
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_messages),
          icon = Icons.Outlined.Email,
          badgeText = stringResource(R.string.badge_one),
          tag = "drawer_messages",
        )
        DrawerCustomIconMenuRow(
          label = stringResource(R.string.menu_roblox_plus),
          tag = "drawer_roblox_plus",
          onClick = onOpenRobuxStore,
        ) {
          RobloxPlusHexIcon(tint = RobloxTextPrimary)
        }
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_buy_gift_cards),
          icon = Icons.Outlined.CardGiftcard,
          tag = "drawer_buy_gift_cards",
          onClick = onOpenRobuxStore,
        )
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_settings),
          icon = Icons.Outlined.Settings,
          badgeText = stringResource(R.string.badge_one),
          tag = "drawer_settings",
          onClick = onOpenSettings,
        )
        DrawerMenuItemRow(
          label = stringResource(R.string.menu_help_safety),
          icon = Icons.Outlined.VerifiedUser,
          tag = "drawer_help_safety",
        )
        if (isOwnerAdmin) {
          DrawerMenuItemRow(
            label = stringResource(R.string.owner_console_title),
            icon = Icons.Filled.AdminPanelSettings,
            badgeText = "VIP",
            tag = "drawer_owner_console",
            onClick = onOpenOwnerConsole,
          )
        }

        HorizontalDivider(
          color = RobloxDivider,
          thickness = 1.dp,
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        )

        DrawerMenuItemRow(
          label = stringResource(R.string.menu_learn),
          icon = Icons.Outlined.School,
          tag = "drawer_learn",
        )
        DrawerCustomIconMenuRow(
          label = stringResource(R.string.menu_create),
          tag = "drawer_create",
        ) {
          RobloxTiltedSquareIcon(
            modifier = Modifier.size(21.dp),
            color = RobloxTextPrimary,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, RobloxButtonBorder),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp)
          .padding(bottom = 14.dp)
          .height(48.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable(onClick = onOpenSwitchAccounts)
          .testTag("drawer_switch_accounts"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = stringResource(R.string.action_switch_accounts),
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
          )
        }
      }
      }
    }
  }
}

@Composable
private fun DrawerAccountHeader(
  settings: AppSettingsData,
  activeProfile: RobloxPerson?,
  onOpenSwitchAccounts: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(start = 18.dp, end = 16.dp, top = 16.dp, bottom = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RobloxMediaImage(
      imageUrl = activeProfile?.avatarUrl,
      fallbackRes = R.drawable.avatar_king,
      contentDescription = stringResource(R.string.cd_avatar),
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .size(62.dp)
        .clip(CircleShape),
    )

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = activeProfile?.displayName ?: stringResource(R.string.drawer_display_name),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        if (settings.showVerifiedBadge || activeProfile?.isVerified == true) {
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.Filled.Verified,
            contentDescription = null,
            tint = RobloxAccentBlue,
            modifier = Modifier.size(15.dp),
          )
        }
        if (settings.showRobloxPlusBadge) {
          Spacer(modifier = Modifier.width(3.dp))
          RobloxPlusHexIcon(
            tint = RobloxTextPrimary,
            modifier = Modifier.size(14.dp),
          )
        }
        if (settings.showDeveloperBadge) {
          Spacer(modifier = Modifier.width(3.dp))
          RobloxTiltedSquareIcon(
            color = RobloxTextPrimary,
            modifier = Modifier.size(13.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(1.dp))
      Text(
        text = activeProfile?.username ?: stringResource(R.string.drawer_username),
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Spacer(modifier = Modifier.width(6.dp))

    Surface(
      shape = RoundedCornerShape(50),
      color = RobloxSurfaceElevated,
    ) {
      Text(
        text = stringResource(R.string.drawer_status_unchecked),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
      )
    }

    Spacer(modifier = Modifier.width(10.dp))

    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .clickable(onClick = onOpenSwitchAccounts)
        .testTag("drawer_account_dropdown"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.KeyboardArrowDown,
        contentDescription = stringResource(R.string.cd_account_dropdown),
        tint = RobloxTextPrimary,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}

@Composable
private fun DrawerRobuxCard(
  robuxBalance: String,
  onBuyRobux: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = RobloxBackground,
    border = BorderStroke(1.dp, RobloxBorder),
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 18.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        RobuxCoinIcon(sizeDp = 21.dp, tint = RobloxTextPrimary)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = robuxBalance,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = RobloxSurfaceElevated,
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .clickable(onClick = onBuyRobux)
          .testTag("drawer_buy_robux"),
      ) {
        Text(
          text = stringResource(R.string.action_buy_robux),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.5.sp,
          modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
private fun DrawerMenuItemRow(
  label: String,
  icon: ImageVector,
  tag: String,
  badgeText: String? = null,
  onClick: () -> Unit = { },
) {
  DrawerCustomIconMenuRow(
    label = label,
    tag = tag,
    badgeText = badgeText,
    onClick = onClick,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = RobloxTextPrimary,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
private fun DrawerCustomIconMenuRow(
  label: String,
  tag: String,
  badgeText: String? = null,
  onClick: () -> Unit = { },
  iconContent: @Composable () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(50.dp)
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp)
      .testTag(tag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier.size(24.dp),
      contentAlignment = Alignment.Center,
    ) {
      iconContent()
    }

    Spacer(modifier = Modifier.width(18.dp))

    Text(
      text = label,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      modifier = Modifier.weight(1f),
    )

    if (badgeText != null) {
      Box(
        modifier = Modifier
          .size(21.dp)
          .clip(CircleShape)
          .background(RobloxAccentBlue),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = badgeText,
          color = Color.White,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.5.sp,
        )
      }
    }
  }
}
