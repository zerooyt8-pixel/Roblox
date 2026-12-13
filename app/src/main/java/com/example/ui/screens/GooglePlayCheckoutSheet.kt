package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.RobloxPlusHexIcon
import com.example.ui.components.RobuxCoinIcon
import com.example.ui.theme.RobloxSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class GooglePlayPurchaseItem(
  val title: String,
  val subtitle: String,
  val priceDisplay: String,
  val robuxAward: Long,
  val grantsPlus: Boolean = false,
)

private enum class PlayCheckoutStep {
  MAIN_SHEET,
  PAYMENT_METHODS,
  FINGERPRINT_VERIFY,
}

private enum class FingerprintVerifyState {
  WAITING_TOUCH,
  SCANNING,
  COMPLETED,
}

private data class PlayPaymentMethod(
  val id: String,
  val label: String,
  val badgeText: String,
  val badgeColor: Color,
  val isAdded: Boolean,
)

private const val GCASH_MASKED_LABEL = "GCash: 0953****550"
private const val GCASH_FULL_LABEL = "GCash: 09537084550"

private val availablePaymentMethods = listOf(
  PlayPaymentMethod("gcash", GCASH_MASKED_LABEL, "G", Color(0xFF007DFE), isAdded = true),
  PlayPaymentMethod("maya", "Maya", "maya", Color(0xFF14C46B), isAdded = false),
  PlayPaymentMethod("card", "Credit or debit card", "CARD", Color(0xFF5F6368), isAdded = false),
  PlayPaymentMethod("smart", "Smart Communications billing", "SMART", Color(0xFF009B4D), isAdded = false),
  PlayPaymentMethod("store", "Pay at convenience store", "7/11", Color(0xFFEA4335), isAdded = false),
  PlayPaymentMethod("shopee", "ShopeePay", "S", Color(0xFFEE4D2D), isAdded = false),
  PlayPaymentMethod("paypal", "PayPal", "P", Color(0xFF003087), isAdded = false),
)

private val PlaySheetWhite = Color(0xFFFFFFFF)
private val PlayTextDark = Color(0xFF1F1F1F)
private val PlayTextMuted = Color(0xFF5F6368)
private val PlayBlue = Color(0xFF0B57D0)
private val PlayDivider = Color(0xFFE3E3E3)
private val PlaySuccessGreen = Color(0xFF1E8E3E)

