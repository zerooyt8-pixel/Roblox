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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppSettingsData
import com.example.model.RobloxPerson
import com.example.network.RobloxApiClient
import com.example.ui.components.RobloxMediaImage
import com.example.ui.components.RobloxPlusHexIcon
import com.example.ui.components.RobuxCoinIcon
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val sendRobuxPresets = listOf(25, 50, 100, 200)
private val errorRedColor = Color(0xFFD9383A)

private enum class SendRobuxStep {
  AMOUNT,
  CONFIRM,
  DONE,
}

@Composable
fun GetRobloxPlusSheetOverlay(
  visible: Boolean,
  settings: AppSettingsData,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showSettingsHint by remember(visible) { mutableStateOf(false) }

  BackHandler(enabled = visible, onBack = onDismiss)

  Box(modifier = modifier.fillMaxSize()) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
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
      visible = visible,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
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
          .testTag("get_roblox_plus_sheet"),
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
          Spacer(modifier = Modifier.height(10.dp))

          // Header: Hex + Get Roblox Plus + Close X
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RobloxPlusHexIcon(tint = RobloxTextPrimary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.get_plus_title),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("get_plus_close"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_close),
                tint = RobloxTextPrimary,
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = "${settings.currency.formatAmount(350.0)}/month",
            color = RobloxTextPrimary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
          )

          Spacer(modifier = Modifier.height(14.dp))

          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PlusModalPerkRow(
              icon = {
                Icon(
                  imageVector = Icons.Outlined.LocalOffer,
                  contentDescription = null,
                  tint = RobloxTextPrimary,
                  modifier = Modifier.size(20.dp),
                )
              },
              text = stringResource(R.string.get_plus_perk_1),
            )
            PlusModalPerkRow(
              icon = {
                Icon(
                  imageVector = Icons.Outlined.Brush,
                  contentDescription = null,
                  tint = RobloxTextPrimary,
                  modifier = Modifier.size(20.dp),
                )
              },
              text = stringResource(R.string.get_plus_perk_2),
            )
            PlusModalPerkRow(
              icon = {
                Icon(
                  imageVector = Icons.Outlined.SportsEsports,
                  contentDescription = null,
                  tint = RobloxTextPrimary,
                  modifier = Modifier.size(20.dp),
                )
              },
              text = stringResource(R.string.get_plus_perk_3),
            )
            PlusModalPerkRow(
              icon = {
                RobuxCoinIcon(sizeDp = 20.dp, tint = RobloxTextPrimary)
              },
              text = stringResource(R.string.get_plus_perk_4),
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          if (showSettingsHint) {
            Text(
              text = stringResource(R.string.get_plus_settings_hint),
              color = RobloxAccentBlue,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 13.sp,
              modifier = Modifier.padding(bottom = 10.dp),
            )
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = RobloxAccentBlue,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { showSettingsHint = true }
              .testTag("get_plus_subscribe_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = stringResource(R.string.action_subscribe),
                color = Color.White,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = buildAnnotatedString {
              append(stringResource(R.string.get_plus_terms_prefix))
              withStyle(
                SpanStyle(
                  color = RobloxTextPrimary,
                  textDecoration = TextDecoration.Underline,
                  fontWeight = FontWeight.Medium,
                ),
              ) {
                append(stringResource(R.string.get_plus_terms_link))
              }
              append(stringResource(R.string.get_plus_terms_suffix))
            },
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 12.sp,
            lineHeight = 17.sp,
          )
        }
      }
    }
  }
}

@Composable
private fun PlusModalPerkRow(
  icon: @Composable () -> Unit,
  text: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    icon()
    Spacer(modifier = Modifier.width(14.dp))
    Text(
      text = text,
      color = RobloxTextPrimary,
      fontFamily = RobloxSansFontFamily,
      fontSize = 14.5.sp,
      lineHeight = 19.sp,
    )
  }
}

