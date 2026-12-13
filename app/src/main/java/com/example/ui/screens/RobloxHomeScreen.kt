package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DefaultRobloxCatalog
import com.example.model.HomeFeedSection
import com.example.model.RobloxExperience
import com.example.network.RobloxApiClient
import com.example.ui.components.AddFriendsIcon
import com.example.ui.components.HamburgerMenuWithBadgeIcon
import com.example.ui.components.RobloxMediaImage
import com.example.ui.components.RobloxWordmark
import com.example.ui.components.RobuxCoinIcon
import com.example.ui.components.ShareQrIcon
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSheetBackground
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class HomeTopTab {
  FOR_YOU,
  CHARTS,
  PLUS,
}

enum class HomeBottomTab {
  HOME,
  MOMENTS,
  CHAT,
  ME,
}

private data class SpawnEffectCard(
  val id: String,
  val name: String,
  val primaryColor: Color,
  val secondaryColor: Color,
  val kind: Int,
)

private val spawnEffectCards = listOf(
  SpawnEffectCard("phoenix", "Phoenix Rising", Color(0xFFFF8C24), Color(0xFFFFE066), 0),
  SpawnEffectCard("sunring", "Sunring", Color(0xFFFFD84D), Color(0xFFFFF4B8), 1),
  SpawnEffectCard("violet", "Violet Halo", Color(0xFF9F5BFF), Color(0xFFD88CFF), 2),
)

private val featuredPlsWaitExp = RobloxExperience(
  id = 8737602449L,
  title = "[🤑WORKS] PLS WAIT 💸",
  subtitle = "By X Studios · Donation Showcase",
  ratingPercent = "91%",
  activeCount = "42K active",
  compactActive = "42K",
  localImageRes = R.drawable.thumb_steal_an_egg,
  creatorName = "X Studios",
  genre = "Social",
)

private val lineForHolidayExp = RobloxExperience(
  id = 91023411L,
  title = "Line For Holiday UGC …",
  subtitle = "Claim limited holiday accessories",
  ratingPercent = "76%",
  activeCount = "18K active",
  compactActive = "18K",
  localImageRes = R.drawable.img_holiday_ugc_card,
  creatorName = "Holiday UGC",
  genre = "Simulation",
)

private val popularWithPlusList = listOf(
  RobloxExperience(
    id = 192800L,
    title = "Work at a Pizza Place",
    subtitle = "Cook pizzas, deliver orders & earn coins",
    ratingPercent = "90%",
    activeCount = "31K active",
    compactActive = "31K",
    localImageRes = R.drawable.thumb_throw_an_egg,
    creatorName = "Dued1",
    genre = "Roleplay",
  ),
  RobloxExperience(
    id = 621129760L,
    title = "Boxing Beta!",
    subtitle = "Fast-paced boxing arena with Plus perks",
    ratingPercent = "88%",
    activeCount = "14K active",
    compactActive = "14K",
    localImageRes = R.drawable.thumb_anime_pixel_legends,
    creatorName = "Sketchy Studios",
    genre = "Fighting",
  ),
  DefaultRobloxCatalog.bloxFruits,
)

