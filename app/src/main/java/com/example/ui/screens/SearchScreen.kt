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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppSettingsData
import com.example.model.DefaultRobloxCatalog
import com.example.model.GlobalSearchResults
import com.example.model.RobloxExperience
import com.example.model.RobloxMarketplaceItem
import com.example.model.RobloxPerson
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SearchCategoryTab(val labelRes: Int) {
  TOP(R.string.search_tab_top),
  GAMES(R.string.search_tab_games),
  PEOPLE(R.string.search_tab_people),
  MARKETPLACE(R.string.search_tab_marketplace),
}

@Composable
fun SearchScreen(
  settings: AppSettingsData,
  initialTab: SearchCategoryTab = SearchCategoryTab.TOP,
  recentlyVisited: List<RobloxExperience>,
  addedFriendIds: Set<Long>,
  onToggleAddFriend: (RobloxPerson) -> Unit,
  onRequestSendRobux: (RobloxPerson) -> Unit,
  onGameClick: (RobloxExperience) -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var query by remember { mutableStateOf("") }
  var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
  var isSearching by remember { mutableStateOf(false) }
  var results by remember {
    mutableStateOf(
      GlobalSearchResults(
        experiences = DefaultRobloxCatalog.allLocalExperiences,
        people = DefaultRobloxCatalog.localPeople,
        marketplace = DefaultRobloxCatalog.localMarketplace,
      ),
    )
  }
  var liveTrendingPh by remember { mutableStateOf(DefaultRobloxCatalog.trendingPhilippines) }
  var previewPerson by remember { mutableStateOf<RobloxPerson?>(null) }
  var fullProfilePerson by remember { mutableStateOf<RobloxPerson?>(null) }
  var selectedMarketplaceItem by remember { mutableStateOf<RobloxMarketplaceItem?>(null) }
  var confirmOpenRobloxItem by remember { mutableStateOf<RobloxMarketplaceItem?>(null) }
  val searchContext = androidx.compose.ui.platform.LocalContext.current

  val handleSendRobuxRequest: (RobloxPerson) -> Unit = { target ->
    previewPerson = null
    fullProfilePerson = null
    onRequestSendRobux(target)
  }

  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(Unit) {
    runCatching { focusRequester.requestFocus() }
    val sorts = RobloxApiClient.fetchDiscoverSorts(country = "PH")
    val firstGames = sorts.firstOrNull()?.experiences
    if (!firstGames.isNullOrEmpty()) {
      liveTrendingPh = (firstGames + DefaultRobloxCatalog.trendingPhilippines).distinctBy { it.title }
    }
  }

  LaunchedEffect(query) {
    val trimmed = query.trim().removePrefix("@").trim()
    if (trimmed.isEmpty()) {
      isSearching = false
      results = GlobalSearchResults(
        experiences = DefaultRobloxCatalog.allLocalExperiences,
        people = DefaultRobloxCatalog.localPeople,
        marketplace = DefaultRobloxCatalog.localMarketplace,
      )
      return@LaunchedEffect
    }
    isSearching = true
    delay(480)
    val fetched = RobloxApiClient.searchGlobally(query)
    results = fetched
    isSearching = false
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(RobloxBackground),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding(),
    ) {
      val showResultsMode = query.isNotBlank() || selectedTab != SearchCategoryTab.TOP

      // Top Search Bar matching video 00:05 (Search + Cancel) & 00:19 (Back + pill + X)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(
            start = if (showResultsMode) 6.dp else 18.dp,
            end = 16.dp,
            top = 10.dp,
            bottom = 10.dp,
          ),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (showResultsMode) {
          IconButton(
            onClick = {
              if (query.isNotBlank()) {
                query = ""
              } else {
                onCancel()
              }
            },
            modifier = Modifier.testTag("global_search_back"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = RobloxTextPrimary,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(24.dp),
          color = RobloxCardDark,
          border = BorderStroke(1.dp, RobloxBorder.copy(alpha = 0.6f)),
          modifier = Modifier
            .weight(1f)
            .height(44.dp),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              tint = RobloxTextPrimary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
              modifier = Modifier.weight(1f),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (query.isEmpty()) {
                Text(
                  text = stringResource(R.string.search_hint),
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 16.sp,
                )
              }
              BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(
                  color = RobloxTextPrimary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 16.sp,
                ),
                cursorBrush = SolidColor(Color(0xFF2CE5B5)),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                  onSearch = {
                    keyboardController?.hide()
                    coroutineScope.launch {
                      isSearching = true
                      results = RobloxApiClient.searchGlobally(query)
                      isSearching = false
                    }
                  },
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .focusRequester(focusRequester)
                  .testTag("global_search_input"),
              )
            }
            if (query.isNotEmpty()) {
              Surface(
                shape = CircleShape,
                color = RobloxTextSecondary.copy(alpha = 0.35f),
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
                  .clickable { query = "" }
                  .testTag("global_search_clear"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = RobloxBackground,
                    modifier = Modifier.size(13.dp),
                  )
                }
              }
            }
          }
        }

        if (!showResultsMode) {
          Spacer(modifier = Modifier.width(14.dp))
          Text(
            text = stringResource(R.string.action_cancel),
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            modifier = Modifier
              .clickable(onClick = onCancel)
              .padding(vertical = 8.dp)
              .testTag("global_search_cancel"),
          )
        }
      }

      // Category Filter Tabs: All | Experiences | People | Marketplace
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp),
      ) {
        SearchCategoryTab.entries.forEach { tab ->
          val isSelected = selectedTab == tab
          Box(
            modifier = Modifier
              .weight(1f)
              .height(40.dp)
              .clickable { selectedTab = tab }
              .testTag("search_tab_${tab.name.lowercase()}"),
          ) {
            Text(
              text = stringResource(tab.labelRes),
              color = if (isSelected) RobloxTextPrimary else RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
              fontSize = 13.5.sp,
              maxLines = 1,
              modifier = Modifier.align(Alignment.Center),
            )
            if (isSelected) {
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
      }
      HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)

      if (isSearching) {
        LinearProgressIndicator(
          color = RobloxAccentBlue,
          trackColor = RobloxSurfaceElevated,
          modifier = Modifier
            .fillMaxWidth()
            .height(2.dp),
        )
      }

      val showErrorBanner = !isSearching && query.isNotBlank() && when (selectedTab) {
        SearchCategoryTab.TOP ->
          results.hadExperiencesError && results.hadPeopleError && results.hadMarketplaceError
        SearchCategoryTab.GAMES -> results.hadExperiencesError
        SearchCategoryTab.PEOPLE -> results.hadPeopleError
        SearchCategoryTab.MARKETPLACE -> results.hadMarketplaceError
      }

      if (showErrorBanner) {
        Surface(
          color = RobloxSurfaceElevated,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(
                if (selectedTab == SearchCategoryTab.PEOPLE) R.string.people_search_error
                else R.string.search_live_error,
              ),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 12.5.sp,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.action_retry),
              color = RobloxAccentBlue,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.5.sp,
              modifier = Modifier.clickable {
                coroutineScope.launch {
                  isSearching = true
                  results = RobloxApiClient.searchGlobally(query)
                  isSearching = false
                }
              },
            )
          }
        }
      }

      if (query.isBlank() && selectedTab == SearchCategoryTab.TOP) {
        SearchLandingContent(
          recentlyVisited = recentlyVisited,
          trendingPh = liveTrendingPh,
          onSuggestionClick = { suggestion ->
            query = suggestion
            keyboardController?.hide()
          },
          onGameClick = onGameClick,
          onPersonClick = { previewPerson = it },
          onMarketplaceClick = { selectedMarketplaceItem = it },
          onSeeTab = { selectedTab = it },
          modifier = Modifier.weight(1f),
        )
      } else {
        SearchResultsContent(
          selectedTab = selectedTab,
          results = results,
          isSearching = isSearching,
          addedFriendIds = addedFriendIds,
          onToggleAddFriend = onToggleAddFriend,
          onGameClick = onGameClick,
          onPersonClick = { previewPerson = it },
          onMarketplaceClick = { selectedMarketplaceItem = it },
          onSeeTab = { selectedTab = it },
          modifier = Modifier.weight(1f),
        )
      }
    }

    ProfilePreviewSheetOverlay(
      person = previewPerson,
      isAdded = previewPerson?.let { addedFriendIds.contains(it.id) } ?: false,
      onToggleAdd = {
        previewPerson?.let(onToggleAddFriend)
      },
      onViewFullProfile = { person ->
        previewPerson = null
        fullProfilePerson = person
      },
      onSendRobux = { person -> handleSendRobuxRequest(person) },
      onDismiss = { previewPerson = null },
    )

    FullProfileScreenOverlay(
      person = fullProfilePerson,
      isAdded = fullProfilePerson?.let { addedFriendIds.contains(it.id) } ?: false,
      onToggleAdd = {
        fullProfilePerson?.let(onToggleAddFriend)
      },
      onSendRobux = { person -> handleSendRobuxRequest(person) },
      onGameClick = onGameClick,
      onDismiss = { fullProfilePerson = null },
    )

    MarketplaceItemDetailOverlay(
      item = selectedMarketplaceItem,
      onOpenRobloxMarketplace = { item ->
        confirmOpenRobloxItem = item
      },
      onDismiss = { selectedMarketplaceItem = null },
    )

    ExternalPurchaseConfirmDialog(
      item = confirmOpenRobloxItem,
      onConfirmOpenRoblox = { item ->
        confirmOpenRobloxItem = null
        selectedMarketplaceItem = null
        runCatching {
          val intent = android.content.Intent(
            android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse(item.externalRobloxUrl),
          ).apply { addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK) }
          searchContext.startActivity(intent)
        }
      },
      onDismiss = { confirmOpenRobloxItem = null },
    )
  }
}

