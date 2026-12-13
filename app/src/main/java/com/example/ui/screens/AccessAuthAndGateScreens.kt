package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.firebase.AccessControlUiState
import com.example.firebase.AccessKeyDoc
import com.example.firebase.AccessLogDoc
import com.example.firebase.CreatedKeyNotice
import com.example.firebase.DeviceActivationDoc
import com.example.firebase.KeyTier
import com.example.firebase.SecurityEventDoc
import com.example.firebase.TransactionLogDoc
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private val GateBg = Color(0xFF0C0E14)
private val GateSurface = Color(0xFF151821)
private val GateSurfaceAlt = Color(0xFF1E222E)
private val GateAccent = Color(0xFF335FFF)
private val GateGreen = Color(0xFF22C55E)
private val GateAmber = Color(0xFFF59E0B)
private val GateRed = Color(0xFFEF4444)

private enum class OwnerKeyFilter(val label: String) {
  ALL("All"),
  ACTIVE("Active"),
  READY("Ready"),
  EXPIRED("Expired"),
  REVOKED("Revoked"),
}

@Composable
fun RobloxStudioLoadingScreen(
  isBackendReady: Boolean,
  statusHint: String,
  onBootFinished: () -> Unit,
) {
  var targetProgress by remember { mutableFloatStateOf(0.08f) }
  var stageText by remember { mutableStateOf("Initializing encrypted workspace…") }

  val animatedProgress by animateFloatAsState(
    targetValue = targetProgress,
    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
    label = "boot_progress",
  )

  val infinite = rememberInfiniteTransition(label = "boot_emblem")
  val rotation by infinite.animateFloat(
    initialValue = -14f,
    targetValue = 346f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "emblem_spin",
  )
  val pulse by infinite.animateFloat(
    initialValue = 0.88f,
    targetValue = 1.08f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 950, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "emblem_pulse",
  )

  LaunchedEffect(Unit) {
    targetProgress = 0.30f
    stageText = "Checking runtime integrity & device posture…"
    delay(260L)
    targetProgress = 0.62f
    stageText = "Preparing 3D avatar renderer & catalog sources…"
    delay(280L)
    targetProgress = 0.85f
    stageText = "Verifying cloud authentication session…"
  }

  LaunchedEffect(isBackendReady) {
    if (isBackendReady) {
      delay(220L)
      targetProgress = 1.0f
      stageText = "Studio ready"
      delay(360L)
      onBootFinished()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF0A0C12), Color(0xFF111521), Color(0xFF0A0C12)),
        ),
      )
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(24.dp)
      .testTag("roblox_loading_screen"),
  ) {
    Column(
      modifier = Modifier
        .align(Alignment.Center)
        .widthIn(max = 420.dp)
        .fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier.size(96.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(GateAccent.copy(alpha = 0.34f), Color.Transparent),
              center = Offset(cx, cy),
              radius = size.minDimension * 0.56f * pulse,
            ),
            radius = size.minDimension * 0.56f * pulse,
            center = Offset(cx, cy),
          )
          rotate(degrees = rotation, pivot = Offset(cx, cy)) {
            val side = size.minDimension * 0.52f
            drawRoundRect(
              color = Color.White,
              topLeft = Offset(cx - side / 2f, cy - side / 2f),
              size = Size(side, side),
              cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
              style = Stroke(width = 7.dp.toPx()),
            )
            val inner = side * 0.30f
            drawRoundRect(
              color = GateAccent,
              topLeft = Offset(cx - inner / 2f, cy - inner / 2f),
              size = Size(inner, inner),
              cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = stringResource(R.string.loading_studio_title),
        color = Color.White,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        letterSpacing = 0.6.sp,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = statusHint.ifBlank { stageText },
        color = Color(0xFFA7B0C2),
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(22.dp))

      LinearProgressIndicator(
        progress = { animatedProgress },
        color = GateAccent,
        trackColor = Color.White.copy(alpha = 0.12f),
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(50))
          .testTag("loading_progress_bar"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "${(animatedProgress * 100).toInt().coerceIn(0, 100)}%",
        color = Color(0xFF93C5FD),
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        modifier = Modifier.testTag("loading_percentage_text"),
      )
    }

    Text(
      text = stringResource(R.string.non_official_disclaimer),
      color = Color(0xFF6B7280),
      fontSize = 11.sp,
      textAlign = TextAlign.Center,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 8.dp),
    )
  }
}