@Composable
fun SendRobuxAmountSheetOverlay(
  person: RobloxPerson?,
  settings: AppSettingsData,
  onDeductRobux: (Int) -> Unit,
  onCompleteToHome: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var detailedPerson by remember(person?.id) { mutableStateOf(person) }
  var amountField by remember(person?.id) { mutableStateOf(TextFieldValue("9", TextRange(1))) }
  var step by remember(person?.id) { mutableStateOf(SendRobuxStep.AMOUNT) }
  var isSending by remember(person?.id) { mutableStateOf(false) }
  var sentAmount by remember(person?.id) { mutableStateOf(0) }
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(person?.id) {
    if (person != null && person.createdDate.isBlank()) {
      detailedPerson = RobloxApiClient.fetchUserProfileDetail(person)
    } else {
      detailedPerson = person
    }
  }

  val activePerson = detailedPerson ?: person
  BackHandler(enabled = activePerson != null && !isSending) {
    if (step == SendRobuxStep.DONE) onCompleteToHome() else onDismiss()
  }

  val parsedAmount = amountField.text.toIntOrNull() ?: 0
  val isValid = parsedAmount >= 10
  val targetHandle = activePerson?.username?.removePrefix("@").orEmpty()

  Box(modifier = modifier.fillMaxSize()) {
    AnimatedVisibility(visible = activePerson != null, enter = fadeIn(), exit = fadeOut()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.6f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
              if (!isSending) {
                if (step == SendRobuxStep.DONE) onCompleteToHome() else onDismiss()
              }
            },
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
            .imePadding()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = { },
            )
            .testTag("send_robux_amount_sheet"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .width(38.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(RobloxTextSecondary.copy(alpha = 0.45f)),
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Top row matching Screenshot_20261213-055743_1 & Screenshot_20261213-055752_1:
            // Left: Hex + Send Robux, Right: Coin + exact balance + [X] close button
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RobloxPlusHexIcon(tint = RobloxTextPrimary, modifier = Modifier.size(22.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.send_robux_title),
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f),
              )
              RobuxCoinIcon(sizeDp = 18.dp, tint = RobloxTextPrimary)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = settings.exactRobuxDisplay,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = RobloxSurfaceElevated,
                modifier = Modifier
                  .size(32.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable(enabled = !isSending) {
                    if (step == SendRobuxStep.DONE) onCompleteToHome() else onDismiss()
                  }
                  .testTag("send_robux_sheet_close"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close),
                    tint = RobloxTextPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }

            when (step) {
              SendRobuxStep.AMOUNT -> {
                Spacer(modifier = Modifier.height(20.dp))

                RobloxMediaImage(
                  imageUrl = activePerson.avatarUrl,
                  fallbackRes = activePerson.localAvatarRes,
                  contentDescription = activePerson.displayName,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(RobloxSurfaceElevated),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = targetHandle.ifBlank { activePerson.displayName },
                  color = RobloxTextPrimary,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.5.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Large Coin + Editable Numeric Amount (TextFieldValue prevents 2500 cursor bug)
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  RobuxCoinIcon(sizeDp = 36.dp, tint = RobloxTextPrimary)
                  Spacer(modifier = Modifier.width(8.dp))
                  BasicTextField(
                    value = amountField,
                    onValueChange = { incoming ->
                      val digits = incoming.text.filter { it.isDigit() }.take(7)
                      val normalized = when {
                        digits.isEmpty() -> "0"
                        amountField.text == "0" && digits.length == 2 ->
                          digits.replaceFirst("0", "").ifEmpty { "0" }
                        digits.length > 1 -> digits.trimStart('0').ifEmpty { "0" }
                        else -> digits
                      }
                      amountField = TextFieldValue(
                        text = normalized,
                        selection = TextRange(normalized.length),
                      )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = TextStyle(
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 40.sp,
                      textAlign = TextAlign.Start,
                    ),
                    cursorBrush = SolidColor(RobloxAccentBlue),
                    modifier = Modifier
                      .widthIn(min = 28.dp, max = 180.dp)
                      .testTag("send_robux_amount_input"),
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                  modifier = Modifier.height(20.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  if (!isValid) {
                    Text(
                      text = stringResource(R.string.send_robux_min_error),
                      color = errorRedColor,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Medium,
                      fontSize = 13.5.sp,
                      modifier = Modifier.testTag("send_robux_min_error"),
                    )
                  }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Preset Chips: 25, 50, 100, 200
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  sendRobuxPresets.forEach { preset ->
                    val isSelected = parsedAmount == preset
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = if (isSelected) RobloxAccentBlue.copy(alpha = 0.16f) else RobloxSurfaceElevated,
                      border = if (isSelected) BorderStroke(1.2.dp, RobloxAccentBlue) else null,
                      modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                          val str = preset.toString()
                          amountField = TextFieldValue(str, TextRange(str.length))
                        }
                        .testTag("send_preset_$preset"),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        RobuxCoinIcon(
                          sizeDp = 16.dp,
                          tint = if (isSelected) RobloxAccentBlue else RobloxTextPrimary,
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                          text = preset.toString(),
                          color = if (isSelected) RobloxAccentBlue else RobloxTextPrimary,
                          fontFamily = RobloxSansFontFamily,
                          fontWeight = FontWeight.SemiBold,
                          fontSize = 14.5.sp,
                        )
                      }
                    }
                  }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isValid) RobloxAccentBlue else RobloxAccentBlue.copy(alpha = 0.55f),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = isValid) { step = SendRobuxStep.CONFIRM }
                    .testTag("send_robux_next_button"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = stringResource(R.string.action_next),
                      color = Color.White,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 16.sp,
                    )
                  }
                }
              }

              SendRobuxStep.CONFIRM -> {
                Spacer(modifier = Modifier.height(18.dp))

                // Card 1: Recipient details matching Screenshot_20261213-055743_1
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = RobloxCardDark,
                  border = BorderStroke(1.dp, RobloxBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    RobloxMediaImage(
                      imageUrl = activePerson.avatarUrl,
                      fallbackRes = activePerson.localAvatarRes,
                      contentDescription = activePerson.displayName,
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(RobloxSurfaceElevated),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                      text = activePerson.displayName,
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 17.5.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = activePerson.username,
                      color = RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 14.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                      text = stringResource(R.string.send_robux_friend_duration),
                      color = RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 13.sp,
                      textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = if (activePerson.createdDate.isNotBlank()) {
                        stringResource(R.string.profile_joined, activePerson.createdDate)
                      } else {
                        stringResource(R.string.send_robux_join_unavailable)
                      },
                      color = RobloxTextSecondary,
                      fontFamily = RobloxSansFontFamily,
                      fontSize = 13.sp,
                      textAlign = TextAlign.Center,
                    )
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Card 2: Amount summary matching Screenshot_20261213-055743_1
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = RobloxCardDark,
                  border = BorderStroke(1.dp, RobloxBorder),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    RobuxCoinIcon(sizeDp = 26.dp, tint = RobloxTextPrimary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = parsedAmount.toString(),
                      color = RobloxTextPrimary,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 24.sp,
                    )
                  }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Side-by-side Send + Edit buttons
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RobloxAccentBlue,
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable(enabled = !isSending) {
                        isSending = true
                        coroutineScope.launch {
                          delay(2000)
                          sentAmount = parsedAmount
                          onDeductRobux(parsedAmount)
                          isSending = false
                          step = SendRobuxStep.DONE
                        }
                      }
                      .testTag("send_robux_confirm_button"),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      if (isSending) {
                        CircularProgressIndicator(
                          color = Color.White,
                          strokeWidth = 2.5.dp,
                          modifier = Modifier.size(22.dp),
                        )
                      } else {
                        Text(
                          text = stringResource(R.string.action_send),
                          color = Color.White,
                          fontFamily = RobloxSansFontFamily,
                          fontWeight = FontWeight.Bold,
                          fontSize = 16.sp,
                        )
                      }
                    }
                  }

                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = RobloxBackground,
                    border = BorderStroke(1.dp, RobloxBorder),
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable(enabled = !isSending) { step = SendRobuxStep.AMOUNT }
                      .testTag("send_robux_edit_button"),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = stringResource(R.string.action_edit),
                        color = RobloxTextPrimary,
                        fontFamily = RobloxSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                  text = stringResource(R.string.send_robux_disclaimer),
                  color = RobloxTextSecondary,
                  fontFamily = RobloxSansFontFamily,
                  fontSize = 12.5.sp,
                  lineHeight = 17.sp,
                  textAlign = TextAlign.Center,
                )
              }

              SendRobuxStep.DONE -> {
                Spacer(modifier = Modifier.height(28.dp))

                Icon(
                  imageVector = Icons.Outlined.CheckCircle,
                  contentDescription = null,
                  tint = RobloxTextPrimary,
                  modifier = Modifier.size(58.dp),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                  text = stringResource(R.string.you_sent_robux, sentAmount.toString()),
                  color = RobloxTextPrimary,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.Medium,
                  fontSize = 19.sp,
                  textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(28.dp))

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = RobloxAccentBlue,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onCompleteToHome)
                    .testTag("send_robux_ok_button"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = stringResource(R.string.action_ok),
                      color = Color.White,
                      fontFamily = RobloxSansFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 16.sp,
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
}