@Composable
fun RobloxHomeScreen(
  selectedTopTab: HomeTopTab,
  recentlyVisited: List<RobloxExperience>,
  hasPlusBadge: Boolean,
  selectedSpawnEffectId: String,
  onSelectSpawnEffect: (String) -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenRobuxStore: () -> Unit,
  onOpenAddFriends: () -> Unit,
  onOpenSubscribePlus: () -> Unit,
  onSelectTopTab: (HomeTopTab) -> Unit,
  onGameClick: (RobloxExperience) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedRegionCode by remember { mutableStateOf("PH") }
  var selectedRegionLabel by remember { mutableStateOf("Philippines") }
  var selectedDeviceLabel by remember { mutableStateOf("Standard Phone") }
  var liveSections by remember { mutableStateOf<List<HomeFeedSection>>(emptyList()) }

  LaunchedEffect(selectedRegionCode) {
    val fetched = RobloxApiClient.fetchDiscoverSorts(country = selectedRegionCode)
    if (fetched.isNotEmpty()) {
      liveSections = fetched
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(RobloxBackground)
      .statusBarsPadding(),
  ) {
    HomeHeaderBar(
      onOpenDrawer = onOpenDrawer,
      onOpenSearch = onOpenSearch,
      onOpenRobuxStore = onOpenRobuxStore,
    )

    HomeTopTabs(
      selectedTab = selectedTopTab,
      onSelectTab = onSelectTopTab,
    )

    when (selectedTopTab) {
      HomeTopTab.FOR_YOU -> ForYouScrollFeed(
        recentlyVisited = recentlyVisited,
        liveSections = liveSections,
        onOpenAddFriends = onOpenAddFriends,
        onGameClick = onGameClick,
        modifier = Modifier.weight(1f),
      )

      HomeTopTab.CHARTS -> ChartsScrollFeed(
        liveSections = liveSections,
        selectedDeviceLabel = selectedDeviceLabel,
        selectedRegionLabel = selectedRegionLabel,
        onSelectDevice = { selectedDeviceLabel = it },
        onSelectRegion = { code, label ->
          selectedRegionCode = code
          selectedRegionLabel = label
        },
        onGameClick = onGameClick,
        modifier = Modifier.weight(1f),
      )

      HomeTopTab.PLUS -> PlusHomeFeed(
        hasPlusBadge = hasPlusBadge,
        selectedSpawnEffectId = selectedSpawnEffectId,
        onSelectSpawnEffect = { id ->
          if (hasPlusBadge) {
            onSelectSpawnEffect(id)
          } else {
            onOpenSubscribePlus()
          }
        },
        onSubscribePlus = onOpenSubscribePlus,
        onGameClick = onGameClick,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun ForYouScrollFeed(
  recentlyVisited: List<RobloxExperience>,
  liveSections: List<HomeFeedSection>,
  onOpenAddFriends: () -> Unit,
  onGameClick: (RobloxExperience) -> Unit,
  modifier: Modifier = Modifier,
) {
  val continueList = remember(recentlyVisited) {
    (recentlyVisited + DefaultRobloxCatalog.bloxFruits + DefaultRobloxCatalog.popularExperiences)
      .distinctBy { it.title }
  }
  val trendingTitle = stringResource(R.string.section_trending_ph)
  val todaysPicksTitle = stringResource(R.string.section_todays_picks)
  val popularTitle = stringResource(R.string.section_popular_experiences)

  val curatedSections = remember(trendingTitle, todaysPicksTitle, popularTitle) {
    listOf(
      HomeFeedSection("trending_ph", trendingTitle, DefaultRobloxCatalog.trendingPhilippines),
      HomeFeedSection("todays_picks", todaysPicksTitle, DefaultRobloxCatalog.todaysPicks),
      HomeFeedSection("popular_exp", popularTitle, DefaultRobloxCatalog.popularExperiences),
    )
  }

  val extraSections = remember(curatedSections, liveSections) {
    val combined = mutableListOf<HomeFeedSection>()
    combined.addAll(curatedSections)
    liveSections.forEach { live ->
      if (combined.none { it.title.equals(live.title, ignoreCase = true) }) {
        combined.add(live)
      }
    }
    combined
  }

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    item(key = "quick_actions") {
      FriendsQuickActionsRow(onOpenAddFriends = onOpenAddFriends)
    }

    item(key = "recommended_header") {
      Text(
        text = stringResource(R.string.section_recommended),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        modifier = Modifier.padding(horizontal = 20.dp),
      )
      Spacer(modifier = Modifier.height(14.dp))
    }

    item(key = "recommended_featured") {
      FeaturedDonationBannerCard(
        experience = featuredPlsWaitExp,
        onClick = { onGameClick(featuredPlsWaitExp) },
        modifier = Modifier.padding(horizontal = 20.dp),
      )
      Spacer(modifier = Modifier.height(16.dp))
    }

    item(key = "recommended_grid") {
      RecommendedGrid(
        firstCard = lineForHolidayExp,
        secondCard = DefaultRobloxCatalog.animePixelLegends,
        bottomCards = listOf(DefaultRobloxCatalog.snipeForAnimals, DefaultRobloxCatalog.stealAnEgg),
        onGameClick = onGameClick,
        modifier = Modifier.padding(horizontal = 20.dp),
      )
      Spacer(modifier = Modifier.height(26.dp))
    }

    item(key = "continue_section") {
      SectionHeaderRow(
        title = stringResource(R.string.section_continue),
        onClick = { continueList.firstOrNull()?.let(onGameClick) },
      )
      Spacer(modifier = Modifier.height(12.dp))

      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        itemsIndexed(continueList, key = { idx, item -> "cont_${idx}_${item.title}" }) { index, exp ->
          SquareExperienceTile(
            experience = exp,
            onClick = { onGameClick(exp) },
            modifier = if (index == 0) Modifier.testTag("continue_card") else Modifier,
          )
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }

    items(extraSections, key = { it.id }) { section ->
      SectionHeaderRow(
        title = section.title,
        onClick = { section.experiences.firstOrNull()?.let(onGameClick) },
      )
      Spacer(modifier = Modifier.height(12.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(section.experiences, key = { "${section.id}_${it.id}_${it.title}" }) { exp ->
          WideExperienceCarouselCard(
            experience = exp,
            onClick = { onGameClick(exp) },
          )
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun FeaturedDonationBannerCard(
  experience: RobloxExperience,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val hazemAvatarUrl by produceState<String?>(initialValue = null) {
    value = RobloxApiClient.fetchHazemAvatarUrl()
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("featured_recommended_card"),
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = Color(0xFFF6F7F9),
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(14.dp),
      ) {
        Row(
          modifier = Modifier.align(Alignment.TopStart),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "hazem",
            color = Color(0xFF14161A),
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Box(
            modifier = Modifier
              .size(16.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(RobloxAccentBlue),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "✓",
              color = Color.White,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFFDCEBFF),
          modifier = Modifier.align(Alignment.TopEnd),
        ) {
          Text(
            text = "does the robux donation\ngame actually work??",
            color = Color(0xFF3E6598),
            fontFamily = RobloxSansFontFamily,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.CenterStart)
            .padding(top = 18.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = CircleShape,
            color = Color(0xFFA7D4FF),
            modifier = Modifier.size(76.dp),
          ) {
            RobloxMediaImage(
              imageUrl = hazemAvatarUrl,
              fallbackRes = R.drawable.img_hazem_avatar,
              contentDescription = experience.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .clip(CircleShape),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color(0xFFE4E6EB),
            ) {
              Text(
                text = "it actually\nworks...",
                color = Color(0xFF121417),
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                lineHeight = 23.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
              shape = RoundedCornerShape(50),
              color = Color(0xFF0A84FF),
              modifier = Modifier.align(Alignment.End),
            ) {
              Text(
                text = "wait fr??",
                color = Color.White,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
              )
            }
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(7.dp))
    Text(
      text = experience.title,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Filled.ThumbUp,
        contentDescription = null,
        tint = RobloxTextSecondary,
        modifier = Modifier.size(13.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = "${experience.ratingPercent} Rating",
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 13.sp,
      )
    }
  }
}

@Composable
private fun ChartsScrollFeed(
  liveSections: List<HomeFeedSection>,
  selectedDeviceLabel: String,
  selectedRegionLabel: String,
  onSelectDevice: (String) -> Unit,
  onSelectRegion: (String, String) -> Unit,
  onGameClick: (RobloxExperience) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDeviceMenu by remember { mutableStateOf(false) }
  var showRegionMenu by remember { mutableStateOf(false) }

  val topTrending = remember(liveSections) {
    liveSections.firstOrNull()?.experiences ?: DefaultRobloxCatalog.trendingPhilippines
  }
  val upAndComing = remember(liveSections) {
    liveSections.getOrNull(1)?.experiences ?: DefaultRobloxCatalog.todaysPicks
  }
  val topPlayingNow = remember(liveSections) {
    liveSections.getOrNull(2)?.experiences ?: DefaultRobloxCatalog.popularExperiences
  }

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(22.dp),
  ) {
    // Filter Chips Row matching Screenshot_20261213-065010: [Standard Phone v] [Philippines v]
    item(key = "charts_filters") {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box {
          Surface(
            shape = RoundedCornerShape(50),
            color = RobloxCardDark,
            border = BorderStroke(1.dp, RobloxBorder.copy(alpha = 0.7f)),
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable { showDeviceMenu = true },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = selectedDeviceLabel,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = RobloxTextPrimary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          DropdownMenu(
            expanded = showDeviceMenu,
            onDismissRequest = { showDeviceMenu = false },
            containerColor = RobloxSheetBackground,
          ) {
            listOf("Standard Phone", "Tablet", "Desktop", "Console").forEach { dev ->
              DropdownMenuItem(
                text = { Text(dev, color = RobloxTextPrimary, fontFamily = RobloxSansFontFamily) },
                onClick = {
                  onSelectDevice(dev)
                  showDeviceMenu = false
                },
              )
            }
          }
        }

        Box {
          Surface(
            shape = RoundedCornerShape(50),
            color = RobloxCardDark,
            border = BorderStroke(1.dp, RobloxBorder.copy(alpha = 0.7f)),
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable { showRegionMenu = true },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = selectedRegionLabel,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = RobloxTextPrimary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
          DropdownMenu(
            expanded = showRegionMenu,
            onDismissRequest = { showRegionMenu = false },
            containerColor = RobloxSheetBackground,
          ) {
            listOf(
              "PH" to "Philippines",
              "US" to "United States",
              "JP" to "Japan",
              "GB" to "United Kingdom",
              "ALL" to "Global",
            ).forEach { (code, label) ->
              DropdownMenuItem(
                text = { Text(label, color = RobloxTextPrimary, fontFamily = RobloxSansFontFamily) },
                onClick = {
                  onSelectRegion(code, label)
                  showRegionMenu = false
                },
              )
            }
          }
        }
      }
    }

    item(key = "charts_trending") {
      ChartSectionHeaderRow(
        title = stringResource(R.string.charts_top_trending),
        subtitle = null,
        onClick = { topTrending.firstOrNull()?.let(onGameClick) },
      )
      Spacer(modifier = Modifier.height(12.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        itemsIndexed(topTrending, key = { i, item -> "ct_${i}_${item.title}" }) { _, exp ->
          ChartSquareTile(
            experience = exp,
            onClick = { onGameClick(exp) },
          )
        }
      }
    }

    item(key = "charts_up_and_coming") {
      ChartSectionHeaderRow(
        title = stringResource(R.string.charts_up_and_coming),
        subtitle = null,
        onClick = { upAndComing.firstOrNull()?.let(onGameClick) },
      )
      Spacer(modifier = Modifier.height(12.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        itemsIndexed(upAndComing, key = { i, item -> "cu_${i}_${item.title}" }) { _, exp ->
          ChartSquareTile(
            experience = exp,
            onClick = { onGameClick(exp) },
          )
        }
      }
    }

    item(key = "charts_top_playing") {
      ChartSectionHeaderRow(
        title = stringResource(R.string.charts_top_playing),
        subtitle = stringResource(R.string.charts_top_playing_sub),
        onClick = { topPlayingNow.firstOrNull()?.let(onGameClick) },
      )
      Spacer(modifier = Modifier.height(12.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        itemsIndexed(topPlayingNow, key = { i, item -> "cp_${i}_${item.title}" }) { _, exp ->
          ChartSquareTile(
            experience = exp,
            onClick = { onGameClick(exp) },
          )
        }
      }
    }

    if (liveSections.size > 3) {
      items(liveSections.drop(3), key = { it.id }) { section ->
        ChartSectionHeaderRow(
          title = section.title,
          subtitle = null,
          onClick = { section.experiences.firstOrNull()?.let(onGameClick) },
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
          contentPadding = PaddingValues(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(section.experiences, key = { "${section.id}_${it.id}_${it.title}" }) { exp ->
            ChartSquareTile(
              experience = exp,
              onClick = { onGameClick(exp) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PlusHomeFeed(
  hasPlusBadge: Boolean,
  selectedSpawnEffectId: String,
  onSelectSpawnEffect: (String) -> Unit,
  onSubscribePlus: () -> Unit,
  onGameClick: (RobloxExperience) -> Unit,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "plus_glow")
  val pulse by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(2600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "spawn_pulse",
  )

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(bottom = 28.dp),
  ) {
    item(key = "plus_hero_banner") {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color(0xFF1A1E2D),
                Color(0xFF282032),
                Color(0xFF191C28),
                RobloxBackground,
              ),
            ),
          )
          .padding(bottom = 22.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Spacer(modifier = Modifier.height(18.dp))
          Text(
            text = stringResource(R.string.plus_spawn_title),
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            modifier = Modifier.padding(horizontal = 20.dp),
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.plus_spawn_subtitle),
            color = RobloxTextPrimary.copy(alpha = 0.85f),
            fontFamily = RobloxSansFontFamily,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            modifier = Modifier.padding(horizontal = 20.dp),
          )

          Spacer(modifier = Modifier.height(18.dp))

          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(spawnEffectCards, key = { it.id }) { effect ->
              val isEquipped = selectedSpawnEffectId == effect.id
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF22242B),
                border = if (isEquipped) BorderStroke(1.8.dp, RobloxAccentBlue) else BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier
                  .width(142.dp)
                  .height(198.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onSelectSpawnEffect(effect.id) }
                  .testTag("spawn_effect_${effect.id}"),
              ) {
                Box(modifier = Modifier.fillMaxSize()) {
                  SpawnEffectArtworkCanvas(
                    effect = effect,
                    phase = pulse,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(138.dp),
                  )
                  Column(
                    modifier = Modifier
                      .align(Alignment.BottomStart)
                      .fillMaxWidth()
                      .background(
                        Brush.verticalGradient(
                          colors = listOf(Color.Transparent, Color(0xFF22242B), Color(0xFF22242B)),
                        ),
                      )
                      .padding(horizontal = 12.dp, vertical = 12.dp),
                  ) {
                    Text(
                      text = effect.name,
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.5.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = if (isEquipped && hasPlusBadge) "Equipped" else stringResource(R.string.plus_exclusive),
                      color = if (isEquipped && hasPlusBadge) RobloxAccentBlue else RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 12.5.sp,
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (hasPlusBadge) RobloxSurfaceElevated else RobloxAccentBlue,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp)
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onSubscribePlus)
              .testTag("plus_subscribe_cta"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = if (hasPlusBadge) "Roblox Plus Active" else stringResource(R.string.subscribe_to_plus),
                color = if (hasPlusBadge) RobloxTextPrimary else Color.White,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
              )
            }
          }
        }
      }
    }

    item(key = "popular_with_plus") {
      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.popular_with_plus),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          modifier = Modifier.weight(1f),
        )
        Icon(
          imageVector = Icons.Outlined.Info,
          contentDescription = null,
          tint = RobloxTextPrimary,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.height(14.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(popularWithPlusList, key = { "plus_pop_${it.id}" }) { exp ->
          WideExperienceCarouselCard(
            experience = exp,
            onClick = { onGameClick(exp) },
            modifier = Modifier.width(280.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SpawnEffectArtworkCanvas(
  effect: SpawnEffectCard,
  phase: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height * 0.56f
    val pulseScale = 0.94f + 0.08f * sin(phase * 2.0 * PI).toFloat()

    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(effect.primaryColor.copy(alpha = 0.45f), Color.Transparent),
        center = Offset(cx, cy),
        radius = size.minDimension * 0.48f * pulseScale,
      ),
      radius = size.minDimension * 0.48f * pulseScale,
      center = Offset(cx, cy),
    )

    when (effect.kind) {
      0 -> {
        // Phoenix Rising glowing wings
        for (dir in listOf(-1f, 1f)) {
          val wing = Path().apply {
            moveTo(cx, cy + 16.dp.toPx())
            lineTo(cx + dir * 34.dp.toPx(), cy - 28.dp.toPx())
            lineTo(cx + dir * 24.dp.toPx(), cy - 6.dp.toPx())
            lineTo(cx + dir * 42.dp.toPx(), cy - 8.dp.toPx())
            lineTo(cx + dir * 20.dp.toPx(), cy + 20.dp.toPx())
            close()
          }
          drawPath(
            path = wing,
            color = effect.primaryColor.copy(alpha = 0.85f),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }
      1 -> {
        // Sunring radiant golden halo
        val r = size.minDimension * 0.28f * pulseScale
        drawCircle(
          color = effect.secondaryColor,
          radius = r * 0.45f,
          center = Offset(cx, cy),
        )
        drawCircle(
          color = effect.primaryColor,
          radius = r,
          center = Offset(cx, cy),
          style = Stroke(width = 3.dp.toPx()),
        )
        for (i in 0 until 12) {
          val angle = (i * 30.0 + phase * 60.0) * PI / 180.0
          drawLine(
            color = effect.secondaryColor.copy(alpha = 0.7f),
            start = Offset(cx + (r * 0.8f * cos(angle)).toFloat(), cy + (r * 0.8f * sin(angle)).toFloat()),
            end = Offset(cx + (r * 1.45f * cos(angle)).toFloat(), cy + (r * 1.45f * sin(angle)).toFloat()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }
      else -> {
        // Violet Halo rotating ring
        rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
          val r = size.minDimension * 0.30f
          drawCircle(
            color = effect.primaryColor,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 3.5.dp.toPx()),
          )
          drawCircle(
            color = effect.secondaryColor,
            radius = r * 0.68f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.8.dp.toPx()),
          )
        }
      }
    }
  }
}

@Composable
private fun ChartSectionHeaderRow(
  title: String,
  subtitle: String?,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = title,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = null,
          tint = RobloxTextPrimary,
          modifier = Modifier.size(22.dp),
        )
      }
      if (!subtitle.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          color = RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
          fontSize = 13.5.sp,
        )
      }
    }
    Icon(
      imageVector = Icons.Outlined.Info,
      contentDescription = null,
      tint = RobloxTextPrimary,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
private fun ChartSquareTile(
  experience: RobloxExperience,
  onClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .width(114.dp)
      .clickable(onClick = onClick),
  ) {
    RobloxMediaImage(
      imageUrl = experience.iconUrl,
      fallbackRes = experience.localImageRes,
      contentDescription = experience.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .size(114.dp)
        .clip(RoundedCornerShape(12.dp)),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = experience.title,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      maxLines = 2,
      lineHeight = 17.sp,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(3.dp))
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
private fun SectionHeaderRow(
  title: String,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 20.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 20.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f, fill = false),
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

@Composable
private fun SquareExperienceTile(
  experience: RobloxExperience,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .width(104.dp)
      .clickable(onClick = onClick),
  ) {
    RobloxMediaImage(
      imageUrl = experience.iconUrl,
      fallbackRes = experience.localImageRes,
      contentDescription = experience.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .size(104.dp)
        .clip(RoundedCornerShape(10.dp)),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = experience.title,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.5.sp,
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
    }
  }
}

@Composable
private fun WideExperienceCarouselCard(
  experience: RobloxExperience,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .width(168.dp)
      .clickable(onClick = onClick),
  ) {
    RobloxMediaImage(
      imageUrl = experience.bannerUrl ?: experience.iconUrl,
      fallbackRes = experience.localImageRes,
      contentDescription = experience.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(RoundedCornerShape(10.dp)),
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
      Spacer(modifier = Modifier.width(10.dp))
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
private fun HomeHeaderBar(
  onOpenDrawer: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenRobuxStore: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(52.dp)
      .padding(start = 8.dp, end = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(
      onClick = onOpenDrawer,
      modifier = Modifier.testTag("menu_button"),
    ) {
      HamburgerMenuWithBadgeIcon()
    }

    Spacer(modifier = Modifier.width(2.dp))

    RobloxWordmark()

    Spacer(modifier = Modifier.weight(1f))

    IconButton(
      onClick = onOpenSearch,
      modifier = Modifier.testTag("search_button"),
    ) {
      Icon(
        imageVector = Icons.Outlined.Search,
        contentDescription = stringResource(R.string.cd_search),
        tint = RobloxTextPrimary,
        modifier = Modifier.size(26.dp),
      )
    }

    IconButton(
      onClick = onOpenRobuxStore,
      modifier = Modifier.testTag("robux_button"),
    ) {
      RobuxCoinIcon(sizeDp = 23.dp, tint = RobloxTextPrimary)
    }

    IconButton(
      onClick = { },
      modifier = Modifier.testTag("notifications_button"),
    ) {
      Box {
        Icon(
          imageVector = Icons.Outlined.Notifications,
          contentDescription = stringResource(R.string.cd_notifications),
          tint = RobloxTextPrimary,
          modifier = Modifier.size(25.dp),
        )
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .offset(x = 3.dp, y = (-3).dp)
            .size(16.dp)
            .clip(CircleShape)
            .background(RobloxAccentBlue),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.badge_one),
            color = Color.White,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
          )
        }
      }
    }
  }
}

@Composable
private fun HomeTopTabs(
  selectedTab: HomeTopTab,
  onSelectTab: (HomeTopTab) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(modifier = Modifier.fillMaxWidth()) {
      TopTabItem(
        title = stringResource(R.string.tab_for_you),
        selected = selectedTab == HomeTopTab.FOR_YOU,
        onClick = { onSelectTab(HomeTopTab.FOR_YOU) },
        modifier = Modifier
          .weight(1f)
          .testTag("tab_for_you"),
      )
      TopTabItem(
        title = stringResource(R.string.tab_charts),
        selected = selectedTab == HomeTopTab.CHARTS,
        onClick = { onSelectTab(HomeTopTab.CHARTS) },
        modifier = Modifier
          .weight(1f)
          .testTag("tab_charts"),
      )
      TopTabItem(
        title = stringResource(R.string.tab_plus),
        selected = selectedTab == HomeTopTab.PLUS,
        onClick = { onSelectTab(HomeTopTab.PLUS) },
        modifier = Modifier
          .weight(1f)
          .testTag("tab_plus"),
      )
    }
    HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)
  }
}

@Composable
private fun TopTabItem(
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

@Composable
private fun FriendsQuickActionsRow(onOpenAddFriends: () -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp, vertical = 20.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .clickable(onClick = onOpenAddFriends)
        .testTag("add_friends_button"),
    ) {
      Surface(
        shape = CircleShape,
        color = RobloxSurfaceElevated,
        modifier = Modifier.size(64.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          AddFriendsIcon(tint = RobloxTextPrimary)
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.action_add_friends),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
      )
    }

    Spacer(modifier = Modifier.width(14.dp))

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .clickable(onClick = onOpenAddFriends)
        .testTag("share_qr_button"),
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
        text = stringResource(R.string.action_share_qr),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
      )
    }

    Spacer(modifier = Modifier.width(18.dp))

    Text(
      text = buildAnnotatedString {
        withStyle(
          SpanStyle(
            color = RobloxTextPrimary,
            fontWeight = FontWeight.Bold,
          )
        ) {
          append(stringResource(R.string.lets_play_bold))
        }
        withStyle(
          SpanStyle(
            color = RobloxTextSecondary,
            fontWeight = FontWeight.Normal,
          )
        ) {
          append(stringResource(R.string.lets_play_subtitle))
        }
      },
      fontFamily = RobloxSansFontFamily,
      fontSize = 14.sp,
      lineHeight = 20.sp,
      modifier = Modifier.padding(bottom = 18.dp),
    )
  }
}

@Composable
private fun RecommendedGrid(
  firstCard: RobloxExperience,
  secondCard: RobloxExperience,
  bottomCards: List<RobloxExperience>,
  onGameClick: (RobloxExperience) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ExperienceCard(
        experience = firstCard,
        onClick = { onGameClick(firstCard) },
        modifier = Modifier.weight(1f),
      )
      ExperienceCard(
        experience = secondCard,
        onClick = { onGameClick(secondCard) },
        modifier = Modifier.weight(1f),
      )
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      bottomCards.getOrNull(0)?.let { exp ->
        ExperienceCard(
          experience = exp,
          onClick = { onGameClick(exp) },
          modifier = Modifier.weight(1f),
        )
      }
      bottomCards.getOrNull(1)?.let { exp ->
        ExperienceCard(
          experience = exp,
          onClick = { onGameClick(exp) },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun ExperienceCard(
  experience: RobloxExperience,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clickable(onClick = onClick)
      .let { m -> if (experience.testTag != null) m.testTag(experience.testTag) else m },
  ) {
    RobloxMediaImage(
      imageUrl = experience.bannerUrl ?: experience.iconUrl,
      fallbackRes = experience.localImageRes,
      contentDescription = experience.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(RoundedCornerShape(10.dp)),
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = experience.title,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.5.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(2.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Filled.ThumbUp,
        contentDescription = null,
        tint = RobloxTextSecondary,
        modifier = Modifier.size(13.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = "${experience.ratingPercent} Rating",
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
      )
    }
  }
}