@Composable
fun GooglePlayCheckoutOverlay(
  item: GooglePlayPurchaseItem?,
  accountEmail: String,
  onPurchaseSuccess: (GooglePlayPurchaseItem) -> Unit,
  onPurchaseCancelled: () -> Unit,
) {
  if (item == null) return

  var step by remember(item) { mutableStateOf(PlayCheckoutStep.MAIN_SHEET) }
  var selectedMethodId by remember { mutableStateOf("gcash") }
  var showFullGcash by remember { mutableStateOf(false) }
  var fpState by remember(item) { mutableStateOf(FingerprintVerifyState.WAITING_TOUCH) }

  val selectedMethod = availablePaymentMethods.firstOrNull { it.id == selectedMethodId }
    ?: availablePaymentMethods.first()

  val displayMethodLabel: (PlayPaymentMethod) -> String = { method ->
    when {
      method.id == "gcash" && showFullGcash -> GCASH_FULL_LABEL
      method.id == "gcash" -> GCASH_MASKED_LABEL
      method.isAdded -> method.label
      else -> "${method.label} (Ready)"
    }
  }

  LaunchedEffect(fpState, step) {
    if (step == PlayCheckoutStep.FINGERPRINT_VERIFY) {
      when (fpState) {
        FingerprintVerifyState.SCANNING -> {
          delay(250L)
          fpState = FingerprintVerifyState.COMPLETED
        }
        FingerprintVerifyState.COMPLETED -> {
          delay(650L)
          onPurchaseSuccess(item)
        }
        FingerprintVerifyState.WAITING_TOUCH -> Unit
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.56f))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = {
          if (fpState != FingerprintVerifyState.SCANNING && fpState != FingerprintVerifyState.COMPLETED) {
            onPurchaseCancelled()
          }
        },
      )
      .testTag("google_play_checkout_overlay"),
  ) {
    Surface(
      shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
      color = PlaySheetWhite,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { },
        ),
    ) {
      when (step) {
        PlayCheckoutStep.MAIN_SHEET -> {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 20.dp, vertical = 18.dp),
          ) {
            // Header: Google Play logo + email
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              GooglePlayPrismLogo(modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.google_play_brand),
                color = PlayTextDark,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.5.sp,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = accountEmail,
                color = PlayTextMuted,
                fontFamily = RobloxSansFontFamily,
                fontSize = 12.5.sp,
              )
              Spacer(modifier = Modifier.width(4.dp))
              IconButton(
                onClick = onPurchaseCancelled,
                modifier = Modifier.size(30.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.cd_close),
                  tint = PlayTextMuted,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = PlayDivider)
            Spacer(modifier = Modifier.height(16.dp))

            // Item summary row
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF191B22),
                modifier = Modifier.size(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  if (item.grantsPlus) {
                    RobloxPlusHexIcon(tint = Color.White, modifier = Modifier.size(24.dp))
                  } else {
                    RobuxCoinIcon(sizeDp = 24.dp, tint = Color.White)
                  }
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.title,
                  color = PlayTextDark,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 16.sp,
                )
                Text(
                  text = item.subtitle,
                  color = PlayTextMuted,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 13.sp,
                )
              }
              Text(
                text = item.priceDisplay,
                color = PlayTextDark,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
              )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = PlayDivider)

            // Payment method selector row
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { step = PlayCheckoutStep.PAYMENT_METHODS }
                .padding(vertical = 10.dp)
                .testTag("play_payment_method_row"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              PaymentBrandBadge(selectedMethod)
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = displayMethodLabel(selectedMethod),
                color = PlayTextDark,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.5.sp,
                modifier = Modifier.weight(1f),
              )
              if (selectedMethod.id == "gcash") {
                IconButton(
                  onClick = { showFullGcash = !showFullGcash },
                  modifier = Modifier
                    .size(40.dp)
                    .testTag("gcash_toggle_visibility"),
                ) {
                  Icon(
                    imageVector = if (showFullGcash) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (showFullGcash) "Hide number" else "Show number",
                    tint = PlayTextMuted,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
              Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = PlayTextMuted,
              )
            }

            HorizontalDivider(color = PlayDivider)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = stringResource(R.string.one_tap_buy_hint),
              color = PlayTextMuted,
              fontFamily = RobloxSansFontFamily,
              fontSize = 12.5.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1-tap buy CTA
            Surface(
              shape = RoundedCornerShape(50),
              color = PlayBlue,
              modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(50))
                .clickable {
                  fpState = FingerprintVerifyState.WAITING_TOUCH
                  step = PlayCheckoutStep.FINGERPRINT_VERIFY
                }
                .testTag("play_one_tap_buy_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = stringResource(R.string.one_tap_buy),
                  color = Color.White,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                )
              }
            }
          }
        }

        PlayCheckoutStep.PAYMENT_METHODS -> {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(top = 12.dp, bottom = 18.dp),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(onClick = { step = PlayCheckoutStep.MAIN_SHEET }) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = stringResource(R.string.cd_back),
                  tint = PlayTextDark,
                )
              }
              Column {
                Text(
                  text = stringResource(R.string.payment_methods_title),
                  color = PlayTextDark,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 17.sp,
                )
                Text(
                  text = accountEmail,
                  color = PlayTextMuted,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 12.5.sp,
                )
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = PlayDivider)

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .verticalScroll(rememberScrollState()),
            ) {
              availablePaymentMethods.forEachIndexed { idx, method ->
                if (idx == 1) {
                  HorizontalDivider(color = PlayDivider)
                  Text(
                    text = "Add payment method to your Google Account",
                    color = PlayTextMuted,
                    fontFamily = RobloxSansFontFamily,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                  )
                }
                val isSelected = method.id == selectedMethodId
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                      selectedMethodId = method.id
                      step = PlayCheckoutStep.MAIN_SHEET
                    }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  PaymentBrandBadge(method)
                  Spacer(modifier = Modifier.width(14.dp))
                  Text(
                    text = if (method.isAdded) displayMethodLabel(method) else "Add ${method.label}",
                    color = PlayTextDark,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 14.5.sp,
                    modifier = Modifier.weight(1f),
                  )
                  if (method.id == "gcash") {
                    IconButton(
                      onClick = { showFullGcash = !showFullGcash },
                      modifier = Modifier.size(36.dp),
                    ) {
                      Icon(
                        imageVector = if (showFullGcash) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (showFullGcash) "Hide number" else "Show number",
                        tint = PlayTextMuted,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = null,
                      tint = PlayBlue,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              }
            }
          }
        }

        PlayCheckoutStep.FINGERPRINT_VERIFY -> {
          FingerprintVerificationContent(
            item = item,
            paymentLabel = displayMethodLabel(selectedMethod),
            fpState = fpState,
            onTouchSensor = {
              if (fpState == FingerprintVerifyState.WAITING_TOUCH) {
                fpState = FingerprintVerifyState.SCANNING
              }
            },
            onCancel = onPurchaseCancelled,
          )
        }
      }
    }
  }
}

