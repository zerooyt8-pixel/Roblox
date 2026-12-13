package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppSettingsData
import com.example.model.RobloxPerson
import com.example.model.StoreCurrency
import com.example.ui.components.RobloxPlusHexIcon
import com.example.ui.components.RobuxCoinIcon
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxButtonElevated
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

private data class RobuxPackage(
  val amount: String,
  val phpPrice: Double,
  val compactThousands: Boolean = false,
  val highlighted: Boolean = false,
)

private val robuxPackages = listOf(
  RobuxPackage("22,500", 13600.0, compactThousands = true),
  RobuxPackage("10,000", 6800.0),
  RobuxPackage("4,500", 3400.0),
  RobuxPackage("3,150", 1990.0),
  RobuxPackage("2,200", 1700.0),
  RobuxPackage("1,700", 13600.0 / 10.0),
  RobuxPackage("1,200", 1020.0),
  RobuxPackage("800", 680.0),
  RobuxPackage("560", 490.0, highlighted = true),
  RobuxPackage("400", 350.0),
  RobuxPackage("80", 70.0),
  RobuxPackage("40", 35.0),
)

private data class PlusPlan(
  val titleRes: Int,
  val oldPhpPrice: Double?,
  val phpPrice: Double,
  val valueDescRes: Int?,
  val perks: List<Pair<PlusPerkIcon, Int>>,
)

private enum class PlusPerkIcon {
  TAG,
  CONTROLLER,
  ROBUX,
  BRUSH,
  PLUS_HEX,
  PIGGY_BANK,
}

private val plusPlans = listOf(
  PlusPlan(
    titleRes = R.string.plus_title,
    oldPhpPrice = null,
    phpPrice = 350.0,
    valueDescRes = null,
    perks = listOf(
      PlusPerkIcon.TAG to R.string.plus_perk_discount,
      PlusPerkIcon.CONTROLLER to R.string.plus_perk_servers,
      PlusPerkIcon.ROBUX to R.string.plus_perk_send,
      PlusPerkIcon.BRUSH to R.string.plus_perk_customize,
    ),
  ),
  PlusPlan(
    titleRes = R.string.plus_500_title,
    oldPhpPrice = 700.0,
    phpPrice = 620.0,
    valueDescRes = R.string.plus_500_value,
    perks = listOf(
      PlusPerkIcon.PLUS_HEX to R.string.plus_everything_in_plus,
      PlusPerkIcon.ROBUX to R.string.plus_500_robux,
      PlusPerkIcon.PIGGY_BANK to R.string.plus_500_value,
    ),
  ),
  PlusPlan(
    titleRes = R.string.plus_1000_title,
    oldPhpPrice = 1030.0,
    phpPrice = 890.0,
    valueDescRes = R.string.plus_1000_value,
    perks = listOf(
      PlusPerkIcon.PLUS_HEX to R.string.plus_everything_in_plus,
      PlusPerkIcon.ROBUX to R.string.plus_1000_robux,
      PlusPerkIcon.PIGGY_BANK to R.string.plus_1000_value,
    ),
  ),
  PlusPlan(
    titleRes = R.string.plus_2000_title,
    oldPhpPrice = 1710.0,
    phpPrice = 1500.0,
    valueDescRes = R.string.plus_2000_value,
    perks = listOf(
      PlusPerkIcon.PLUS_HEX to R.string.plus_everything_in_plus,
      PlusPerkIcon.ROBUX to R.string.plus_2000_robux,
      PlusPerkIcon.PIGGY_BANK to R.string.plus_2000_value,
    ),
  ),
)

private val plusPlanRobuxBonus = listOf(0L, 500L, 1000L, 2000L)

