package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.MotionEvent
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.model.AvatarCatalogRepository
import com.example.model.AvatarLoadout
import com.example.model.RobloxMarketplaceItem
import com.example.ui.theme.RobloxAccentBlue
import com.example.ui.theme.RobloxSansFontFamily
import java.io.ByteArrayInputStream
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.json.JSONObject

@Stable
class ThreeJsAvatarController {
  internal var webView: WebView? = null
  internal var isReady by mutableStateOf(false)

  fun resetCamera() {
    evaluateJs("window.AvatarStudio && window.AvatarStudio.resetCamera();")
  }

  fun rotateBy(degrees: Float) {
    evaluateJs("window.AvatarStudio && window.AvatarStudio.rotateBy(${degrees.toDouble()});")
  }

  fun zoomBy(factor: Float) {
    evaluateJs("window.AvatarStudio && window.AvatarStudio.zoomBy(${factor.toDouble()});")
  }

  internal fun applyConfigJson(configJson: String) {
    val quoted = JSONObject.quote(configJson)
    evaluateJs("window.AvatarStudio && window.AvatarStudio.setConfig($quoted);")
  }

  private fun evaluateJs(script: String) {
    val wv = webView ?: return
    if (!isReady) return
    wv.post {
      wv.evaluateJavascript(script, null)
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThreeJsAvatarViewport(
  loadout: AvatarLoadout,
  previewItem: RobloxMarketplaceItem? = null,
  isEmotePlaying: Boolean = true,
  controller: ThreeJsAvatarController = remember { ThreeJsAvatarController() },
  modifier: Modifier = Modifier,
) {
  val isInspection = LocalInspectionMode.current
  val configJson = remember(loadout, previewItem, isEmotePlaying) {
    buildAvatarThreeJsJson(
      loadout = loadout,
      previewItem = previewItem,
      isEmotePlaying = isEmotePlaying,
    )
  }

  if (isInspection) {
    AnimatedRobloxAvatar(
      loadout = loadout,
      modifier = modifier,
    )
    return
  }

  var latestJson by remember { mutableStateOf(configJson) }
  latestJson = configJson

  LaunchedEffect(configJson, controller.isReady) {
    if (controller.isReady) {
      controller.applyConfigJson(configJson)
    }
  }

  DisposableEffect(controller) {
    onDispose {
      controller.webView?.destroy()
      controller.webView = null
      controller.isReady = false
    }
  }

  AndroidView(
    modifier = modifier.testTag("threejs_avatar_viewport"),
    factory = { ctx ->
      WebView(ctx).apply {
        setBackgroundColor(AndroidColor.TRANSPARENT)
        setLayerType(View.LAYER_TYPE_HARDWARE, null)
        isVerticalScrollBarEnabled = false
        isHorizontalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER

        settings.apply {
          javaScriptEnabled = true
          domStorageEnabled = false
          allowFileAccess = false
          allowContentAccess = false
          mediaPlaybackRequiresUserGesture = true
          cacheMode = WebSettings.LOAD_NO_CACHE
          useWideViewPort = true
          loadWithOverviewMode = true
        }

        // Prevent parent vertical scroll containers from stealing orbit drags on the 3D stage
        setOnTouchListener { v, event ->
          when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
              v.parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
              v.parent?.requestDisallowInterceptTouchEvent(false)
            }
          }
          false
        }

        addJavascriptInterface(
          object {
            @JavascriptInterface
            fun onReady() {
              post {
                controller.isReady = true
                controller.applyConfigJson(latestJson)
              }
            }
          },
          "AndroidAvatarBridge",
        )

        webViewClient = object : WebViewClient() {
          override fun shouldInterceptRequest(
            view: WebView?,
            request: WebResourceRequest?,
          ): WebResourceResponse? {
            val uri = request?.url ?: return null
            if (uri.scheme == "https" && uri.host == ASSET_HOST) {
              val assetName = when (uri.path) {
                "/index.html", "/" -> "avatar3d/index.html"
                "/three.min.js" -> "avatar3d/three.min.js"
                "/OrbitControls.js" -> "avatar3d/OrbitControls.js"
                else -> return notFoundResponse()
              }
              val mime = if (assetName.endsWith(".html")) "text/html" else "application/javascript"
              return runCatching {
                WebResourceResponse(mime, "UTF-8", ctx.assets.open(assetName))
              }.getOrElse { notFoundResponse() }
            }
            return notFoundResponse()
          }
        }

        controller.webView = this
        loadUrl("https://$ASSET_HOST/index.html")
      }
    },
    update = {
      if (controller.isReady) {
        controller.applyConfigJson(configJson)
      }
    },
  )
}

private const val ASSET_HOST = "local-avatar.studio"

private fun notFoundResponse(): WebResourceResponse =
  WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(ByteArray(0)))

