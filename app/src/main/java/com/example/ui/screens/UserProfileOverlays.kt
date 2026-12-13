package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.RobloxExperience
import com.example.model.RobloxPerson
import com.example.model.UserCommunityItem
import com.example.model.WornAssetItem
import com.example.network.RobloxApiClient
import com.example.ui.components.RobloxMediaImage
import com.example.ui.components.RobuxCoinIcon
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxButtonElevated
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSheetBackground
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary
import java.util.Locale

@Composable
fun ProfilePreviewSheetOverlay(
  person: RobloxPerson?,
  isAdded: Boolean,
  onToggleAdd: () -> Unit,
  onViewFullProfile: (RobloxPerson) -> Unit,
  onSendRobux: (RobloxPerson) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var detailedPerson by remember(person?.id) { mutableStateOf(person) }
  var isTrusted by remember(person?.id) { mutableStateOf(false) }
  var isFollowing by remember(person?.id) { mutableStateOf(false) }
  var isBlocked by remember(person?.id) { mutableStateOf(false) }
  var showOverflowMenu by remember(person?.id) { mutableStateOf(false) }
  var statusToast by remember(person?.id) { mutableStateOf<String?>(null) }

  LaunchedEffect(person?.id) {
    if (person != null) {
      detailedPerson = person
      detailedPerson = RobloxApiClient.fetchUserProfileDetail(person)
    }
  }

  val activePerson = detailedPerson ?: person
  BackHandler(enabled = activePerson != null, onBack = onDismiss)

  Box(modifier = modifier.fillMaxSize()) {
    AnimatedVisibility(visible = activePerson != null, enter = fadeIn(), exit = fadeOut()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.62f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          ),
      )
    }

    AnimatedVisibility(
      visible = activePerson != null,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      if (activePerson != null) {
        Surface(
          shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
          color = RobloxSheetBackground,
          modifier = Modifier
            .fillMaxWidth()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = { },
            )
            .testTag("profile_preview_sheet"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(bottom = 16.dp),
          ) {
            // Avatar Stage + overlapping circular headshot matching video 00:31-00:36
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(186.dp)
                  .background(
                    Brush.verticalGradient(
                      colors = listOf(
                        RobloxSurfaceElevated,
                        RobloxCardDark,
                        RobloxSheetBackground,
                      ),
                    ),
                  ),
              ) {
                RobloxMediaImage(
                  imageUrl = activePerson.fullAvatarUrl ?: activePerson.avatarUrl,
                  fallbackRes = activePerson.localAvatarRes,
                  contentDescription = activePerson.displayName,
                  contentScale = ContentScale.Fit,
                  modifier = Modifier
                    .align(Alignment.Center)
                    .size(182.dp),
                )

                IconButton(
                  onClick = onDismiss,
                  modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .testTag("profile_preview_close"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = RobloxTextPrimary,
                  )
                }
              }

              // Overlapping circular avatar + name row at bottom
              Row(
                modifier = Modifier
                  .align(Alignment.BottomStart)
                  .fillMaxWidth()
                  .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.Bottom,
              ) {
                Surface(
                  shape = CircleShape,
                  color = RobloxSurfaceElevated,
                  border = BorderStroke(2.5.dp, RobloxSheetBackground),
                  modifier = Modifier.size(66.dp),
                ) {
                  RobloxMediaImage(
                    imageUrl = activePerson.avatarUrl,
                    fallbackRes = activePerson.localAvatarRes,
                    contentDescription = activePerson.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = activePerson.displayName,
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 18.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    if (activePerson.isVerified) {
                      Spacer(modifier = Modifier.width(4.dp))
                      Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = stringResource(R.string.status_verified_user),
                        tint = RobloxAccentBlue,
                        modifier = Modifier.size(17.dp),
                      )
                    }
                  }
                  Text(
                    text = activePerson.username,
                    color = RobloxTextSecondary,
                    fontFamily = RobloxSansFontFamily,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stat pills row: Friends | Followers | Following
            ProfileStatsPillsRow(
              friendsCount = activePerson.friendsCount,
              followersCount = activePerson.followersCount,
              followingCount = activePerson.followingCount,
              modifier = Modifier.padding(horizontal = 18.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action row: Add friend | Add trusted... | ...
            ProfileActionButtonsRow(
              isAdded = isAdded,
              isTrusted = isTrusted,
              isFollowing = isFollowing,
              isBlocked = isBlocked,
              addLabelRes = R.string.profile_add_friend,
              showOverflowMenu = showOverflowMenu,
              onToggleAdd = onToggleAdd,
              onToggleTrusted = { isTrusted = !isTrusted },
              onOpenMenu = { showOverflowMenu = true },
              onDismissMenu = { showOverflowMenu = false },
              onSendRobux = {
                showOverflowMenu = false
                onSendRobux(activePerson)
              },
              onToggleFollow = {
                showOverflowMenu = false
                isFollowing = !isFollowing
                statusToast = if (isFollowing) "Following ${activePerson.displayName}" else "Unfollowed"
              },
              onToggleBlock = {
                showOverflowMenu = false
                isBlocked = !isBlocked
                statusToast = if (isBlocked) "Blocked ${activePerson.displayName}" else "Unblocked"
              },
              onSimpleAction = { label ->
                showOverflowMenu = false
                statusToast = "$label for ${activePerson.displayName}"
              },
              modifier = Modifier.padding(horizontal = 18.dp),
            )

            if (statusToast != null) {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = statusToast.orEmpty(),
                color = RobloxAccentBlue,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(horizontal = 18.dp),
              )
            }

            if (activePerson.wearingItems.isNotEmpty()) {
              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = stringResource(R.string.profile_currently_wearing),
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.padding(horizontal = 18.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              CurrentlyWearingRow(items = activePerson.wearingItems)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // View full profile button
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = RobloxButtonElevated,
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onViewFullProfile(activePerson) }
                .testTag("view_full_profile_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = stringResource(R.string.profile_view_full),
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
  }
}

@Composable
fun FullProfileScreenOverlay(
  person: RobloxPerson?,
  isAdded: Boolean,
  onToggleAdd: () -> Unit,
  onSendRobux: (RobloxPerson) -> Unit,
  onGameClick: (RobloxExperience) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (person == null) return

  var detailedPerson by remember(person.id) { mutableStateOf(person) }
  var isTrusted by remember(person.id) { mutableStateOf(false) }
  var isFollowing by remember(person.id) { mutableStateOf(false) }
  var isBlocked by remember(person.id) { mutableStateOf(false) }
  var showOverflowMenu by remember(person.id) { mutableStateOf(false) }
  var bioExpanded by remember(person.id) { mutableStateOf(false) }
  var statusToast by remember(person.id) { mutableStateOf<String?>(null) }

  LaunchedEffect(person.id) {
    if (person.wearingItems.isEmpty() || person.favoriteGames.isEmpty() || person.communities.isEmpty()) {
      detailedPerson = RobloxApiClient.fetchUserProfileDetail(person)
    } else {
      detailedPerson = person
    }
  }

  val activePerson = detailedPerson
  BackHandler(enabled = true, onBack = onDismiss)

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(RobloxBackground)
      .statusBarsPadding()
      .navigationBarsPadding()
      .testTag("full_profile_screen"),
  ) {
    // Top bar: X + "Profile" centered
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .padding(horizontal = 6.dp),
    ) {
      IconButton(
        onClick = onDismiss,
        modifier = Modifier
          .align(Alignment.CenterStart)
          .testTag("full_profile_close"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(R.string.cd_close),
          tint = RobloxTextPrimary,
        )
      }
      Text(
        text = stringResource(R.string.profile_title),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        modifier = Modifier.align(Alignment.Center),
      )
    }
    HorizontalDivider(color = RobloxDivider.copy(alpha = 0.6f), thickness = 0.7.dp)

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(bottom = 28.dp),
    ) {
      Spacer(modifier = Modifier.height(12.dp))

      // Large 3D Avatar Stage matching video 00:46
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = RobloxCardDark,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .height(254.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(RobloxSurfaceElevated, RobloxCardDark),
              ),
            ),
        ) {
          RobloxMediaImage(
            imageUrl = activePerson.fullAvatarUrl ?: activePerson.avatarUrl,
            fallbackRes = activePerson.localAvatarRes,
            contentDescription = activePerson.displayName,
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .align(Alignment.Center)
              .size(230.dp),
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = RobloxBackground.copy(alpha = 0.72f),
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(12.dp),
          ) {
            Text(
              text = stringResource(R.string.profile_3d_badge),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 12.5.sp,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            )
          }
        }
      }

      // Overlapping headshot + DisplayName + @username
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .offset(y = (-14).dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        Surface(
          shape = CircleShape,
          color = RobloxSurfaceElevated,
          border = BorderStroke(3.dp, RobloxBackground),
          modifier = Modifier.size(68.dp),
        ) {
          RobloxMediaImage(
            imageUrl = activePerson.avatarUrl,
            fallbackRes = activePerson.localAvatarRes,
            contentDescription = activePerson.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.padding(bottom = 4.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = activePerson.displayName,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 19.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (activePerson.isVerified) {
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = stringResource(R.string.status_verified_user),
                tint = RobloxAccentBlue,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          Text(
            text = activePerson.username,
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 14.sp,
          )
        }
      }

      ProfileStatsPillsRow(
        friendsCount = activePerson.friendsCount,
        followersCount = activePerson.followersCount,
        followingCount = activePerson.followingCount,
        modifier = Modifier.padding(horizontal = 16.dp),
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Bio section matching "No bio yet" + "more"
      val bioText = activePerson.description.ifBlank { stringResource(R.string.profile_no_bio) }
      Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
          text = bioText,
          color = RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
          fontSize = 14.sp,
          lineHeight = 19.sp,
          maxLines = if (bioExpanded) 12 else 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(if (bioExpanded) R.string.profile_less else R.string.profile_more),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 13.5.sp,
          textDecoration = TextDecoration.Underline,
          modifier = Modifier.clickable { bioExpanded = !bioExpanded },
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      ProfileActionButtonsRow(
        isAdded = isAdded,
        isTrusted = isTrusted,
        isFollowing = isFollowing,
        isBlocked = isBlocked,
        addLabelRes = R.string.profile_add_friend_cap,
        showOverflowMenu = showOverflowMenu,
        onToggleAdd = onToggleAdd,
        onToggleTrusted = { isTrusted = !isTrusted },
        onOpenMenu = { showOverflowMenu = true },
        onDismissMenu = { showOverflowMenu = false },
        onSendRobux = {
          showOverflowMenu = false
          onSendRobux(activePerson)
        },
        onToggleFollow = {
          showOverflowMenu = false
          isFollowing = !isFollowing
          statusToast = if (isFollowing) "Following ${activePerson.displayName}" else "Unfollowed"
        },
        onToggleBlock = {
          showOverflowMenu = false
          isBlocked = !isBlocked
          statusToast = if (isBlocked) "Blocked ${activePerson.displayName}" else "Unblocked"
        },
        onSimpleAction = { label ->
          showOverflowMenu = false
          statusToast = "$label for ${activePerson.displayName}"
        },
        modifier = Modifier.padding(horizontal = 16.dp),
      )

      if (statusToast != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = statusToast.orEmpty(),
          color = RobloxAccentBlue,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 12.5.sp,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      }

      if (activePerson.wearingItems.isNotEmpty()) {
        Spacer(modifier = Modifier.height(22.dp))
        Text(
          text = stringResource(R.string.profile_currently_wearing),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        CurrentlyWearingRow(items = activePerson.wearingItems)
      }

      if (activePerson.favoriteGames.isNotEmpty()) {
        Spacer(modifier = Modifier.height(22.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.profile_favorites),
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
          )
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = RobloxTextPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(activePerson.favoriteGames, key = { "fav_${it.id}_${it.title}" }) { exp ->
            Column(
              modifier = Modifier
                .width(116.dp)
                .clickable { onGameClick(exp) },
            ) {
              RobloxMediaImage(
                imageUrl = exp.iconUrl,
                fallbackRes = exp.localImageRes,
                contentDescription = exp.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(116.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(RobloxSurfaceElevated),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = exp.title,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.ThumbUp,
                  contentDescription = null,
                  tint = RobloxTextSecondary,
                  modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                  text = exp.ratingPercent,
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 12.sp,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.Outlined.Group,
                  contentDescription = null,
                  tint = RobloxTextSecondary,
                  modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                  text = exp.compactActive,
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 12.sp,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      if (activePerson.communities.isNotEmpty()) {
        Spacer(modifier = Modifier.height(22.dp))
        Text(
          text = stringResource(R.string.profile_communities),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(activePerson.communities, key = { "comm_${it.id}" }) { comm ->
            CommunityCard(item = comm)
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStatsPillsRow(
  friendsCount: Int,
  followersCount: Int,
  followingCount: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    StatPill(
      text = stringResource(R.string.profile_friends_label, formatProfileCount(friendsCount)),
      modifier = Modifier.weight(1f),
    )
    StatPill(
      text = stringResource(R.string.profile_followers_label, formatProfileCount(followersCount)),
      modifier = Modifier.weight(1f),
    )
    StatPill(
      text = stringResource(R.string.profile_following_label, formatProfileCount(followingCount)),
      modifier = Modifier.weight(1f),
    )
  }
}

@Composable
private fun StatPill(
  text: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = RobloxSurfaceElevated,
    modifier = modifier.height(34.dp),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = text,
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ProfileActionButtonsRow(
  isAdded: Boolean,
  isTrusted: Boolean,
  isFollowing: Boolean,
  isBlocked: Boolean,
  addLabelRes: Int,
  showOverflowMenu: Boolean,
  onToggleAdd: () -> Unit,
  onToggleTrusted: () -> Unit,
  onOpenMenu: () -> Unit,
  onDismissMenu: () -> Unit,
  onSendRobux: () -> Unit,
  onToggleFollow: () -> Unit,
  onToggleBlock: () -> Unit,
  onSimpleAction: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = if (isAdded) RobloxButtonElevated else RobloxAccentBlue,
      modifier = Modifier
        .weight(1f)
        .height(42.dp)
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onToggleAdd)
        .testTag("profile_add_friend_button"),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = stringResource(if (isAdded) R.string.action_added else addLabelRes),
          color = if (isAdded) RobloxTextPrimary else Color.White,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(10.dp),
      color = if (isTrusted) RobloxAccentBlue.copy(alpha = 0.2f) else RobloxButtonElevated,
      border = if (isTrusted) BorderStroke(1.dp, RobloxAccentBlue) else null,
      modifier = Modifier
        .weight(1f)
        .height(42.dp)
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onToggleTrusted),
    ) {
      Box(
        modifier = Modifier.padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(if (isTrusted) R.string.profile_trusted else R.string.profile_add_trusted),
          color = if (isTrusted) RobloxAccentBlue else RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Box {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = RobloxButtonElevated,
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable(onClick = onOpenMenu)
          .testTag("profile_more_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.MoreHoriz,
            contentDescription = stringResource(R.string.cd_more_options),
            tint = RobloxTextPrimary,
          )
        }
      }

      DropdownMenu(
        expanded = showOverflowMenu,
        onDismissRequest = onDismissMenu,
        containerColor = RobloxSheetBackground,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .width(196.dp)
          .testTag("profile_overflow_menu"),
      ) {
        val sendRobuxLabel = stringResource(R.string.menu_send_robux)
        val followLabel = stringResource(if (isFollowing) R.string.menu_following else R.string.menu_follow)
        val inventoryLabel = stringResource(R.string.menu_inventory)
        val tradeLabel = stringResource(R.string.menu_trade_items)
        val favLabel = stringResource(R.string.menu_favorites)
        val blockLabel = stringResource(if (isBlocked) R.string.menu_blocked_user else R.string.menu_block_user)
        val reportLabel = stringResource(R.string.menu_report_abuse)

        DropdownMenuItem(
          text = {
            Text(
              text = sendRobuxLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.5.sp,
            )
          },
          onClick = onSendRobux,
          modifier = Modifier.testTag("menu_item_send_robux"),
        )
        DropdownMenuItem(
          text = {
            Text(
              text = followLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.5.sp,
            )
          },
          onClick = onToggleFollow,
        )
        DropdownMenuItem(
          text = {
            Text(
              text = inventoryLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.5.sp,
            )
          },
          onClick = { onSimpleAction(inventoryLabel) },
        )
        DropdownMenuItem(
          text = {
            Text(
              text = tradeLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.5.sp,
            )
          },
          onClick = { onSimpleAction(tradeLabel) },
        )
        DropdownMenuItem(
          text = {
            Text(
              text = favLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.5.sp,
            )
          },
          onClick = { onSimpleAction(favLabel) },
        )
        DropdownMenuItem(
          text = {
            Text(
              text = blockLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.5.sp,
            )
          },
          onClick = onToggleBlock,
        )
        DropdownMenuItem(
          text = {
            Text(
              text = reportLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.5.sp,
            )
          },
          onClick = { onSimpleAction(reportLabel) },
        )
      }
    }
  }
}

@Composable
private fun CurrentlyWearingRow(items: List<WornAssetItem>) {
  LazyRow(
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    items(items, key = { "worn_${it.id}" }) { asset ->
      Column(modifier = Modifier.width(96.dp)) {
        RobloxMediaImage(
          imageUrl = asset.imageUrl,
          fallbackRes = null,
          contentDescription = asset.name,
          contentScale = ContentScale.Crop,
          isItemPlaceholder = true,
          modifier = Modifier
            .size(96.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(RobloxSurfaceElevated),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = asset.name,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          val isNumericPrice = asset.priceText.firstOrNull()?.isDigit() == true
          if (isNumericPrice) {
            RobuxCoinIcon(sizeDp = 12.dp, tint = RobloxTextSecondary)
            Spacer(modifier = Modifier.width(4.dp))
          }
          Text(
            text = asset.priceText,
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 12.sp,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun CommunityCard(item: UserCommunityItem) {
  Column(modifier = Modifier.width(106.dp)) {
    Box(
      modifier = Modifier
        .size(106.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(RobloxSurfaceElevated),
    ) {
      RobloxMediaImage(
        imageUrl = item.imageUrl,
        fallbackRes = R.drawable.thumb_continue_skull,
        contentDescription = item.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      if (item.isOwner) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = Color.Black.copy(alpha = 0.72f),
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(6.dp),
        ) {
          Text(
            text = "Owner",
            color = Color.White,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = item.name,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = item.memberCountText.ifBlank { item.roleName },
      color = RobloxTextSecondary,
      fontFamily = RobloxSansFontFamily,
      fontSize = 11.5.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private fun formatProfileCount(count: Int): String {
  return when {
    count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0).replace(".0M", "M")
    count >= 1_000 -> String.format(Locale.US, "%.1fK", count / 1_000.0).replace(".0K", "K")
    else -> count.toString()
  }
}