@Composable
private fun FingerprintVerificationContent(
  item: GooglePlayPurchaseItem,
  paymentLabel: String,
  fpState: FingerprintVerifyState,
  onTouchSensor: () -> Unit,
  onCancel: () -> Unit,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "fp_pulse")
  val pulse by infiniteTransition.animateFloat(
    initialValue = 0.88f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "fp_ring",
  )
  var isHolding by remember { mutableStateOf(false) }
  var holdProgress by remember { mutableFloatStateOf(0f) }
  val scope = rememberCoroutineScope()

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 24.dp, vertical = 22.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GooglePlayPrismLogo(modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.google_play_brand),
        color = PlayTextMuted,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        modifier = Modifier.weight(1f),
      )
      Text(
        text = "${item.title} · ${item.priceDisplay}",
        color = PlayTextDark,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
      )
    }

    Spacer(modifier = Modifier.height(22.dp))

    Text(
      text = when (fpState) {
        FingerprintVerifyState.WAITING_TOUCH -> stringResource(R.string.fingerprint_verify_title)
        FingerprintVerifyState.SCANNING -> stringResource(R.string.fingerprint_scanning)
        FingerprintVerifyState.COMPLETED -> stringResource(R.string.fingerprint_verified)
      },
      color = if (fpState == FingerprintVerifyState.COMPLETED) PlaySuccessGreen else PlayTextDark,
      fontFamily = RobloxSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 20.sp,
    )

    Spacer(modifier = Modifier.height(6.dp))

    Text(
      text = when {
        fpState == FingerprintVerifyState.WAITING_TOUCH && isHolding -> "Keep holding to verify…"
        fpState == FingerprintVerifyState.WAITING_TOUCH -> stringResource(R.string.fingerprint_touch_sensor)
        fpState == FingerprintVerifyState.SCANNING -> "Authorizing $paymentLabel…"
        else -> if (item.grantsPlus) "Roblox Plus activated" else "+${item.robuxAward} Robux added to your balance"
      },
      color = PlayTextMuted,
      fontFamily = RobloxSansFontFamily,
      fontSize = 13.5.sp,
      textAlign = TextAlign.Center,
    )

    Spacer(modifier = Modifier.height(26.dp))

    // Press-and-hold interactive fingerprint sensor pad
    Box(
      modifier = Modifier
        .size(104.dp)
        .clip(CircleShape)
        .pointerInput(fpState) {
          if (fpState != FingerprintVerifyState.WAITING_TOUCH) return@pointerInput
          awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            isHolding = true
            holdProgress = 0f
            val holdJob = scope.launch {
              val durationMs = 1100L
              val startMs = System.currentTimeMillis()
              while (true) {
                val elapsed = System.currentTimeMillis() - startMs
                holdProgress = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)
                if (holdProgress >= 1f) {
                  isHolding = false
                  onTouchSensor()
                  break
                }
                delay(16L)
              }
            }
            waitForUpOrCancellation()
            if (holdJob.isActive) {
              holdJob.cancel()
              isHolding = false
              holdProgress = 0f
            }
          }
        }
        .testTag("fingerprint_sensor_pad"),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val ringColor = when (fpState) {
          FingerprintVerifyState.WAITING_TOUCH -> PlayBlue.copy(alpha = if (isHolding) 0.25f else 0.22f)
          FingerprintVerifyState.SCANNING -> PlayBlue.copy(alpha = 0.65f)
          FingerprintVerifyState.COMPLETED -> PlaySuccessGreen.copy(alpha = 0.35f)
        }
        drawCircle(
          color = ringColor,
          radius = (size.minDimension / 2f) * if (fpState == FingerprintVerifyState.COMPLETED || isHolding) 0.92f else pulse * 0.85f,
          style = Stroke(width = 3.dp.toPx()),
        )
        if (holdProgress > 0f && fpState == FingerprintVerifyState.WAITING_TOUCH) {
          drawArc(
            color = PlayBlue,
            startAngle = -90f,
            sweepAngle = 360f * holdProgress,
            useCenter = false,
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }
      Surface(
        shape = CircleShape,
        color = when {
          fpState == FingerprintVerifyState.COMPLETED -> PlaySuccessGreen.copy(alpha = 0.14f)
          isHolding -> PlayBlue.copy(alpha = 0.22f)
          else -> PlayBlue.copy(alpha = 0.12f)
        },
        modifier = Modifier.size(68.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (fpState == FingerprintVerifyState.COMPLETED) {
              Icons.Filled.CheckCircle
            } else {
              Icons.Outlined.Fingerprint
            },
            contentDescription = stringResource(R.string.fingerprint_verify_title),
            tint = if (fpState == FingerprintVerifyState.COMPLETED) PlaySuccessGreen else PlayBlue,
            modifier = Modifier.size(40.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(22.dp))

    if (fpState == FingerprintVerifyState.WAITING_TOUCH) {
      Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFFF1F3F4),
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .clickable(onClick = onCancel),
      ) {
        Text(
          text = stringResource(R.string.action_cancel),
          color = PlayTextDark,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 14.sp,
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
        )
      }
    }
  }
}

