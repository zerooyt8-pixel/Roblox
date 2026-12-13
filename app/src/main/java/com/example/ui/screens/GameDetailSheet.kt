package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.RobloxMediaImage
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxButtonBorder
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSheetBackground
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

data class GameDetailInfo(
  val title: String,
  val subtitle: String,
  val ratingPercent: String,
  val activeCount: String,
  @DrawableRes val iconRes: Int,
  @DrawableRes val bannerRes: Int,
  val bannerHasBuiltInDots: Boolean = false,
  val iconUrl: String? = null,
  val bannerUrl: String? = null,
  val creatorName: String? = null,
)

@Composable
fun GameDetailSheetOverlay(
  game: GameDetailInfo?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var liked by remember(game) { mutableStateOf(false) }
  var disliked by remember(game) { mutableStateOf(false) }
  var notifyEnabled by remember(game) { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize()) {
    AnimatedVisibility(
      visible = game != null,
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
          .testTag("game_detail_scrim"),
      )
    }

    AnimatedVisibility(
      visible = game != null,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      if (game != null) {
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
            .testTag("game_detail_sheet"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding(),
          ) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
              modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(38.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(RobloxTextSecondary.copy(alpha = 0.45f)),
            )

            Column(
              modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            ) {
              Spacer(modifier = Modifier.height(18.dp))

              // Game Header (Icon + Title + Subtitle + Verified + Maturity)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
              ) {
                RobloxMediaImage(
                  imageUrl = game.iconUrl,
                  fallbackRes = game.iconRes,
                  contentDescription = game.title,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp)),
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = game.title,
                    color = RobloxTextPrimary,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = game.subtitle,
                      color = RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 14.5.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                      imageVector = Icons.Filled.CheckBox,
                      contentDescription = null,
                      tint = RobloxAccentBlue,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = stringResource(R.string.detail_maturity_minimal),
                    color = RobloxTextSecondary,
                    fontFamily = RobloxSansFontFamily,
                    fontSize = 13.5.sp,
                  )
                }
              }

              Spacer(modifier = Modifier.height(18.dp))

              // Large 16:9 Carousel Preview Banner
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .aspectRatio(16f / 9f)
                  .clip(RoundedCornerShape(12.dp)),
              ) {
                RobloxMediaImage(
                  imageUrl = game.bannerUrl ?: game.iconUrl,
                  fallbackRes = game.bannerRes,
                  contentDescription = game.title,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                if (!game.bannerHasBuiltInDots) {
                  Row(
                    modifier = Modifier
                      .align(Alignment.BottomCenter)
                      .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Box(
                      modifier = Modifier
                        .width(28.dp)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.85f)),
                    )
                    repeat(3) {
                      Box(
                        modifier = Modifier
                          .size(7.dp)
                          .clip(CircleShape)
                          .background(Color.White.copy(alpha = 0.65f)),
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              // Stat / Action Pills Row
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                // Rating pill: 👍 91% | 👎
                Surface(
                  shape = RoundedCornerShape(50),
                  color = RobloxSurfaceElevated,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      modifier = Modifier.clickable {
                        liked = !liked
                        if (liked) disliked = false
                      },
                    ) {
                      Icon(
                        imageVector = if (liked) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = null,
                        tint = if (liked) RobloxAccentBlue else RobloxTextPrimary,
                        modifier = Modifier.size(18.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = game.ratingPercent,
                        color = RobloxTextPrimary,
                        fontFamily = RobloxSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    VerticalDivider(
                      color = RobloxButtonBorder,
                      thickness = 1.dp,
                      modifier = Modifier.height(16.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                      imageVector = if (disliked) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                      contentDescription = null,
                      tint = if (disliked) RobloxAccentBlue else RobloxTextPrimary,
                      modifier = Modifier
                        .size(18.dp)
                        .clickable {
                          disliked = !disliked
                          if (disliked) liked = false
                        },
                    )
                  }
                }

                // Active players pill
                Surface(
                  shape = RoundedCornerShape(50),
                  color = RobloxSurfaceElevated,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Groups,
                      contentDescription = null,
                      tint = RobloxTextPrimary,
                      modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                      text = game.activeCount,
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 14.sp,
                    )
                  }
                }

                // Notify pill
                Surface(
                  shape = RoundedCornerShape(50),
                  color = RobloxSurfaceElevated,
                  modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { notifyEnabled = !notifyEnabled }
                    .testTag("game_detail_notify"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = if (notifyEnabled) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                      contentDescription = null,
                      tint = if (notifyEnabled) RobloxAccentBlue else RobloxTextPrimary,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = stringResource(R.string.detail_notify),
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 14.sp,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(22.dp))

              Text(
                text = stringResource(R.string.detail_events),
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
              )

              Spacer(modifier = Modifier.height(12.dp))

              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(86.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { },
              ) {
                Image(
                  painter = painterResource(id = R.drawable.game_event_banner),
                  contentDescription = stringResource(R.string.detail_events),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                Surface(
                  shape = RoundedCornerShape(50),
                  color = Color.White,
                  modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, bottom = 10.dp),
                ) {
                  Text(
                    text = stringResource(R.string.detail_event_time),
                    color = Color(0xFF121215),
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))
            }

            // Bottom Action Bar: (...) | Invite | Wide Blue Play Button
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(RobloxSheetBackground)
                .padding(horizontal = 20.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, RobloxTextSecondary.copy(alpha = 0.6f)),
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .clickable { }
                  .testTag("game_detail_more"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.MoreHoriz,
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = RobloxTextPrimary,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.width(14.dp))

              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .clickable { }
                  .testTag("game_detail_invite"),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.PersonAdd,
                  contentDescription = stringResource(R.string.cd_join_friends),
                  tint = RobloxTextPrimary,
                  modifier = Modifier.size(26.dp),
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Surface(
                shape = RoundedCornerShape(10.dp),
                color = RobloxAccentBlue,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { }
                  .testTag("game_detail_play"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_game),
                    tint = Color.White,
                    modifier = Modifier.size(32.dp),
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