@Composable
fun RobuxStoreScreen(
  settings: AppSettingsData,
  friendsList: List<RobloxPerson>,
  onRunTimedLoading: (Long, () -> Unit) -> Unit,
  onRequestSendRobux: (RobloxPerson) -> Unit,
  onPurchaseGranted: (robuxAward: Long, grantsPlus: Boolean) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val expandedFaq = remember { mutableStateMapOf<Int, Boolean>() }
  val currency = settings.currency
  var showSendSearch by remember { mutableStateOf(false) }
  var pendingCheckoutItem by remember { mutableStateOf<GooglePlayPurchaseItem?>(null) }
  var showCancelledDialog by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize()) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(RobloxBackground)
      .statusBarsPadding()
      .navigationBarsPadding(),
  ) {
    // Top Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .padding(start = 8.dp, end = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onClose,
        modifier = Modifier.testTag("robux_store_close"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(R.string.cd_close),
          tint = RobloxTextSecondary,
          modifier = Modifier.size(26.dp),
        )
      }

      Spacer(modifier = Modifier.width(6.dp))
      RobuxCoinIcon(sizeDp = 22.dp, tint = RobloxTextPrimary)
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = settings.navbarRobuxDisplay,
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
      )

      Spacer(modifier = Modifier.weight(1f))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = RobloxSurfaceElevated,
        modifier = Modifier
          .clip(RoundedCornerShape(10.dp))
          .clickable { onRunTimedLoading(2000L) { showSendSearch = true } }
          .testTag("robux_send_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.FileUpload,
            contentDescription = null,
            tint = RobloxTextPrimary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_send),
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
          )
        }
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(bottom = 28.dp),
    ) {
      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = stringResource(R.string.robux_packages_title),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        modifier = Modifier.padding(horizontal = 18.dp),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = buildAnnotatedString {
          append(stringResource(R.string.robux_terms_prefix))
          withStyle(SpanStyle(color = RobloxTextPrimary, fontWeight = FontWeight.Bold)) {
            append(stringResource(R.string.robux_terms_bold))
          }
          append(stringResource(R.string.robux_terms_suffix))
        },
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        modifier = Modifier.padding(horizontal = 18.dp),
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Packages Card
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = RobloxCardDark,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          robuxPackages.forEach { pkg ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RobuxCoinIcon(sizeDp = 18.dp, tint = RobloxTextPrimary)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = pkg.amount,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
              )
              if (pkg.highlighted) {
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                  shape = RoundedCornerShape(50),
                  color = RobloxBackground,
                  border = BorderStroke(1.dp, RobloxBorder),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Stars,
                      contentDescription = null,
                      tint = RobloxTextPrimary,
                      modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = stringResource(R.string.badge_for_you),
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Medium,
                      fontSize = 12.sp,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.weight(1f))

              val formattedPkgPrice = currency.formatAmount(pkg.phpPrice, pkg.compactThousands)
              val parsedRobux = pkg.amount.replace(",", "").toLongOrNull() ?: 0L
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (pkg.highlighted) RobloxAccentBlue else RobloxButtonElevated,
                modifier = Modifier
                  .width(114.dp)
                  .height(42.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    pendingCheckoutItem = GooglePlayPurchaseItem(
                      title = "${pkg.amount} Robux",
                      subtitle = "Roblox",
                      priceDisplay = formattedPkgPrice,
                      robuxAward = parsedRobux,
                      grantsPlus = false,
                    )
                  }
                  .testTag("robux_pkg_${pkg.amount}"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = formattedPkgPrice,
                    color = if (pkg.highlighted) Color.White else RobloxTextPrimary,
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

      Spacer(modifier = Modifier.height(28.dp))

      // New on Roblox header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        RobloxPlusHexIcon(tint = RobloxTextPrimary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.new_on_roblox),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
          text = stringResource(R.string.learn_more),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 14.5.sp,
          textDecoration = TextDecoration.Underline,
          modifier = Modifier.clickable { },
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Plus Carousel
      val pagerState = rememberPagerState(pageCount = { plusPlans.size })
      HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(start = 18.dp, end = 34.dp),
        pageSpacing = 12.dp,
        modifier = Modifier.fillMaxWidth(),
      ) { page ->
        val plan = plusPlans[page]
        val planTitle = stringResource(plan.titleRes)
        val planPrice = currency.formatAmount(plan.phpPrice)
        PlusPlanCard(
          plan = plan,
          currency = currency,
          onSubscribe = {
            pendingCheckoutItem = GooglePlayPurchaseItem(
              title = planTitle,
              subtitle = "Roblox Monthly Subscription",
              priceDisplay = "$planPrice/mo",
              robuxAward = plusPlanRobuxBonus.getOrElse(page) { 0L },
              grantsPlus = true,
            )
          },
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        repeat(plusPlans.size) { idx ->
          val active = pagerState.currentPage == idx
          Box(
            modifier = Modifier
              .padding(horizontal = 4.dp)
              .size(6.dp)
              .clip(CircleShape)
              .background(if (active) RobloxTextSecondary else RobloxSurfaceElevated),
          )
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      Text(
        text = stringResource(R.string.more_ways_robux),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        modifier = Modifier.padding(horizontal = 18.dp),
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Gift Card
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = RobloxBackground,
        border = BorderStroke(1.dp, RobloxBorder),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = stringResource(R.string.gift_card_title),
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = stringResource(R.string.gift_card_desc),
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 14.5.sp,
            lineHeight = 20.sp,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = RobloxButtonElevated,
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable {
                pendingCheckoutItem = GooglePlayPurchaseItem(
                  title = "1,000 Robux Gift Card",
                  subtitle = "Roblox (+25% Bonus)",
                  priceDisplay = currency.formatAmount(500.0),
                  robuxAward = 1000L,
                  grantsPlus = false,
                )
              }
              .testTag("gift_card_buy_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = stringResource(R.string.action_buy),
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      Text(
        text = stringResource(R.string.faq_title),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        modifier = Modifier.padding(horizontal = 18.dp),
      )

      Spacer(modifier = Modifier.height(14.dp))

      val faqs = listOf(
        R.string.faq_q1 to R.string.faq_a1,
        R.string.faq_q2 to R.string.faq_a2,
        R.string.faq_q3 to R.string.faq_a3,
      )
      Column(
        modifier = Modifier.padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        faqs.forEachIndexed { index, (qRes, aRes) ->
          val isOpen = expandedFaq[index] == true
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = RobloxBackground,
            border = BorderStroke(1.dp, RobloxBorder),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { expandedFaq[index] = !isOpen },
          ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(qRes),
                  color = RobloxTextPrimary,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.5.sp,
                  modifier = Modifier.weight(1f),
                )
                Icon(
                  imageVector = if (isOpen) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                  contentDescription = null,
                  tint = RobloxTextPrimary,
                )
              }
              AnimatedVisibility(visible = isOpen) {
                Text(
                  text = stringResource(aRes),
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 13.5.sp,
                  lineHeight = 19.sp,
                  modifier = Modifier.padding(top = 10.dp),
                )
              }
            }
          }
        }
      }
    }
  }

    SendRobuxSearchOverlay(
      visible = showSendSearch,
      settings = settings,
      friendsList = friendsList,
      onSelectUser = { person ->
        showSendSearch = false
        onRequestSendRobux(person)
      },
      onClose = { showSendSearch = false },
    )

    GooglePlayCheckoutOverlay(
      item = pendingCheckoutItem,
      accountEmail = "kenelitee@gmail.com",
      onPurchaseSuccess = { purchased ->
        pendingCheckoutItem = null
        onPurchaseGranted(purchased.robuxAward, purchased.grantsPlus)
      },
      onPurchaseCancelled = {
        pendingCheckoutItem = null
        showCancelledDialog = true
      },
    )

    PurchaseNotCompletedDialog(
      visible = showCancelledDialog,
      onDismiss = { showCancelledDialog = false },
    )
  }
}