@Composable
fun PurchaseNotCompletedDialog(
  visible: Boolean,
  onDismiss: () -> Unit,
) {
  if (!visible) return
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.58f))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onDismiss,
      ),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xFF23252C),
      border = BorderStroke(1.dp, Color(0xFF3A3D48)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 36.dp)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { },
        ),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.purchase_not_completed),
          color = Color.White,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 15.5.sp,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFF335FFF),
          modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onDismiss),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = stringResource(R.string.action_ok),
              color = Color.White,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.5.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PaymentBrandBadge(method: PlayPaymentMethod) {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = method.badgeColor.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, method.badgeColor.copy(alpha = 0.35f)),
    modifier = Modifier.size(width = 36.dp, height = 24.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      when (method.id) {
        "card" -> Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = method.badgeColor, modifier = Modifier.size(16.dp))
        "smart" -> Icon(Icons.Outlined.SimCard, contentDescription = null, tint = method.badgeColor, modifier = Modifier.size(16.dp))
        "store" -> Icon(Icons.Outlined.Storefront, contentDescription = null, tint = method.badgeColor, modifier = Modifier.size(16.dp))
        "shopee", "paypal" -> Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = method.badgeColor, modifier = Modifier.size(15.dp))
        else -> Text(
          text = method.badgeText,
          color = method.badgeColor,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = if (method.badgeText.length > 2) 9.sp else 12.sp,
        )
      }
    }
  }
}

@Composable
private fun GooglePlayPrismLogo(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val pathBlue = Path().apply {
      moveTo(w * 0.1f, h * 0.08f)
      lineTo(w * 0.56f, h * 0.5f)
      lineTo(w * 0.1f, h * 0.92f)
      close()
    }
    drawPath(pathBlue, Color(0xFF4285F4))
    val pathGreen = Path().apply {
      moveTo(w * 0.1f, h * 0.08f)
      lineTo(w * 0.78f, h * 0.38f)
      lineTo(w * 0.56f, h * 0.5f)
      close()
    }
    drawPath(pathGreen, Color(0xFF34A853))
    val pathRed = Path().apply {
      moveTo(w * 0.1f, h * 0.92f)
      lineTo(w * 0.78f, h * 0.62f)
      lineTo(w * 0.56f, h * 0.5f)
      close()
    }
    drawPath(pathRed, Color(0xFFEA4335))
    val pathYellow = Path().apply {
      moveTo(w * 0.56f, h * 0.5f)
      lineTo(w * 0.78f, h * 0.38f)
      lineTo(w * 0.94f, h * 0.5f)
      lineTo(w * 0.78f, h * 0.62f)
      close()
    }
    drawPath(pathYellow, Color(0xFFFBBC05))
  }
}
