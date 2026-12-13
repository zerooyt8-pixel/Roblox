package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

@OptIn(UnstableApi::class)
@Composable
fun CreateMomentOverlay(
  visible: Boolean,
  isPublishing: Boolean,
  onPublishMoment: (
    title: String,
    caption: String,
    videoUrl: String,
    thumbnailUrl: String,
    sourceType: String,
    durationMs: Long,
  ) -> Unit,
  onClose: () -> Unit,
) {
  if (!visible) return

  val context = LocalContext.current
  val isInspection = LocalInspectionMode.current

  var title by remember { mutableStateOf("") }
  var caption by remember { mutableStateOf("") }
  var videoUrlInput by remember { mutableStateOf("") }
  var thumbnailUrlInput by remember { mutableStateOf("") }
  var pickedUri by remember { mutableStateOf<Uri?>(null) }
  var validationError by remember { mutableStateOf<String?>(null) }

  val videoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri: Uri? ->
    if (uri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      pickedUri = uri
      videoUrlInput = uri.toString()
      validationError = null
    }
  }

  val previewSource = pickedUri?.toString()
    ?: videoUrlInput.trim().takeIf { it.startsWith("https://") || it.startsWith("content://") }

  val previewPlayer = remember(previewSource) {
    if (previewSource == null || isInspection) {
      null
    } else {
      ExoPlayer.Builder(context).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
        volume = 0f
        setMediaItem(MediaItem.fromUri(Uri.parse(previewSource)))
        prepare()
        playWhenReady = true
      }
    }
  }

  DisposableEffect(previewPlayer) {
    onDispose {
      previewPlayer?.release()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(RobloxBackground)
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = { },
      )
      .testTag("create_moment_overlay"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("create_moment_back"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = RobloxTextPrimary,
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.create_moment_title),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 19.sp,
        )
      }

      Column(
        modifier = Modifier
          .weight(1f)
          .widthIn(max = 600.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Real ExoPlayer Preview Card
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = RobloxCardDark,
          border = BorderStroke(1.dp, RobloxBorder),
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        ) {
          Box(contentAlignment = Alignment.Center) {
            if (previewPlayer != null) {
              AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                  PlayerView(ctx).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    layoutParams = ViewGroup.LayoutParams(
                      ViewGroup.LayoutParams.MATCH_PARENT,
                      ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    player = previewPlayer
                  }
                },
                update = { view ->
                  if (view.player != previewPlayer) {
                    view.player = previewPlayer
                  }
                },
              )
            } else {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.VideoLibrary,
                  contentDescription = null,
                  tint = RobloxTextSecondary,
                  modifier = Modifier.size(34.dp),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Pick a video from your device or paste an HTTPS video URL to preview.",
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 12.5.sp,
                )
              }
            }
          }
        }

        // Zero-permission Photo Picker button
        OutlinedButton(
          onClick = {
            videoPicker.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
            )
          },
          border = BorderStroke(1.dp, RobloxAccentBlue),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("pick_moment_video_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.VideoLibrary,
            contentDescription = null,
            tint = RobloxAccentBlue,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.moments_pick_video),
            color = RobloxAccentBlue,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
          )
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = RobloxAccentBlue,
          unfocusedBorderColor = RobloxBorder,
          focusedContainerColor = RobloxSurfaceElevated,
          unfocusedContainerColor = RobloxSurfaceElevated,
          focusedTextColor = RobloxTextPrimary,
          unfocusedTextColor = RobloxTextPrimary,
        )

        OutlinedTextField(
          value = videoUrlInput,
          onValueChange = {
            videoUrlInput = it
            if (pickedUri != null && it != pickedUri.toString()) {
              pickedUri = null
            }
            validationError = null
          },
          label = { Text(stringResource(R.string.moments_video_url_hint), color = RobloxTextSecondary, fontSize = 12.sp) },
          singleLine = true,
          colors = fieldColors,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("moment_video_url_input"),
        )

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Moment Title", color = RobloxTextSecondary, fontSize = 12.sp) },
          singleLine = true,
          colors = fieldColors,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("moment_title_input"),
        )

        OutlinedTextField(
          value = caption,
          onValueChange = { caption = it },
          label = { Text("Caption / Hashtags", color = RobloxTextSecondary, fontSize = 12.sp) },
          maxLines = 3,
          colors = fieldColors,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("moment_caption_input"),
        )

        OutlinedTextField(
          value = thumbnailUrlInput,
          onValueChange = { thumbnailUrlInput = it },
          label = { Text("Optional HTTPS Thumbnail URL", color = RobloxTextSecondary, fontSize = 12.sp) },
          singleLine = true,
          colors = fieldColors,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        if (validationError != null) {
          Text(
            text = validationError.orEmpty(),
            color = Color(0xFFFF6B6B),
            fontFamily = RobloxSansFontFamily,
            fontSize = 13.sp,
          )
        }

        Button(
          enabled = !isPublishing,
          onClick = {
            val cleanVideo = videoUrlInput.trim()
            if (!cleanVideo.startsWith("https://") && !cleanVideo.startsWith("content://")) {
              validationError = "Please pick a device video or enter a valid https:// video link."
              return@Button
            }
            val cleanThumb = thumbnailUrlInput.trim()
            val safeThumb = if (cleanThumb.startsWith("https://")) cleanThumb else ""
            val sourceType = if (cleanVideo.startsWith("content://")) "DEVICE_PICKER" else "URL"
            val detectedDuration = (previewPlayer?.duration ?: 0L).coerceAtLeast(0L)
            onPublishMoment(
              title.trim().ifBlank { "My Moment" },
              caption.trim(),
              cleanVideo,
              safeThumb,
              sourceType,
              detectedDuration,
            )
          },
          colors = ButtonDefaults.buttonColors(containerColor = RobloxAccentBlue),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .testTag("create_moment_continue_button"),
        ) {
          if (isPublishing) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
          } else {
            Text(
              text = stringResource(R.string.moments_publish),
              color = Color.White,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.5.sp,
            )
          }
        }
      }
    }
  }
}