@Composable
fun SendRobuxSearchOverlay(
  visible: Boolean,
  settings: AppSettingsData,
  friendsList: List<RobloxPerson>,
  onSelectUser: (RobloxPerson) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!visible) return

  var query by remember { mutableStateOf("") }
  var isSearching by remember { mutableStateOf(false) }
  var searchResults by remember { mutableStateOf<List<RobloxPerson>>(emptyList()) }
  val focusRequester = remember { FocusRequester() }

  BackHandler(enabled = visible, onBack = onClose)

  LaunchedEffect(Unit) {
    runCatching { focusRequester.requestFocus() }
  }

  LaunchedEffect(query) {
    val clean = query.trim().removePrefix("@").trim()
    if (clean.isEmpty()) {
      isSearching = false
      searchResults = emptyList()
      return@LaunchedEffect
    }
    isSearching = true
    delay(420)
    val (list, _) = RobloxApiClient.searchPeopleOnly(clean)
    searchResults = list
    isSearching = false
  }

  val displayedPeople = if (query.isBlank()) friendsList else searchResults

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(RobloxBackground)
      .statusBarsPadding()
      .navigationBarsPadding()
      .imePadding()
      .testTag("send_robux_search_overlay"),
  ) {
    // Header: Hex + Send Robux ... Coin + navbarRobuxDisplay + X
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .padding(start = 18.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RobloxPlusHexIcon(tint = RobloxTextPrimary, modifier = Modifier.size(22.dp))
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = stringResource(R.string.send_robux_title),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        modifier = Modifier.weight(1f),
      )
      RobuxCoinIcon(sizeDp = 18.dp, tint = RobloxTextPrimary)
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = settings.navbarRobuxDisplay,
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
      )
      Spacer(modifier = Modifier.width(4.dp))
      IconButton(
        onClick = onClose,
        modifier = Modifier.testTag("send_robux_search_close"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(R.string.cd_close),
          tint = RobloxTextPrimary,
        )
      }
    }

    // Blue-bordered Search bar
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = RobloxCardDark,
      border = BorderStroke(1.5.dp, RobloxAccentBlue),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 18.dp, vertical = 8.dp)
        .height(46.dp),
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
            cursorBrush = SolidColor(RobloxAccentBlue),
            modifier = Modifier
              .fillMaxWidth()
              .focusRequester(focusRequester)
              .testTag("send_robux_user_search_input"),
          )
        }
        if (query.isNotEmpty()) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = RobloxTextSecondary,
            modifier = Modifier
              .size(18.dp)
              .clickable { query = "" },
          )
        }
      }
    }

    if (isSearching) {
      LinearProgressIndicator(
        color = RobloxAccentBlue,
        trackColor = RobloxSurfaceElevated,
        modifier = Modifier
          .fillMaxWidth()
          .height(2.dp),
      )
    }

    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      contentPadding = PaddingValues(vertical = 10.dp),
    ) {
      if (query.isBlank() && friendsList.isEmpty()) {
        item(key = "no_friends_yet") {
          Text(
            text = stringResource(R.string.send_robux_no_friends_prompt),
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 32.dp),
          )
        }
      } else {
        if (displayedPeople.isNotEmpty()) {
          item(key = "people_count_hdr") {
            Text(
              text = "${stringResource(R.string.search_tab_people)} (${displayedPeople.size})",
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.5.sp,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            )
          }
        }

        if (!isSearching && query.isNotBlank() && displayedPeople.isEmpty()) {
          item(key = "empty_send_people") {
            Text(
              text = stringResource(R.string.search_no_results),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 14.5.sp,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            )
          }
        } else {
          items(displayedPeople, key = { "sr_p_${it.id}_${it.username}" }) { person ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectUser(person) }
                .padding(horizontal = 18.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RobloxMediaImage(
                imageUrl = person.avatarUrl,
                fallbackRes = person.localAvatarRes,
                contentDescription = person.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(50.dp)
                  .clip(CircleShape)
                  .background(RobloxSurfaceElevated),
              )
              Spacer(modifier = Modifier.width(12.dp))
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
            HorizontalDivider(
              color = RobloxDivider.copy(alpha = 0.35f),
              thickness = 0.6.dp,
              modifier = Modifier.padding(start = 80.dp, end = 18.dp),
            )
          }
        }
      }
    }
  }
}
