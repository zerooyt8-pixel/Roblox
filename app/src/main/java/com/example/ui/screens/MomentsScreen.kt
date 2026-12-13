package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.firebase.MomentDoc
import com.example.firebase.MomentsFeedFilter
import com.example.firebase.MomentsUiState
import com.example.model.RobloxPerson
import com.example.ui.components.HamburgerMenuWithBadgeIcon
import com.example.ui.components.RobloxMediaImage
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSheetBackground
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun MomentsScreen(
  state: MomentsUiState,
  activeProfile: RobloxPerson? = null,
  onSelectFilter: (MomentsFeedFilter) -> Unit,
  onRefreshFeed: () -> Unit,
  onLoadMore: () -> Unit,
  onToggleReaction: (MomentDoc, String) -> Unit,
  onRecordViewOnce: (MomentDoc) -> Unit,
  onToggleFollow: (MomentDoc) -> Unit,
  onOpenComments: (String) -> Unit,
  onCloseComments: () -> Unit,
  onPostComment: (String, String) -> Unit,
  onShareMoment: (MomentDoc) -> Unit,
  onReportMoment: (MomentDoc, String) -> Unit,
  onClearStatusBanner: () -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenCreateMoment: () -> Unit,
  onOpenMeProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var isMuted by remember { mutableStateOf(false) }
  var isFullscreenHudHidden by remember { mutableStateOf(false) }
  var newCommentText by remember { mutableStateOf("") }
  var creatorModalMoment by remember { mutableStateOf<MomentDoc?>(null) }
  var reportTargetMoment by remember { mutableStateOf<MomentDoc?>(null) }
  var reportReason by remember { mutableStateOf("Spam or misleading video") }

  LaunchedEffect(state.statusBanner) {
    if (state.statusBanner != null) {
      delay(2600)
      onClearStatusBanner()
    }
  }

  val totalPages = when {
    state.items.isEmpty() -> 0
    !state.hasMore -> state.items.size + 1
    else -> state.items.size
  }

  val pagerState = rememberPagerState(
    initialPage = 0,
    pageCount = { totalPages.coerceAtLeast(1) },
  )

  // Prefetch next cursor batch when near end
  LaunchedEffect(pagerState.settledPage, state.items.size, state.hasMore) {
    if (state.items.isNotEmpty() &&
      pagerState.settledPage >= state.items.size - 2 &&
      state.hasMore &&
      !state.isLoadingMore
    ) {
      onLoadMore()
    }
    state.items.getOrNull(pagerState.settledPage)?.let { currentClip ->
      onRecordViewOnce(currentClip)
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color.Black)
      .testTag("moments_screen"),
  ) {
    when {
      state.isInitialLoading && state.items.isEmpty() -> {
        Column(
          modifier = Modifier.align(Alignment.Center),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          CircularProgressIndicator(color = RobloxAccentBlue, modifier = Modifier.size(34.dp))
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Loading Moments…",
            color = Color.White.copy(alpha = 0.8f),
            fontFamily = RobloxSansFontFamily,
            fontSize = 13.5.sp,
          )
        }
      }

      state.feedError != null && state.items.isEmpty() -> {
        Column(
          modifier = Modifier
            .align(Alignment.Center)
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = state.feedError,
            color = Color.White,
            fontFamily = RobloxSansFontFamily,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = onRefreshFeed,
            colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
          ) {
            Text(stringResource(R.string.action_retry), color = Color.White)
          }
        }
      }

      state.items.isEmpty() -> {
        Column(
          modifier = Modifier
            .align(Alignment.Center)
            .widthIn(max = 360.dp)
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = if (state.filter == MomentsFeedFilter.FOLLOWING) {
              "No Moments from followed creators yet"
            } else {
              "No Moments available yet"
            },
            color = Color.White,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = if (state.filter == MomentsFeedFilter.FOLLOWING) {
              "Follow creators from Trending or post your own clip to see them here."
            } else {
              "Tap + above to share a video Moment."
            },
            color = Color.White.copy(alpha = 0.72f),
            fontFamily = RobloxSansFontFamily,
            fontSize = 13.5.sp,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = {
              if (state.filter == MomentsFeedFilter.FOLLOWING) {
                onSelectFilter(MomentsFeedFilter.TRENDING)
              } else {
                onOpenCreateMoment()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
          ) {
            Text(
              text = if (state.filter == MomentsFeedFilter.FOLLOWING) {
                "Explore Trending"
              } else {
                stringResource(R.string.create_moment_title)
              },
              color = Color.White,
            )
          }
        }
      }

      else -> {
        VerticalPager(
          state = pagerState,
          modifier = Modifier.fillMaxSize(),
        ) { page ->
          if (page >= state.items.size) {
            CaughtUpFeedCard(
              onRefresh = onRefreshFeed,
              onCreateMoment = onOpenCreateMoment,
            )
          } else {
            val clip = state.items[page]
            val userReaction = state.userReactions[clip.id]
            val isFollowed = state.followingCreators.containsKey(clip.creatorKey)
            val isActivePage = pagerState.settledPage == page

            RealVideoMomentPage(
              clip = clip,
              isActivePage = isActivePage,
              isMuted = isMuted,
              isFullscreenHudHidden = isFullscreenHudHidden,
              userReaction = userReaction,
              isFollowed = isFollowed,
              onToggleMute = { isMuted = !isMuted },
              onToggleFullscreenHud = { isFullscreenHudHidden = !isFullscreenHudHidden },
              onToggleReaction = { emoji -> onToggleReaction(clip, emoji) },
              onToggleFollow = { onToggleFollow(clip) },
              onOpenCreatorProfile = { creatorModalMoment = clip },
              onOpenComments = { onOpenComments(clip.id) },
              onShare = {
                onShareMoment(clip)
                val shareText = "${clip.title} by ${clip.authorHandle} — ${clip.videoUrl}"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_TEXT, shareText)
                  addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching {
                  context.startActivity(Intent.createChooser(sendIntent, "Share Moment"))
                }
              },
              onRequestReport = { reportTargetMoment = clip },
            )
          }
        }
      }
    }

    // Top overlay bar (hidden cleanly if user activates distraction-free fullscreen)
    if (!isFullscreenHudHidden) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(top = 6.dp),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onOpenDrawer,
            modifier = Modifier.testTag("moments_menu_button"),
          ) {
            HamburgerMenuWithBadgeIcon()
          }
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.moments_title),
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = onRefreshFeed,
            modifier = Modifier.testTag("moments_refresh_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Refresh,
              contentDescription = stringResource(R.string.moments_refresh),
              tint = RobloxTextPrimary,
              modifier = Modifier.size(22.dp),
            )
          }
          IconButton(
            onClick = onOpenCreateMoment,
            modifier = Modifier.testTag("moments_create_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = stringResource(R.string.create_moment_title),
              tint = RobloxTextPrimary,
              modifier = Modifier.size(26.dp),
            )
          }
          IconButton(
            onClick = onOpenMeProfile,
            modifier = Modifier.testTag("moments_profile_button"),
          ) {
            if (!activeProfile?.avatarUrl.isNullOrBlank()) {
              RobloxMediaImage(
                imageUrl = activeProfile.avatarUrl,
                fallbackRes = R.drawable.avatar_king,
                contentDescription = stringResource(R.string.cd_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(28.dp)
                  .clip(CircleShape),
              )
            } else {
              Icon(
                imageVector = Icons.Outlined.AccountCircle,
                contentDescription = stringResource(R.string.cd_avatar),
                tint = RobloxTextPrimary,
                modifier = Modifier.size(26.dp),
              )
            }
          }
        }

        // Trending | Following pills
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FilterPill(
            label = stringResource(R.string.moments_trending),
            selected = state.filter == MomentsFeedFilter.TRENDING,
            onClick = { onSelectFilter(MomentsFeedFilter.TRENDING) },
            tag = "moments_filter_trending",
          )
          FilterPill(
            label = stringResource(R.string.moments_following),
            selected = state.filter == MomentsFeedFilter.FOLLOWING,
            onClick = { onSelectFilter(MomentsFeedFilter.FOLLOWING) },
            tag = "moments_filter_following",
          )
        }
      }
    }

    // Status toast banner
    AnimatedVisibility(
      visible = state.statusBanner != null,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .padding(top = 96.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = RobloxCardDark.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, RobloxAccentBlue),
      ) {
        Text(
          text = state.statusBanner.orEmpty(),
          color = Color.White,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.5.sp,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
      }
    }

    // Comments modal sheet
    if (state.activeCommentsMomentId != null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.55f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onCloseComments,
          ),
      ) {
        Surface(
          shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
          color = RobloxSheetBackground,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .height(400.dp)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = { },
            ),
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .navigationBarsPadding()
              .padding(18.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Comments (${state.comments.size})",
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f),
              )
              IconButton(onClick = onCloseComments) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = RobloxTextPrimary)
              }
            }
            HorizontalDivider(color = RobloxDivider)
            if (state.isLoadingComments) {
              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth(),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator(color = RobloxAccentBlue, modifier = Modifier.size(26.dp))
              }
            } else if (state.comments.isEmpty()) {
              Box(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth(),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "No comments yet. Start the conversation!",
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 13.5.sp,
                )
              }
            } else {
              LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(state.comments, key = { it.id.ifBlank { "${it.authorUid}_${it.text.hashCode()}" } }) { comment ->
                  Row(verticalAlignment = Alignment.Top) {
                    RobloxMediaImage(
                      imageUrl = comment.authorAvatarUrl.ifBlank { null },
                      fallbackRes = R.drawable.avatar_king,
                      contentDescription = comment.authorName,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = comment.authorName,
                        color = RobloxTextSecondary,
                        fontFamily = RobloxSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                      )
                      Text(
                        text = comment.text,
                        color = RobloxTextPrimary,
                        fontFamily = RobloxSansFontFamily,
                        fontSize = 14.sp,
                      )
                    }
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(22.dp),
                color = RobloxSurfaceElevated,
                modifier = Modifier
                  .weight(1f)
                  .height(42.dp),
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                  contentAlignment = Alignment.CenterStart,
                ) {
                  if (newCommentText.isEmpty()) {
                    Text(
                      text = "Add a comment…",
                      color = RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 14.sp,
                    )
                  }
                  BasicTextField(
                    value = newCommentText,
                    onValueChange = { newCommentText = it },
                    singleLine = true,
                    textStyle = TextStyle(
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 14.sp,
                    ),
                    cursorBrush = SolidColor(RobloxAccentBlue),
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
              Spacer(modifier = Modifier.width(8.dp))
              IconButton(
                onClick = {
                  val targetId = state.activeCommentsMomentId ?: return@IconButton
                  val clean = newCommentText.trim()
                  if (clean.isNotEmpty()) {
                    onPostComment(targetId, clean)
                    newCommentText = ""
                  }
                },
              ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = RobloxAccentBlue)
              }
            }
          }
        }
      }
    }

    // Creator Profile Quick Sheet
    creatorModalMoment?.let { moment ->
      val isFollowed = state.followingCreators.containsKey(moment.creatorKey)
      AlertDialog(
        onDismissRequest = { creatorModalMoment = null },
        containerColor = RobloxSheetBackground,
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            RobloxMediaImage(
              imageUrl = moment.authorAvatarUrl.ifBlank { null },
              fallbackRes = R.drawable.avatar_king,
              contentDescription = moment.authorName,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = moment.authorName,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
              )
              Text(
                text = moment.authorHandle,
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontSize = 13.sp,
              )
            }
          }
        },
        text = {
          Text(
            text = "Title: ${moment.title}\nSource: ${moment.sourceType}\nViews: ${moment.viewCount} · Likes: ${moment.reactionCount}",
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
          )
        },
        confirmButton = {
          Button(
            onClick = {
              onToggleFollow(moment)
              creatorModalMoment = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
          ) {
            Text(
              text = stringResource(if (isFollowed) R.string.menu_following else R.string.menu_follow),
              color = Color.White,
            )
          }
        },
        dismissButton = {
          TextButton(onClick = { creatorModalMoment = null }) {
            Text(stringResource(R.string.cd_close), color = RobloxTextSecondary)
          }
        },
      )
    }

    // Report Modal
    reportTargetMoment?.let { target ->
      AlertDialog(
        onDismissRequest = { reportTargetMoment = null },
        containerColor = RobloxSheetBackground,
        title = {
          Text(
            text = "Report Moment",
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
          )
        },
        text = {
          Column {
            Text(
              text = "Reason for reporting \"${target.title}\":",
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = RobloxSurfaceElevated,
              modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                BasicTextField(
                  value = reportReason,
                  onValueChange = { reportReason = it },
                  singleLine = true,
                  textStyle = TextStyle(
                    color = RobloxTextPrimary,
                    fontFamily = RobloxSansFontFamily,
                    fontSize = 13.5.sp,
                  ),
                  cursorBrush = SolidColor(RobloxAccentBlue),
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        },
        confirmButton = {
          Button(
            onClick = {
              onReportMoment(target, reportReason)
              reportTargetMoment = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
          ) {
            Text("Submit Report", color = Color.White)
          }
        },
        dismissButton = {
          TextButton(onClick = { reportTargetMoment = null }) {
            Text(stringResource(R.string.action_cancel), color = RobloxTextSecondary)
          }
        },
      )
    }
  }
}

@OptIn(UnstableApi::class)
@Composable
private fun RealVideoMomentPage(
  clip: MomentDoc,
  isActivePage: Boolean,
  isMuted: Boolean,
  isFullscreenHudHidden: Boolean,
  userReaction: String?,
  isFollowed: Boolean,
  onToggleMute: () -> Unit,
  onToggleFullscreenHud: () -> Unit,
  onToggleReaction: (String) -> Unit,
  onToggleFollow: () -> Unit,
  onOpenCreatorProfile: () -> Unit,
  onOpenComments: () -> Unit,
  onShare: () -> Unit,
  onRequestReport: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val isInspection = LocalInspectionMode.current

  var isPausedByUser by remember(clip.id) { mutableStateOf(false) }
  var isBuffering by remember(clip.id) { mutableStateOf(true) }
  var playbackError by remember(clip.id) { mutableStateOf<String?>(null) }
  var currentPositionMs by remember(clip.id) { mutableLongStateOf(0L) }
  var durationMs by remember(clip.id) { mutableLongStateOf(clip.durationMs.coerceAtLeast(1L)) }
  var sliderDragFraction by remember(clip.id) { mutableFloatStateOf(-1f) }

  val exoPlayer = remember(clip.id, clip.videoUrl) {
    if (isInspection) {
      null
    } else {
      ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
        setMediaItem(MediaItem.fromUri(Uri.parse(clip.videoUrl)))
        prepare()
      }
    }
  }

  // Lifecycle & playback control
  DisposableEffect(exoPlayer, lifecycleOwner) {
    val listener = object : Player.Listener {
      override fun onPlaybackStateChanged(playbackState: Int) {
        isBuffering = playbackState == Player.STATE_BUFFERING
        val playerDur = exoPlayer?.duration ?: 0L
        if (playerDur > 0L) durationMs = playerDur
      }

      override fun onPlayerError(error: PlaybackException) {
        isBuffering = false
        playbackError = error.localizedMessage ?: "Video stream unavailable."
      }
    }
    exoPlayer?.addListener(listener)

    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> exoPlayer?.pause()
        Lifecycle.Event.ON_RESUME -> {
          if (isActivePage && !isPausedByUser && playbackError == null) {
            exoPlayer?.play()
          }
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)

    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      exoPlayer?.removeListener(listener)
      exoPlayer?.release()
    }
  }

  LaunchedEffect(exoPlayer, isActivePage, isPausedByUser, playbackError) {
    exoPlayer?.playWhenReady = isActivePage && !isPausedByUser && playbackError == null
  }

  LaunchedEffect(exoPlayer, isMuted) {
    exoPlayer?.volume = if (isMuted) 0f else 1f
  }

  LaunchedEffect(exoPlayer, isActivePage) {
    while (isActivePage && exoPlayer != null) {
      currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
      val d = exoPlayer.duration
      if (d > 0L) durationMs = d
      delay(250)
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = { isPausedByUser = !isPausedByUser },
      ),
  ) {
    if (exoPlayer != null) {
      AndroidView(
        modifier = Modifier
          .fillMaxSize()
          .testTag("moment_exoplayer_view_${clip.id}"),
        factory = { ctx ->
          PlayerView(ctx).apply {
            useController = false
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            layoutParams = ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
            player = exoPlayer
          }
        },
        update = { view ->
          if (view.player != exoPlayer) {
            view.player = exoPlayer
          }
        },
      )
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xFF14161D)),
      )
    }

    if (isBuffering && playbackError == null) {
      CircularProgressIndicator(
        color = Color.White,
        modifier = Modifier
          .align(Alignment.Center)
          .size(38.dp),
      )
    }

    if (playbackError != null) {
      Column(
        modifier = Modifier
          .align(Alignment.Center)
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = playbackError.orEmpty(),
          color = Color.White,
          fontFamily = RobloxSansFontFamily,
          fontSize = 13.5.sp,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
          onClick = {
            playbackError = null
            isBuffering = true
            exoPlayer?.prepare()
            exoPlayer?.play()
          },
          colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
        ) {
          Text(stringResource(R.string.action_retry), color = Color.White)
        }
      }
    } else if (isPausedByUser) {
      Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.56f),
        modifier = Modifier
          .align(Alignment.Center)
          .size(66.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = stringResource(R.string.action_play),
            tint = Color.White,
            modifier = Modifier.size(36.dp),
          )
        }
      }
    }

    // Bottom dark vignette
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(250.dp)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
          ),
        ),
    )

    if (!isFullscreenHudHidden) {
      // Right vertical action rail
      Column(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(end = 14.dp, bottom = 78.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Primary Fire / Like Reaction
        ActionRailIcon(
          icon = if (userReaction != null) Icons.Filled.LocalFireDepartment else Icons.Outlined.LocalFireDepartment,
          label = clip.reactionCount.toString(),
          tint = when (userReaction) {
            "HEART" -> Color(0xFFFF4D6D)
            "STAR" -> Color(0xFFFFD166)
            "FIRE" -> Color(0xFFFF7B00)
            else -> Color.White
          },
          onClick = { onToggleReaction("FIRE") },
        )

        // Secondary Heart Reaction
        ActionRailIcon(
          icon = if (userReaction == "HEART") Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
          label = "Heart",
          tint = if (userReaction == "HEART") Color(0xFFFF4D6D) else Color.White,
          onClick = { onToggleReaction("HEART") },
        )

        // Comments
        ActionRailIcon(
          icon = Icons.Outlined.ChatBubbleOutline,
          label = clip.commentCount.toString(),
          tint = Color.White,
          onClick = onOpenComments,
        )

        // Share
        ActionRailIcon(
          icon = Icons.AutoMirrored.Filled.Reply,
          label = clip.shareCount.toString(),
          tint = Color.White,
          onClick = onShare,
        )

        // Mute / Unmute
        ActionRailIcon(
          icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
          label = if (isMuted) "Muted" else "Sound",
          tint = Color.White,
          onClick = onToggleMute,
        )

        // Report
        ActionRailIcon(
          icon = Icons.Filled.Flag,
          label = stringResource(R.string.moments_report),
          tint = Color.White.copy(alpha = 0.85f),
          onClick = onRequestReport,
        )
      }
    }

    // Bottom info & Seekbar
    Column(
      modifier = Modifier
        .align(Alignment.BottomStart)
        .fillMaxWidth()
        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
    ) {
      if (!isFullscreenHudHidden) {
        Row(
          modifier = Modifier.padding(end = 68.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onOpenCreatorProfile),
          ) {
            RobloxMediaImage(
              imageUrl = clip.authorAvatarUrl.ifBlank { null },
              fallbackRes = R.drawable.avatar_king,
              contentDescription = clip.authorName,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = clip.authorName,
              color = Color.White,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isFollowed) RobloxAccentBlue else Color.White.copy(alpha = 0.22f),
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .clickable(onClick = onToggleFollow),
          ) {
            Text(
              text = stringResource(if (isFollowed) R.string.menu_following else R.string.menu_follow),
              color = Color.White,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.sp,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = clip.title,
          color = Color.White,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(end = 68.dp),
        )
        if (clip.caption.isNotBlank()) {
          Text(
            text = clip.caption,
            color = Color.White.copy(alpha = 0.88f),
            fontFamily = RobloxSansFontFamily,
            fontSize = 13.5.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 68.dp),
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Visibility,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "${clip.viewCount} views",
            color = Color.White.copy(alpha = 0.8f),
            fontFamily = RobloxSansFontFamily,
            fontSize = 12.sp,
          )
          Spacer(modifier = Modifier.width(12.dp))
          Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = Color(0xFFFFD166),
            modifier = Modifier.size(13.dp),
          )
          Spacer(modifier = Modifier.width(3.dp))
          Text(
            text = "${clip.reactionCount} reactions",
            color = Color.White.copy(alpha = 0.88f),
            fontFamily = RobloxSansFontFamily,
            fontSize = 12.sp,
          )
        }
      }

      val fraction = if (sliderDragFraction >= 0f) {
        sliderDragFraction
      } else {
        (currentPositionMs.toFloat() / durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${formatDuration(currentPositionMs)} / ${formatDuration(durationMs)}",
          color = Color.White.copy(alpha = 0.88f),
          fontFamily = RobloxSansFontFamily,
          fontSize = 11.sp,
        )
        Slider(
          value = fraction,
          onValueChange = { sliderDragFraction = it },
          onValueChangeFinished = {
            val targetMs = (sliderDragFraction * durationMs).toLong().coerceIn(0L, durationMs)
            exoPlayer?.seekTo(targetMs)
            currentPositionMs = targetMs
            sliderDragFraction = -1f
          },
          colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Color.White,
            inactiveTrackColor = Color.White.copy(alpha = 0.25f),
          ),
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 8.dp),
        )
        IconButton(
          onClick = onToggleFullscreenHud,
          modifier = Modifier.size(32.dp),
        ) {
          Icon(
            imageVector = if (isFullscreenHudHidden) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
            contentDescription = "Toggle fullscreen HUD",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun CaughtUpFeedCard(
  onRefresh: () -> Unit,
  onCreateMoment: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0E1016))
      .padding(28.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.widthIn(max = 360.dp),
    ) {
      Text(
        text = stringResource(R.string.moments_caught_up),
        color = Color.White,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = stringResource(R.string.moments_caught_up_sub),
        color = Color.White.copy(alpha = 0.72f),
        fontFamily = RobloxSansFontFamily,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(20.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = onRefresh,
          colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
        ) {
          Text(stringResource(R.string.moments_refresh), color = Color.White)
        }
        Button(
          onClick = onCreateMoment,
          colors = ButtonDefaults.buttonColors(containerColor = RobloxSurfaceElevated),
        ) {
          Text(stringResource(R.string.create_moment_title), color = Color.White)
        }
      }
    }
  }
}

@Composable
private fun FilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = if (selected) Color.White else Color.Black.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .clickable(onClick = onClick)
      .testTag(tag),
  ) {
    Text(
      text = label,
      color = if (selected) Color.Black else Color.White,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.5.sp,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun ActionRailIcon(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  tint: Color,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.clickable(onClick = onClick),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(27.dp),
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = label,
      color = Color.White,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 11.5.sp,
    )
  }
}

private fun formatDuration(ms: Long): String {
  val totalSec = (ms / 1000L).coerceAtLeast(0L)
  val mins = totalSec / 60L
  val secs = totalSec % 60L
  return String.format(Locale.US, "%d:%02d", mins, secs)
}