@Composable
private fun PlusPlanCard(
  plan: PlusPlan,
  currency: StoreCurrency,
  onSubscribe: () -> Unit,
) {
  val formattedPrice = currency.formatAmount(plan.phpPrice)
  val formattedOldPrice = plan.oldPhpPrice?.let { currency.formatAmount(it) }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = RobloxBackground,
    border = BorderStroke(1.dp, RobloxBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(plan.titleRes),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          modifier = Modifier.weight(1f),
        )
        if (formattedOldPrice != null) {
          Text(
            text = formattedOldPrice,
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 14.5.sp,
            textDecoration = TextDecoration.LineThrough,
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
          text = formattedPrice,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        plan.perks.forEach { (iconType, textRes) ->
          val perkLabel = if (iconType == PlusPerkIcon.PIGGY_BANK && formattedOldPrice != null) {
            "$formattedOldPrice total value"
          } else {
            stringResource(textRes)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            when (iconType) {
              PlusPerkIcon.TAG -> PerkIcon(Icons.Outlined.LocalOffer)
              PlusPerkIcon.CONTROLLER -> PerkIcon(Icons.Outlined.SportsEsports)
              PlusPerkIcon.BRUSH -> PerkIcon(Icons.Outlined.Brush)
              PlusPerkIcon.PIGGY_BANK -> PerkIcon(Icons.Outlined.Savings)
              PlusPerkIcon.ROBUX -> RobuxCoinIcon(sizeDp = 18.dp, tint = RobloxTextPrimary)
              PlusPerkIcon.PLUS_HEX -> RobloxPlusHexIcon(tint = RobloxTextPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = perkLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 14.5.sp,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = RobloxButtonElevated,
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable(onClick = onSubscribe),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = "$formattedPrice/month",
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
          )
        }
      }
    }
  }
}

@Composable
private fun PerkIcon(icon: ImageVector) {
  Icon(
    imageVector = icon,
    contentDescription = null,
    tint = RobloxTextPrimary,
    modifier = Modifier.size(18.dp),
  )
}