internal fun buildAvatarThreeJsJson(
  loadout: AvatarLoadout,
  previewItem: RobloxMarketplaceItem? = null,
  isEmotePlaying: Boolean = true,
): String {
  val animKey = if (!isEmotePlaying) {
    "idle"
  } else {
    resolveAnimationKey(loadout.animationKey, previewItem)
  }

  val combinedText = buildString {
    append(loadout.shirtStyle).append(' ')
    append(loadout.hatStyle).append(' ')
    append(loadout.hairStyle).append(' ')
    append(loadout.faceStyle).append(' ')
    append(loadout.bodyStyle).append(' ')
    append(loadout.equippedSummary).append(' ')
    if (previewItem != null) {
      append(previewItem.name).append(' ')
      append(previewItem.categoryLabel).append(' ')
      append(previewItem.itemType)
    }
  }.lowercase(Locale.US)

  val hasCap = loadout.hatStyle != "none" ||
    combinedText.contains("cap") ||
    combinedText.contains("hat") ||
    combinedText.contains("beanie") ||
    combinedText.contains("helmet") ||
    combinedText.contains("fedora")

  val hasGlasses = loadout.faceStyle.contains("glasses", true) ||
    combinedText.contains("glasses") ||
    combinedText.contains("shades") ||
    combinedText.contains("goggles")

  val hasNecklace = combinedText.contains("necklace") || combinedText.contains("chain")
  val hasCrown = combinedText.contains("crown") ||
    combinedText.contains("halo") ||
    combinedText.contains("mahoraga") ||
    combinedText.contains("tiara")
  val hasWings = combinedText.contains("wing") ||
    combinedText.contains("cape") ||
    combinedText.contains("backpack") ||
    combinedText.contains("aura")

  val hasHair = loadout.hairStyle != "none" || combinedText.contains("hair")

  val hairColor = when {
    combinedText.contains("blonde") || combinedText.contains("gold") -> "#e6c36a"
    combinedText.contains("white") || combinedText.contains("silver") -> "#e2e8f0"
    combinedText.contains("pink") -> "#f472b6"
    combinedText.contains("blue") -> "#3b82f6"
    combinedText.contains("red") -> "#dc2626"
    else -> "#1b1512"
  }

  val shirtPattern = when {
    combinedText.contains("sweater") || combinedText.contains("knit") -> "sweater"
    combinedText.contains("jacket") || combinedText.contains("hoodie") || combinedText.contains("coat") -> "jacket"
    combinedText.contains("t-shirt") || combinedText.contains("tee") -> "tshirt"
    else -> "classic"
  }

  val shirtColor = when {
    combinedText.contains("red") || combinedText.contains("santa") -> "#991b1b"
    combinedText.contains("white") -> "#dce2ec"
    combinedText.contains("blue") || combinedText.contains("korblox") -> "#1d3557"
    combinedText.contains("green") -> "#14532d"
    combinedText.contains("purple") || combinedText.contains("starwisp") -> "#4c1d95"
    else -> "#252a38"
  }

  val shirtAccent = when {
    combinedText.contains("gold") || combinedText.contains("mahoraga") -> "#f59e0b"
    combinedText.contains("pink") -> "#ec4899"
    combinedText.contains("red") -> "#ef4444"
    combinedText.contains("green") -> "#22c55e"
    else -> "#335fff"
  }

  val bodyStyle = when {
    combinedText.contains("mini") || combinedText.contains("plushie") -> "mini_plushie"
    combinedText.contains("tall") || combinedText.contains("muscle") || combinedText.contains("superhero") -> "tall_muscle"
    combinedText.contains("r6") || combinedText.contains("classic") -> "r6_classic"
    else -> loadout.bodyStyle
  }

  val expression = when {
    animKey == "vibing" || animKey == "dance" -> "vibing"
    combinedText.contains("cool") || hasGlasses -> "cool"
    combinedText.contains("happy") || combinedText.contains("smile") -> "open"
    else -> "smile"
  }

  val previewColor = when {
    previewItem == null -> "#335fff"
    previewItem.name.contains("red", true) -> "#ef4444"
    previewItem.name.contains("gold", true) -> "#f59e0b"
    previewItem.name.contains("green", true) -> "#22c55e"
    previewItem.name.contains("purple", true) -> "#a855f7"
    else -> "#335fff"
  }

  val pantsColor = if (combinedText.contains("korblox")) "#0f172a" else "#1e222b"
  val shoeColor = if (combinedText.contains("shoe") || combinedText.contains("sneaker")) "#e2e8f0" else "#111318"

  fun esc(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"")

  return buildString {
    append('{')
    append("\"animationKey\":\"${esc(animKey)}\",")
    append("\"bodyStyle\":\"${esc(bodyStyle)}\",")
    append("\"spawnEffectKey\":\"${esc(loadout.spawnEffectKey)}\",")
    append("\"skinColor\":\"#f1c27d\",")
    append("\"shirtColor\":\"${esc(shirtColor)}\",")
    append("\"shirtAccent\":\"${esc(shirtAccent)}\",")
    append("\"shirtPattern\":\"${esc(shirtPattern)}\",")
    append("\"pantsColor\":\"${esc(pantsColor)}\",")
    append("\"shoeColor\":\"${esc(shoeColor)}\",")
    append("\"hairColor\":\"${esc(hairColor)}\",")
    append("\"expression\":\"${esc(expression)}\",")
    append("\"hasCap\":$hasCap,")
    append("\"hasGlasses\":$hasGlasses,")
    append("\"hasNecklace\":$hasNecklace,")
    append("\"hasCrown\":$hasCrown,")
    append("\"hasWings\":$hasWings,")
    append("\"hasHair\":$hasHair,")
    append("\"isPreviewingItem\":${previewItem != null},")
    append("\"previewColor\":\"${esc(previewColor)}\",")
    append("\"forceWave\":false")
    append('}')
  }
}

