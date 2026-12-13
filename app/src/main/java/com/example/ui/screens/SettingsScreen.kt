package com.example.ui.screens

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppSettingsData
import com.example.model.StoreCurrency
import com.example.model.supportedCurrencies
import com.example.ui.components.RobloxPlusHexIcon
import com.example.ui.components.RobloxTiltedSquareIcon
import com.example.ui.components.RobuxCoinIcon
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxButtonBorder
import com.example.ui.theme.RobloxCardDark
import com.example.ui.theme.RobloxDivider
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxSheetBackground
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

private val balancePresets = listOf("0", "100", "1K", "1M", "1B", "1T")

@Composable
fun SettingsScreen(
  currentSettings: AppSettingsData,
  onSave: (AppSettingsData) -> Unit,
  onCancel: () -> Unit,
  onSignOutGoogle: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  var draft by remember(currentSettings) { mutableStateOf(currentSettings) }
  var showCurrencyPicker by remember { mutableStateOf(false) }
  val hasChanges = draft != currentSettings

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(RobloxBackground),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
    ) {
      // Redesigned sleek Roblox-native Top Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .padding(start = 6.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onCancel,
          modifier = Modifier.testTag("settings_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            tint = RobloxTextPrimary,
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = stringResource(R.string.settings_title),
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          modifier = Modifier.weight(1f),
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = RobloxAccentBlue.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, RobloxAccentBlue.copy(alpha = 0.4f)),
        ) {
          Text(
            text = stringResource(R.string.settings_subtitle_badge),
            color = RobloxAccentBlue,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
          )
        }
      }

      HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)

      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // 1. Profile Badges Section
        SettingsSectionCard(
          iconBadge = {
            Icon(
              imageVector = Icons.Outlined.Verified,
              contentDescription = null,
              tint = RobloxAccentBlue,
              modifier = Modifier.size(20.dp),
            )
          },
          title = stringResource(R.string.settings_badges_title),
          subtitle = stringResource(R.string.settings_badges_desc),
          trailingBadge = {
            Surface(
              shape = RoundedCornerShape(50),
              color = RobloxSurfaceElevated,
            ) {
              Text(
                text = "${draft.enabledBadgeCount}/3 ON",
                color = RobloxTextSecondary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          },
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BadgeToggleRow(
              title = stringResource(R.string.badge_plus_title),
              subtitle = stringResource(R.string.badge_plus_desc),
              checked = draft.showRobloxPlusBadge,
              onCheckedChange = { draft = draft.copy(showRobloxPlusBadge = it) },
              tag = "toggle_badge_plus",
            ) {
              RobloxPlusHexIcon(tint = RobloxTextPrimary, modifier = Modifier.size(20.dp))
            }

            BadgeToggleRow(
              title = stringResource(R.string.badge_verified_title),
              subtitle = stringResource(R.string.badge_verified_desc),
              checked = draft.showVerifiedBadge,
              onCheckedChange = { draft = draft.copy(showVerifiedBadge = it) },
              tag = "toggle_badge_verified",
            ) {
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = RobloxAccentBlue,
                modifier = Modifier.size(20.dp),
              )
            }

            BadgeToggleRow(
              title = stringResource(R.string.badge_dev_title),
              subtitle = stringResource(R.string.badge_dev_desc),
              checked = draft.showDeveloperBadge,
              onCheckedChange = { draft = draft.copy(showDeveloperBadge = it) },
              tag = "toggle_badge_dev",
            ) {
              RobloxTiltedSquareIcon(
                color = RobloxTextPrimary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        // 2. Robux Balances Section
        SettingsSectionCard(
          iconBadge = {
            RobuxCoinIcon(sizeDp = 20.dp, tint = RobloxAccentBlue)
          },
          title = stringResource(R.string.settings_robux_title),
          subtitle = stringResource(R.string.settings_robux_desc),
        ) {
          Text(
            text = stringResource(R.string.settings_balance_value),
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
          )
          Spacer(modifier = Modifier.height(8.dp))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = RobloxBackground,
            border = BorderStroke(1.dp, RobloxBorder),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp),
          ) {
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RobuxCoinIcon(sizeDp = 18.dp, tint = RobloxTextSecondary)
              Spacer(modifier = Modifier.width(10.dp))
              Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (draft.robuxBalanceInput.isEmpty()) {
                  Text(
                    text = "0",
                    color = RobloxTextSecondary.copy(alpha = 0.6f),
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                  )
                }
                BasicTextField(
                  value = draft.robuxBalanceInput,
                  onValueChange = { draft = draft.copy(robuxBalanceInput = it) },
                  singleLine = true,
                  textStyle = TextStyle(
                    color = RobloxTextPrimary,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                  ),
                  cursorBrush = SolidColor(RobloxAccentBlue),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("robux_balance_input"),
                )
              }
              if (draft.robuxBalanceInput.isNotEmpty() && draft.robuxBalanceInput != "0") {
                Icon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = stringResource(R.string.cd_close),
                  tint = RobloxTextSecondary,
                  modifier = Modifier
                    .size(18.dp)
                    .clickable { draft = draft.copy(robuxBalanceInput = "0") },
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Preset Chips: 0, 100, 1K, 1M, 1B, 1T
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            balancePresets.forEach { preset ->
              val selected = draft.robuxBalanceInput.equals(preset, ignoreCase = true)
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) RobloxAccentBlue else RobloxSurfaceElevated,
                modifier = Modifier
                  .weight(1f)
                  .height(36.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { draft = draft.copy(robuxBalanceInput = preset) }
                  .testTag("preset_$preset"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = preset,
                    color = if (selected) Color.White else RobloxTextPrimary,
                    fontFamily = RobloxSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.settings_displays_navbar),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 13.5.sp,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              RobuxCoinIcon(sizeDp = 16.dp, tint = RobloxTextPrimary)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = draft.navbarRobuxDisplay,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.settings_exact_balance),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 13.5.sp,
            )
            Text(
              text = draft.exactRobuxDisplay,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.5.sp,
            )
          }
        }

        // 3. Store Currency Section
        SettingsSectionCard(
          iconBadge = {
            Icon(
              imageVector = Icons.Outlined.Language,
              contentDescription = null,
              tint = RobloxAccentBlue,
              modifier = Modifier.size(20.dp),
            )
          },
          title = stringResource(R.string.settings_currency_title),
          subtitle = stringResource(R.string.settings_currency_desc),
        ) {
          Text(
            text = stringResource(R.string.settings_country_currency),
            color = RobloxTextSecondary,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
          )
          Spacer(modifier = Modifier.height(8.dp))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = RobloxBackground,
            border = BorderStroke(1.dp, RobloxBorder),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { showCurrencyPicker = true }
              .testTag("currency_selector_button"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = draft.currency.displayLabel,
                color = RobloxTextPrimary,
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = RobloxTextSecondary,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.settings_active_currency),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 13.sp,
            )
            Text(
              text = draft.currency.activeLabel,
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            )
          }
        }

        // 4. Theme Mode Section
        SettingsSectionCard(
          iconBadge = {
            Icon(
              imageVector = Icons.Outlined.Palette,
              contentDescription = null,
              tint = RobloxAccentBlue,
              modifier = Modifier.size(20.dp),
            )
          },
          title = stringResource(R.string.settings_theme_title),
          subtitle = stringResource(R.string.settings_theme_desc),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ThemeOptionButton(
              label = stringResource(R.string.settings_light_mode),
              icon = Icons.Outlined.LightMode,
              selected = !draft.isDarkMode,
              onClick = { draft = draft.copy(isDarkMode = false) },
              modifier = Modifier
                .weight(1f)
                .testTag("theme_light_button"),
            )
            ThemeOptionButton(
              label = stringResource(R.string.settings_dark_mode),
              icon = Icons.Outlined.DarkMode,
              selected = draft.isDarkMode,
              onClick = { draft = draft.copy(isDarkMode = true) },
              modifier = Modifier
                .weight(1f)
                .testTag("theme_dark_button"),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.settings_current_appearance),
              color = RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontSize = 13.sp,
            )
            Text(
              text = stringResource(if (draft.isDarkMode) R.string.settings_dark_mode else R.string.settings_light_mode),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
            )
          }
        }

        if (onSignOutGoogle != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = RobloxCardDark,
            border = BorderStroke(1.dp, RobloxBorder),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { onSignOutGoogle() }
              .testTag("settings_google_sign_out"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                tint = Color(0xFFF87171),
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = stringResource(R.string.auth_sign_out),
                color = Color(0xFFF87171),
                fontFamily = RobloxSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp,
              )
            }
          }
        }
      }

      // Sticky Footer Bar
      Surface(
        color = RobloxSheetBackground,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(if (hasChanges) R.string.settings_unsaved else R.string.settings_up_to_date),
              color = if (hasChanges) RobloxAccentBlue else RobloxTextSecondary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = if (hasChanges) FontWeight.SemiBold else FontWeight.Normal,
              fontSize = 13.sp,
              modifier = Modifier.weight(1f),
            )

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = RobloxSurfaceElevated,
              border = BorderStroke(1.dp, RobloxButtonBorder),
              modifier = Modifier
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onCancel)
                .testTag("settings_cancel_button"),
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(R.string.action_cancel),
                  color = RobloxTextPrimary,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                )
              }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = RobloxAccentBlue,
              modifier = Modifier
                .height(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onSave(draft) }
                .testTag("settings_save_button"),
            ) {
              Box(
                modifier = Modifier.padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(R.string.action_save_changes),
                  color = Color.White,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                )
              }
            }
          }
        }
      }
    }

    // Currency Picker Modal Overlay
    CurrencyPickerOverlay(
      visible = showCurrencyPicker,
      selectedCode = draft.currencyCode,
      onSelect = { selected ->
        draft = draft.copy(currencyCode = selected.code)
        showCurrencyPicker = false
      },
      onDismiss = { showCurrencyPicker = false },
    )
  }
}

