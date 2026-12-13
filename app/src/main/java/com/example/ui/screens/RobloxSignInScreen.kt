package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.RobloxPerson
import com.example.network.RobloxApiClient
import com.example.ui.components.RobloxMediaImage
import kotlinx.coroutines.launch

private val SignInBg = Color(0xFF111216)
private val SignInInputBg = Color(0xFF181A20)
private val SignInInputBorder = Color(0xFF3E424C)
private val SignInButtonActive = Color(0xFF335FFF)
private val SignInButtonMuted = Color(0xFF283A73)
private val SignInTextPrimary = Color(0xFFF3F4F6)
private val SignInTextMuted = Color(0xFF9CA3AF)

@Composable
fun RobloxSignInScreen(
  canDismiss: Boolean,
  onSignedIn: (RobloxPerson) -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(enabled = canDismiss) {
    onDismiss()
  }

  var identifier by remember { mutableStateOf("") }
  var isConfirmStep by remember { mutableStateOf(false) }
  var isLookingUp by remember { mutableStateOf(false) }
  var resolvedPerson by remember { mutableStateOf<RobloxPerson?>(null) }
  var errorText by remember { mutableStateOf<String?>(null) }
  val scope = rememberCoroutineScope()

  val submitUsernameStep: () -> Unit = {
    val clean = identifier.trim().removePrefix("@").trim()
    if (clean.isEmpty()) {
      errorText = "Enter a public Roblox username."
    } else {
      scope.launch {
        isLookingUp = true
        errorText = null
        val found = RobloxApiClient.fetchRobloxUserForSignIn(clean)
        isLookingUp = false
        if (found != null) {
          resolvedPerson = found
          isConfirmStep = true
        } else {
          resolvedPerson = RobloxPerson(
            id = kotlin.math.abs(clean.lowercase().hashCode().toLong()).coerceAtLeast(100000L),
            displayName = clean,
            username = "@$clean",
            isVerified = false,
            localAvatarRes = R.drawable.avatar_stage_center,
          )
          isConfirmStep = true
        }
      }
    }
  }

  val confirmProfileConnection: () -> Unit = {
    val target = resolvedPerson
    if (target != null) {
      onSignedIn(target)
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(SignInBg)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 520.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
      ) {
        IconButton(
          onClick = {
            if (isConfirmStep) {
              isConfirmStep = false
              errorText = null
            } else if (canDismiss) {
              onDismiss()
            } else {
              identifier = ""
              errorText = null
            }
          },
          modifier = Modifier
            .align(Alignment.CenterStart)
            .size(48.dp)
            .testTag("roblox_sign_in_close"),
        ) {
          Icon(
            imageVector = if (isConfirmStep) Icons.AutoMirrored.Filled.ArrowBack else Icons.Filled.Close,
            contentDescription = stringResource(R.string.cd_close),
            tint = SignInTextPrimary,
            modifier = Modifier.size(26.dp),
          )
        }
        Text(
          text = stringResource(R.string.roblox_sign_in_title),
          color = SignInTextPrimary,
          fontSize = 19.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.align(Alignment.Center),
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = SignInInputBg,
        border = BorderStroke(1.dp, SignInButtonActive.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = null,
            tint = SignInButtonActive,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = stringResource(R.string.roblox_profile_notice),
            color = Color(0xFFCBD5E1),
            fontSize = 12.sp,
            lineHeight = 17.sp,
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      if (!isConfirmStep) {
        Text(
          text = stringResource(R.string.roblox_identifier_label),
          color = SignInTextPrimary,
          fontSize = 15.sp,
          fontWeight = FontWeight.Medium,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SignInInputBg)
            .border(1.dp, SignInInputBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (identifier.isEmpty()) {
            Text(
              text = "e.g. Roblox or king7373777",
              color = SignInTextMuted,
              fontSize = 15.sp,
            )
          }
          BasicTextField(
            value = identifier,
            onValueChange = {
              identifier = it
              errorText = null
            },
            singleLine = true,
            textStyle = TextStyle(color = SignInTextPrimary, fontSize = 16.sp),
            cursorBrush = SolidColor(SignInButtonActive),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { submitUsernameStep() }),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("roblox_username_input"),
          )
        }

        if (!errorText.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = errorText!!, color = Color(0xFFFCA5A5), fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        val hasInput = identifier.trim().isNotEmpty()
        Button(
          onClick = submitUsernameStep,
          enabled = !isLookingUp,
          shape = RoundedCornerShape(8.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (hasInput) SignInButtonActive else SignInButtonMuted,
            contentColor = if (hasInput) Color.White else Color.White.copy(alpha = 0.55f),
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("roblox_sign_in_next_button"),
        ) {
          if (isLookingUp) {
            CircularProgressIndicator(
              color = Color.White,
              strokeWidth = 2.dp,
              modifier = Modifier.size(20.dp),
            )
          } else {
            Text(
              text = stringResource(R.string.action_next),
              fontSize = 16.sp,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
          text = stringResource(R.string.roblox_forgot_username),
          color = SignInTextPrimary,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Medium,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .clickable {
              errorText = "Uses Roblox public Users & Avatar APIs to preview your avatar & worn items."
            }
            .padding(vertical = 4.dp),
        )

        Spacer(modifier = Modifier.height(20.dp))
        Text(
          text = stringResource(R.string.roblox_or_divider),
          color = SignInTextPrimary,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
          onClick = {
            identifier = "Roblox"
            submitUsernameStep()
          },
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("roblox_quick_lookup_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.PersonSearch,
            contentDescription = null,
            tint = SignInTextPrimary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${stringResource(R.string.roblox_use_quick_lookup)} (@Roblox)",
            color = SignInTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      } else {
        resolvedPerson?.let { target ->
          Text(
            text = stringResource(R.string.roblox_confirm_profile_label),
            color = SignInTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
          )
          Spacer(modifier = Modifier.height(10.dp))

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = SignInInputBg,
            border = BorderStroke(1.dp, SignInInputBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RobloxMediaImage(
                imageUrl = target.avatarUrl,
                fallbackRes = target.localAvatarRes,
                contentDescription = target.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(56.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF272A34)),
              )
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = target.displayName,
                    color = SignInTextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                  )
                  if (target.isVerified) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                      imageVector = Icons.Filled.Verified,
                      contentDescription = stringResource(R.string.status_verified_user),
                      tint = SignInButtonActive,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                }
                Text(
                  text = target.username,
                  color = SignInTextMuted,
                  fontSize = 13.5.sp,
                )
                Text(
                  text = "User ID: ${target.id}",
                  color = SignInTextMuted,
                  fontSize = 11.5.sp,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(20.dp))
        }

        Button(
          onClick = confirmProfileConnection,
          shape = RoundedCornerShape(8.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = SignInButtonActive,
            contentColor = Color.White,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("roblox_sign_in_submit_button"),
        ) {
          Text(
            text = stringResource(R.string.roblox_sign_in_confirm),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}