@Composable
fun PrivateGoogleSignInScreen(
  isBusy: Boolean,
  errorMessage: String?,
  onSignInWithGoogle: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(GateBg)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(20.dp)
      .testTag("private_login_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = GateSurface,
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 460.dp),
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          shape = CircleShape,
          color = GateAccent.copy(alpha = 0.16f),
          modifier = Modifier.size(64.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.VerifiedUser,
              contentDescription = null,
              tint = GateAccent,
              modifier = Modifier.size(32.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = stringResource(R.string.auth_google_title),
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 21.sp,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.auth_google_subtitle),
          color = Color(0xFFA7B0C2),
          fontSize = 13.5.sp,
          lineHeight = 20.sp,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = GateSurfaceAlt,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "Private Platform Protection",
              color = Color.White,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            )
            Text(
              text = "• Backend Firebase identity verification required\n• Encrypted key license & owner access verification\n• Roblox passwords and cookies are never stored",
              color = Color(0xFF9CA3AF),
              fontSize = 12.sp,
              lineHeight = 18.sp,
            )
          }
        }

        if (!errorMessage.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(14.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = GateRed.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, GateRed.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = errorMessage,
              color = Color(0xFFFCA5A5),
              fontSize = 12.5.sp,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
          onClick = onSignInWithGoogle,
          enabled = !isBusy,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = GateAccent, contentColor = Color.White),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("google_sign_in_button"),
        ) {
          if (isBusy) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Authenticating…", fontWeight = FontWeight.SemiBold)
          } else {
            Text(
              text = stringResource(R.string.auth_google_button),
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = stringResource(R.string.non_official_disclaimer),
          color = Color(0xFF6B7280),
          fontSize = 11.sp,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccessKeyGateScreen(
  state: AccessControlUiState,
  signedInEmail: String?,
  onSubmitKey: (String) -> Unit,
  onEnterKeyless: () -> Unit,
  onSignOut: () -> Unit,
) {
  var keyInput by remember { mutableStateOf("") }
  var showKeyText by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(GateBg)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = GateSurface,
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 500.dp),
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Security,
            contentDescription = null,
            tint = GateAccent,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.access_gate_title),
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp,
            )
            if (!signedInEmail.isNullOrBlank()) {
              Text(
                text = signedInEmail,
                color = Color(0xFF93C5FD),
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          IconButton(
            onClick = onSignOut,
            modifier = Modifier.testTag("gate_sign_out_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Logout,
              contentDescription = stringResource(R.string.auth_sign_out),
              tint = Color(0xFF9CA3AF),
            )
          }
        }

        if (state.isBlockedByMaintenance) {
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = GateAmber.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, GateAmber.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Maintenance Mode Active: Only the authenticated Owner can unlock access right now.",
              color = Color(0xFFFCD34D),
              fontSize = 12.sp,
              modifier = Modifier.padding(12.dp),
            )
          }
        } else if (state.isBlockedByPrivateMode) {
          Spacer(modifier = Modifier.height(12.dp))
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = GateSurfaceAlt,
            border = BorderStroke(1.dp, GateAccent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Private Platform: Public registration is paused by the owner. Enter an authorized access key or owner key.",
              color = Color(0xFFBFDBFE),
              fontSize = 12.sp,
              modifier = Modifier.padding(12.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.access_gate_subtitle),
          color = Color(0xFFB6BECE),
          fontSize = 13.sp,
          lineHeight = 19.sp,
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(14.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          val badges = listOf("Keyless") + KeyTier.entries.map { it.label }
          badges.forEach { label ->
            val highlightKeyless = label == "Keyless" && state.config.keylessEnabled && !state.isBlockedByMaintenance
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (highlightKeyless) GateGreen.copy(alpha = 0.2f) else GateSurfaceAlt,
              border = BorderStroke(
                1.dp,
                if (highlightKeyless) GateGreen else Color.White.copy(alpha = 0.08f),
              ),
            ) {
              Text(
                text = label,
                color = if (highlightKeyless) GateGreen else Color(0xFFCBD5E1),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
              )
            }
          }
        }

        if (state.config.keylessEnabled && !state.isBlockedByMaintenance) {
          Spacer(modifier = Modifier.height(16.dp))
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = GateGreen.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, GateGreen.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = GateGreen,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.access_keyless_badge),
                  color = GateGreen,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              Button(
                onClick = onEnterKeyless,
                enabled = !state.isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = GateGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("enter_keyless_button"),
              ) {
                Text(
                  text = stringResource(R.string.access_keyless_enter),
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
          value = keyInput,
          onValueChange = { keyInput = it },
          label = { Text(stringResource(R.string.access_key_hint)) },
          leadingIcon = {
            Icon(Icons.Filled.Key, contentDescription = null, tint = Color(0xFF9CA3AF))
          },
          trailingIcon = {
            IconButton(onClick = { showKeyText = !showKeyText }) {
              Icon(
                imageVector = if (showKeyText) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
              )
            }
          },
          visualTransformation = if (showKeyText) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions = KeyboardActions(onDone = { onSubmitKey(keyInput) }),
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = GateAccent,
            unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
            focusedLabelColor = GateAccent,
            unfocusedLabelColor = Color(0xFF9CA3AF),
          ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("access_key_input"),
        )

        if (!state.errorMessage.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = state.errorMessage,
            color = Color(0xFFFCA5A5),
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
          onClick = { onSubmitKey(keyInput) },
          enabled = !state.isSubmitting && keyInput.isNotBlank(),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = GateAccent, contentColor = Color.White),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("activate_key_button"),
        ) {
          if (state.isSubmitting) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
          } else {
            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.access_activate_button), fontWeight = FontWeight.SemiBold)
          }
        }

        state.posture?.let { posture ->
          Spacer(modifier = Modifier.height(16.dp))
          HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Device: ${posture.deviceModel}",
              color = Color(0xFF7E8799),
              fontSize = 11.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = if (posture.tamperFlagged) "Integrity Alert" else "Shield Active",
              color = if (posture.tamperFlagged) GateRed else GateGreen,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerSecurityConsoleSheet(
  visible: Boolean,
  state: AccessControlUiState,
  cloudEmail: String?,
  onUpdatePlatformConfig: (keyless: Boolean, allowPublicReg: Boolean, maintenance: Boolean) -> Unit,
  onCreateKey: (KeyTier) -> Unit,
  onRegenerateKey: (oldKeyId: String, tier: KeyTier) -> Unit,
  onToggleKeyRevoked: (String, Boolean) -> Unit,
  onRevokeDeviceSession: (String) -> Unit,
  onAcknowledgeSecurityEvent: (String) -> Unit,
  onDismissCreatedKeyNotice: () -> Unit,
  onSignOut: () -> Unit,
  onDismiss: () -> Unit,
) {
  if (!visible) return
  var selectedTab by remember { mutableIntStateOf(0) }
  var selectedTier by remember { mutableStateOf(KeyTier.HOURS_12) }
  var keySearch by remember { mutableStateOf("") }
  var keyFilter by remember { mutableStateOf(OwnerKeyFilter.ALL) }
  val clipboard = LocalClipboardManager.current

  val nowMs = System.currentTimeMillis()
  val filteredKeys = remember(state.ownerKeys, keySearch, keyFilter, nowMs) {
    state.ownerKeys.filter { k ->
      val isExpired = k.durationMillis > 0L && k.expiresAt > 0L && nowMs > k.expiresAt
      val matchesFilter = when (keyFilter) {
        OwnerKeyFilter.ALL -> true
        OwnerKeyFilter.REVOKED -> k.revoked
        OwnerKeyFilter.EXPIRED -> !k.revoked && isExpired
        OwnerKeyFilter.ACTIVE -> !k.revoked && !isExpired && k.redeemedByUid.isNotBlank()
        OwnerKeyFilter.READY -> !k.revoked && !isExpired && k.redeemedByUid.isBlank()
      }
      val q = keySearch.trim()
      val matchesQuery = q.isEmpty() ||
        k.keyHint.contains(q, ignoreCase = true) ||
        k.tier.contains(q, ignoreCase = true) ||
        k.redeemedDeviceModel.contains(q, ignoreCase = true) ||
        k.id.contains(q, ignoreCase = true)
      matchesFilter && matchesQuery
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      color = GateBg,
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(GateSurface)
              .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.AdminPanelSettings,
              contentDescription = null,
              tint = GateAccent,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.owner_console_title),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
              )
              Text(
                text = "${cloudEmail ?: "Owner"} · ${state.ownerDevices.count { it.active }} active · ${state.ownerKeys.size} keys",
                color = Color(0xFF9CA3AF),
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(onClick = onSignOut, modifier = Modifier.testTag("owner_sign_out_btn")) {
              Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.auth_sign_out), tint = GateAmber)
            }
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("owner_console_close")) {
              Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close), tint = Color.White)
            }
          }

          if (!state.statusMessage.isNullOrBlank()) {
            Text(
              text = state.statusMessage,
              color = GateGreen,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
          }
          if (!state.errorMessage.isNullOrBlank()) {
            Text(
              text = state.errorMessage,
              color = GateRed,
              fontSize = 12.sp,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
          }

          ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = GateSurface,
            contentColor = Color.White,
            edgePadding = 12.dp,
          ) {
            Tab(
              selected = selectedTab == 0,
              onClick = { selectedTab = 0 },
              text = { Text("${stringResource(R.string.owner_tab_keys)} (${state.ownerKeys.size})") },
            )
            Tab(
              selected = selectedTab == 1,
              onClick = { selectedTab = 1 },
              text = { Text("${stringResource(R.string.owner_tab_devices)} (${state.ownerDevices.size})") },
            )
            Tab(
              selected = selectedTab == 2,
              onClick = { selectedTab = 2 },
              text = { Text("${stringResource(R.string.owner_tab_access_logs)} (${state.ownerAccessLogs.size})") },
            )
            Tab(
              selected = selectedTab == 3,
              onClick = { selectedTab = 3 },
              text = { Text("${stringResource(R.string.owner_tab_transactions)} (${state.ownerTransactionLogs.size})") },
            )
            Tab(
              selected = selectedTab == 4,
              onClick = { selectedTab = 4 },
              text = { Text("${stringResource(R.string.owner_tab_security)} (${state.ownerSecurityEvents.count { !it.acknowledged }})") },
            )
          }

          when (selectedTab) {
            0 -> {
              LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                item {
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GateSurface,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                  ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                      Text(
                        text = "Access Key Generator (SHA-256 Vault)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                      )
                      Text(
                        text = "Plaintext key is shown once upon creation; only the SHA-256 hash is persisted.",
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.5.sp,
                      )
                      Spacer(modifier = Modifier.height(10.dp))
                      FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        KeyTier.entries.forEach { tier ->
                          val selected = selectedTier == tier
                          Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) GateAccent else GateSurfaceAlt,
                            border = BorderStroke(1.dp, if (selected) GateAccent else Color.White.copy(alpha = 0.14f)),
                            modifier = Modifier
                              .clickable { selectedTier = tier }
                              .testTag("owner_tier_${tier.label}"),
                          ) {
                            Text(
                              text = tier.label,
                              color = Color.White,
                              fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                              fontSize = 12.sp,
                              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                          }
                        }
                      }
                      Spacer(modifier = Modifier.height(12.dp))
                      Button(
                        onClick = { onCreateKey(selectedTier) },
                        enabled = !state.isSubmitting,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GateAccent),
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(48.dp)
                          .testTag("owner_generate_key_btn"),
                      ) {
                        Text("${stringResource(R.string.owner_generate_key)} (${selectedTier.label})")
                      }
                    }
                  }
                }

                item {
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                      value = keySearch,
                      onValueChange = { keySearch = it },
                      placeholder = { Text("Search keys by hint, tier, or device…", fontSize = 13.sp) },
                      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFF9CA3AF)) },
                      singleLine = true,
                      colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GateAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                      ),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_key_search_input"),
                    )
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      OwnerKeyFilter.entries.forEach { filter ->
                        val active = keyFilter == filter
                        Surface(
                          shape = RoundedCornerShape(50),
                          color = if (active) GateAccent.copy(alpha = 0.25f) else GateSurfaceAlt,
                          border = BorderStroke(1.dp, if (active) GateAccent else Color.White.copy(alpha = 0.1f)),
                          modifier = Modifier.clickable { keyFilter = filter },
                        ) {
                          Text(
                            text = filter.label,
                            color = if (active) Color.White else Color(0xFF9CA3AF),
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                          )
                        }
                      }
                    }
                  }
                }

                if (filteredKeys.isEmpty()) {
                  item {
                    Text(
                      text = "No matching keys found.",
                      color = Color(0xFF9CA3AF),
                      fontSize = 13.sp,
                      modifier = Modifier.padding(vertical = 12.dp),
                    )
                  }
                } else {
                  items(filteredKeys, key = { it.id }) { keyDoc ->
                    val tierObj = KeyTier.fromLabel(keyDoc.tier)
                    OwnerKeyRowCard(
                      keyDoc = keyDoc,
                      onCopyHint = { clipboard.setText(AnnotatedString(keyDoc.keyHint.ifBlank { keyDoc.id })) },
                      onToggleRevoked = { onToggleKeyRevoked(keyDoc.id, !keyDoc.revoked) },
                      onRegenerate = { onRegenerateKey(keyDoc.id, tierObj) },
                    )
                  }
                }
              }
            }

            1 -> {
              LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                items(state.ownerDevices, key = { it.id }) { dev ->
                  OwnerDeviceRowCard(
                    dev = dev,
                    onRevokeSession = { onRevokeDeviceSession(dev.id) },
                  )
                }
              }
            }

            2 -> {
              LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
              ) {
                if (state.ownerAccessLogs.isEmpty()) {
                  item {
                    Text(
                      text = "No access logs recorded yet.",
                      color = Color(0xFF9CA3AF),
                      fontSize = 13.sp,
                    )
                  }
                } else {
                  items(state.ownerAccessLogs, key = { it.id }) { log ->
                    OwnerAccessLogCard(log)
                  }
                }
              }
            }

            3 -> {
              LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
              ) {
                if (state.ownerTransactionLogs.isEmpty()) {
                  item {
                    Text(
                      text = "No catalog checkout or free-claim transactions logged yet.",
                      color = Color(0xFF9CA3AF),
                      fontSize = 13.sp,
                    )
                  }
                } else {
                  items(state.ownerTransactionLogs, key = { it.id }) { tx ->
                    OwnerTransactionLogCard(tx)
                  }
                }
              }
            }

            else -> {
              LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                item {
                  PlatformControlSwitchCard(
                    title = stringResource(R.string.owner_keyless_toggle),
                    subtitle = if (state.config.keylessEnabled) {
                      "Enabled: Authorized users may enter without a separate timed key."
                    } else {
                      "Disabled: Users require an active timed or lifetime key."
                    },
                    checked = state.config.keylessEnabled,
                    activeColor = GateGreen,
                    testTag = "owner_keyless_switch",
                    onCheckedChange = { enabled ->
                      onUpdatePlatformConfig(
                        enabled,
                        state.config.allowPublicRegistration,
                        state.config.maintenanceMode,
                      )
                    },
                  )
                }
                item {
                  PlatformControlSwitchCard(
                    title = stringResource(R.string.owner_public_reg_toggle),
                    subtitle = if (state.config.allowPublicRegistration) {
                      "Open to verified Google Sign-In accounts with a valid license."
                    } else {
                      "Private Mode: Only existing/key-holding users or Owner may enter."
                    },
                    checked = state.config.allowPublicRegistration,
                    activeColor = GateAccent,
                    testTag = "owner_public_reg_switch",
                    onCheckedChange = { allow ->
                      onUpdatePlatformConfig(
                        state.config.keylessEnabled,
                        allow,
                        state.config.maintenanceMode,
                      )
                    },
                  )
                }
                item {
                  PlatformControlSwitchCard(
                    title = stringResource(R.string.owner_maintenance_toggle),
                    subtitle = if (state.config.maintenanceMode) {
                      "Maintenance Mode ON: Non-owner traffic paused at gate."
                    } else {
                      "Operational: Platform accessible to authorized sessions."
                    },
                    checked = state.config.maintenanceMode,
                    activeColor = GateAmber,
                    testTag = "owner_maintenance_switch",
                    onCheckedChange = { maint ->
                      onUpdatePlatformConfig(
                        state.config.keylessEnabled,
                        state.config.allowPublicRegistration,
                        maint,
                      )
                    },
                  )
                }

                items(state.ownerSecurityEvents, key = { it.id }) { evt ->
                  OwnerSecurityEventCard(
                    event = evt,
                    onAcknowledge = { onAcknowledgeSecurityEvent(evt.id) },
                  )
                }
              }
            }
          }
        }

        // One-Time Plaintext Key Reveal Modal (Never persisted in plaintext)
        state.createdKeyNotice?.let { notice ->
          CreatedKeyRevealModal(
            notice = notice,
            onCopy = { clipboard.setText(AnnotatedString(notice.rawKey)) },
            onDismiss = onDismissCreatedKeyNotice,
          )
        }
      }
    }
  }
}