@Composable
private fun SettingsSectionCard(
  iconBadge: @Composable () -> Unit,
  title: String,
  subtitle: String,
  trailingBadge: (@Composable () -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = RobloxCardDark,
    border = BorderStroke(1.dp, RobloxBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = RobloxAccentBlue.copy(alpha = 0.14f),
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            iconBadge()
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = title,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          modifier = Modifier.weight(1f),
        )
        if (trailingBadge != null) {
          trailingBadge()
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = subtitle,
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
      )

      Spacer(modifier = Modifier.height(14.dp))

      content()
    }
  }
}

@Composable
private fun BadgeToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
  iconContent: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = RobloxBackground,
    border = BorderStroke(1.dp, RobloxBorder),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable { onCheckedChange(!checked) }
      .testTag(tag),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = RobloxSurfaceElevated,
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          iconContent()
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          color = RobloxTextPrimary,
          fontFamily = RobloxSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
        )
        Text(
          text = subtitle,
          color = RobloxTextSecondary,
          fontFamily = RobloxSansFontFamily,
          fontSize = 12.5.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = RobloxAccentBlue,
          uncheckedThumbColor = RobloxTextSecondary,
          uncheckedTrackColor = RobloxSurfaceElevated,
          uncheckedBorderColor = RobloxBorder,
        ),
      )
    }
  }
}

