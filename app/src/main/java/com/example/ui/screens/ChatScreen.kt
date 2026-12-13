package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HamburgerMenuWithBadgeIcon
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxBorder
import com.example.ui.theme.RobloxSansFontFamily
import com.example.ui.theme.RobloxTextPrimary
import com.example.ui.theme.RobloxTextSecondary

@Composable
fun ChatScreen(
  onOpenDrawer: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenAddFriends: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(RobloxBackground)
      .statusBarsPadding(),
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
        modifier = Modifier.testTag("chat_menu_button"),
      ) {
        HamburgerMenuWithBadgeIcon()
      }

      Spacer(modifier = Modifier.width(6.dp))

      Text(
        text = stringResource(R.string.chat_title),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
      )

      Spacer(modifier = Modifier.weight(1f))

      IconButton(
        onClick = onOpenSearch,
        modifier = Modifier.testTag("chat_search_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Search,
          contentDescription = stringResource(R.string.cd_search),
          tint = RobloxTextPrimary,
          modifier = Modifier.size(26.dp),
        )
      }

      IconButton(
        onClick = onOpenAddFriends,
        modifier = Modifier.testTag("chat_compose_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.EditNote,
          contentDescription = stringResource(R.string.cd_compose_chat),
          tint = RobloxTextPrimary,
          modifier = Modifier.size(27.dp),
        )
      }
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 30.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      EmptyFriendsTiltedEmblem(
        borderColor = RobloxBorder.copy(alpha = 0.7f),
        iconTint = RobloxTextSecondary,
      )

      Spacer(modifier = Modifier.height(22.dp))

      Text(
        text = stringResource(R.string.add_friends_title),
        color = RobloxTextPrimary,
        fontFamily = RobloxSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = stringResource(R.string.no_friends_desc),
        color = RobloxTextSecondary,
        fontFamily = RobloxSansFontFamily,
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(26.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = RobloxTextPrimary,
        modifier = Modifier
          .fillMaxWidth()
          .height(46.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable(onClick = onOpenAddFriends)
          .testTag("chat_add_friends_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = stringResource(R.string.add_friends_title),
            color = RobloxBackground,
            fontFamily = RobloxSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.5.sp,
          )
        }
      }
    }
  }
}

@Composable
fun EmptyFriendsTiltedEmblem(
  borderColor: Color,
  iconTint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(104.dp)) {
    rotate(degrees = -12f) {
      val boxSize = size.minDimension * 0.86f
      val left = (size.width - boxSize) / 2f
      val top = (size.height - boxSize) / 2f
      drawRoundRect(
        color = borderColor,
        topLeft = Offset(left, top),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx()),
      )
    }

    // Tilted person silhouette inside
    rotate(degrees = -12f) {
      val stroke = 2.4.dp.toPx()
      rotate(degrees = 14f, pivot = Offset(size.width * 0.50f, size.height * 0.35f)) {
        val head = size.minDimension * 0.21f
        drawRoundRect(
          color = iconTint,
          topLeft = Offset(size.width * 0.50f - head / 2f, size.height * 0.35f - head / 2f),
          size = Size(head, head),
          cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
          style = Stroke(width = stroke, join = StrokeJoin.Round),
        )
      }
      val body = Path().apply {
        moveTo(size.width * 0.31f, size.height * 0.72f)
        cubicTo(
          size.width * 0.31f, size.height * 0.54f,
          size.width * 0.42f, size.height * 0.51f,
          size.width * 0.50f, size.height * 0.51f,
        )
        cubicTo(
          size.width * 0.58f, size.height * 0.51f,
          size.width * 0.69f, size.height * 0.54f,
          size.width * 0.69f, size.height * 0.72f,
        )
        close()
      }
      drawPath(
        path = body,
        color = iconTint,
        style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
    }
  }
}
