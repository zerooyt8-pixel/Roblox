package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.RobloxSurfaceElevated
import com.example.ui.theme.RobloxTextSecondary

@Composable
fun RobloxMediaImage(
  imageUrl: String?,
  @DrawableRes fallbackRes: Int?,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
  isItemPlaceholder: Boolean = false,
) {
  if (!imageUrl.isNullOrBlank()) {
    SubcomposeAsyncImage(
      model = ImageRequest.Builder(LocalContext.current)
        .data(imageUrl)
        .crossfade(true)
        .build(),
      contentDescription = contentDescription,
      contentScale = contentScale,
      loading = {
        FallbackOrPlaceholder(
          fallbackRes = fallbackRes,
          contentDescription = contentDescription,
          contentScale = contentScale,
          isItemPlaceholder = isItemPlaceholder,
        )
      },
      error = {
        FallbackOrPlaceholder(
          fallbackRes = fallbackRes,
          contentDescription = contentDescription,
          contentScale = contentScale,
          isItemPlaceholder = isItemPlaceholder,
        )
      },
      modifier = modifier,
    )
  } else {
    Box(modifier = modifier) {
      FallbackOrPlaceholder(
        fallbackRes = fallbackRes,
        contentDescription = contentDescription,
        contentScale = contentScale,
        isItemPlaceholder = isItemPlaceholder,
      )
    }
  }
}

@Composable
private fun FallbackOrPlaceholder(
  @DrawableRes fallbackRes: Int?,
  contentDescription: String?,
  contentScale: ContentScale,
  isItemPlaceholder: Boolean,
) {
  if (fallbackRes != null) {
    Image(
      painter = painterResource(id = fallbackRes),
      contentDescription = contentDescription,
      contentScale = contentScale,
      modifier = Modifier.fillMaxSize(),
    )
  } else {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(RobloxSurfaceElevated),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = if (isItemPlaceholder) Icons.Outlined.Checkroom else Icons.Outlined.Person,
        contentDescription = contentDescription,
        tint = RobloxTextSecondary,
        modifier = Modifier.size(28.dp),
      )
    }
  }
}