private fun resolveAnimationKey(baseKey: String, previewItem: RobloxMarketplaceItem?): String {
  val previewLower = previewItem?.let { "${it.name} ${it.categoryLabel}".lowercase(Locale.US) }.orEmpty()
  return when {
    previewLower.contains("dance") || previewLower.contains("groovy") || previewLower.contains("boogie") -> "dance"
    previewLower.contains("vibing") -> "vibing"
    previewLower.contains("wave") || previewLower.contains("hello") -> "wave"
    previewLower.contains("run") || previewLower.contains("sprint") -> "run"
    previewLower.contains("walk") -> "walk"
    previewLower.contains("jump") || previewLower.contains("leap") -> "jump"
    previewLower.contains("sit") || previewLower.contains("chair") -> "sit"
    else -> baseKey.ifBlank { "idle" }
  }
}

@Composable
fun AnimatedRobloxAvatar(
  loadout: AvatarLoadout,
  avatarImageUrl: String? = null,
  rotationYDegrees: Float = 0f,
  celebrateTrigger: Int = 0,
  forceWaveMode: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "avatar_stage_anim")
  val cycle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2f * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(
        durationMillis = when {
          forceWaveMode -> 1500
          loadout.animationKey == "vibing" || loadout.animationKey == "dance" -> 1150
          loadout.animationKey == "wave" -> 1400
          else -> 2600
        },
        easing = LinearEasing,
      ),
      repeatMode = RepeatMode.Restart,
    ),
    label = "avatar_cycle",
  )

  val pulsePhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "aura_pulse",
  )

  val isVibing = loadout.animationKey == "vibing" || loadout.animationKey == "dance"
  val isWaving = forceWaveMode || loadout.animationKey == "wave"
  val isMini = loadout.bodyStyle == "mini_plushie"
  val isTallMuscle = loadout.bodyStyle == "tall_muscle"

  val scaleFactor = when {
    isMini -> 0.86f
    isTallMuscle -> 1.07f
    else -> 1f
  } * (if (isVibing) 1f + 0.025f * sin(cycle * 2f) else 1f)

  val bobTranslationY = when {
    isVibing -> sin(cycle * 2f) * 10f
    isWaving -> sin(cycle) * 6f
    else -> sin(cycle) * 4f
  }
  val swayTiltZ = when {
    isVibing -> sin(cycle) * 3.5f
    isWaving -> -3f + sin(cycle) * 2.5f
    else -> 0f
  }

  val resolvedUrl = loadout.previewAvatarUrl?.takeIf { it.isNotBlank() }
    ?: avatarImageUrl?.takeIf { it.isNotBlank() }

  val wornItems = AvatarCatalogRepository.marketplaceItems.filter { it.id in loadout.wornItemIds }
  val accentBlueColor = RobloxAccentBlue

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val baseBottom = size.height * 0.90f
      val unit = size.minDimension / 240f

      drawOval(
        color = Color.Black.copy(alpha = 0.42f),
        topLeft = Offset(cx - 56f * unit, baseBottom - 10f * unit),
        size = Size(112f * unit, 20f * unit),
      )

      if (loadout.spawnEffectKey != "none") {
        val auraColor = when (loadout.spawnEffectKey) {
          "phoenix" -> Color(0xFFFF8C24)
          "sunring" -> Color(0xFFFFD84D)
          else -> Color(0xFFAA66FF)
        }
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(auraColor.copy(alpha = 0.36f + 0.14f * pulsePhase), Color.Transparent),
            center = Offset(cx, baseBottom - 95f * unit),
            radius = 105f * unit,
          ),
          radius = 105f * unit,
          center = Offset(cx, baseBottom - 95f * unit),
        )
        drawOval(
          color = auraColor.copy(alpha = 0.78f),
          topLeft = Offset(cx - 64f * unit, baseBottom - 14f * unit),
          size = Size(128f * unit, 24f * unit),
          style = Stroke(width = 2.6f * unit),
        )
      }

      if (celebrateTrigger > 0 && (isVibing || isWaving || wornItems.isNotEmpty())) {
        val r = 74f * unit
        for (i in 0 until 6) {
          val a = (i * 60.0 + pulsePhase * 45.0) * PI / 180.0
          drawCircle(
            color = accentBlueColor.copy(alpha = 0.45f),
            radius = 3.2f * unit,
            center = Offset(
              cx + (r * cos(a)).toFloat(),
              baseBottom - 105f * unit + (r * 0.42f * sin(a)).toFloat(),
            ),
          )
        }
      }
    }

    RobloxMediaImage(
      imageUrl = resolvedUrl,
      fallbackRes = R.drawable.avatar_stage_center,
      contentDescription = "Roblox 3D Avatar",
      contentScale = ContentScale.Fit,
      modifier = Modifier
        .fillMaxSize(0.92f)
        .padding(bottom = 12.dp)
        .graphicsLayer {
          rotationY = rotationYDegrees
          rotationZ = swayTiltZ
          translationY = bobTranslationY
          scaleX = scaleFactor
          scaleY = scaleFactor
          cameraDistance = 14f * density
        },
    )

    if (wornItems.isNotEmpty()) {
      Row(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .padding(horizontal = 56.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        wornItems.take(4).forEach { worn ->
          Surface(
            shape = CircleShape,
            color = Color(0xFF1A1C23).copy(alpha = 0.88f),
            border = BorderStroke(1.2.dp, RobloxAccentBlue.copy(alpha = 0.8f)),
          ) {
            RobloxMediaImage(
              imageUrl = worn.imageUrl,
              fallbackRes = worn.imageRes,
              contentDescription = worn.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(28.dp)
                .clip(CircleShape),
            )
          }
        }
        if (wornItems.size > 4) {
          Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF1A1C23).copy(alpha = 0.88f),
          ) {
            Text(
              text = "+${wornItems.size - 4}",
              color = Color.White,
              fontFamily = RobloxSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 11.sp,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}