@Composable
private fun SearchLandingContent(
  recentlyVisited: List<RobloxExperience>,
  trendingPh: List<RobloxExperience>,
  onSuggestionClick: (String) -> Unit,
  onGameClick: (RobloxExperience) -> Unit,
  onPersonClick: (RobloxPerson) -> Unit,
  onMarketplaceClick: (RobloxMarketplaceItem) -> Unit,
  onSeeTab: (SearchCategoryTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val recentList = remember(recentlyVisited) {
    (recentlyVisited + DefaultRobloxCatalog.bloxFruits).distinctBy { it.title }
  }

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
  ) {
    // "Try searching for"
    item(key = "try_searching") {
      Text(
        text = stringResource(R.string.search_try_searching_for),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        modifier = Modifier.padding(horizontal = 18.dp),
      )
      Spacer(modifier = Modifier.height(14.dp))

      LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(DefaultRobloxCatalog.trySearchingSuggestions, key = { it }) { suggestion ->
          Surface(
            shape = RoundedCornerShape(50),
            color = RobloxCardDark,
            border = BorderStroke(1.dp, RobloxBorder.copy(alpha = 0.5f)),
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable { onSuggestionClick(suggestion) }
              .testTag("suggestion_$suggestion"),
          ) {
            Text(
              text = suggestion,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 15.sp,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }

    // "Recently Visited"
    item(key = "recently_visited") {
      Text(
        text = stringResource(R.string.search_recently_visited),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        modifier = Modifier.padding(horizontal = 18.dp),
      )
      Spacer(modifier = Modifier.height(12.dp))

      LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(recentList, key = { "rec_${it.id}_${it.title}" }) { exp ->
          Column(
            modifier = Modifier
              .width(120.dp)
              .clickable { onGameClick(exp) },
          ) {
            RobloxMediaImage(
              imageUrl = exp.iconUrl,
              fallbackRes = exp.localImageRes,
              contentDescription = exp.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = exp.title,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.5.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.ThumbUp,
                contentDescription = null,
                tint = RobloxTextSecondary,
                modifier = Modifier.size(13.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = exp.ratingPercent,
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 13.sp,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Icon(
                imageVector = Icons.Outlined.Group,
                contentDescription = null,
                tint = RobloxTextSecondary,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = exp.compactActive,
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 13.sp,
                maxLines = 1,
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(26.dp))
    }

    // "Trending Games in Philippines"
    item(key = "trending_ph") {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.section_trending_ph),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 19.sp,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = stringResource(R.string.action_view_all),
          color = RobloxAccentBlue,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.5.sp,
          modifier = Modifier.clickable { onSeeTab(SearchCategoryTab.GAMES) },
        )
      }
      Spacer(modifier = Modifier.height(12.dp))

      LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(trendingPh, key = { "tr_${it.id}_${it.title}" }) { exp ->
          Column(
            modifier = Modifier
              .width(154.dp)
              .clickable { onGameClick(exp) },
          ) {
            RobloxMediaImage(
              imageUrl = exp.bannerUrl ?: exp.iconUrl,
              fallbackRes = exp.localImageRes,
              contentDescription = exp.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp)),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = exp.title,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.ThumbUp,
                contentDescription = null,
                tint = RobloxTextSecondary,
                modifier = Modifier.size(12.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = exp.ratingPercent,
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 12.sp,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = exp.activeCount,
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 12.sp,
                maxLines = 1,
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(26.dp))
    }

    // People preview row
    item(key = "landing_people") {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.search_tab_people),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 19.sp,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = stringResource(R.string.action_view_all),
          color = RobloxAccentBlue,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.5.sp,
          modifier = Modifier.clickable { onSeeTab(SearchCategoryTab.PEOPLE) },
        )
      }
      Spacer(modifier = Modifier.height(12.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        items(DefaultRobloxCatalog.localPeople, key = { "lp_${it.id}" }) { person ->
          Column(
            modifier = Modifier
              .width(78.dp)
              .clickable { onPersonClick(person) },
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            RobloxMediaImage(
              imageUrl = person.avatarUrl,
              fallbackRes = person.localAvatarRes,
              contentDescription = person.displayName,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(RobloxSurfaceElevated),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = person.displayName,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.5.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(26.dp))
    }

    // Marketplace preview row
    item(key = "landing_market") {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.search_tab_marketplace),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 19.sp,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = stringResource(R.string.action_view_all),
          color = RobloxAccentBlue,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.5.sp,
          modifier = Modifier.clickable { onSeeTab(SearchCategoryTab.MARKETPLACE) },
        )
      }
      Spacer(modifier = Modifier.height(12.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(DefaultRobloxCatalog.localMarketplace, key = { "lm_${it.id}" }) { item ->
          MarketplaceSearchCard(
            item = item,
            onClick = { onMarketplaceClick(item) },
            modifier = Modifier.width(116.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SearchResultsContent(
  selectedTab: SearchCategoryTab,
  results: GlobalSearchResults,
  isSearching: Boolean,
  addedFriendIds: Set<Long>,
  onToggleAddFriend: (RobloxPerson) -> Unit,
  onGameClick: (RobloxExperience) -> Unit,
  onPersonClick: (RobloxPerson) -> Unit,
  onMarketplaceClick: (RobloxMarketplaceItem) -> Unit,
  onSeeTab: (SearchCategoryTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showPeople = selectedTab == SearchCategoryTab.TOP || selectedTab == SearchCategoryTab.PEOPLE
  val showGames = selectedTab == SearchCategoryTab.TOP || selectedTab == SearchCategoryTab.GAMES
  val showMarket = selectedTab == SearchCategoryTab.TOP || selectedTab == SearchCategoryTab.MARKETPLACE

  val expToShow = if (selectedTab == SearchCategoryTab.TOP) results.experiences.take(6) else results.experiences
  val peopleToShow = if (selectedTab == SearchCategoryTab.TOP) results.people.take(10) else results.people
  val marketToShow = if (selectedTab == SearchCategoryTab.TOP) results.marketplace.take(6) else results.marketplace

  val hasAny =
    (showPeople && peopleToShow.isNotEmpty()) ||
      (showGames && expToShow.isNotEmpty()) ||
      (showMarket && marketToShow.isNotEmpty())

  if (!hasAny && !isSearching) {
    Box(
      modifier = modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = stringResource(R.string.search_no_results),
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 15.sp,
      )
    }
    return
  }

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. People section: horizontal avatars with '+' in TOP tab (video 00:19-00:22);
    // full-body profile cards in PEOPLE tab (video 00:29)
    if (showPeople && peopleToShow.isNotEmpty()) {
      if (selectedTab == SearchCategoryTab.TOP) {
        item(key = "res_people_top_hdr") {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSeeTab(SearchCategoryTab.PEOPLE) }
              .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.search_tab_people),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = null,
              tint = RobloxTextPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        item(key = "res_people_top_row") {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            items(peopleToShow, key = { "top_p_${it.id}_${it.username}" }) { person ->
              val isAdded = addedFriendIds.contains(person.id)
              Column(
                modifier = Modifier
                  .width(96.dp)
                  .clickable { onPersonClick(person) },
              ) {
                Box(modifier = Modifier.size(78.dp)) {
                  RobloxMediaImage(
                    imageUrl = person.avatarUrl,
                    fallbackRes = person.localAvatarRes,
                    contentDescription = person.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                      .size(74.dp)
                      .clip(CircleShape)
                      .background(RobloxSurfaceElevated),
                  )
                  Surface(
                    shape = CircleShape,
                    color = if (isAdded) RobloxAccentBlue else Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                      .align(Alignment.BottomEnd)
                      .size(28.dp)
                      .clip(CircleShape)
                      .clickable { onToggleAddFriend(person) },
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = if (isAdded) Icons.Filled.Check else Icons.Filled.Add,
                        contentDescription = stringResource(R.string.action_add),
                        tint = if (isAdded) Color.White else Color.Black,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = person.displayName,
                    color = RobloxTextPrimary,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (person.isVerified) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                      imageVector = Icons.Filled.Verified,
                      contentDescription = null,
                      tint = RobloxAccentBlue,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
                Text(
                  text = person.username,
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 12.5.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      } else {
        // Dedicated People Tab: Full-body Avatar Card matching video 00:29
        items(peopleToShow, key = { "people_card_${it.id}_${it.username}" }) { person ->
          val isAdded = addedFriendIds.contains(person.id)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 18.dp)
              .clickable { onPersonClick(person) },
          ) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = RobloxCardDark,
              modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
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
                  imageUrl = person.fullAvatarUrl ?: person.avatarUrl,
                  fallbackRes = person.localAvatarRes,
                  contentDescription = person.displayName,
                  contentScale = ContentScale.Fit,
                  modifier = Modifier
                    .align(Alignment.Center)
                    .size(200.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = person.displayName,
                    color = RobloxTextPrimary,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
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
              Spacer(modifier = Modifier.width(12.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isAdded) RobloxAccentBlue else RobloxButtonElevated,
                modifier = Modifier
                  .width(112.dp)
                  .height(38.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onToggleAddFriend(person) },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  if (isAdded) {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = stringResource(R.string.action_added),
                      tint = Color.White,
                      modifier = Modifier.size(18.dp),
                    )
                  } else {
                    Icon(
                      imageVector = Icons.Filled.PersonAddAlt1,
                      contentDescription = stringResource(R.string.action_add),
                      tint = RobloxTextPrimary,
                      modifier = Modifier.size(19.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // 2. Games section
    if (showGames && expToShow.isNotEmpty()) {
      if (selectedTab == SearchCategoryTab.TOP) {
        item(key = "res_exp_hdr") {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSeeTab(SearchCategoryTab.GAMES) }
              .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.search_tab_games),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = null,
              tint = RobloxTextPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      val expRows = expToShow.chunked(2)
      items(expRows.size, key = { "exprow_$it" }) { rowIdx ->
        val pair = expRows[rowIdx]
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          pair.forEach { exp ->
            SearchExperienceGridCard(
              experience = exp,
              onClick = { onGameClick(exp) },
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }

    // 3. Marketplace section
    if (showMarket && marketToShow.isNotEmpty()) {
      if (selectedTab == SearchCategoryTab.TOP) {
        item(key = "res_mkt_hdr") {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSeeTab(SearchCategoryTab.MARKETPLACE) }
              .padding(horizontal = 18.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.search_tab_marketplace),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
              contentDescription = null,
              tint = RobloxTextPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }

      val mktRows = marketToShow.chunked(3)
      items(mktRows.size, key = { "mktrow_$it" }) { rowIdx ->
        val chunk = mktRows[rowIdx]
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          chunk.forEach { item ->
            MarketplaceSearchCard(
              item = item,
              onClick = { onMarketplaceClick(item) },
              modifier = Modifier.weight(1f),
            )
          }
          repeat(3 - chunk.size) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun SearchExperienceGridCard(
  experience: RobloxExperience,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.clickable(onClick = onClick),
  ) {
    RobloxMediaImage(
      imageUrl = experience.bannerUrl ?: experience.iconUrl,
      fallbackRes = experience.localImageRes,
      contentDescription = experience.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(RoundedCornerShape(10.dp))
        .background(RobloxSurfaceElevated),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = experience.title,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Filled.ThumbUp,
        contentDescription = null,
        tint = RobloxTextSecondary,
        modifier = Modifier.size(12.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = experience.ratingPercent,
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 12.sp,
      )
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.Outlined.Group,
        contentDescription = null,
        tint = RobloxTextSecondary,
        modifier = Modifier.size(13.dp),
      )
      Spacer(modifier = Modifier.width(3.dp))
      Text(
        text = experience.compactActive,
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 12.sp,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun MarketplaceSearchCard(
  item: RobloxMarketplaceItem,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.clickable(onClick = onClick)) {
    RobloxMediaImage(
      imageUrl = item.imageUrl,
      fallbackRes = item.localImageRes,
      contentDescription = item.name,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .clip(RoundedCornerShape(10.dp))
        .background(RobloxSurfaceElevated),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = item.name,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = item.creatorName,
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 11.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
      )
      Spacer(modifier = Modifier.width(3.dp))
      Icon(
        imageVector = Icons.Filled.CheckBox,
        contentDescription = null,
        tint = RobloxAccentBlue,
        modifier = Modifier.size(12.dp),
      )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (!item.priceText.equals("Free", ignoreCase = true)) {
        RobuxCoinIcon(sizeDp = 13.dp, tint = RobloxTextPrimary)
        Spacer(modifier = Modifier.width(4.dp))
      }
      Text(
        text = item.priceText,
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
      )
    }
  }
}

@Composable
private fun MarketplaceItemDetailOverlay(
  item: RobloxMarketplaceItem?,
  onOpenRobloxMarketplace: (RobloxMarketplaceItem) -> Unit,
  onDismiss: () -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    AnimatedVisibility(visible = item != null, enter = fadeIn(), exit = fadeOut()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.6f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          ),
      )
    }
    AnimatedVisibility(
      visible = item != null,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      if (item != null) {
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
              .padding(horizontal = 20.dp, vertical = 14.dp),
          ) {
            Box(
              modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(38.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(RobloxTextSecondary.copy(alpha = 0.45f)),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Top) {
              RobloxMediaImage(
                imageUrl = item.imageUrl,
                fallbackRes = item.localImageRes,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(86.dp)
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
                Text(
                  text = stringResource(R.string.detail_by_creator, item.creatorName) + " · #${item.id}",
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  if (!item.priceText.equals("Free", ignoreCase = true) && !item.priceText.equals("Offsale", ignoreCase = true)) {
                    RobuxCoinIcon(sizeDp = 16.dp, tint = RobloxTextPrimary)
                    Spacer(modifier = Modifier.width(5.dp))
                  }
                  Text(
                    text = item.priceText,
                    color = RobloxTextPrimary,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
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
            if (item.description.isNotBlank()) {
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = item.description,
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = RobloxAccentBlue,
              modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onOpenRobloxMarketplace(item) },
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = stringResource(R.string.catalog_open_roblox),
                  color = Color.White,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.5.sp,
                )
              }
            }
          }
        }
      }
    }
  }
}