@Composable
private fun PlatformControlSwitchCard(
  title: String,
  subtitle: String,
  checked: Boolean,
  activeColor: Color,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = GateSurface,
    border = BorderStroke(
      1.dp,
      if (checked) activeColor.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f),
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = subtitle, color = Color(0xFF9CA3AF), fontSize = 12.sp)
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = activeColor),
        modifier = Modifier.testTag(testTag),
      )
    }
  }
}

@Composable
private fun CreatedKeyRevealModal(
  notice: CreatedKeyNotice,
  onCopy: () -> Unit,
  onDismiss: () -> Unit,
) {
  var copied by remember(notice) { mutableStateOf(false) }
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.72f))
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = GateSurface,
      border = BorderStroke(1.dp, GateGreen.copy(alpha = 0.55f)),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 440.dp)
        .testTag("created_key_reveal_modal"),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.Key, contentDescription = null, tint = GateGreen, modifier = Modifier.size(22.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Key Ready (${notice.tier.label})",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Copy and deliver this key now. For security, only its SHA-256 hash is stored in the database.",
          color = Color(0xFFA7B0C2),
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = GateSurfaceAlt,
          border = BorderStroke(1.dp, GateAccent.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = notice.rawKey,
              color = GateGreen,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = {
                onCopy()
                copied = true
              },
              modifier = Modifier.testTag("copy_created_key_btn"),
            ) {
              Icon(Icons.Filled.ContentCopy, contentDescription = "Copy key", tint = Color.White)
            }
          }
        }
        if (copied) {
          Spacer(modifier = Modifier.height(6.dp))
          Text("Copied to clipboard!", color = GateGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = GateAccent),
          modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        ) {
          Text("Done", fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun OwnerKeyRowCard(
  keyDoc: AccessKeyDoc,
  onCopyHint: () -> Unit,
  onToggleRevoked: () -> Unit,
  onRegenerate: () -> Unit,
) {
  val now = System.currentTimeMillis()
  val isExpired = keyDoc.durationMillis > 0L && keyDoc.expiresAt > 0L && now > keyDoc.expiresAt
  val statusLabel = when {
    keyDoc.revoked -> "REVOKED"
    isExpired -> "EXPIRED"
    keyDoc.expiresAt > 0L -> "ACTIVE · Exp ${formatShortDate(keyDoc.expiresAt)}"
    keyDoc.redeemedByUid.isNotBlank() -> "ACTIVE (Lifetime)"
    else -> "READY"
  }
  val statusColor = when {
    keyDoc.revoked -> GateRed
    isExpired -> GateAmber
    else -> GateGreen
  }
  val displayLabel = keyDoc.keyHint.ifBlank { "SHA256:${keyDoc.id.take(14)}…" }
  val createdMs = keyDoc.createdAt?.toDate()?.time

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = GateSurface,
    border = BorderStroke(1.dp, if (keyDoc.revoked) GateRed.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f)),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = displayLabel,
            color = Color.White,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
          )
          Text(
            text = "Tier: ${keyDoc.tier} · Uses: ${keyDoc.useCount}/${keyDoc.maxUses}" +
              if (keyDoc.redeemedDeviceModel.isNotBlank()) " · ${keyDoc.redeemedDeviceModel}" else " · Unused",
            color = Color(0xFF9CA3AF),
            fontSize = 12.sp,
          )
          if (createdMs != null) {
            Text(
              text = "Created: ${formatShortDate(createdMs)} · Hash: ${keyDoc.id.take(10)}…",
              color = Color(0xFF6B7280),
              fontSize = 11.sp,
            )
          }
        }
        IconButton(onClick = onCopyHint) {
          Icon(Icons.Filled.ContentCopy, contentDescription = "Copy hint", tint = GateAccent)
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = statusLabel,
          color = statusColor,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.weight(1f),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onRegenerate,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, GateAccent.copy(alpha = 0.7f)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, tint = GateAccent, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Regenerate", color = GateAccent, fontSize = 11.5.sp)
          }
          OutlinedButton(
            onClick = onToggleRevoked,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, if (keyDoc.revoked) GateGreen else GateRed),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = if (keyDoc.revoked) "Restore" else "Revoke",
              color = if (keyDoc.revoked) GateGreen else GateRed,
              fontSize = 11.5.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OwnerDeviceRowCard(
  dev: DeviceActivationDoc,
  onRevokeSession: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = GateSurface,
    border = BorderStroke(
      1.dp,
      if (dev.tamperFlagged || !dev.active) GateRed.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f),
    ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.PhoneAndroid,
        contentDescription = null,
        tint = if (dev.tamperFlagged || !dev.active) GateRed else GateAccent,
        modifier = Modifier.size(28.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${dev.deviceModel} (Android ${dev.androidVersion})",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
        Text(
          text = "Key: ${dev.keyId} · Tier: ${dev.tier} · ${if (dev.active) "ACTIVE" else "REVOKED"}",
          color = if (dev.active) Color(0xFF93C5FD) else GateRed,
          fontSize = 12.sp,
        )
        Text(
          text = "UID: ${dev.userId.take(14)} · ID: ${dev.deviceId.take(18)}",
          color = Color(0xFF8B93A5),
          fontSize = 11.sp,
        )
        Text(
          text = if (dev.expiresAtMillis > 0L) {
            "Exp: ${formatShortDate(dev.expiresAtMillis)} · ${dev.tamperSummary}"
          } else {
            dev.tamperSummary
          },
          color = if (dev.tamperFlagged) GateRed else GateGreen,
          fontSize = 11.sp,
        )
      }
      if (dev.active && dev.tier != "Owner") {
        OutlinedButton(
          onClick = onRevokeSession,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, GateRed.copy(alpha = 0.7f)),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        ) {
          Text("Revoke", color = GateRed, fontSize = 11.sp)
        }
      }
    }
  }
}

