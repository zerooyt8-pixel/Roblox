package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxBackground
import com.example.ui.theme.RobloxTextPrimary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HamburgerMenuWithBadgeIcon(
  modifier: Modifier = Modifier,
  tint: Color = RobloxTextPrimary,
  badgeColor: Color = RobloxAccentBlue,
) {
  Canvas(modifier = modifier.size(26.dp)) {
    val stroke = 2.dp.toPx()
    val left = 2.dp.toPx()
    val right = size.width - 4.dp.toPx()
    val topLineRight = size.width - 7.dp.toPx()

    drawLine(
      color = tint,
      start = Offset(left, size.height * 0.27f),
      end = Offset(topLineRight, size.height * 0.27f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(left, size.height * 0.50f),
      end = Offset(right, size.height * 0.50f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(left, size.height * 0.73f),
      end = Offset(right, size.height * 0.73f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawCircle(
      color = badgeColor,
      radius = 4.2.dp.toPx(),
      center = Offset(size.width - 4.dp.toPx(), size.height * 0.22f),
    )
  }
}

@Composable
fun RobloxWordmark(modifier: Modifier = Modifier) {
  Image(
    painter = painterResource(id = R.drawable.ic_roblox_wordmark),
    contentDescription = "ROBLOX",
    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(RobloxTextPrimary),
    modifier = modifier
      .height(18.dp)
      .width(101.dp),
  )
}

@Composable
fun RobloxTiltedSquareIcon(
  modifier: Modifier = Modifier,
  color: Color = RobloxTextPrimary,
) {
  Canvas(modifier = modifier) {
    rotate(degrees = 15f) {
      val outerSize = size.minDimension * 0.82f
      val innerSize = outerSize * 0.28f
      val cx = size.width / 2f
      val cy = size.height / 2f
      val path = Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(
          Rect(
            left = cx - outerSize / 2f,
            top = cy - outerSize / 2f,
            right = cx + outerSize / 2f,
            bottom = cy + outerSize / 2f,
          )
        )
        addRect(
          Rect(
            left = cx - innerSize / 2f,
            top = cy - innerSize / 2f,
            right = cx + innerSize / 2f,
            bottom = cy + innerSize / 2f,
          )
        )
      }
      drawPath(path = path, color = color)
    }
  }
}

@Composable
fun RobuxCoinIcon(
  modifier: Modifier = Modifier,
  sizeDp: Dp = 22.dp,
  tint: Color = RobloxTextPrimary,
) {
  Canvas(modifier = modifier.size(sizeDp)) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val minDim = size.minDimension

    // Outer rounded hexagon outline
    val outerR = minDim * 0.455f
    val outerHex = Path()
    for (i in 0 until 6) {
      val angle = (i * 60.0 - 90.0) * PI / 180.0
      val x = cx + (outerR * cos(angle)).toFloat()
      val y = cy + (outerR * sin(angle)).toFloat()
      if (i == 0) outerHex.moveTo(x, y) else outerHex.lineTo(x, y)
    }
    outerHex.close()
    drawPath(
      path = outerHex,
      color = tint,
      style = Stroke(width = minDim * 0.075f, join = StrokeJoin.Round),
    )

    // Inner solid white hexagon with square cutout
    val innerR = minDim * 0.305f
    val sqHalf = minDim * 0.132f
    val innerNut = Path().apply {
      fillType = PathFillType.EvenOdd
      for (i in 0 until 6) {
        val angle = (i * 60.0 - 90.0) * PI / 180.0
        val x = cx + (innerR * cos(angle)).toFloat()
        val y = cy + (innerR * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
      }
      close()
      addRoundRect(
        RoundRect(
          left = cx - sqHalf,
          top = cy - sqHalf,
          right = cx + sqHalf,
          bottom = cy + sqHalf,
          cornerRadius = CornerRadius(minDim * 0.025f, minDim * 0.025f),
        )
      )
    }
    drawPath(path = innerNut, color = tint)
    // Subtle rounded bevel on inner hexagon vertices matching the screenshot
    val innerOutline = Path().apply {
      for (i in 0 until 6) {
        val angle = (i * 60.0 - 90.0) * PI / 180.0
        val x = cx + ((innerR - minDim * 0.015f) * cos(angle)).toFloat()
        val y = cy + ((innerR - minDim * 0.015f) * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
      }
      close()
    }
    drawPath(
      path = innerOutline,
      color = tint,
      style = Stroke(width = minDim * 0.04f, join = StrokeJoin.Round),
    )
  }
}

@Composable
fun AddFriendsIcon(
  modifier: Modifier = Modifier,
  tint: Color = RobloxTextPrimary,
) {
  Canvas(modifier = modifier.size(28.dp)) {
    val stroke = 1.8.dp.toPx()
    // Tilted square head
    rotate(degrees = 14f, pivot = Offset(size.width * 0.42f, size.height * 0.29f)) {
      val head = size.minDimension * 0.29f
      drawRoundRect(
        color = tint,
        topLeft = Offset(size.width * 0.42f - head / 2f, size.height * 0.29f - head / 2f),
        size = Size(head, head),
        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
        style = Stroke(width = stroke, join = StrokeJoin.Round),
      )
    }
    // Shoulders arc
    val bodyPath = Path().apply {
      moveTo(size.width * 0.14f, size.height * 0.78f)
      cubicTo(
        size.width * 0.14f, size.height * 0.56f,
        size.width * 0.30f, size.height * 0.52f,
        size.width * 0.44f, size.height * 0.52f,
      )
      cubicTo(
        size.width * 0.53f, size.height * 0.52f,
        size.width * 0.60f, size.height * 0.55f,
        size.width * 0.64f, size.height * 0.60f,
      )
    }
    drawPath(
      path = bodyPath,
      color = tint,
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
    // Bottom horizontal baseline under shoulders
    drawLine(
      color = tint,
      start = Offset(size.width * 0.14f, size.height * 0.78f),
      end = Offset(size.width * 0.50f, size.height * 0.78f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    // Plus sign at bottom right
    val px = size.width * 0.75f
    val py = size.height * 0.73f
    val arm = size.minDimension * 0.14f
    drawLine(
      color = tint,
      start = Offset(px - arm, py),
      end = Offset(px + arm, py),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(px, py - arm),
      end = Offset(px, py + arm),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun ShareQrIcon(
  modifier: Modifier = Modifier,
  tint: Color = RobloxTextPrimary,
) {
  Canvas(modifier = modifier.size(26.dp)) {
    val stroke = 1.9.dp.toPx()
    val box = size.minDimension * 0.32f
    val pad = size.minDimension * 0.12f
    val gap = size.minDimension * 0.12f
    val r = CornerRadius(2.dp.toPx(), 2.dp.toPx())

    // Top-left
    drawRoundRect(
      color = tint,
      topLeft = Offset(pad, pad),
      size = Size(box, box),
      cornerRadius = r,
      style = Stroke(width = stroke),
    )
    // Top-right
    drawRoundRect(
      color = tint,
      topLeft = Offset(pad + box + gap, pad),
      size = Size(box, box),
      cornerRadius = r,
      style = Stroke(width = stroke),
    )
    // Bottom-left
    drawRoundRect(
      color = tint,
      topLeft = Offset(pad, pad + box + gap),
      size = Size(box, box),
      cornerRadius = r,
      style = Stroke(width = stroke),
    )
    // Bottom-right QR dots
    val bx = pad + box + gap
    val by = pad + box + gap
    val dot = box * 0.36f
    drawRect(color = tint, topLeft = Offset(bx, by), size = Size(dot, dot))
    drawRect(color = tint, topLeft = Offset(bx + box - dot, by + dot * 0.6f), size = Size(dot, dot))
    drawRect(color = tint, topLeft = Offset(bx + dot * 0.5f, by + box - dot), size = Size(dot, dot))
    drawRect(color = tint, topLeft = Offset(bx + box - dot, by), size = Size(dot * 0.8f, dot * 0.8f))
  }
}

@Composable
fun ChatNavIcon(
  modifier: Modifier = Modifier,
  tint: Color = RobloxTextPrimary,
  filled: Boolean = false,
) {
  val backgroundColor = RobloxBackground
  Canvas(modifier = modifier.size(22.dp)) {
    val stroke = 1.6.dp.toPx()
    val left = 2.dp.toPx()
    val top = 3.dp.toPx()
    val right = size.width - 2.dp.toPx()
    val bottom = size.height - 5.dp.toPx()
    val radius = 3.5.dp.toPx()

    val path = Path().apply {
      moveTo(left + radius, top)
      lineTo(right - radius, top)
      quadraticTo(right, top, right, top + radius)
      lineTo(right, bottom - radius)
      quadraticTo(right, bottom, right - radius, bottom)
      lineTo(left + 6.5.dp.toPx(), bottom)
      lineTo(left + 2.5.dp.toPx(), size.height - 2.dp.toPx())
      lineTo(left + 2.5.dp.toPx(), bottom)
      quadraticTo(left, bottom, left, bottom - radius)
      lineTo(left, top + radius)
      quadraticTo(left, top, left + radius, top)
      close()
    }
    if (filled) {
      drawPath(path = path, color = tint)
      val lineColor = backgroundColor
      drawLine(
        color = lineColor,
        start = Offset(left + 4.dp.toPx(), (top + bottom) * 0.42f),
        end = Offset(right - 4.dp.toPx(), (top + bottom) * 0.42f),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = lineColor,
        start = Offset(left + 4.dp.toPx(), (top + bottom) * 0.62f),
        end = Offset(right - 6.dp.toPx(), (top + bottom) * 0.62f),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
    } else {
      drawPath(
        path = path,
        color = tint,
        style = Stroke(width = stroke, join = StrokeJoin.Round),
      )
      drawLine(
        color = tint,
        start = Offset(left + 4.dp.toPx(), (top + bottom) * 0.42f),
        end = Offset(right - 4.dp.toPx(), (top + bottom) * 0.42f),
        strokeWidth = 1.4.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = tint,
        start = Offset(left + 4.dp.toPx(), (top + bottom) * 0.62f),
        end = Offset(right - 6.dp.toPx(), (top + bottom) * 0.62f),
        strokeWidth = 1.4.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }
  }
}

@Composable
fun RobloxPlusHexIcon(
  modifier: Modifier = Modifier,
  tint: Color = RobloxTextPrimary,
) {
  Canvas(modifier = modifier.size(22.dp)) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.44f
    val outer = Path()
    for (i in 0 until 6) {
      val angle = (i * 60.0 - 90.0) * PI / 180.0
      val x = cx + (r * cos(angle)).toFloat()
      val y = cy + (r * sin(angle)).toFloat()
      if (i == 0) outer.moveTo(x, y) else outer.lineTo(x, y)
    }
    outer.close()
    drawPath(outer, color = tint, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))

    val r2 = size.minDimension * 0.24f
    val inner = Path()
    for (i in 0 until 6) {
      val angle = (i * 60.0 - 90.0) * PI / 180.0
      val x = cx + (r2 * cos(angle)).toFloat()
      val y = cy + (r2 * sin(angle)).toFloat()
      if (i == 0) inner.moveTo(x, y) else inner.lineTo(x, y)
    }
    inner.close()
    drawPath(inner, color = tint, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))
    drawLine(
      color = tint,
      start = Offset(cx - r2 * 0.85f, cy + r2 * 0.4f),
      end = Offset(cx - r2 * 0.85f, cy + r * 0.85f),
      strokeWidth = 1.4.dp.toPx(),
      cap = StrokeCap.Round,
    )
  }
}

@Composable
fun MomentsNavIcon(
  modifier: Modifier = Modifier,
  tint: Color = RobloxTextPrimary,
  filled: Boolean = false,
) {
  val bgColor = RobloxBackground
  Canvas(modifier = modifier.size(23.dp)) {
    rotate(degrees = 14f) {
      val boxSize = size.minDimension * 0.78f
      val left = (size.width - boxSize) / 2f
      val top = (size.height - boxSize) / 2f
      val r = CornerRadius(3.dp.toPx(), 3.dp.toPx())
      if (filled) {
        drawRoundRect(
          color = tint,
          topLeft = Offset(left, top),
          size = Size(boxSize, boxSize),
          cornerRadius = r,
        )
      } else {
        drawRoundRect(
          color = tint,
          topLeft = Offset(left, top),
          size = Size(boxSize, boxSize),
          cornerRadius = r,
          style = Stroke(width = 1.7.dp.toPx(), join = StrokeJoin.Round),
        )
      }

      val cx = size.width / 2f
      val cy = size.height / 2f
      val triR = boxSize * 0.25f
      val triPath = Path().apply {
        moveTo(cx - triR * 0.55f, cy - triR * 0.85f)
        lineTo(cx + triR * 0.95f, cy)
        lineTo(cx - triR * 0.55f, cy + triR * 0.85f)
        close()
      }
      drawPath(
        path = triPath,
        color = if (filled) bgColor else tint,
      )
    }
  }
}
