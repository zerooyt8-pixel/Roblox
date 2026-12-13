package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.ContactPage
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.RobloxPerson
import com.example.network.RobloxApiClient
import com.example.ui.components.RobloxMediaImage
import com.example.ui.components.ShareQrIcon
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxMutedBlueButton
import com.example.ui.theme.RobloxOnlineGreen
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary
import kotlinx.coroutines.delay

private enum class FriendsScreenTab {
  ADD_FRIENDS,
  FRIENDS,
}

private enum class FriendsFilterChip(val labelRes: Int) {
  ALL(R.string.filter_all),
  ONLINE(R.string.filter_online),
  TRUSTED(R.string.filter_trusted),
}

private data class SuggestedPerson(
  val displayName: String,
  val handle: String,
  @DrawableRes val avatarRes: Int,
  val isOnline: Boolean = false,
)

private val suggestedPeople = listOf(
  SuggestedPerson("lifeisbwesit1", "@lifeisbwesit1", R.drawable.avatar_king, isOnline = true),
  SuggestedPerson("Potatoking10119", "@Potatoking10119", R.drawable.avatar_potatoking),
  SuggestedPerson("wertukmur5", "@wertukmur5", R.drawable.avatar_king),
)

@Composable
fun AddFriendsScreen(
  friendsList: List<RobloxPerson>,
  addedFriendIds: Set<Long>,
  onToggleFriend: (RobloxPerson) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableStateOf(FriendsScreenTab.ADD_FRIENDS) }
  var selectedFilter by remember { mutableStateOf(FriendsFilterChip.ALL) }
  var searchQuery by remember { mutableStateOf("") }
  var isSearchingUsers by remember { mutableStateOf(false) }
  var livePeople by remember { mutableStateOf<List<RobloxPerson>>(emptyList()) }
  val addedMap = remember { mutableStateMapOf<String, Boolean>() }

  LaunchedEffect(searchQuery) {
    val clean = searchQuery.trim().removePrefix("@").trim()
    if (clean.length < 2) {
      isSearchingUsers = false
      livePeople = emptyList()
      return@LaunchedEffect
    }
    isSearchingUsers = true
    delay(480)
    val (fetched, _) = RobloxApiClient.searchPeopleOnly(clean)
    livePeople = fetched
    isSearchingUsers = false
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(RobloxBackground)
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    // Search header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 6.dp, end = 18.dp, top = 8.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("add_friends_back"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = stringResource(R.string.cd_back),
          tint = RobloxTextPrimary,
        )
      }

      Spacer(modifier = Modifier.width(6.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = RobloxBackground,
        border = BorderStroke(1.dp, RobloxBorder),
        modifier = Modifier
          .weight(1f)
          .height(42.dp),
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
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (searchQuery.isEmpty()) {
              Text(
                text = stringResource(R.string.search_for_people),
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 15.sp,
              )
            }
            BasicTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              singleLine = true,
              textStyle = TextStyle(
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 15.sp,
              ),
              cursorBrush = SolidColor(RobloxTextPrimary),
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }

    // Tabs: Add friends | Friends
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(modifier = Modifier.fillMaxWidth()) {
        FriendsTabItem(
          title = stringResource(R.string.tab_add_friends),
          selected = selectedTab == FriendsScreenTab.ADD_FRIENDS,
          onClick = { selectedTab = FriendsScreenTab.ADD_FRIENDS },
          modifier = Modifier
            .weight(1f)
            .testTag("tab_add_friends"),
        )
        FriendsTabItem(
          title = stringResource(R.string.tab_friends),
          selected = selectedTab == FriendsScreenTab.FRIENDS,
          onClick = { selectedTab = FriendsScreenTab.FRIENDS },
          modifier = Modifier
            .weight(1f)
            .testTag("tab_friends"),
        )
      }
      HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)
    }

    if (selectedTab == FriendsScreenTab.ADD_FRIENDS) {
      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
      ) {
        Spacer(modifier = Modifier.height(18.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable { }
              .testTag("contacts_button"),
          ) {
            Surface(
              shape = CircleShape,
              color = RobloxSurfaceElevated,
              modifier = Modifier.size(64.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Outlined.ContactPage,
                  contentDescription = stringResource(R.string.action_contacts),
                  tint = RobloxTextPrimary,
                  modifier = Modifier.size(28.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.action_contacts),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable { }
              .testTag("qr_code_button"),
          ) {
            Surface(
              shape = CircleShape,
              color = RobloxSurfaceElevated,
              modifier = Modifier.size(64.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                ShareQrIcon(tint = RobloxTextPrimary)
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.action_qr_code),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
          text = stringResource(R.string.people_you_may_know),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (isSearchingUsers) {
          LinearProgressIndicator(
            color = RobloxAccentBlue,
            trackColor = RobloxSurfaceElevated,
            modifier = Modifier
              .fillMaxWidth()
              .height(2.dp),
          )
          Spacer(modifier = Modifier.height(10.dp))
        }

        val cleanSearch = searchQuery.trim().removePrefix("@").trim()
        if (cleanSearch.length >= 2) {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (livePeople.isEmpty() && !isSearchingUsers) {
              Text(
                text = stringResource(R.string.search_no_results),
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 14.5.sp,
              )
            } else {
              livePeople.forEach { person ->
                val isAdded = addedFriendIds.contains(person.id)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  RobloxMediaImage(
                    imageUrl = person.avatarUrl,
                    fallbackRes = person.localAvatarRes,
                    contentDescription = person.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .size(56.dp)
                      .clip(CircleShape)
                      .background(RobloxSurfaceElevated),
                  )
                  Spacer(modifier = Modifier.width(14.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        text = person.displayName,
                        color = RobloxTextPrimary,
                        fontFamily = RobloxSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      if (person.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                          imageVector = Icons.Filled.Verified,
                          contentDescription = null,
                          tint = RobloxAccentBlue,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    }
                    Text(
                      text = person.username,
                      color = RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 13.5.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = person.presenceText,
                      color = RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 12.5.sp,
                    )
                  }
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isAdded) RobloxSurfaceElevated else RobloxMutedBlueButton,
                    modifier = Modifier
                      .width(86.dp)
                      .height(38.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable { onToggleFriend(person) },
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = stringResource(if (isAdded) R.string.action_added else R.string.action_add),
                        color = if (isAdded) RobloxTextPrimary else Color.White,
                        fontFamily = RobloxSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                      )
                    }
                  }
                }
              }
            }
          }
        } else {
          val filtered = suggestedPeople.filter {
            searchQuery.isBlank() ||
              it.displayName.contains(searchQuery, ignoreCase = true) ||
              it.handle.contains(searchQuery, ignoreCase = true)
          }

          Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            filtered.forEachIndexed { idx, person ->
              val suggestedId = -(1000L + idx)
              val asRobloxPerson = RobloxPerson(
                id = suggestedId,
                displayName = person.displayName,
                username = person.handle,
                localAvatarRes = person.avatarRes,
                presenceText = if (person.isOnline) "Online" else "Offline",
              )
              val isAdded = addedFriendIds.contains(suggestedId)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(modifier = Modifier.size(56.dp)) {
                  Image(
                    painter = painterResource(id = person.avatarRes),
                    contentDescription = person.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .fillMaxSize()
                      .clip(CircleShape),
                  )
                  if (person.isOnline) {
                    Box(
                      modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(RobloxBackground)
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(RobloxOnlineGreen),
                    )
                  }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = person.displayName,
                    color = RobloxTextPrimary,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                  )
                  Text(
                    text = person.handle,
                    color = RobloxTextSecondary,
                    fontFamily = RobloxSansFontFamily,
                    fontSize = 13.5.sp,
                  )
                  Text(
                    text = stringResource(R.string.played_together),
                    color = RobloxTextSecondary,
                    fontFamily = RobloxSansFontFamily,
                    fontSize = 12.5.sp,
                  )
                }

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (isAdded) RobloxSurfaceElevated else RobloxMutedBlueButton,
                  modifier = Modifier
                    .width(86.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleFriend(asRobloxPerson) }
                    .testTag("add_person_${person.displayName}"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = stringResource(if (isAdded) R.string.action_added else R.string.action_add),
                      color = if (isAdded) RobloxTextPrimary else Color.White,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 14.sp,
                    )
                  }
                }
              }
            }
          }
        }
      }
    } else {
      // Friends Tab (empty state matching screenshot 203449)
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FriendsFilterChip.entries.forEach { chip ->
            val selected = selectedFilter == chip
            Surface(
              shape = RoundedCornerShape(50),
              color = if (selected) RobloxTextPrimary else RobloxSurfaceElevated,
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { selectedFilter = chip },
            ) {
              Text(
                text = stringResource(chip.labelRes),
                color = if (selected) RobloxBackground else RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
              )
            }
          }
        }

        if (friendsList.isEmpty()) {
          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            EmptyFriendsTiltedEmblem(
              borderColor = RobloxBorder,
              iconTint = RobloxTextPrimary,
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
              text = stringResource(R.string.no_friends_desc),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 14.5.sp,
              lineHeight = 20.sp,
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(26.dp))

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = RobloxTextPrimary,
              modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { selectedTab = FriendsScreenTab.ADD_FRIENDS }
                .testTag("friends_empty_add_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = stringResource(R.string.add_friends_title),
                  color = RobloxBackground,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.5.sp,
                )
              }
            }
          }
        } else {
          Column(
            modifier = Modifier
              .weight(1f)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            friendsList.forEach { person ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                RobloxMediaImage(
                  imageUrl = person.avatarUrl,
                  fallbackRes = person.localAvatarRes,
                  contentDescription = person.displayName,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(RobloxSurfaceElevated),
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = person.displayName,
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 15.5.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    if (person.isVerified) {
                      Spacer(modifier = Modifier.width(4.dp))
                      Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = RobloxAccentBlue,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                  Text(
                    text = person.username,
                    color = RobloxTextSecondary,
                    fontFamily = RobloxSansFontFamily,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
private fun FriendsTabItem(
  title: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(44.dp)
      .clickable(onClick = onClick),
  ) {
    Text(
      text = title,
      color = if (selected) RobloxTextPrimary else RobloxTextSecondary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
      fontSize = 15.sp,
      modifier = Modifier.align(Alignment.Center),
    )
    if (selected) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(2.dp)
          .background(RobloxTextPrimary)
          .align(Alignment.BottomCenter),
      )
    }
  }
}
