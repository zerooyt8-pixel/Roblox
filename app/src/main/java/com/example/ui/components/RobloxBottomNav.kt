package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.screens.HomeBottomTab
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

@Composable
fun RobloxBottomNavigationBar(
  selectedTab: HomeBottomTab,
  onSelectTab: (HomeBottomTab) -> Unit,
  activeAvatarUrl: String? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(RobloxBackground)
      .navigationBarsPadding(),
  ) {
    HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(58.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BottomNavItem(
        label = stringResource(R.string.nav_home),
        selected = selectedTab == HomeBottomTab.HOME,
        onClick = { onSelectTab(HomeBottomTab.HOME) },
        modifier = Modifier
          .weight(1f)
          .testTag("bottom_nav_home"),
      ) { color ->
        Icon(
          imageVector = if (selectedTab == HomeBottomTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
          contentDescription = stringResource(R.string.nav_home),
          tint = color,
          modifier = Modifier.size(25.dp),
        )
      }

      BottomNavItem(
        label = stringResource(R.string.nav_moments),
        selected = selectedTab == HomeBottomTab.MOMENTS,
        onClick = { onSelectTab(HomeBottomTab.MOMENTS) },
        modifier = Modifier
          .weight(1f)
          .testTag("bottom_nav_moments"),
      ) { color ->
        MomentsNavIcon(
          tint = color,
          filled = selectedTab == HomeBottomTab.MOMENTS,
        )
      }

      BottomNavItem(
        label = stringResource(R.string.nav_chat),
        selected = selectedTab == HomeBottomTab.CHAT,
        onClick = { onSelectTab(HomeBottomTab.CHAT) },
        modifier = Modifier
          .weight(1f)
          .testTag("bottom_nav_chat"),
      ) { color ->
        ChatNavIcon(
          tint = color,
          filled = selectedTab == HomeBottomTab.CHAT,
        )
      }

      BottomNavItem(
        label = stringResource(R.string.nav_me),
        selected = selectedTab == HomeBottomTab.ME,
        onClick = { onSelectTab(HomeBottomTab.ME) },
        modifier = Modifier
          .weight(1f)
          .testTag("bottom_nav_me"),
      ) { _ ->
        Box {
          RobloxMediaImage(
            imageUrl = activeAvatarUrl,
            fallbackRes = R.drawable.avatar_king,
            contentDescription = stringResource(R.string.cd_avatar),
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(25.dp)
              .clip(CircleShape),
          )
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .offset(x = 3.dp, y = (-2).dp)
              .size(8.dp)
              .clip(CircleShape)
              .background(RobloxAccentBlue),
          )
        }
      }
    }
  }
}

@Composable
fun RobloxNavigationRail(
  selectedTab: HomeBottomTab,
  onSelectTab: (HomeBottomTab) -> Unit,
  activeAvatarUrl: String? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.background(RobloxBackground),
  ) {
    NavigationRail(
      containerColor = RobloxBackground,
      modifier = Modifier
        .statusBarsPadding()
        .navigationBarsPadding(),
    ) {
      Spacer(modifier = Modifier.weight(1f))
      androidx.compose.material3.NavigationRailItem(
        selected = selectedTab == HomeBottomTab.HOME,
        onClick = { onSelectTab(HomeBottomTab.HOME) },
        icon = {
          Icon(
            imageVector = if (selectedTab == HomeBottomTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
            contentDescription = stringResource(R.string.nav_home),
          )
        },
        label = {
          Text(
            text = stringResource(R.string.nav_home),
            fontFamily = RobloxSansFontFamily,
            fontSize = 11.sp,
          )
        },
        colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
          selectedIconColor = RobloxTextPrimary,
          selectedTextColor = RobloxTextPrimary,
          unselectedIconColor = RobloxTextSecondary,
          unselectedTextColor = RobloxTextSecondary,
          indicatorColor = Color.White.copy(alpha = 0.08f),
        ),
        modifier = Modifier.testTag("rail_nav_home"),
      )

      androidx.compose.material3.NavigationRailItem(
        selected = selectedTab == HomeBottomTab.MOMENTS,
        onClick = { onSelectTab(HomeBottomTab.MOMENTS) },
        icon = {
          MomentsNavIcon(
            tint = if (selectedTab == HomeBottomTab.MOMENTS) RobloxTextPrimary else RobloxTextSecondary,
            filled = selectedTab == HomeBottomTab.MOMENTS,
          )
        },
        label = {
          Text(
            text = stringResource(R.string.nav_moments),
            fontFamily = RobloxSansFontFamily,
            fontSize = 11.sp,
          )
        },
        colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
          selectedTextColor = RobloxTextPrimary,
          unselectedTextColor = RobloxTextSecondary,
          indicatorColor = Color.White.copy(alpha = 0.08f),
        ),
        modifier = Modifier.testTag("rail_nav_moments"),
      )

      androidx.compose.material3.NavigationRailItem(
        selected = selectedTab == HomeBottomTab.CHAT,
        onClick = { onSelectTab(HomeBottomTab.CHAT) },
        icon = {
          ChatNavIcon(
            tint = if (selectedTab == HomeBottomTab.CHAT) RobloxTextPrimary else RobloxTextSecondary,
            filled = selectedTab == HomeBottomTab.CHAT,
          )
        },
        label = {
          Text(
            text = stringResource(R.string.nav_chat),
            fontFamily = RobloxSansFontFamily,
            fontSize = 11.sp,
          )
        },
        colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
          selectedTextColor = RobloxTextPrimary,
          unselectedTextColor = RobloxTextSecondary,
          indicatorColor = Color.White.copy(alpha = 0.08f),
        ),
        modifier = Modifier.testTag("rail_nav_chat"),
      )

      androidx.compose.material3.NavigationRailItem(
        selected = selectedTab == HomeBottomTab.ME,
        onClick = { onSelectTab(HomeBottomTab.ME) },
        icon = {
          RobloxMediaImage(
            imageUrl = activeAvatarUrl,
            fallbackRes = R.drawable.avatar_king,
            contentDescription = stringResource(R.string.cd_avatar),
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(25.dp)
              .clip(CircleShape),
          )
        },
        label = {
          Text(
            text = stringResource(R.string.nav_me),
            fontFamily = RobloxSansFontFamily,
            fontSize = 11.sp,
          )
        },
        colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
          selectedTextColor = RobloxTextPrimary,
          unselectedTextColor = RobloxTextSecondary,
          indicatorColor = Color.White.copy(alpha = 0.08f),
        ),
        modifier = Modifier.testTag("rail_nav_me"),
      )
      Spacer(modifier = Modifier.weight(1f))
    }
    androidx.compose.material3.VerticalDivider(color = RobloxDivider, thickness = 0.8.dp)
  }
}

@Composable
private fun BottomNavItem(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  iconContent: @Composable (Color) -> Unit,
) {
  val contentColor = if (selected) RobloxTextPrimary else RobloxTextSecondary
  Column(
    modifier = modifier
      .height(58.dp)
      .clickable(onClick = onClick),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    iconContent(contentColor)
    Spacer(modifier = Modifier.height(3.dp))
    Text(
      text = label,
      color = contentColor,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 11.sp,
    )
  }
}
