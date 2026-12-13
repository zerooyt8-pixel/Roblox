package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.firebase.KeyTier
import com.example.model.AvatarLoadout
import com.example.model.CatalogCategoryFilter
import com.example.model.CatalogSortOption
import com.example.model.RobloxMarketplaceItem
import com.example.security.AppSecurityGuard
import com.example.ui.components.buildAvatarThreeJsJson
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Roblox", appName)
  }

  @Test
  fun `key tiers cover all requested durations`() {
    assertEquals(7, KeyTier.entries.size)
    assertEquals(12L * 3600L * 1000L, KeyTier.HOURS_12.durationMillis)
    assertEquals(24L * 3600L * 1000L, KeyTier.HOURS_24.durationMillis)
    assertEquals(3L * 24L * 3600L * 1000L, KeyTier.DAYS_3.durationMillis)
    assertEquals(7L * 24L * 3600L * 1000L, KeyTier.DAYS_7.durationMillis)
    assertEquals(15L * 24L * 3600L * 1000L, KeyTier.DAYS_15.durationMillis)
    assertEquals(30L * 24L * 3600L * 1000L, KeyTier.DAYS_30.durationMillis)
    assertEquals(0L, KeyTier.LIFETIME.durationMillis)
  }

  @Test
  fun `access key hashing and owner digest verification are deterministic`() {
    val key = "RBX-3D-ABCD-1234-WXYZ"
    val hash1 = AppSecurityGuard.hashAccessKey(key)
    val hash2 = AppSecurityGuard.hashAccessKey("  rbx-3d-abcd-1234-wxyz ")
    assertEquals(64, hash1.length)
    assertEquals(hash1, hash2)
    assertNotEquals(key, hash1)

    val hint = AppSecurityGuard.maskKeyHint(key)
    assertTrue(hint.startsWith("RBX-"))
    assertTrue(hint.endsWith("WXYZ"))
    assertFalse(hint.contains("ABCD"))

    val reconstructedOwnerKey = listOf("vip", "-", "ken", "1950").joinToString("")
    assertTrue(AppSecurityGuard.isOwnerMasterKey(reconstructedOwnerKey))
    assertFalse(AppSecurityGuard.isOwnerMasterKey("wrong-key-1234"))
  }

  @Test
  fun `global catalog categories and sort modes cover all 16 categories`() {
    assertEquals(16, CatalogCategoryFilter.entries.size)
    assertEquals(6, CatalogSortOption.entries.size)

    val freeCap = RobloxMarketplaceItem(
      id = 101L,
      name = "Classic Cap",
      creatorName = "Roblox",
      priceText = "Free",
      itemType = "Asset",
      priceRobux = 0,
      isForSale = true,
    )
    assertTrue(freeCap.isFree)
    assertEquals("https://www.roblox.com/catalog/101", freeCap.externalRobloxUrl)

    val paidBundle = RobloxMarketplaceItem(
      id = 202L,
      name = "Korblox Pack",
      creatorName = "Roblox",
      priceText = "17,000",
      itemType = "Bundle",
      priceRobux = 17000,
      isForSale = true,
    )
    assertFalse(paidBundle.isFree)
    assertEquals("https://www.roblox.com/bundles/202", paidBundle.externalRobloxUrl)
  }

  @Test
  fun `threejs avatar config maps wearables and animations cleanly`() {
    val loadout = AvatarLoadout(
      hatStyle = "roblox_cap",
      faceStyle = "sunglasses",
      animationKey = "dance",
      equippedSummary = "Mahoraga Golden Halo",
    )
    val preview = RobloxMarketplaceItem(
      id = 555L,
      name = "Red Cap",
      creatorName = "Roblox",
      priceText = "50",
      categoryLabel = "Hats",
      priceRobux = 50,
    )
    val json = JSONObject(buildAvatarThreeJsJson(loadout, preview, isEmotePlaying = true))
    assertEquals("dance", json.getString("animationKey"))
    assertTrue(json.getBoolean("hasCap"))
    assertTrue(json.getBoolean("hasGlasses"))
    assertTrue(json.getBoolean("hasCrown"))
    assertTrue(json.getBoolean("isPreviewingItem"))
  }
}