@Composable
private fun OwnerAccessLogCard(log: AccessLogDoc) {
  val ts = log.createdAt?.toDate()?.time
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = GateSurface,
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Filled.History, contentDescription = null, tint = GateAccent, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${log.action} · ${log.userEmail.ifBlank { log.userId.take(12) }}",
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
        )
        Text(text = log.details, color = Color(0xFF9CA3AF), fontSize = 12.sp)
        Text(
          text = "${log.deviceModel}${if (ts != null) " · ${formatShortDate(ts)}" else ""}",
          color = Color(0xFF6B7280),
          fontSize = 11.sp,
        )
      }
    }
  }
}

@Composable
private fun OwnerTransactionLogCard(tx: TransactionLogDoc) {
  val ts = tx.createdAt?.toDate()?.time
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = GateSurface,
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = GateGreen, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${tx.itemName} (#${tx.itemId}) · ${tx.priceText}",
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
        )
        Text(
          text = "${tx.status} · ${tx.itemType}",
          color = GateGreen,
          fontSize = 11.5.sp,
        )
        Text(
          text = "User: ${tx.userId.take(14)}${if (ts != null) " · ${formatShortDate(ts)}" else ""}",
          color = Color(0xFF6B7280),
          fontSize = 11.sp,
        )
      }
    }
  }
}

@Composable
private fun OwnerSecurityEventCard(
  event: SecurityEventDoc,
  onAcknowledge: () -> Unit,
) {
  val accent = when (event.severity) {
    "CRITICAL" -> GateRed
    "WARNING" -> GateAmber
    else -> GateAccent
  }
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = GateSurface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "${event.severity} · ${event.eventType}",
          color = accent,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          modifier = Modifier.weight(1f),
        )
        if (!event.acknowledged) {
          OutlinedButton(
            onClick = onAcknowledge,
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
          ) {
            Text("Ack", fontSize = 11.sp, color = Color.White)
          }
        } else {
          Text("Seen", color = GateGreen, fontSize = 11.sp)
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(text = event.details, color = Color.White, fontSize = 13.sp)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Device: ${event.deviceModel} (${event.deviceId})",
        color = Color(0xFF9CA3AF),
        fontSize = 11.sp,
      )
    }
  }
}

private fun formatShortDate(epochMs: Long): String {
  return SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(epochMs))
}