@Composable
private fun ThemeOptionButton(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (selected) RobloxAccentBlue.copy(alpha = 0.16f) else RobloxBackground,
    border = BorderStroke(1.2.dp, if (selected) RobloxAccentBlue else RobloxBorder),
    modifier = modifier
      .height(48.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxSize(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) RobloxAccentBlue else RobloxTextPrimary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        color = if (selected) RobloxAccentBlue else RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
      )
    }
  }
}

@Composable
private fun CurrencyPickerOverlay(
  visible: Boolean,
  selectedCode: String,
  onSelect: (StoreCurrency) -> Unit,
  onDismiss: () -> Unit,
) {
  Box(modifier = Modifier.fillMaxSize()) {
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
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
          .fillMaxHeight(0.82f)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = { },
          ),
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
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
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.settings_select_currency),
              color = RobloxTextPrimary,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_close),
                tint = RobloxTextPrimary,
              )
            }
          }
          HorizontalDivider(color = RobloxDivider, thickness = 0.8.dp)

          LazyColumn(modifier = Modifier.weight(1f)) {
            items(supportedCurrencies, key = { it.code }) { currency ->
              val isSelected = currency.code == selectedCode
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onSelect(currency) }
                  .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = currency.displayLabel,
                  color = RobloxTextPrimary,
                  fontFamily = RobloxSansFontFamily,
                  fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                  fontSize = 16.sp,
                  modifier = Modifier.weight(1f),
                )
                RadioButton(
                  selected = isSelected,
                  onClick = { onSelect(currency) },
                  colors = RadioButtonDefaults.colors(
                    selectedColor = RobloxAccentBlue,
                    unselectedColor = RobloxTextSecondary,
                  ),
                )
              }
              HorizontalDivider(color = RobloxDivider.copy(alpha = 0.5f), thickness = 0.6.dp)
            }
          }
        }
      }
    }
  }
}
